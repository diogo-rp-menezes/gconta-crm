package br.com.gconta.crm.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientsViewModel(
    private val repository: CrmRepository,
    val currentUserId: String,
    val officeId: String = "",
    private val onMessage: (String) -> Unit
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val clients: StateFlow<UiState<List<ClientRecord>>> =
        repository.observeClients(currentUserId, officeId)
            .toUiStateFlow(TAG, "clients")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun createClient(client: ClientRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addClient(client)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Cliente cadastrado com sucesso"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar cliente"
                }
            )
        }
    }

    fun updateClient(client: ClientRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateClient(client)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Cadastro do cliente atualizado"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar cliente"
                }
            )
        }
    }

    fun deleteClient(clientId: String) {
        viewModelScope.launch {
            val res = repository.deleteClient(clientId)
            onMessage(
                if (res.isSuccess) {
                    "Cliente removido"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir cliente"
                }
            )
        }
    }

    private companion object {
        const val TAG = "ClientsViewModel"
    }
}
