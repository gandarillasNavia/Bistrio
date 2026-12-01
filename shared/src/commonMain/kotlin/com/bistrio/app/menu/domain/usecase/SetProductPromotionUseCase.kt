package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.model.PromotionError
import com.bistrio.app.menu.domain.model.PromotionException
import com.bistrio.app.menu.domain.model.PromotionInput
import com.bistrio.app.menu.domain.repository.MenuRepository

class SetProductPromotionUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(productId: String, input: PromotionInput): Result<Unit> {
        val discount = input.discountText.trim().toIntOrNull()
            ?.takeIf { it in Promotion.MIN_DISCOUNT..Promotion.MAX_DISCOUNT }
        val from = BoliviaDate.startOfDay(input.fromText)
        val to = BoliviaDate.endOfDay(input.toText)
        val errors = buildSet {
            if (discount == null) add(PromotionError.DISCOUNT_INVALID)
            if (from == null) add(PromotionError.FROM_INVALID)
            if (to == null) add(PromotionError.TO_INVALID)
            if (from != null && to != null && to < from) add(PromotionError.RANGE_INVALID)
        }
        val promotion = discount?.let { d ->
            from?.let { f -> to?.takeIf { it >= f }?.let { t -> Promotion(d, f, t, input.active) } }
        }
        if (errors.isNotEmpty() || promotion == null) return Result.failure(PromotionException(errors))
        requireOnline().onFailure { return Result.failure(it) }
        return repository.setProductPromotion(productId, promotion)
    }
}
