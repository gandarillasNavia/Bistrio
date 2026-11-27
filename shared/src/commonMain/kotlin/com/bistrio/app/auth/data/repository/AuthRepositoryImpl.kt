package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.auth.data.mapper.toRole
import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.repository.AuthRepository
import dev.gitlive.firebase.FirebaseNetworkException
import dev.gitlive.firebase.auth.FirebaseAuthException
import kotlin.coroutines.cancellation.CancellationException

class AuthRepositoryImpl(private val remote: AuthRemoteDataSource) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Unit> {
        val uid = try {
            remote.signIn(email, password)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseNetworkException) {
            return failure(LoginError.UNAVAILABLE)
        } catch (e: FirebaseAuthException) {
            return failure(LoginError.INVALID_CREDENTIALS)
        } catch (e: Exception) {
            return failure(LoginError.UNAVAILABLE)
        }
        val role = try {
            remote.fetchUser(uid)?.takeIf { it.active }?.toRole()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (role == null) {
            remote.signOut()
            return failure(LoginError.NO_ROLE)
        }
        return Result.success(Unit)
    }

    private fun failure(error: LoginError) = Result.failure<Unit>(LoginException(error))
}
