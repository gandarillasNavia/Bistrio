package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.auth.data.mapper.toRole
import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.SessionRepository
import kotlin.coroutines.cancellation.CancellationException

class SessionRepositoryImpl(private val remote: AuthRemoteDataSource) : SessionRepository {
    override suspend fun currentSession(): Session? {
        val uid = remote.currentUid() ?: return null
        val role = try {
            remote.fetchUser(uid)?.takeIf { it.active }?.toRole()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        return role?.let { Session(it) }
    }

    override suspend fun clear() = remote.signOut()
}
