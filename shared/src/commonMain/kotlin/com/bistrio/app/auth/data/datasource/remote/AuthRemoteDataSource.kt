package com.bistrio.app.auth.data.datasource.remote

import com.bistrio.app.auth.data.dto.UserDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore

class AuthRemoteDataSource {
    suspend fun signIn(email: String, password: String): String {
        val result = Firebase.auth.signInWithEmailAndPassword(email, password)
        return result.user?.uid ?: error("No user after sign-in")
    }

    fun currentUid(): String? = Firebase.auth.currentUser?.uid

    suspend fun fetchUser(uid: String): UserDto? {
        val doc = Firebase.firestore.collection("users").document(uid).get()
        return if (doc.exists) doc.data<UserDto>() else null
    }

    suspend fun signOut() = Firebase.auth.signOut()
}