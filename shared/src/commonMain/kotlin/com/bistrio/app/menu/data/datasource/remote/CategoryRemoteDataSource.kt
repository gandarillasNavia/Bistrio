package com.bistrio.app.menu.data.datasource.remote

import com.bistrio.app.menu.data.dto.CategoryDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRemoteDataSource {
    private val categories get() = Firebase.firestore.collection("categories")

    fun observeAll(): Flow<List<Pair<String, CategoryDto>>> =
        categories.snapshots.map { snapshot -> snapshot.documents.map { it.id to it.data<CategoryDto>() } }

    suspend fun fetch(id: String): CategoryDto? {
        val doc = categories.document(id).get()
        return if (doc.exists) doc.data<CategoryDto>() else null
    }

    suspend fun create(category: CategoryDto) {
        categories.add(category)
    }

    suspend fun save(id: String, category: CategoryDto) {
        categories.document(id).set(category)
    }

    suspend fun delete(id: String) {
        categories.document(id).delete()
    }
}
