package com.bistrio.app.order.data.datasource.remote

import com.bistrio.app.core.data.audit.AuditFields
import com.bistrio.app.core.data.dto.Auditable
import com.bistrio.app.order.data.dto.OrderDto
import com.bistrio.app.order.domain.model.StaleOrderException
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRemoteDataSource {
    private val orders get() = Firebase.firestore.collection("orders")

    suspend fun create(order: OrderDto): String = orders.add(order).id

    suspend fun fetch(id: String): OrderDto? {
        val doc = orders.document(id).get()
        return if (doc.exists) doc.data<OrderDto>() else null
    }

    fun observe(id: String): Flow<OrderDto?> =
        orders.document(id).snapshots.map { doc -> if (doc.exists) doc.data<OrderDto>() else null }

    fun observeByCustomer(customerId: String): Flow<List<Pair<String, OrderDto>>> =
        orders.where { "customerId" equalTo customerId }.snapshots
            .map { snapshot -> snapshot.documents.map { it.id to it.data<OrderDto>() } }

    fun observeByStatus(status: String): Flow<List<Pair<String, OrderDto>>> =
        orders.where { "status" equalTo status }.snapshots
            .map { snapshot -> snapshot.documents.map { it.id to it.data<OrderDto>() } }

    fun observeSince(since: Long): Flow<List<Pair<String, OrderDto>>> =
        orders.where { "createdAt" greaterThanOrEqualTo since }.snapshots
            .map { snapshot -> snapshot.documents.map { it.id to it.data<OrderDto>() } }

    suspend fun advance(id: String, from: String, to: String, stamp: (Auditable) -> AuditFields) {
        Firebase.firestore.runTransaction {
            val reference = orders.document(id)
            val snapshot = get(reference)
            if (!snapshot.exists) throw NoSuchElementException("Order $id not found")
            val order = snapshot.data<OrderDto>()
            if (order.status != from) throw StaleOrderException()
            val audit = stamp(order)
            updateFields(reference) {
                "status" to to
                "lastModifiedAt" to audit.lastModifiedAt
                "lastModifiedBy" to audit.lastModifiedBy
            }
        }
    }
}
