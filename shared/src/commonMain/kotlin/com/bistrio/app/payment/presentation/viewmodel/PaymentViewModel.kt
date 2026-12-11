package com.bistrio.app.payment.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.order.domain.usecase.GetOrderUseCase
import com.bistrio.app.payment.domain.export.QrExporter
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentStatus
import com.bistrio.app.payment.domain.usecase.AwaitPaymentUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val orderId: String,
    private val getOrder: GetOrderUseCase,
    private val gateway: PaymentGateway,
    private val requireOnline: RequireOnlineUseCase,
    private val exporter: QrExporter,
    private val awaitPayment: AwaitPaymentUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(PaymentState())
    val state = _state.asStateFlow()

    private val _effect = Channel<PaymentEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var chargeJob: Job? = null
    private var pollJob: Job? = null

    init {
        start()
    }

    fun onEvent(event: PaymentEvent) {
        when (event) {
            PaymentEvent.OnRetry -> start()
            PaymentEvent.OnCancelOrder -> cancelOrder()
            PaymentEvent.OnSaveQr -> exportQr(exporter::save, PaymentEffect.QrSaved)
            PaymentEvent.OnShareQr -> exportQr(exporter::share, null)
            PaymentEvent.OnVerifyPayment -> verifyPayment()
        }
    }

    private fun start() {
        chargeJob?.cancel()
        pollJob?.cancel()
        _state.update { it.copy(loading = true, error = null, status = PaymentStatus.PENDING) }
        chargeJob = viewModelScope.launch {
            requireOnline().onFailure { return@launch fail(it) }
            val total = loadTotal() ?: return@launch
            val charge = gateway.createCharge(orderId).getOrElse { return@launch fail(it) }
            _state.update { it.copy(loading = false, total = total, charge = charge) }
            pollJob = viewModelScope.launch {
                val status = awaitPayment(orderId)
                _state.update { it.copy(status = status) }
            }
            gateway.observeStatus(orderId)
                .catch { fail(it) }
                .collect { status ->
                    _state.update { it.copy(status = status) }
                    if (status.isFinal) pollJob?.cancel()
                }
        }
    }

    private suspend fun loadTotal(): Money? {
        _state.value.total?.let { return it }
        return getOrder(orderId).fold(onSuccess = { it.total }, onFailure = { fail(it); null })
    }

    private fun fail(error: Throwable) {
        _state.update { it.copy(loading = false, error = error.toUiError()) }
    }

    private fun exportQr(action: (String) -> Result<Unit>, done: PaymentEffect?) {
        val qr = _state.value.charge?.qrImageBase64 ?: return
        viewModelScope.launch {
            action(qr)
                .onSuccess { done?.let { _effect.send(it) } }
                .onFailure { _effect.send(PaymentEffect.ShowError(UiError.GENERIC)) }
        }
    }

    private fun verifyPayment() {
        if (_state.value.verifying) return
        _state.update { it.copy(verifying = true) }
        viewModelScope.launch {
            requireOnline()
                .mapCatching { gateway.verify(orderId).getOrThrow() }
                .onSuccess { status ->
                    if (status.isFinal) {
                        _state.update { it.copy(status = status) }
                    } else {
                        _effect.send(PaymentEffect.PaymentNotReflected)
                    }
                }
                .onFailure { _effect.send(PaymentEffect.ShowError(it.toUiError())) }
            _state.update { it.copy(verifying = false) }
        }
    }

    private fun cancelOrder() {
        if (_state.value.cancelling) return
        _state.update { it.copy(cancelling = true) }
        viewModelScope.launch {
            requireOnline()
                .mapCatching { gateway.cancel(orderId).getOrThrow() }
                .onFailure { _effect.send(PaymentEffect.ShowError(it.toUiError())) }
            _state.update { it.copy(cancelling = false) }
        }
    }
}
