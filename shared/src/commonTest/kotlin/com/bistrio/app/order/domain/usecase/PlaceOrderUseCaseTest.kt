package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.usecase.FakeConnectivity
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.order.domain.model.EmptyCartException
import com.bistrio.app.order.domain.model.MAX_ORDER_LINES
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderDraft
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.order.domain.model.OrderTooLargeException
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class PlaceOrderUseCaseTest {
    private class FakeOrderRepository : OrderRepository {
        var created: OrderDraft? = null

        override suspend fun create(draft: OrderDraft): Result<String> {
            created = draft
            return Result.success("order-1")
        }

        override suspend fun getOrder(id: String): Result<Order> =
            Result.success(Order(id, emptyList(), Money.ZERO, "", OrderStatus.PENDING_PAYMENT))
    }

    private fun product(id: String, cents: Long) = Product(
        id = id, name = "Product $id", description = "", categoryId = "c", price = Money(cents),
        available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true
    )

    private val repository = FakeOrderRepository()
    private val useCase = PlaceOrderUseCase(repository, RequireOnlineUseCase(FakeConnectivity(true)))

    @Test
    fun placesTheCartAsADraftWithItsTotalAndTrimmedNote() = runTest {
        val cart = Cart().add(product("a", 1_000)).add(product("a", 1_000)).add(product("b", 300))
            .withNote("  sin azúcar  ")
        val result = useCase(cart, now = 0)
        assertEquals("order-1", result.getOrThrow())
        val draft = repository.created!!
        assertEquals(Money(2_300), draft.total)
        assertEquals("sin azúcar", draft.note)
        assertEquals(listOf("a" to 2, "b" to 1), draft.items.map { it.productId to it.quantity })
        assertEquals(Money(1_000), draft.items.first().unitPrice)
    }

    @Test
    fun emptyCart_isRejected() = runTest {
        assertIs<EmptyCartException>(useCase(Cart(), now = 0).exceptionOrNull())
        assertNull(repository.created)
    }

    @Test
    fun tooManyDifferentProducts_isRejected() = runTest {
        var cart = Cart()
        repeat(MAX_ORDER_LINES + 1) { cart = cart.add(product("p$it", 100)) }
        assertIs<OrderTooLargeException>(useCase(cart, now = 0).exceptionOrNull())
        assertNull(repository.created)
    }

    @Test
    fun offline_failsWithoutCreatingTheOrder() = runTest {
        val offline = PlaceOrderUseCase(repository, RequireOnlineUseCase(FakeConnectivity(false)))
        assertIs<OfflineException>(offline(Cart().add(product("a", 100)), now = 0).exceptionOrNull())
        assertNull(repository.created)
    }
}
