package com.bistrio.app.menu.data.datasource.remote

import com.bistrio.app.menu.data.dto.ProductDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MenuRemoteDataSource {
    private val products get() = Firebase.firestore.collection("products")

    fun observeAll(): Flow<List<Pair<String, ProductDto>>> =
        products.snapshots.map { snapshot -> snapshot.documents.map { it.id to it.data<ProductDto>() } }

    suspend fun fetch(id: String): ProductDto? {
        val doc = products.document(id).get()
        return if (doc.exists) doc.data<ProductDto>() else null
    }

    suspend fun create(product: ProductDto) {
        products.add(product)
    }

    suspend fun save(id: String, product: ProductDto) {
        products.document(id).set(product)
    }

    suspend fun updateAvailability(id: String, available: Boolean, modifiedAt: Long, modifiedBy: String) {
        products.document(id).updateFields {
            "available" to available
            "lastModifiedAt" to modifiedAt
            "lastModifiedBy" to modifiedBy
        }
    }
}
