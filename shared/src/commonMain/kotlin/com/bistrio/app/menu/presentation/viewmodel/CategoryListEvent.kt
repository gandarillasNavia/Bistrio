package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.menu.domain.model.Category

sealed interface CategoryListEvent {
    data object OnRetry : CategoryListEvent
    data object OnAddClick : CategoryListEvent
    data class OnEditClick(val category: Category) : CategoryListEvent
    data class OnDialogNameChange(val value: String) : CategoryListEvent
    data class OnDialogIconChange(val key: String) : CategoryListEvent
    data object OnDialogSave : CategoryListEvent
    data object OnDialogDismiss : CategoryListEvent
    data class OnMoveUp(val category: Category) : CategoryListEvent
    data class OnMoveDown(val category: Category) : CategoryListEvent
    data class OnDeleteClick(val category: Category) : CategoryListEvent
    data object OnDeleteConfirm : CategoryListEvent
    data object OnDeleteDismiss : CategoryListEvent
}
