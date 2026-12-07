package com.bistrio.app.menu.presentation.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bistrio.app.menu.domain.model.CategoryIconKey

private val DefaultIconSize = 40.dp

internal fun categoryIconVector(key: String?): ImageVector = when (CategoryIconKey.normalize(key)) {
    CategoryIconKey.LATTE -> categoryLatteIcon
    CategoryIconKey.COFFEE -> categoryCoffeeIcon
    CategoryIconKey.PASTRY -> categoryPastryIcon
    CategoryIconKey.TEA -> categoryTeaIcon
    CategoryIconKey.FRAPPE -> categoryFrappeIcon
    CategoryIconKey.SMOOTHIES -> categorySmoothiesIcon
    CategoryIconKey.CONFECTIONERY -> categoryConfectioneryIcon
    else -> categoryOtherIcon
}

@Composable
fun CategoryIcon(
    key: String?,
    modifier: Modifier = Modifier,
    size: Dp = DefaultIconSize,
    tint: Color = Color.Unspecified
) {
    val vector = categoryIconVector(key)
    val own = CategoryIconKey.normalize(key) == CategoryIconKey.LATTE
    if (own) {
        Image(vector, contentDescription = null, modifier = modifier.size(size))
    } else {
        val color = if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else tint
        Icon(vector, contentDescription = null, modifier = modifier.size(size), tint = color)
    }
}
