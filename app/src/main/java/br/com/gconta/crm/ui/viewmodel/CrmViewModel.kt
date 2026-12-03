package br.com.gconta.crm.ui.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.core.FcmNotificationHelper
import br.com.gconta.crm.core.UserPreferencesStore
import br.com.gconta.crm.core.reauthenticateWithGoogle
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.OfficeRecord
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.model.UserProfile
import br.com.gconta.crm.data.remote.AsaasFunctionsClient
import br.com.gconta.crm.data.remote.OfficeFunctionsClient
import br.com.gconta.crm.data.repository.CrmRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.TotpMultiFactorGenerator
import com.google.firebase.auth.TotpSecret
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CrmViewModel(
    @Suppress("unused") private val context: Context,
    internal val repository: CrmRepository,
    private val prefsStore: UserPreferencesStore,
    internal val asaasFunctions: AsaasFunctionsClient,
    val currentUserId: String,
    val currentUserEmail: String,
    private val officeFunctions: OfficeFunctionsClient = OfficeFunctionsClient()
) : ViewModel() {

    private val _twoFactorEnabled = MutableStateFlow(
        Firebase.auth.currentUser?.multiFactor?.enrolledFactors?.any {
            it.factorId == TotpMultiFactorGenerator.FACTOR_ID
        } == true
    )
    val twoFactorEnabled: StateFlow<Boolean> = _twoFactorEnabled.asStateFlow()

    private val _totpEnrollment = MutableStateFlow<TotpEnrollmentInfo?>(null)
    val totpEnrollment: StateFlow<TotpEnrollmentInfo?> = _totpEnrollment.asStateFlow()
    private var pendingTotpSecret: TotpSecret? = null

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val preferredLanguage: StateFlow<String> = prefsStore.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "pt")

    val darkMode: StateFlow<String> = prefsStore.darkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "system")

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow(TAG, "userProfile")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentOffice: StateFlow<UiState<OfficeRecord?>> =
        userProfile.flatMapLatest { profileState ->
            val officeId = (profileState as? UiState.Success)?.data?.officeId?.trim().orEmpty()
            if (officeId.isNotBlank()) {
                repository.observeOffice(officeId).toUiStateFlow(TAG, "currentOffice")
            } else {
                flowOf(UiState.Success(null))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        userProfile.flatMapLatest { profileState ->
            val officeId = (profileState as? UiState.Success)?.data?.officeId?.trim().orEmpty()
            repository.observeAuditLogs(currentUserId, officeId)
                .toUiStateFlow(TAG, "auditLogs")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        userProfile.flatMapLatest { profileState ->
            val loaded = (profileState as? UiState.Success)?.data
            val canListAll = (loaded?.role == "ADMIN" && loaded.active) ||
                currentUserEmail.equals("diretoria@gcontadf.com", ignoreCase = true)
            if (canListAll) {
                repository.observeAllUsersForAdmin().toUiStateFlow(TAG, "adminUsers")
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch {
            val lang = prefsStore.preferredLanguage.first()
            val theme = prefsStore.darkMode.first()
            repository.ensureUserProfile(lang, theme)
            registerFcmToken()
        }
        viewModelScope.launch {
            userProfile.collect { profileState ->
                val profile = (profileState as? UiState.Success)?.data
                if (profile != null) {
                    repository.activeOfficeId = profile.officeId.trim()
                    FcmNotificationHelper.syncTopicSubscription(profile.role)
                }
            }
        }
    }

    private fun registerFcmToken() {
        FcmNotificationHelper.fetchFcmToken { token ->
            viewModelScope.launch {
                repository.updateFcmToken(token)
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            prefsStore.setLanguage(code)
            repository.syncPreferencesToProfile(code, darkMode.value)
        }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch {
            prefsStore.setDarkMode(mode)
            repository.syncPreferencesToProfile(preferredLanguage.value, mode)
        }
    }

    fun beginTwoFactorEnrollment(context: Context, credentialManager: CredentialManager) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                reauthenticateWithGoogle(context, credentialManager)
                val user = Firebase.auth.currentUser ?: error("Sessão Firebase encerrada.")
                val session = user.multiFactor.session.await()
                val secret = TotpMultiFactorGenerator.generateSecret(session).await()
                pendingTotpSecret = secret
                _totpEnrollment.value = TotpEnrollmentInfo(
                    sharedSecretKey = secret.sharedSecretKey,
                    qrCodeUri = secret.generateQrCodeUrl(user.email ?: currentUserEmail, "GConta CRM")
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _snackbarMessage.value = error.localizedMessage ?: "Não foi possível iniciar a configuração de MFA."
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun completeTwoFactorEnrollment(code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val secret = pendingTotpSecret ?: error("Inicie a configuração do autenticador primeiro.")
                val user = Firebase.auth.currentUser ?: error("Sessão Firebase encerrada.")
                require(code.length == 6 && code.all(Char::isDigit)) { "Informe o código TOTP de seis dígitos." }
                val assertion = TotpMultiFactorGenerator.getAssertionForEnrollment(secret, code)
                user.multiFactor.enroll(assertion, "GConta CRM").await()
                _twoFactorEnabled.value = true
                pendingTotpSecret = null
                _totpEnrollment.value = null
                repository.updateTwoFactor(true)
                _snackbarMessage.value = "MFA TOTP ativado no Firebase Authentication."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _snackbarMessage.value = error.localizedMessage ?: "Não foi possível ativar MFA."
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun disableTwoFactor(context: Context, credentialManager: CredentialManager) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                reauthenticateWithGoogle(context, credentialManager)
                val user = Firebase.auth.currentUser ?: error("Sessão Firebase encerrada.")
                val factor = user.multiFactor.enrolledFactors.firstOrNull {
                    it.factorId == TotpMultiFactorGenerator.FACTOR_ID
                } ?: error("Não há um autenticador TOTP cadastrado.")
                user.multiFactor.unenroll(factor.uid).await()
                _twoFactorEnabled.value = false
                repository.updateTwoFactor(false)
                _snackbarMessage.value = "MFA TOTP desativado no Firebase Authentication."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _snackbarMessage.value = error.localizedMessage ?: "Não foi possível desativar MFA."
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateLgpdConsent(accepted: Boolean) {
        viewModelScope.launch {
            val res = repository.updateLgpdConsent(accepted)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun createOffice(name: String, cnpj: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = officeFunctions.createOffice(name, cnpj)
            _isBusy.value = false
            _snackbarMessage.value = res.fold(
                onSuccess = {
                    repository.activeOfficeId = it.officeId
                    "Escritório multi-tenant criado (${it.officeId})"
                },
                onFailure = { it.localizedMessage ?: "Não foi possível criar o escritório." }
            )
        }
    }

    fun updateUserRole(targetUid: String, targetEmail: String, role: String, active: Boolean) {
        viewModelScope.launch {
            val officeId = repository.activeOfficeId.trim()
            if (officeId.isNotBlank()) {
                val res = officeFunctions.assignOfficeMember(targetUid, role, active)
                _snackbarMessage.value = if (res.isSuccess) {
                    "Membro vinculado ao escritório ($role)"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Falha ao atualizar membro do escritório"
                }
            } else {
                val res = repository.updateUserRoleAsAdmin(targetUid, targetEmail, role, active)
                _snackbarMessage.value = if (res.isSuccess) {
                    "Permissão RBAC atualizada ($role)"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Falha RBAC"
                }
            }
        }
    }

    fun recordExportAudit(format: String) {
        viewModelScope.launch {
            repository.logAuditEvent(
                action = "EXPORT_REPORT_$format",
                targetType = "MONTHLY_REPORT",
                details = "Generated and exported monthly compliance/CRM report ($format)",
                standard = "LGPD"
            )
        }
    }

    fun loadStarterTemplates() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.loadStarterAccountingTemplates()
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Modelos iniciais carregados"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao carregar modelos"
            }
        }
    }

    private companion object {
        const val TAG = "CrmViewModel"
    }
}

data class TotpEnrollmentInfo(
    val sharedSecretKey: String,
    val qrCodeUri: String
)
