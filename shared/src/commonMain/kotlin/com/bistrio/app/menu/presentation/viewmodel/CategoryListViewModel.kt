package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryException
import com.bistrio.app.menu.domain.model.CategoryInUseException
import com.bistrio.app.menu.domain.usecase.CategoryOrder
import com.bistrio.app.menu.domain.usecase.DeleteCategoryUseCase
import com.bistrio.app.menu.domain.usecase.ObserveCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.ReorderCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.SaveCategoryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryListViewModel(
    private val observeCategories: ObserveCategoriesUseCase,
    private val saveCategory: SaveCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val reorderCategories: ReorderCategoriesUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(CategoryListState())
    val state = _state.asStateFlow()

    private val _effect = Channel<CategoryListEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: CategoryListEvent) {
        when (event) {
            CategoryListEvent.OnRetry -> observe()
            CategoryListEvent.OnAddClick -> _state.update { it.copy(dialog = CategoryDialogState(null, "")) }
            is CategoryListEvent.OnEditClick ->
                _state.update {
                    it.copy(
                        dialog = CategoryDialogState(event.category.id, event.category.name, event.category.iconKey)
                    )
                }
            is CategoryListEvent.OnDialogNameChange ->
                _state.update { s -> s.copy(dialog = s.dialog?.copy(name = event.value, error = null)) }
            is CategoryListEvent.OnDialogIconChange ->
                _state.update { s -> s.copy(dialog = s.dialog?.copy(iconKey = event.key)) }
            CategoryListEvent.OnDialogSave -> save()
            CategoryListEvent.OnDialogDismiss -> _state.update { it.copy(dialog = null) }
            is CategoryListEvent.OnMoveUp -> move(event.category, -1)
            is CategoryListEvent.OnMoveDown -> move(event.category, 1)
            is CategoryListEvent.OnDeleteClick -> _state.update { it.copy(pendingDelete = event.category) }
            CategoryListEvent.OnDeleteConfirm -> confirmDelete()
            CategoryListEvent.OnDeleteDismiss -> _state.update { it.copy(pendingDelete = null) }
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(categories = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeCategories()
                .catch { e -> _state.update { it.copy(categories = ViewState.Error(e.toUiError())) } }
                .collect { list -> _state.update { it.copy(categories = ViewState.Success(list)) } }
        }
    }

    private fun save() {
        val dialog = _state.value.dialog ?: return
        if (dialog.saving) return
        _state.update { it.copy(dialog = dialog.copy(saving = true, error = null)) }
        viewModelScope.launch {
            saveCategory(dialog.id, dialog.name, dialog.iconKey)
                .onSuccess { _state.update { it.copy(dialog = null) } }
                .onFailure { e ->
                    val error = (e as? CategoryException)?.error
                    _state.update { s -> s.copy(dialog = s.dialog?.copy(saving = false, error = error)) }
                    if (error == null) _effect.send(CategoryListEffect.ShowError(e.toUiError()))
                }
        }
    }

    private fun move(category: Category, delta: Int) {
        val current = (_state.value.categories as? ViewState.Success)?.data ?: return
        val reordered = CategoryOrder.moved(current, category.id, delta)
        if (reordered == current) return
        viewModelScope.launch {
            reorderCategories(reordered).onFailure { _effect.send(CategoryListEffect.ShowError(it.toUiError())) }
        }
    }

    private fun confirmDelete() {
        val category = _state.value.pendingDelete ?: return
        _state.update { it.copy(pendingDelete = null) }
        viewModelScope.launch {
            deleteCategory(category.id).onFailure { e ->
                val effect = if (e is CategoryInUseException) {
                    CategoryListEffect.ShowInUse(e.productCount)
                } else {
                    CategoryListEffect.ShowError(e.toUiError())
                }
                _effect.send(effect)
            }
        }
    }
}
