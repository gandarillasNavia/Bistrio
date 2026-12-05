package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.ProductDraft
import com.bistrio.app.menu.domain.model.ProductError
import com.bistrio.app.menu.domain.model.ProductException
import com.bistrio.app.menu.domain.repository.MenuRepository

class SaveProductUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase,
    private val validate: ValidateProductUseCase
) {
    suspend operator fun invoke(
        id: String?,
        name: String,
        description: String,
        categoryId: String,
        priceText: String
    ): Result<String> {
        val errors = validate(name, description, priceText)
        val price = ParsePrice.parse(priceText)
        if (errors.isNotEmpty() || price == null) {
            return Result.failure(ProductException(errors.ifEmpty { setOf(ProductError.PRICE_INVALID) }))
        }
        requireOnline().onFailure { return Result.failure(it) }
        return repository.saveProduct(ProductDraft(id, name.trim(), description.trim(), categoryId, price))
    }
}
