package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.model.PromotionError
import com.bistrio.app.menu.presentation.viewmodel.PromotionDialogState
import com.bistrio.app.menu.presentation.viewmodel.PromotionEvent
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.product_form_save
import com.bistrio.app.resources.products_cancel
import com.bistrio.app.resources.promotion_active
import com.bistrio.app.resources.promotion_discount_value
import com.bistrio.app.resources.promotion_error_from
import com.bistrio.app.resources.promotion_error_range
import com.bistrio.app.resources.promotion_error_to
import com.bistrio.app.resources.promotion_from
import com.bistrio.app.resources.promotion_pick_accept
import com.bistrio.app.resources.promotion_pick_date
import com.bistrio.app.resources.promotion_remove
import com.bistrio.app.resources.promotion_title
import com.bistrio.app.resources.promotion_to
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val DISCOUNT_STEP = 5
private const val SLIDER_STEPS = (Promotion.MAX_DISCOUNT - DISCOUNT_STEP) / DISCOUNT_STEP - 1

private enum class DateTarget { FROM, TO }

@Composable
fun PromotionDialog(dialog: PromotionDialogState, onEvent: (PromotionEvent) -> Unit) {
    val online = LocalIsOnline.current
    AlertDialog(
        onDismissRequest = { onEvent(PromotionEvent.OnDismiss) },
        title = { Text(stringResource(Res.string.promotion_title, dialog.productName)) },
        text = { PromotionFields(dialog, onEvent) },
        confirmButton = {
            TextButton(onClick = { onEvent(PromotionEvent.OnSave) }, enabled = online && !dialog.saving) {
                Text(stringResource(Res.string.product_form_save))
            }
        },
        dismissButton = {
            Row {
                if (dialog.hasPromotion) {
                    TextButton(onClick = { onEvent(PromotionEvent.OnRemove) }, enabled = online && !dialog.saving) {
                        Text(stringResource(Res.string.promotion_remove))
                    }
                }
                TextButton(onClick = { onEvent(PromotionEvent.OnDismiss) }) {
                    Text(stringResource(Res.string.products_cancel))
                }
            }
        }
    )
}

@Composable
private fun PromotionFields(dialog: PromotionDialogState, onEvent: (PromotionEvent) -> Unit) {
    var picking by remember { mutableStateOf<DateTarget?>(null) }
    val discount = (dialog.discountText.toIntOrNull() ?: DISCOUNT_STEP)
        .coerceIn(DISCOUNT_STEP, Promotion.MAX_DISCOUNT)
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)
    ) {
        Text(stringResource(Res.string.promotion_discount_value, "$discount%"))
        Slider(
            value = discount.toFloat(),
            onValueChange = { onEvent(PromotionEvent.OnDiscountChange(it.roundToInt().toString())) },
            valueRange = DISCOUNT_STEP.toFloat()..Promotion.MAX_DISCOUNT.toFloat(),
            steps = SLIDER_STEPS
        )
        DateField(
            label = stringResource(Res.string.promotion_from),
            value = dialog.fromText,
            error = fromError(dialog.errors),
            onClick = { picking = DateTarget.FROM }
        )
        DateField(
            label = stringResource(Res.string.promotion_to),
            value = dialog.toText,
            error = toError(dialog.errors),
            onClick = { picking = DateTarget.TO }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(Res.string.promotion_active))
            Switch(checked = dialog.active, onCheckedChange = { onEvent(PromotionEvent.OnActiveChange(it)) })
        }
    }
    picking?.let { target ->
        val isFrom = target == DateTarget.FROM
        PromotionDatePicker(
            initial = if (isFrom) dialog.fromText else dialog.toText,
            notBefore = if (isFrom) null else dialog.fromText,
            onPick = { text ->
                onEvent(if (isFrom) PromotionEvent.OnFromChange(text) else PromotionEvent.OnToChange(text))
                picking = null
            },
            onDismiss = { picking = null }
        )
    }
}

@Composable
private fun DateField(label: String, value: String, error: String?, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.small)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Text(value.ifEmpty { stringResource(Res.string.promotion_pick_date) })
        }
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromotionDatePicker(
    initial: String,
    notBefore: String?,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val minimum = notBefore?.let(BoliviaDate::toPickerMillis)
    val today = BoliviaDate.toPickerMillis(BoliviaDate.format(currentTimeMillis()))
    val state = rememberDatePickerState(
        initialSelectedDateMillis = BoliviaDate.toPickerMillis(initial) ?: minimum ?: today,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = minimum == null || utcTimeMillis >= minimum
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPick(BoliviaDate.fromPickerMillis(it)) } },
                enabled = state.selectedDateMillis != null
            ) { Text(stringResource(Res.string.promotion_pick_accept)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.products_cancel)) } }
    ) { DatePicker(state = state) }
}

@Composable
private fun fromError(errors: Set<PromotionError>): String? =
    if (PromotionError.FROM_INVALID in errors) stringResource(Res.string.promotion_error_from) else null

@Composable
private fun toError(errors: Set<PromotionError>): String? = when {
    PromotionError.TO_INVALID in errors -> stringResource(Res.string.promotion_error_to)
    PromotionError.RANGE_INVALID in errors -> stringResource(Res.string.promotion_error_range)
    else -> null
}
