package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.currentPrice

@Composable
fun ProductPrice(product: Product, now: Long, modifier: Modifier = Modifier) {
    val current = product.currentPrice(now)
    if (current == product.price) {
        Text(product.price.format(), style = MaterialTheme.typography.bodyLarge, modifier = modifier)
    } else {
        Column(modifier) {
            Text(
                product.price.format(),
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                current.format(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
