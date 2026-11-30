package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.repository.MenuRepository

class ObserveAllProductsUseCase(private val repository: MenuRepository) {
    operator fun invoke() = repository.observeAllProducts()
}
