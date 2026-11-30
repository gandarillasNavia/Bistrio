package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.repository.MenuRepository

class GetProductUseCase(private val repository: MenuRepository) {
    suspend operator fun invoke(id: String) = repository.getProduct(id)
}
