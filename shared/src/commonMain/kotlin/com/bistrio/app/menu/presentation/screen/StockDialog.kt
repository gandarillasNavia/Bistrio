package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.menu.presentation.viewmodel.StockDialogState
import com.bistrio.app.menu.presentation.viewmodel.StockEvent
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.product_form_save
import com.bistrio.app.resources.products_cancel
import com.bistrio.app.resources.stock_dialog_label
import com.bistrio.app.resources.stock_dialog_title
import com.bistrio.app.resources.stock_error
import com.bistrio.ds.components.BistrioTextField
import org.jetbrains.compose.resources.stringResource

@Composable
fun StockDialog(dialog: StockDialogState, onEvent: (StockEvent) -> Unit) {
    val online = LocalIsOnline.current
    AlertDialog(
        onDismissRequest = { onEvent(StockEvent.OnDismiss) },
        title = { Text(stringResource(Res.string.stock_dialog_title, dialog.productName)) },
        text = {
            BistrioTextField(
                value = dialog.quantityText,
                onValueChange = { onEvent(StockEvent.OnQuantityChange(it)) },
                label = stringResource(Res.string.stock_dialog_label),
                isError = dialog.invalid,
                supportingText = if (dialog.invalid) stringResource(Res.string.stock_error) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onEvent(StockEvent.OnSave) }, enabled = online && !dialog.saving) {
                Text(stringResource(Res.string.product_form_save))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onEvent(StockEvent.OnDismiss) }) {
                    Text(stringResource(Res.string.products_cancel))
                }
            }
        }
    )
}
