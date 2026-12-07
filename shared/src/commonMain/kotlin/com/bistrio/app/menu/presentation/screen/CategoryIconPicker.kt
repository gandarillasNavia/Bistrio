package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bistrio.app.menu.domain.model.CategoryIconKey
import com.bistrio.app.menu.presentation.icons.CategoryIcon
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.categories_dialog_icon
import com.bistrio.app.resources.category_icon_coffee
import com.bistrio.app.resources.category_icon_confectionery
import com.bistrio.app.resources.category_icon_frappe
import com.bistrio.app.resources.category_icon_latte
import com.bistrio.app.resources.category_icon_other
import com.bistrio.app.resources.category_icon_pastry
import com.bistrio.app.resources.category_icon_smoothies
import com.bistrio.app.resources.category_icon_tea
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

private val OptionSize = 56.dp
private val OptionIconSize = 32.dp
private val SelectedBorder = 2.dp
private val IdleBorder = 1.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategoryIconPicker(selected: String, onSelect: (String) -> Unit) {
    val spacing = BistrioTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Text(stringResource(Res.string.categories_dialog_icon), style = MaterialTheme.typography.labelLarge)
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.small)
        ) {
            CategoryIconKey.ALL.forEach { key ->
                IconOption(key, isSelected = key == selected, onClick = { onSelect(key) })
            }
        }
    }
}

@Composable
private fun IconOption(key: String, isSelected: Boolean, onClick: () -> Unit) {
    val label = categoryIconLabel(key)
    val border = if (isSelected) {
        BorderStroke(SelectedBorder, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(IdleBorder, MaterialTheme.colorScheme.outlineVariant)
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = border,
        modifier = Modifier
            .size(OptionSize)
            .semantics { contentDescription = label }
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CategoryIcon(key, size = OptionIconSize)
        }
    }
}

@Composable
internal fun categoryIconLabel(key: String): String = stringResource(
    when (key) {
        CategoryIconKey.LATTE -> Res.string.category_icon_latte
        CategoryIconKey.COFFEE -> Res.string.category_icon_coffee
        CategoryIconKey.PASTRY -> Res.string.category_icon_pastry
        CategoryIconKey.TEA -> Res.string.category_icon_tea
        CategoryIconKey.FRAPPE -> Res.string.category_icon_frappe
        CategoryIconKey.SMOOTHIES -> Res.string.category_icon_smoothies
        CategoryIconKey.CONFECTIONERY -> Res.string.category_icon_confectionery
        else -> Res.string.category_icon_other
    }
)
