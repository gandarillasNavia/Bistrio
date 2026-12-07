package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.runningPromotions
import com.bistrio.app.menu.presentation.icons.CategoryIcon
import com.bistrio.app.menu.domain.model.CategoryIconKey
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.menu_categories_title
import com.bistrio.app.resources.menu_uncategorized
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

private val TileMinWidth = 104.dp
private val TileIconSize = 48.dp

internal fun MenuSection.routeKey(): String = category?.id.orEmpty()

@Composable
internal fun MenuHome(sections: List<MenuSection>, onOpenCategory: (String) -> Unit) {
    val now = rememberNow()
    val promotions = remember(sections, now) { sections.runningPromotions(now) }
    val uncategorized = stringResource(Res.string.menu_uncategorized)
    val spacing = BistrioTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Adaptive(TileMinWidth),
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        if (promotions.isNotEmpty()) {
            item(key = "promotions", span = { GridItemSpan(maxLineSpan) }) {
                PromotionCarousel(promotions, now) { product ->
                    val section = sections.firstOrNull { section -> section.products.any { it.id == product.id } }
                    onOpenCategory(section?.routeKey().orEmpty())
                }
            }
        }
        item(key = "categories-title", span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle(stringResource(Res.string.menu_categories_title))
        }
        items(sections, key = { "category-${it.routeKey()}" }) { section ->
            CategoryTile(
                iconKey = section.category?.iconKey ?: CategoryIconKey.OTHER,
                name = section.category?.name ?: uncategorized,
                onClick = { onOpenCategory(section.routeKey()) }
            )
        }
    }
}

@Composable
private fun CategoryTile(iconKey: String, name: String, onClick: () -> Unit) {
    BistrioCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CategoryIcon(iconKey, size = TileIconSize)
        }
        Text(
            name,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
