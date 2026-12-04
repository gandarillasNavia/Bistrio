package com.bistrio.app.order.data.datasource.remote

import com.bistrio.app.order.data.dto.OrderDto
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
}
