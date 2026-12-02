package br.com.gconta.crm.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.BuildConfig
import br.com.gconta.crm.core.FcmNotificationHelper
import br.com.gconta.crm.core.LocalizationProvider
import br.com.gconta.crm.core.reauthenticateWithGoogle
import br.com.gconta.crm.core.UserPreferencesStore
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DeadlineStatus
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.RequestPriority
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.model.UserProfile
import br.com.gconta.crm.data.remote.AsaasFunctionsClient
import br.com.gconta.crm.data.repository.CrmRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.Firebase
import com.google.firebase.auth.TotpMultiFactorGenerator
import com.google.firebase.auth.TotpSecret
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CrmViewModel(
    private val context: Context,
    private val repository: CrmRepository,
    private val prefsStore: UserPreferencesStore,
    private val asaasFunctions: AsaasFunctionsClient,
    val currentUserId: String,
    val currentUserEmail: String
) : ViewModel() {

    private val _twoFactorEnabled = MutableStateFlow(
        Firebase.auth.currentUser?.multiFactor?.enrolledFactors?.any { it.factorId == TotpMultiFactorGenerator.FACTOR_ID } == true
    )
    val twoFactorEnabled: StateFlow<Boolean> = _twoFactorEnabled.asStateFlow()

    private val _totpEnrollment = MutableStateFlow<TotpEnrollmentInfo?>(null)
    val totpEnrollment: StateFlow<TotpEnrollmentInfo?> = _totpEnrollment.asStateFlow()
    private var pendingTotpSecret: TotpSecret? = null

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _paymentGatewayConfigured = MutableStateFlow(false)
    val paymentGatewayConfigured: StateFlow<Boolean> = _paymentGatewayConfigured.asStateFlow()

    val preferredLanguage: StateFlow<String> = prefsStore.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "pt")

    val darkMode: StateFlow<String> = prefsStore.darkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "system")

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("userProfile")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val clients: StateFlow<UiState<List<ClientRecord>>> =
        repository.observeClients(currentUserId)
            .toUiStateFlow("clients")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val departments: StateFlow<UiState<List<DepartmentRecord>>> =
        repository.observeDepartments(currentUserId)
            .toUiStateFlow("departments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val staffMembers: StateFlow<UiState<List<StaffMember>>> =
        repository.observeStaffMembers(currentUserId)
            .toUiStateFlow("staffMembers")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val requests: StateFlow<UiState<List<ClientRequest>>> =
        repository.observeRequests(currentUserId)
            .toUiStateFlow("requests")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val deadlines: StateFlow<UiState<List<TaxDeadline>>> =
        repository.observeDeadlines(currentUserId)
            .toUiStateFlow("deadlines")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val documents: StateFlow<UiState<List<SharedDocument>>> =
        repository.observeDocuments(currentUserId)
            .toUiStateFlow("documents")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val communications: StateFlow<UiState<List<CommunicationLog>>> =
        repository.observeCommunications(currentUserId)
            .toUiStateFlow("communications")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val payments: StateFlow<UiState<List<PaymentTransaction>>> =
        repository.observePayments(currentUserId)
            .toUiStateFlow("payments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        repository.observeAuditLogs(currentUserId)
            .toUiStateFlow("auditLogs")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        userProfile.flatMapLatest { profileState ->
            val loaded = (profileState as? UiState.Success)?.data
            val canListAll = (loaded?.role == "ADMIN" && loaded.active) ||
                currentUserEmail.equals("diretoria@gcontadf.com", ignoreCase = true)
            if (canListAll) {
                repository.observeAllUsersForAdmin().toUiStateFlow("adminUsers")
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
                    FcmNotificationHelper.syncTopicSubscription(profile.role)
                    _paymentGatewayConfigured.value = BuildConfig.DEBUG && BuildConfig.FIREBASE_EMULATOR_HOST.isNotBlank() ||
                        asaasFunctions.isConfigured().getOrDefault(false)
                }
            }
        }
        viewModelScope.launch {
            deadlines.collect { deadlineState ->
                val list = (deadlineState as? UiState.Success)?.data ?: emptyList()
                checkAndNotifyUrgentDeadlines(list)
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

    private fun checkAndNotifyUrgentDeadlines(list: List<TaxDeadline>) {
        val now = System.currentTimeMillis()
        list.forEach { deadline ->
            if (deadline.status != DeadlineStatus.FILED.name && !deadline.alertSent) {
                val isNearExpiration = (deadline.dueDateEpochMs - now in 1..(48 * 3600 * 1000L)) ||
                        deadline.status == DeadlineStatus.URGENT.name
                if (isNearExpiration) {
                    val sent = FcmNotificationHelper.notifyExpiringTaxDeadline(context, deadline)
                    if (sent) {
                        markDeadlineAlertSent(deadline)
                    }
                }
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
                val user = Firebase.auth.currentUser ?: error("SessÃ£o Firebase encerrada.")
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
                _snackbarMessage.value = error.localizedMessage ?: "NÃ£o foi possÃ­vel iniciar a configuraÃ§Ã£o de MFA."
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun completeTwoFactorEnrollment(code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val secret = pendingTotpSecret ?: error("Inicie a configuraÃ§Ã£o do autenticador primeiro.")
                val user = Firebase.auth.currentUser ?: error("SessÃ£o Firebase encerrada.")
                require(code.length == 6 && code.all(Char::isDigit)) { "Informe o cÃ³digo TOTP de seis dÃ­gitos." }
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
                _snackbarMessage.value = error.localizedMessage ?: "NÃ£o foi possÃ­vel ativar MFA."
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
                val user = Firebase.auth.currentUser ?: error("SessÃ£o Firebase encerrada.")
                val factor = user.multiFactor.enrolledFactors.firstOrNull {
                    it.factorId == TotpMultiFactorGenerator.FACTOR_ID
                } ?: error("NÃ£o hÃ¡ um autenticador TOTP cadastrado.")
                user.multiFactor.unenroll(factor.uid).await()
                _twoFactorEnabled.value = false
                repository.updateTwoFactor(false)
                _snackbarMessage.value = "MFA TOTP desativado no Firebase Authentication."
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _snackbarMessage.value = error.localizedMessage ?: "NÃ£o foi possÃ­vel desativar MFA."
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

    fun updateUserRole(targetUid: String, targetEmail: String, role: String, active: Boolean) {
        viewModelScope.launch {
            val res = repository.updateUserRoleAsAdmin(targetUid, targetEmail, role, active)
            _snackbarMessage.value = if (res.isSuccess) {
                "PermissÃ£o RBAC atualizada ($role)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Falha RBAC"
            }
        }
    }

    fun createClient(client: ClientRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addClient(client)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Cliente cadastrado com sucesso"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar cliente"
            }
        }
    }

    fun updateClient(client: ClientRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateClient(client)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Cadastro do cliente atualizado"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar cliente"
            }
        }
    }

    fun deleteClient(clientId: String) {
        viewModelScope.launch {
            val res = repository.deleteClient(clientId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Cliente removido"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir cliente"
            }
        }
    }

    fun createDepartment(dept: DepartmentRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addDepartment(dept)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Departamento criado com sucesso"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar departamento"
            }
        }
    }

    fun updateDepartment(dept: DepartmentRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateDepartment(dept)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Departamento atualizado"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar departamento"
            }
        }
    }

    fun deleteDepartment(deptId: String) {
        viewModelScope.launch {
            val res = repository.deleteDepartment(deptId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Departamento removido"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir departamento"
            }
        }
    }

    fun createStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addStaffMember(staff)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "FuncionÃ¡rio cadastrado com sucesso"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar funcionÃ¡rio"
            }
        }
    }

    fun updateStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateStaffMember(staff)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Dados do funcionÃ¡rio atualizados"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar funcionÃ¡rio"
            }
        }
    }

    fun deleteStaffMember(staffId: String) {
        viewModelScope.launch {
            val res = repository.deleteStaffMember(staffId)
            _snackbarMessage.value = if (res.isSuccess) {
                "FuncionÃ¡rio removido"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir funcionÃ¡rio"
            }
        }
    }

    fun deleteRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.deleteClientRequest(requestId)
            if (res.isFailure) _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteDeadline(deadlineId: String) {
        viewModelScope.launch {
            val res = repository.deleteTaxDeadline(deadlineId)
            if (res.isFailure) _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            val res = repository.deleteSharedDocument(docId)
            if (res.isFailure) _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun createRequest(request: ClientRequest) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addClientRequest(request)
            _isBusy.value = false
            if (res.isSuccess) {
                val createdId = res.getOrNull().orEmpty()
                val fullRequest = request.copy(id = createdId)
                if (request.priority == RequestPriority.URGENT.name) {
                    FcmNotificationHelper.notifyUrgentClientRequest(context, fullRequest)
                }
                _snackbarMessage.value = "SolicitaÃ§Ã£o registrada"
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar solicitaÃ§Ã£o"
            }
        }
    }

    fun updateRequest(request: ClientRequest) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateClientRequest(request)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "SolicitaÃ§Ã£o atualizada"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar solicitaÃ§Ã£o"
            }
        }
    }

    fun advanceRequestStatus(req: ClientRequest) {
        val next = when (req.status) {
            "PENDING" -> "IN_PROGRESS"
            "IN_PROGRESS" -> "AWAITING_DOCS"
            "AWAITING_DOCS" -> "COMPLETED"
            else -> "COMPLETED"
        }
        viewModelScope.launch {
            val res = repository.updateRequestStatus(req.id, next)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun createDeadline(deadline: TaxDeadline) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addTaxDeadline(deadline)
            _isBusy.value = false
            if (res.isSuccess) {
                val now = System.currentTimeMillis()
                val isNearExpiration = (deadline.dueDateEpochMs - now in 1..(48 * 3600 * 1000L)) ||
                        deadline.status == DeadlineStatus.URGENT.name ||
                        deadline.status == DeadlineStatus.UPCOMING.name
                if (isNearExpiration && !deadline.alertSent) {
                    val sent = FcmNotificationHelper.notifyExpiringTaxDeadline(context, deadline)
                    if (sent) {
                        markDeadlineAlertSent(deadline)
                    }
                }
                _snackbarMessage.value = "Prazo fiscal cadastrado"
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar prazo"
            }
        }
    }

    fun markDeadlineFiled(deadlineId: String) {
        viewModelScope.launch {
            val res = repository.updateDeadlineStatus(deadlineId, "FILED", true)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun markDeadlineAlertSent(deadline: TaxDeadline) {
        viewModelScope.launch {
            repository.updateDeadlineStatus(deadline.id, deadline.status, true)
        }
    }

    fun createDocument(doc: SharedDocument) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addSharedDocument(doc)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "Documento compartilhado"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao salvar documento"
            }
        }
    }

    fun toggleDocumentShare(doc: SharedDocument) {
        viewModelScope.launch {
            val res = repository.toggleDocumentSharing(doc.id, !doc.sharedWithClient)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun createCommunication(log: CommunicationLog) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addCommunicationLog(log)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "ComunicaÃ§Ã£o registrada"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao registrar comunicaÃ§Ã£o"
            }
        }
    }

    fun updateCommunication(log: CommunicationLog) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateCommunicationLog(log)
            _isBusy.value = false
            _snackbarMessage.value = if (res.isSuccess) {
                "ComunicaÃ§Ã£o atualizada"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar comunicaÃ§Ã£o"
            }
        }
    }

    fun deleteCommunication(commId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunicationLog(commId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Registro de comunicaÃ§Ã£o removido"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir comunicaÃ§Ã£o"
            }
        }
    }

    fun createPayment(payment: PaymentTransaction) {
        viewModelScope.launch {
            _isBusy.value = true
            if (payment.gatewayProvider == "ASAAS") {
                if (!_paymentGatewayConfigured.value) {
                    _isBusy.value = false
                    _snackbarMessage.value = LocalizationProvider.forLanguage(preferredLanguage.value).gatewayMissingKey
                    return@launch
                }
                val response = asaasFunctions.createCharge(payment)
                _isBusy.value = false
                _snackbarMessage.value = response.fold(
                    onSuccess = { LocalizationProvider.forLanguage(preferredLanguage.value).asaasChargeCreated },
                    onFailure = { it.localizedMessage ?: "NÃ£o foi possÃ­vel criar a cobranÃ§a no Asaas." }
                )
            } else {
                val res = repository.addPaymentTransaction(payment)
                _isBusy.value = false
                _snackbarMessage.value = if (res.isSuccess) {
                    LocalizationProvider.forLanguage(preferredLanguage.value).paymentRecordedLocally
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar cobranÃ§a"
                }
            }
        }
    }

    fun confirmPaymentPaid(paymentId: String) {
        viewModelScope.launch {
            val res = repository.markPaymentPaid(paymentId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Pagamento confirmado"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Erro ao confirmar pagamento"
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

    private fun <T> Flow<T>.toUiStateFlow(label: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }

    private companion object {
        const val TAG = "CrmViewModel"
    }
}

data class TotpEnrollmentInfo(
    val sharedSecretKey: String,
    val qrCodeUri: String
)
