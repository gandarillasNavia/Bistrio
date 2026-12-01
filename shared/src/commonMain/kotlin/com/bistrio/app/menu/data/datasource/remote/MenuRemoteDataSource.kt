package com.bistrio.app.menu.data.datasource.remote

import com.bistrio.app.core.data.audit.AuditFields
import com.bistrio.app.core.data.dto.Auditable
import com.bistrio.app.menu.data.dto.ProductDto
import com.bistrio.app.menu.domain.model.InsufficientStockException
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentReference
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

    suspend fun updateStock(id: String, trackStock: Boolean, stock: Int, modifiedAt: Long, modifiedBy: String) {
        products.document(id).updateFields {
            "trackStock" to trackStock
            "stock" to stock
            "lastModifiedAt" to modifiedAt
            "lastModifiedBy" to modifiedBy
        }
    }

    suspend fun decrementStock(quantities: Map<String, Int>, stamp: (Auditable) -> AuditFields) {
        Firebase.firestore.runTransaction {
            val loaded = quantities.map { (id, quantity) ->
                val reference = products.document(id)
                val snapshot = get(reference)
                if (!snapshot.exists) throw NoSuchElementException("Product $id not found")
                Pending(id, reference, snapshot.data<ProductDto>(), quantity)
            }
            loaded.filter { it.product.trackStock }.forEach { pending ->
                if (pending.product.stock < pending.quantity) throw InsufficientStockException(pending.id)
                val audit = stamp(pending.product)
                updateFields(pending.reference) {
                    "stock" to pending.product.stock - pending.quantity
                    "lastModifiedAt" to audit.lastModifiedAt
                    "lastModifiedBy" to audit.lastModifiedBy
                }
            }
        }
    }

    private class Pending(
        val id: String,
        val reference: DocumentReference,
        val product: ProductDto,
        val quantity: Int
    )
}
