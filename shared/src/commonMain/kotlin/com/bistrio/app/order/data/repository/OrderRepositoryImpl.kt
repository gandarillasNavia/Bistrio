package com.bistrio.app.order.data.repository

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.core.data.audit.AuditStamper
import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.order.data.datasource.remote.OrderRemoteDataSource
import com.bistrio.app.order.data.dto.OrderDto
import com.bistrio.app.order.data.dto.toDomain
import com.bistrio.app.order.data.dto.toDto
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderDraft
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.order.domain.model.STAFF_BOARD_STATUSES
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

class OrderRepositoryImpl(
    private val remote: OrderRemoteDataSource,
    private val auth: AuthRemoteDataSource,
    private val auditStamper: AuditStamper
) : OrderRepository {

    override suspend fun create(draft: OrderDraft): Result<String> = suspendResult {
        val uid = auth.currentUid() ?: error("A signed-in customer is required to place an order")
        val customer = auth.fetchUser(uid) ?: error("The customer profile was not found")
        val audit = auditStamper.forCreate()
        remote.create(
            OrderDto(
                customerId = uid,
                customerName = customer.name,
                customerPhone = customer.phone,
                items = draft.items.map { it.toDto() },
                totalCents = draft.total.cents,
                status = OrderStatus.PENDING_PAYMENT.name,
                note = draft.note,
                createdAt = audit.createdAt,
                createdBy = audit.createdBy,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    override suspend fun getOrder(id: String): Result<Order> = suspendResult {
        val dto = remote.fetch(id) ?: throw NoSuchElementException("Order $id not found")
        dto.toDomain(id)
    }

    override fun observeOrder(id: String): Flow<Order?> = remote.observe(id).map { it?.toDomain(id) }

    override fun observeMyOrders(): Flow<List<Order>> {
        val uid = auth.currentUid() ?: return emptyFlow()
        return remote.observeByCustomer(uid).map { list -> list.map { (id, dto) -> dto.toDomain(id) } }
    }

    override fun observeActiveOrders(): Flow<List<Order>> =
        combine(STAFF_BOARD_STATUSES.map { remote.observeByStatus(it.name) }) { groups ->
            groups.flatMap { group -> group.map { (id, dto) -> dto.toDomain(id) } }
        }

    override fun observeOrdersSince(since: Long): Flow<List<Order>> =
        remote.observeSince(since).map { list -> list.map { (id, dto) -> dto.toDomain(id) } }

    override suspend fun advance(id: String, from: OrderStatus, to: OrderStatus): Result<Unit> = suspendResult {
        remote.advance(id, from.name, to.name, auditStamper::forUpdate)
    }
}
