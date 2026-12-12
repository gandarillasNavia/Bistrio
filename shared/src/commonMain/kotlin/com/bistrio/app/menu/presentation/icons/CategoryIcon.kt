package com.bistrio.app.menu.presentation.icons

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bistrio.app.menu.domain.model.CategoryIconKey
import com.bistrio.ds.icons.BistrioIcon
import com.bistrio.ds.icons.BistrioIcons

private val DefaultIconSize = 40.dp

internal fun categoryIconVector(key: String?): ImageVector = when (CategoryIconKey.normalize(key)) {
    CategoryIconKey.LATTE -> BistrioIcons.Latte
    CategoryIconKey.COFFEE -> BistrioIcons.Coffee
    CategoryIconKey.PASTRY -> BistrioIcons.Pastry
    CategoryIconKey.TEA -> BistrioIcons.Tea
    CategoryIconKey.FRAPPE -> BistrioIcons.Frappe
    CategoryIconKey.SMOOTHIES -> BistrioIcons.Smoothies
    CategoryIconKey.CONFECTIONERY -> BistrioIcons.Confectionery
    else -> BistrioIcons.Other
}

@Composable
fun CategoryIcon(
    key: String?,
    modifier: Modifier = Modifier,
    size: Dp = DefaultIconSize,
    tint: Color = Color.Unspecified
) {
    BistrioIcon(
        icon = categoryIconVector(key),
        modifier = modifier,
        size = size,
        tint = if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else tint
    )
}
