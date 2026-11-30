package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.repository.CategoryRepository

class ObserveCategoriesUseCase(private val repository: CategoryRepository) {
    operator fun invoke() = repository.observeCategories()
}
