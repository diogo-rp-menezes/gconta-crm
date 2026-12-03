package br.com.gconta.crm.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StaffDepartmentsViewModel(
    private val repository: CrmRepository,
    val currentUserId: String,
    val officeId: String = "",
    private val onMessage: (String) -> Unit
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val departments: StateFlow<UiState<List<DepartmentRecord>>> =
        repository.observeDepartments(currentUserId, officeId)
            .toUiStateFlow(TAG, "departments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val staffMembers: StateFlow<UiState<List<StaffMember>>> =
        repository.observeStaffMembers(currentUserId, officeId)
            .toUiStateFlow(TAG, "staffMembers")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun createDepartment(dept: DepartmentRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addDepartment(dept)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Departamento criado com sucesso"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar departamento"
                }
            )
        }
    }

    fun updateDepartment(dept: DepartmentRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateDepartment(dept)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Departamento atualizado"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar departamento"
                }
            )
        }
    }

    fun deleteDepartment(deptId: String) {
        viewModelScope.launch {
            val res = repository.deleteDepartment(deptId)
            onMessage(
                if (res.isSuccess) {
                    "Departamento removido"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir departamento"
                }
            )
        }
    }

    fun createStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addStaffMember(staff)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Funcionário cadastrado com sucesso"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar funcionário"
                }
            )
        }
    }

    fun updateStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateStaffMember(staff)
            _isBusy.value = false
            onMessage(
                if (res.isSuccess) {
                    "Dados do funcionário atualizados"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar funcionário"
                }
            )
        }
    }

    fun deleteStaffMember(staffId: String) {
        viewModelScope.launch {
            val res = repository.deleteStaffMember(staffId)
            onMessage(
                if (res.isSuccess) {
                    "Funcionário removido"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao excluir funcionário"
                }
            )
        }
    }

    private companion object {
        const val TAG = "StaffDepartmentsVM"
    }
}
