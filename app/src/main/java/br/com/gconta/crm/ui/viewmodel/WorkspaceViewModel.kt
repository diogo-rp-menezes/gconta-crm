package br.com.gconta.crm.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.core.FcmNotificationHelper
import br.com.gconta.crm.core.FiscalRecurrenceGenerator
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DeadlineStatus
import br.com.gconta.crm.data.model.RequestPriority
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.remote.PendingDriveUpload
import br.com.gconta.crm.data.repository.CrmRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.UUID

class WorkspaceViewModel(
    private val context: Context,
    private val repository: CrmRepository,
    val currentUserId: String,
    val officeId: String = "",
    private val onMessage: (String) -> Unit
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val requests: StateFlow<UiState<List<ClientRequest>>> =
        repository.observeRequests(currentUserId, officeId)
            .toUiStateFlow(TAG, "requests")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val deadlines: StateFlow<UiState<List<TaxDeadline>>> =
        repository.observeDeadlines(currentUserId, officeId)
            .toUiStateFlow(TAG, "deadlines")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val documents: StateFlow<UiState<List<SharedDocument>>> =
        repository.observeDocuments(currentUserId, officeId)
            .toUiStateFlow(TAG, "documents")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val communications: StateFlow<UiState<List<CommunicationLog>>> =
        repository.observeCommunications(currentUserId, officeId)
            .toUiStateFlow(TAG, "communications")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch {
            deadlines.collect { deadlineState ->
                val list = (deadlineState as? UiState.Success)?.data ?: emptyList()
                checkAndNotifyUrgentDeadlines(list)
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
                onMessage("Solicitação registrada")
            } else {
                onMessage(res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar solicitação")
            }
        }
    }

    fun updateRequest(request: ClientRequest) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateClientRequest(request)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Solicitação atualizada"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar solicitação"
                }
            )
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
                res.exceptionOrNull()?.localizedMessage?.let(onMessage)
            }
        }
    }

    fun deleteRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.deleteClientRequest(requestId)
            if (res.isFailure) res.exceptionOrNull()?.localizedMessage?.let(onMessage)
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
                onMessage("Prazo fiscal cadastrado")
            } else {
                onMessage(res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar prazo")
            }
        }
    }

    fun markDeadlineFiled(deadlineId: String) {
        viewModelScope.launch {
            val res = repository.updateDeadlineStatus(deadlineId, "FILED", true)
            if (res.isFailure) res.exceptionOrNull()?.localizedMessage?.let(onMessage)
        }
    }

    fun markDeadlineAlertSent(deadline: TaxDeadline) {
        viewModelScope.launch {
            repository.updateDeadlineStatus(deadline.id, deadline.status, true)
        }
    }

    fun deleteDeadline(deadlineId: String) {
        viewModelScope.launch {
            val res = repository.deleteTaxDeadline(deadlineId)
            if (res.isFailure) res.exceptionOrNull()?.localizedMessage?.let(onMessage)
        }
    }

    fun generateMonthlyRecurringDeadlines(clients: List<ClientRecord>) {
        viewModelScope.launch {
            _isBusy.value = true
            val cal = Calendar.getInstance()
            val year = cal.get(Calendar.YEAR)
            val monthOneBased = cal.get(Calendar.MONTH) + 1
            val existing = (deadlines.value as? UiState.Success)?.data.orEmpty()
            val missing = FiscalRecurrenceGenerator.generateMissingForMonth(
                clients = clients,
                existingDeadlines = existing,
                year = year,
                monthOneBased = monthOneBased
            )
            if (missing.isEmpty()) {
                _isBusy.value = false
                onMessage("Todas as obrigações recorrentes do mês já foram geradas")
                return@launch
            }
            var createdCount = 0
            missing.forEach { deadline ->
                if (repository.addTaxDeadline(deadline).isSuccess) {
                    createdCount += 1
                }
            }
            _isBusy.value = false
            onMessage("$createdCount obrigações recorrentes geradas para %02d/%04d".format(monthOneBased, year))
        }
    }

    fun createDocument(doc: SharedDocument) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addSharedDocument(doc)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Documento compartilhado"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao salvar documento"
                }
            )
        }
    }

    fun createLocalDocumentAndEnqueueUpload(
        uri: Uri,
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        clientName: String = "Cliente Drive/Arquivo",
        category: String = "FISCAL",
        oauthAccessToken: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val uploadId = UUID.randomUUID().toString()
            val sanitizedName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80)
            val copiedFile = withContext(Dispatchers.IO) {
                val stagingDir = File(context.applicationContext.filesDir, "pending_drive_uploads").apply {
                    mkdirs()
                }
                val dest = File(stagingDir, "${uploadId}_$sanitizedName")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Não foi possível ler o arquivo selecionado.")
                dest
            }

            val sourceType = if (uri.toString().contains("drive", ignoreCase = true)) {
                "GOOGLE_DRIVE"
            } else {
                "LOCAL_ATTACHMENT"
            }

            val docRes = repository.addSharedDocument(
                SharedDocument(
                    clientName = clientName,
                    title = fileName.take(120),
                    category = category,
                    sourceType = sourceType,
                    driveFileId = uri.lastPathSegment.orEmpty().take(120),
                    driveUrl = uri.toString().take(500),
                    mimeType = mimeType.take(100),
                    fileSizeBytes = fileSizeBytes.coerceAtLeast(copiedFile.length()),
                    sharedWithClient = true,
                    driveSyncStatus = "PENDING"
                )
            )

            docRes.fold(
                onSuccess = { docId ->
                    val queueRes = repository.enqueueUpload(
                        upload = PendingDriveUpload(
                            id = uploadId,
                            documentId = docId,
                            fileName = fileName,
                            mimeType = mimeType,
                            filePath = copiedFile.absolutePath,
                            clientName = clientName,
                            documentTitle = fileName.take(120),
                            category = category,
                            createdAtMillis = System.currentTimeMillis()
                        ),
                        oauthAccessToken = oauthAccessToken
                    )
                    _isBusy.value = false
                    onMessage(
                        if (queueRes.isSuccess) {
                            "Documento salvo e enfileirado para sincronização"
                        } else {
                            queueRes.exceptionOrNull()?.localizedMessage ?: "Documento salvo, mas falhou ao enfileirar upload"
                        }
                    )
                },
                onFailure = { error ->
                    copiedFile.delete()
                    _isBusy.value = false
                    onMessage(error.localizedMessage ?: "Erro ao salvar documento")
                }
            )
        }
    }

    fun toggleDocumentShare(doc: SharedDocument) {
        viewModelScope.launch {
            val res = repository.toggleDocumentSharing(doc.id, !doc.sharedWithClient)
            if (res.isFailure) res.exceptionOrNull()?.localizedMessage?.let(onMessage)
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            val res = repository.deleteSharedDocument(docId)
            if (res.isFailure) res.exceptionOrNull()?.localizedMessage?.let(onMessage)
        }
    }

    fun createCommunication(log: CommunicationLog) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addCommunicationLog(log)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Comunicação registrada"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao registrar comunicação"
                }
            )
        }
    }

    fun updateCommunication(log: CommunicationLog) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateCommunicationLog(log)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Comunicação atualizada"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar comunicação"
                }
            )
        }
    }

    fun deleteCommunication(commId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunicationLog(commId)
            onMessage(
                if (res.isSuccess) {
                    "Registro de comunicação removido"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir comunicação"
                }
            )
        }
    }

    private companion object {
        const val TAG = "WorkspaceViewModel"
    }
}
