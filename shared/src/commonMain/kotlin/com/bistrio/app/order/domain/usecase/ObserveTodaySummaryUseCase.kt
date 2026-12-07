package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.order.domain.model.TodaySummary
import com.bistrio.app.order.domain.model.summarizeToday
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveTodaySummaryUseCase(
    private val repository: OrderRepository,
    private val now: () -> Long = ::currentTimeMillis
) {
    operator fun invoke(): Flow<TodaySummary> {
        val current = now()
        val startOfDay = BoliviaDate.startOfDay(BoliviaDate.format(current)) ?: current
        return combine(repository.observeOrdersSince(startOfDay), repository.observeActiveOrders(), ::summarizeToday)
    }
}
