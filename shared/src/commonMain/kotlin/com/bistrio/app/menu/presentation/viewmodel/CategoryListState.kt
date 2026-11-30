package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryError

data class CategoryDialogState(
    val id: String?,
    val name: String,
    val error: CategoryError? = null,
    val saving: Boolean = false
)

data class CategoryListState(
    val categories: ViewState<List<Category>> = ViewState.Loading,
    val dialog: CategoryDialogState? = null,
    val pendingDelete: Category? = null
)
