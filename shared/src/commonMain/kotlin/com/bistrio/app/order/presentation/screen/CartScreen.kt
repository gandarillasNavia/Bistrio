package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.menu.domain.model.currentPrice
import com.bistrio.app.order.domain.model.CartLine
import com.bistrio.app.order.domain.model.MAX_NOTE_LENGTH
import com.bistrio.app.order.domain.model.maxOrderQuantity
import com.bistrio.app.order.presentation.viewmodel.CartEvent
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.cart_empty_message
import com.bistrio.app.resources.cart_empty_title
import com.bistrio.app.resources.cart_note_counter
import com.bistrio.app.resources.cart_note_label
import com.bistrio.app.resources.cart_remove
import com.bistrio.app.resources.cart_title
import com.bistrio.app.resources.cart_total
import com.bistrio.app.resources.nav_back
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTextField
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun CartScreen(onBack: () -> Unit, viewModel: CartViewModel) {
    val state by viewModel.state.collectAsState()
    val cart = state.cart
    val now = rememberNow()
    val spacing = BistrioTheme.spacing

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.cart_title),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        },
        bottomBar = {
            if (!cart.isEmpty) TotalBar(cart.total(now).format())
        }
    ) { padding ->
        if (cart.isEmpty) {
            EmptyView(
                title = stringResource(Res.string.cart_empty_title),
                message = stringResource(Res.string.cart_empty_message),
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).imePadding(),
                contentPadding = PaddingValues(spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                items(cart.lines, key = { it.product.id }) { line ->
                    CartLineCard(line, now, viewModel::onEvent)
                }
                item(key = "note") {
                    BistrioTextField(
                        value = cart.note,
                        onValueChange = { viewModel.onEvent(CartEvent.OnNoteChange(it)) },
                        label = stringResource(Res.string.cart_note_label),
                        supportingText = stringResource(
                            Res.string.cart_note_counter,
                            cart.note.length,
                            MAX_NOTE_LENGTH
                        ),
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CartLineCard(line: CartLine, now: Long, onEvent: (CartEvent) -> Unit) {
    val product = line.product
    val unitPrice = product.currentPrice(now)
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(unitPrice.format(), style = MaterialTheme.typography.bodyMedium)
            Text(
                (unitPrice * line.quantity).format(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = BistrioTheme.spacing.small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantityStepper(
                productName = product.name,
                quantity = line.quantity,
                canIncrease = line.quantity < product.maxOrderQuantity,
                onDecrement = { onEvent(CartEvent.OnDecrement(product.id)) },
                onIncrement = { onEvent(CartEvent.OnIncrement(product.id)) }
            )
            TextButton(onClick = { onEvent(CartEvent.OnRemove(product.id)) }) {
                Text(stringResource(Res.string.cart_remove))
            }
        }
    }
}

@Composable
private fun TotalBar(total: String) {
    val spacing = BistrioTheme.spacing
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = spacing.small) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(spacing.large),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(Res.string.cart_total), style = MaterialTheme.typography.titleMedium)
            Text(total, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
