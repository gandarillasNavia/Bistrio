package com.bistrio.app.debug


import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

@Suppress("TooGenericExceptionCaught")
suspend fun pingFirestore(): String =
    try {
        val doc = Firebase.firestore.collection("config").document("ping").get()
        "OK (documento existe: ${doc.exists})"
    } catch (e: Exception) {
        "error: ${e.message}"
    }