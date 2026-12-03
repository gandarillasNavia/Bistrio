package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.cart_view
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun CartBar(cart: Cart, onClick: () -> Unit) {
    val now = rememberNow()
    val spacing = BistrioTheme.spacing
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = spacing.small) {
        PrimaryButton(
            text = stringResource(Res.string.cart_view, cart.itemCount, cart.total(now).format()),
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(spacing.large)
        )
    }
}
