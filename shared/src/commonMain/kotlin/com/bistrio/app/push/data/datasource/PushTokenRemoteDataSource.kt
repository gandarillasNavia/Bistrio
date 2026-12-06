package com.bistrio.app.push.data.datasource

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.firestore

class PushTokenRemoteDataSource {
    private val users get() = Firebase.firestore.collection("users")

    suspend fun add(uid: String, token: String, modifiedAt: Long) {
        users.document(uid).updateFields {
            "fcmTokens" to FieldValue.arrayUnion(token)
            "lastModifiedAt" to modifiedAt
            "lastModifiedBy" to uid
        }
    }

    suspend fun remove(uid: String, token: String, modifiedAt: Long) {
        users.document(uid).updateFields {
            "fcmTokens" to FieldValue.arrayRemove(token)
            "lastModifiedAt" to modifiedAt
            "lastModifiedBy" to uid
        }
    }
}
