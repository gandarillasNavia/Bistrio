package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.order_decrease
import com.bistrio.app.resources.order_increase
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

private val StepperButtonSize = 48.dp
private val QuantityMinWidth = 32.dp

@Composable
fun QuantityStepper(
    productName: String,
    quantity: Int,
    canIncrease: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val decreaseLabel = stringResource(Res.string.order_decrease, productName)
    val increaseLabel = stringResource(Res.string.order_increase, productName)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
            onClick = onDecrement,
            modifier = Modifier.size(StepperButtonSize).semantics { contentDescription = decreaseLabel },
            contentPadding = PaddingValues(0.dp)
        ) { Text("−", style = MaterialTheme.typography.titleLarge) }
        Text(
            quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = QuantityMinWidth).padding(horizontal = BistrioTheme.spacing.small)
        )
        OutlinedButton(
            onClick = onIncrement,
            enabled = canIncrease,
            modifier = Modifier.size(StepperButtonSize).semantics { contentDescription = increaseLabel },
            contentPadding = PaddingValues(0.dp)
        ) { Text("+", style = MaterialTheme.typography.titleLarge) }
    }
}
