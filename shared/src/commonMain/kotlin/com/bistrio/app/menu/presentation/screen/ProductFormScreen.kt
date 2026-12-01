package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.ScrollableCenteredColumn
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.ProductError
import com.bistrio.app.menu.presentation.viewmodel.ProductFormEffect
import com.bistrio.app.menu.presentation.viewmodel.ProductFormEvent
import com.bistrio.app.menu.presentation.viewmodel.ProductFormState
import com.bistrio.app.menu.presentation.viewmodel.ProductFormViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.product_form_category
import com.bistrio.app.resources.product_form_category_none
import com.bistrio.app.resources.product_form_description
import com.bistrio.app.resources.product_form_error_description_long
import com.bistrio.app.resources.product_form_error_name_blank
import com.bistrio.app.resources.product_form_error_name_long
import com.bistrio.app.resources.product_form_error_price
import com.bistrio.app.resources.product_form_name
import com.bistrio.app.resources.product_form_price
import com.bistrio.app.resources.product_form_save
import com.bistrio.app.resources.product_form_title_edit
import com.bistrio.app.resources.product_form_title_new
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.ds.components.BistrioTextField
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ProductFormScreen(
    productId: String?,
    onDone: () -> Unit,
    viewModel: ProductFormViewModel = koinViewModel(
        key = productId ?: NEW_KEY,
        parameters = { parametersOf(productId) }
    )
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProductFormEffect.Saved -> onDone()
                is ProductFormEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
            }
        }
    }

    val title = if (productId == null) Res.string.product_form_title_new else Res.string.product_form_title_edit
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(title),
                navigationIcon = {
                    BistrioBackButton(onDone, stringResource(Res.string.nav_back))
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val viewState: ViewState<Unit> = when {
            state.loading -> ViewState.Loading
            state.loadError != null -> ViewState.Error(state.loadError ?: UiError.GENERIC)
            else -> ViewState.Success(Unit)
        }
        ViewStateContent(
            state = viewState,
            onRetry = { viewModel.onEvent(ProductFormEvent.OnRetryLoad) },
            modifier = Modifier.padding(padding)
        ) {
            ProductForm(state, viewModel::onEvent, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ProductForm(state: ProductFormState, onEvent: (ProductFormEvent) -> Unit, modifier: Modifier) {
    val gap = BistrioTheme.spacing.medium
    ScrollableCenteredColumn(modifier.padding(BistrioTheme.spacing.large)) {
        BistrioTextField(
            value = state.name,
            onValueChange = { onEvent(ProductFormEvent.OnNameChange(it)) },
            label = stringResource(Res.string.product_form_name),
            isError = state.errors.any { it == ProductError.NAME_BLANK || it == ProductError.NAME_TOO_LONG },
            supportingText = nameError(state.errors),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(gap))
        BistrioTextField(
            value = state.description,
            onValueChange = { onEvent(ProductFormEvent.OnDescriptionChange(it)) },
            label = stringResource(Res.string.product_form_description),
            isError = ProductError.DESCRIPTION_TOO_LONG in state.errors,
            supportingText = if (ProductError.DESCRIPTION_TOO_LONG in state.errors) {
                stringResource(Res.string.product_form_error_description_long)
            } else {
                null
            },
            singleLine = false,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(gap))
        BistrioTextField(
            value = state.priceText,
            onValueChange = { onEvent(ProductFormEvent.OnPriceChange(it)) },
            label = stringResource(Res.string.product_form_price),
            isError = ProductError.PRICE_INVALID in state.errors,
            supportingText = if (ProductError.PRICE_INVALID in state.errors) {
                stringResource(Res.string.product_form_error_price)
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(gap))
        CategoryPicker(state, onEvent)
        Spacer(Modifier.height(BistrioTheme.spacing.extraLarge))
        PrimaryButton(
            text = stringResource(Res.string.product_form_save),
            onClick = { onEvent(ProductFormEvent.OnSave) },
            enabled = LocalIsOnline.current,
            loading = state.saving,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(state: ProductFormState, onEvent: (ProductFormEvent) -> Unit) {
    val spacing = BistrioTheme.spacing
    Text(
        stringResource(Res.string.product_form_category),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.fillMaxWidth()
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        FilterChip(
            selected = state.categories.none { it.id == state.categoryId },
            onClick = { onEvent(ProductFormEvent.OnCategoryChange("")) },
            label = { Text(stringResource(Res.string.product_form_category_none)) }
        )
        state.categories.forEach { category ->
            FilterChip(
                selected = category.id == state.categoryId,
                onClick = { onEvent(ProductFormEvent.OnCategoryChange(category.id)) },
                label = { Text(category.name) }
            )
        }
    }
}

@Composable
private fun nameError(errors: Set<ProductError>): String? = when {
    ProductError.NAME_BLANK in errors -> stringResource(Res.string.product_form_error_name_blank)
    ProductError.NAME_TOO_LONG in errors -> stringResource(Res.string.product_form_error_name_long)
    else -> null
}

private const val NEW_KEY = "new"
