package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.menu.domain.model.PromotionError
import com.bistrio.app.menu.presentation.viewmodel.PromotionDialogState
import com.bistrio.app.menu.presentation.viewmodel.PromotionEvent
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.product_form_save
import com.bistrio.app.resources.products_cancel
import com.bistrio.app.resources.promotion_active
import com.bistrio.app.resources.promotion_discount
import com.bistrio.app.resources.promotion_error_discount
import com.bistrio.app.resources.promotion_error_from
import com.bistrio.app.resources.promotion_error_range
import com.bistrio.app.resources.promotion_error_to
import com.bistrio.app.resources.promotion_from
import com.bistrio.app.resources.promotion_remove
import com.bistrio.app.resources.promotion_title
import com.bistrio.app.resources.promotion_to
import com.bistrio.ds.components.BistrioTextField
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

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
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)
    ) {
        BistrioTextField(
            value = dialog.discountText,
            onValueChange = { onEvent(PromotionEvent.OnDiscountChange(it)) },
            label = stringResource(Res.string.promotion_discount),
            isError = PromotionError.DISCOUNT_INVALID in dialog.errors,
            supportingText = errorText(PromotionError.DISCOUNT_INVALID in dialog.errors) {
                stringResource(Res.string.promotion_error_discount)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        BistrioTextField(
            value = dialog.fromText,
            onValueChange = { onEvent(PromotionEvent.OnFromChange(it)) },
            label = stringResource(Res.string.promotion_from),
            isError = PromotionError.FROM_INVALID in dialog.errors,
            supportingText = errorText(PromotionError.FROM_INVALID in dialog.errors) {
                stringResource(Res.string.promotion_error_from)
            },
            modifier = Modifier.fillMaxWidth()
        )
        BistrioTextField(
            value = dialog.toText,
            onValueChange = { onEvent(PromotionEvent.OnToChange(it)) },
            label = stringResource(Res.string.promotion_to),
            isError = PromotionError.TO_INVALID in dialog.errors || PromotionError.RANGE_INVALID in dialog.errors,
            supportingText = toError(dialog.errors),
            modifier = Modifier.fillMaxWidth()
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
}

@Composable
private fun errorText(show: Boolean, text: @Composable () -> String): String? = if (show) text() else null

@Composable
private fun toError(errors: Set<PromotionError>): String? = when {
    PromotionError.TO_INVALID in errors -> stringResource(Res.string.promotion_error_to)
    PromotionError.RANGE_INVALID in errors -> stringResource(Res.string.promotion_error_range)
    else -> null
}
