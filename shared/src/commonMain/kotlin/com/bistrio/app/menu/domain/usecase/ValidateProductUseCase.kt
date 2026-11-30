package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.ProductError

class ValidateProductUseCase {
    operator fun invoke(name: String, description: String, priceText: String): Set<ProductError> = buildSet {
        if (name.isBlank()) add(ProductError.NAME_BLANK)
        if (name.trim().length > MAX_NAME) add(ProductError.NAME_TOO_LONG)
        if (description.trim().length > MAX_DESCRIPTION) add(ProductError.DESCRIPTION_TOO_LONG)
        if (ParsePrice.parse(priceText) == null) add(ProductError.PRICE_INVALID)
    }

    private companion object {
        const val MAX_NAME = 60
        const val MAX_DESCRIPTION = 300
    }
}
