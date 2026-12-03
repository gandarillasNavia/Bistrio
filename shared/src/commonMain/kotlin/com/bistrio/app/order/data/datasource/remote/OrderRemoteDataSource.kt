package com.bistrio.app.order.data.datasource.remote

import com.bistrio.app.order.data.dto.OrderDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

class OrderRemoteDataSource {
    private val orders get() = Firebase.firestore.collection("orders")

    suspend fun create(order: OrderDto): String = orders.add(order).id

    suspend fun fetch(id: String): OrderDto? {
        val doc = orders.document(id).get()
        return if (doc.exists) doc.data<OrderDto>() else null
    }
}
