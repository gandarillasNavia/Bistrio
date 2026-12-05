package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.core.domain.image.ImageTooLargeException
import com.bistrio.app.core.domain.image.PrepareImageUseCase
import com.bistrio.app.menu.domain.model.ProductException
import com.bistrio.app.menu.domain.usecase.GetProductUseCase
import com.bistrio.app.menu.domain.usecase.ObserveCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.ParsePrice
import com.bistrio.app.menu.domain.usecase.SaveProductUseCase
import com.bistrio.app.menu.domain.usecase.UploadProductImageUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductFormViewModel(
    private val productId: String?,
    private val getProduct: GetProductUseCase,
    private val saveProduct: SaveProductUseCase,
    private val observeCategories: ObserveCategoriesUseCase,
    private val prepareImage: PrepareImageUseCase,
    private val uploadImage: UploadProductImageUseCase
) : ViewModel() {
    private var savedId: String? = productId

    private val _state = MutableStateFlow(ProductFormState(loading = productId != null))
    val state = _state.asStateFlow()

    private val _effect = Channel<ProductFormEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeCategoryList()
        if (productId != null) load(productId)
    }

    fun onEvent(event: ProductFormEvent) {
        when (event) {
            is ProductFormEvent.OnNameChange -> _state.update { it.copy(name = event.value, errors = emptySet()) }
            is ProductFormEvent.OnDescriptionChange ->
                _state.update { it.copy(description = event.value, errors = emptySet()) }
            is ProductFormEvent.OnPriceChange -> _state.update { it.copy(priceText = event.value, errors = emptySet()) }
            is ProductFormEvent.OnCategoryChange -> _state.update { it.copy(categoryId = event.categoryId) }
            is ProductFormEvent.OnImagePicked -> pickImage(event.bytes)
            ProductFormEvent.OnSave -> save()
            ProductFormEvent.OnRetryLoad -> productId?.let { load(it) }
        }
    }

    private fun observeCategoryList() {
        viewModelScope.launch {
            observeCategories()
                .catch { emit(emptyList()) }
                .collect { list -> _state.update { it.copy(categories = list) } }
        }
    }

    private fun load(id: String) {
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            getProduct(id)
                .onSuccess { product ->
                    _state.update {
                        it.copy(
                            loading = false,
                            categoryId = product.categoryId,
                            name = product.name,
                            description = product.description,
                            priceText = ParsePrice.format(product.price),
                            imageUrl = product.imageUrl
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, loadError = e.toUiError()) } }
        }
    }

    private fun pickImage(bytes: ByteArray) {
        _state.update { it.copy(processingImage = true, imageError = null) }
        viewModelScope.launch {
            prepareImage(bytes)
                .onSuccess { image -> _state.update { it.copy(processingImage = false, newImage = image) } }
                .onFailure { e ->
                    val error = if (e is ImageTooLargeException) ImageError.TOO_LARGE else ImageError.INVALID
                    _state.update { it.copy(processingImage = false, imageError = error) }
                }
        }
    }

    private fun save() {
        val current = _state.value
        if (current.saving) return
        _state.update { it.copy(saving = true, errors = emptySet()) }
        viewModelScope.launch {
            saveProduct(savedId, current.name, current.description, current.categoryId, current.priceText)
                .onSuccess { id ->
                    savedId = id
                    uploadPickedImage(id, current)
                }
                .onFailure { e ->
                    val errors = (e as? ProductException)?.errors
                    _state.update { it.copy(saving = false, errors = errors.orEmpty()) }
                    if (errors == null) _effect.send(ProductFormEffect.ShowError(e.toUiError()))
                }
        }
    }

    private suspend fun uploadPickedImage(id: String, current: ProductFormState) {
        val image = current.newImage
        if (image == null) {
            _state.update { it.copy(saving = false) }
            _effect.send(ProductFormEffect.Saved)
            return
        }
        uploadImage(id, image)
            .onSuccess {
                _state.update { it.copy(saving = false, newImage = null) }
                _effect.send(ProductFormEffect.Saved)
            }
            .onFailure {
                _state.update { it.copy(saving = false) }
                _effect.send(ProductFormEffect.ImageUploadFailed)
            }
    }
}
