package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryError
import com.bistrio.app.menu.presentation.icons.CategoryIcon
import com.bistrio.app.menu.presentation.viewmodel.CategoryDialogState
import com.bistrio.app.menu.presentation.viewmodel.CategoryListEffect
import com.bistrio.app.menu.presentation.viewmodel.CategoryListEvent
import com.bistrio.app.menu.presentation.viewmodel.CategoryListViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.categories_add
import com.bistrio.app.resources.categories_delete
import com.bistrio.app.resources.categories_delete_confirm
import com.bistrio.app.resources.categories_delete_message
import com.bistrio.app.resources.categories_delete_title
import com.bistrio.app.resources.categories_dialog_edit
import com.bistrio.app.resources.categories_dialog_name
import com.bistrio.app.resources.categories_dialog_new
import com.bistrio.app.resources.categories_edit
import com.bistrio.app.resources.categories_empty_message
import com.bistrio.app.resources.categories_empty_title
import com.bistrio.app.resources.categories_error_duplicate
import com.bistrio.app.resources.categories_error_name_blank
import com.bistrio.app.resources.categories_error_name_long
import com.bistrio.app.resources.categories_in_use
import com.bistrio.app.resources.categories_move_down
import com.bistrio.app.resources.categories_move_up
import com.bistrio.app.resources.categories_save
import com.bistrio.app.resources.categories_title
import com.bistrio.app.resources.products_cancel
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTextField
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val CardIconSize = 32.dp

@Composable
fun CategoryListScreen(
    onBack: () -> Unit,
    viewModel: CategoryListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CategoryListEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
                is CategoryListEffect.ShowInUse ->
                    snackbar.showSnackbar(getString(Res.string.categories_in_use, effect.productCount))
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.categories_title),
                navigationIcon = {
                    BistrioBackButton(onBack, stringResource(Res.string.nav_back))
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            PrimaryButton(
                text = stringResource(Res.string.categories_add),
                onClick = { viewModel.onEvent(CategoryListEvent.OnAddClick) },
                modifier = Modifier.padding(BistrioTheme.spacing.large)
            )
            ViewStateContent(
                state = state.categories,
                onRetry = { viewModel.onEvent(CategoryListEvent.OnRetry) },
                loading = { CardsSkeleton(count = 4, lines = 2) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.categories_empty_title),
                        message = stringResource(Res.string.categories_empty_message)
                    )
                }
            ) { categories ->
                CategoryGrid(categories, viewModel::onEvent)
            }
        }
    }

    state.dialog?.let { CategoryDialog(it, viewModel::onEvent) }
    state.pendingDelete?.let { DeleteDialog(viewModel::onEvent) }
}

@Composable
private fun CategoryGrid(categories: List<Category>, onEvent: (CategoryListEvent) -> Unit) {
    val spacing = BistrioTheme.spacing
    LazyVerticalGrid(
        columns = CardGridCells,
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        itemsIndexed(categories, key = { _, category -> category.id }) { index, category ->
            CategoryCard(category, canMoveUp = index > 0, canMoveDown = index < categories.lastIndex, onEvent)
        }
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onEvent: (CategoryListEvent) -> Unit
) {
    val online = LocalIsOnline.current
    BistrioCard(Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIcon(category.iconKey, size = CardIconSize)
            Text(category.name, style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = { onEvent(CategoryListEvent.OnMoveUp(category)) }, enabled = online && canMoveUp) {
            Text(stringResource(Res.string.categories_move_up))
        }
        TextButton(onClick = { onEvent(CategoryListEvent.OnMoveDown(category)) }, enabled = online && canMoveDown) {
            Text(stringResource(Res.string.categories_move_down))
        }
        TextButton(onClick = { onEvent(CategoryListEvent.OnEditClick(category)) }) {
            Text(stringResource(Res.string.categories_edit))
        }
        TextButton(onClick = { onEvent(CategoryListEvent.OnDeleteClick(category)) }, enabled = online) {
            Text(stringResource(Res.string.categories_delete))
        }
    }
}

@Composable
private fun CategoryDialog(dialog: CategoryDialogState, onEvent: (CategoryListEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(CategoryListEvent.OnDialogDismiss) },
        title = {
            val title = if (dialog.id == null) Res.string.categories_dialog_new else Res.string.categories_dialog_edit
            Text(stringResource(title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)) {
                BistrioTextField(
                    value = dialog.name,
                    onValueChange = { onEvent(CategoryListEvent.OnDialogNameChange(it)) },
                    label = stringResource(Res.string.categories_dialog_name),
                    isError = dialog.error != null,
                    supportingText = dialog.error?.let { nameErrorText(it) },
                    modifier = Modifier.fillMaxWidth()
                )
                CategoryIconPicker(
                    selected = dialog.iconKey,
                    onSelect = { onEvent(CategoryListEvent.OnDialogIconChange(it)) }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onEvent(CategoryListEvent.OnDialogSave) },
                enabled = LocalIsOnline.current && !dialog.saving
            ) { Text(stringResource(Res.string.categories_save)) }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(CategoryListEvent.OnDialogDismiss) }) {
                Text(stringResource(Res.string.products_cancel))
            }
        }
    )
}

@Composable
private fun nameErrorText(error: CategoryError): String = stringResource(
    when (error) {
        CategoryError.NAME_BLANK -> Res.string.categories_error_name_blank
        CategoryError.NAME_TOO_LONG -> Res.string.categories_error_name_long
        CategoryError.NAME_DUPLICATE -> Res.string.categories_error_duplicate
    }
)

@Composable
private fun DeleteDialog(onEvent: (CategoryListEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(CategoryListEvent.OnDeleteDismiss) },
        title = { Text(stringResource(Res.string.categories_delete_title)) },
        text = { Text(stringResource(Res.string.categories_delete_message)) },
        confirmButton = {
            TextButton(onClick = { onEvent(CategoryListEvent.OnDeleteConfirm) }) {
                Text(stringResource(Res.string.categories_delete_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(CategoryListEvent.OnDeleteDismiss) }) {
                Text(stringResource(Res.string.products_cancel))
            }
        }
    )
}
