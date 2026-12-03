package br.com.gconta.crm.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gconta.crm.BuildConfig
import br.com.gconta.crm.core.LocalizationProvider
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.remote.AsaasFunctionsClient
import br.com.gconta.crm.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaymentsViewModel(
    private val repository: CrmRepository,
    private val asaasFunctions: AsaasFunctionsClient,
    val currentUserId: String,
    val officeId: String = "",
    private val preferredLanguageProvider: () -> String,
    private val onMessage: (String) -> Unit
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _paymentGatewayConfigured = MutableStateFlow(false)
    val paymentGatewayConfigured: StateFlow<Boolean> = _paymentGatewayConfigured.asStateFlow()

    val payments: StateFlow<UiState<List<PaymentTransaction>>> =
        repository.observePayments(currentUserId, officeId)
            .toUiStateFlow(TAG, "payments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun refreshGatewayStatus() {
        viewModelScope.launch {
            _paymentGatewayConfigured.value =
                (BuildConfig.DEBUG && BuildConfig.FIREBASE_EMULATOR_HOST.isNotBlank()) ||
                    asaasFunctions.isConfigured().getOrDefault(false)
        }
    }

    fun createPayment(payment: PaymentTransaction) {
        viewModelScope.launch {
            _isBusy.value = true
            val strings = LocalizationProvider.forLanguage(preferredLanguageProvider())
            if (payment.gatewayProvider == "ASAAS") {
                if (!_paymentGatewayConfigured.value) {
                    _isBusy.value = false
                    onMessage(strings.gatewayMissingKey)
                    return@launch
                }
                val response = asaasFunctions.createCharge(payment)
                _isBusy.value = false
                onMessage(
                    response.fold(
                        onSuccess = { strings.asaasChargeCreated },
                        onFailure = { it.localizedMessage ?: "Não foi possível criar a cobrança no Asaas." }
                    )
                )
            } else {
                val res = repository.addPaymentTransaction(payment)
                _isBusy.value = false
                onMessage(
                    if (res.isSuccess) {
                        strings.paymentRecordedLocally
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "Erro ao criar cobrança"
                    }
                )
            }
        }
    }

    fun confirmPaymentPaid(paymentId: String) {
        viewModelScope.launch {
            val res = repository.markPaymentPaid(paymentId)
            onMessage(
                if (res.isSuccess) {
                    "Pagamento confirmado"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Erro ao confirmar pagamento"
                }
            )
        }
    }

    private companion object {
        const val TAG = "PaymentsViewModel"
    }
}
