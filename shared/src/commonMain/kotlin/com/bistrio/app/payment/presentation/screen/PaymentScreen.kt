package com.bistrio.app.payment.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.payment.domain.model.PaymentStatus
import com.bistrio.app.payment.presentation.viewmodel.PaymentEffect
import com.bistrio.app.payment.presentation.viewmodel.PaymentEvent
import com.bistrio.app.payment.presentation.viewmodel.PaymentState
import com.bistrio.app.payment.presentation.viewmodel.PaymentViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.payment_amount
import com.bistrio.app.resources.payment_back_to_menu
import com.bistrio.app.resources.payment_cancel_order
import com.bistrio.app.resources.payment_cancelled_message
import com.bistrio.app.resources.payment_cancelled_title
import com.bistrio.app.resources.payment_expired_message
import com.bistrio.app.resources.payment_expired_title
import com.bistrio.app.resources.payment_failed_message
import com.bistrio.app.resources.payment_failed_title
import com.bistrio.app.resources.payment_new_qr
import com.bistrio.app.resources.payment_not_reflected
import com.bistrio.app.resources.payment_paid_message
import com.bistrio.app.resources.payment_paid_title
import com.bistrio.app.resources.payment_qr_description
import com.bistrio.app.resources.payment_qr_saved
import com.bistrio.app.resources.payment_save_qr
import com.bistrio.app.resources.payment_share_qr
import com.bistrio.app.resources.payment_scan_hint
import com.bistrio.app.resources.payment_time_left
import com.bistrio.app.resources.payment_title
import com.bistrio.app.resources.payment_view_order
import com.bistrio.app.resources.payment_verify
import com.bistrio.app.resources.payment_waiting
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Duration.Companion.seconds

private val SpinnerSize = 18.dp

@Composable
fun PaymentScreen(
    orderId: String,
    onDone: () -> Unit,
    onViewOrder: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel(key = orderId, parameters = { parametersOf(orderId) })
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)
    val savedMessage = stringResource(Res.string.payment_qr_saved)
    val notReflectedMessage = stringResource(Res.string.payment_not_reflected)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PaymentEffect.QrSaved -> snackbar.showSnackbar(savedMessage)
                PaymentEffect.PaymentNotReflected -> snackbar.showSnackbar(notReflectedMessage)
                is PaymentEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.payment_title),
                navigationIcon = { BistrioBackButton(onDone, stringResource(Res.string.nav_back)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val viewState = when {
            state.loading -> ViewState.Loading
            state.error != null -> ViewState.Error(state.error ?: UiError.GENERIC)
            else -> ViewState.Success(state)
        }
        ViewStateContent(
            state = viewState,
            onRetry = { viewModel.onEvent(PaymentEvent.OnRetry) },
            modifier = Modifier.padding(padding)
        ) { content ->
            PaymentContent(content, viewModel::onEvent, onDone, onViewOrder, Modifier.padding(padding))
        }
    }
}

@Composable
internal fun PaymentContent(
    state: PaymentState,
    onEvent: (PaymentEvent) -> Unit,
    onDone: () -> Unit,
    onViewOrder: () -> Unit,
    modifier: Modifier
) {
    val now = rememberNow(1.seconds)
    val remaining = (state.charge?.expiresAt ?: 0L) - now
    val timedOut = state.status == PaymentStatus.PENDING && remaining <= 0
    val newQr = { onEvent(PaymentEvent.OnRetry) }
    when {
        state.status == PaymentStatus.PAID -> StatusMessage(
            title = stringResource(Res.string.payment_paid_title),
            message = stringResource(Res.string.payment_paid_message),
            actionText = stringResource(Res.string.payment_view_order),
            onAction = onViewOrder,
            modifier = modifier
        )
        state.status == PaymentStatus.CANCELLED -> StatusMessage(
            title = stringResource(Res.string.payment_cancelled_title),
            message = stringResource(Res.string.payment_cancelled_message),
            actionText = stringResource(Res.string.payment_back_to_menu),
            onAction = onDone,
            modifier = modifier
        )
        state.status == PaymentStatus.FAILED -> StatusMessage(
            title = stringResource(Res.string.payment_failed_title),
            message = stringResource(Res.string.payment_failed_message),
            actionText = stringResource(Res.string.payment_new_qr),
            onAction = newQr,
            modifier = modifier
        )
        state.status == PaymentStatus.EXPIRED || timedOut -> StatusMessage(
            title = stringResource(Res.string.payment_expired_title),
            message = stringResource(Res.string.payment_expired_message),
            actionText = stringResource(Res.string.payment_new_qr),
            onAction = newQr,
            modifier = modifier
        )
        else -> WaitingForPayment(state, remaining, onEvent, modifier)
    }
}

@Composable
private fun StatusMessage(
    title: String,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier
) {
    EmptyView(title = title, message = message, actionText = actionText, onAction = onAction, modifier = modifier)
}

@Composable
private fun WaitingForPayment(
    state: PaymentState,
    remaining: Long,
    onEvent: (PaymentEvent) -> Unit,
    modifier: Modifier
) {
    val spacing = BistrioTheme.spacing
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.large)
    ) {
        Text(stringResource(Res.string.payment_amount), style = MaterialTheme.typography.titleMedium)
        Text(
            state.total?.format().orEmpty(),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        state.charge?.let { charge ->
            QrImage(charge.qrImageBase64, stringResource(Res.string.payment_qr_description))
        }
        Text(
            stringResource(Res.string.payment_time_left, formatRemaining(remaining)),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            stringResource(Res.string.payment_scan_hint),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        QrActions(onEvent)
        PrimaryButton(
            text = stringResource(Res.string.payment_verify),
            onClick = { onEvent(PaymentEvent.OnVerifyPayment) },
            enabled = LocalIsOnline.current,
            loading = state.verifying,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(SpinnerSize), strokeWidth = 2.dp)
            Text(stringResource(Res.string.payment_waiting), style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(
            onClick = { onEvent(PaymentEvent.OnCancelOrder) },
            enabled = LocalIsOnline.current && !state.cancelling
        ) { Text(stringResource(Res.string.payment_cancel_order)) }
    }
}

@Composable
private fun QrActions(onEvent: (PaymentEvent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)) {
        OutlinedButton(onClick = { onEvent(PaymentEvent.OnSaveQr) }) {
            Text(stringResource(Res.string.payment_save_qr))
        }
        OutlinedButton(onClick = { onEvent(PaymentEvent.OnShareQr) }) {
            Text(stringResource(Res.string.payment_share_qr))
        }
    }
}
