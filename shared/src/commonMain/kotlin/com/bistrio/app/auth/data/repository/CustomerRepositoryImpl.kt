package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.auth.data.dto.UserDto
import com.bistrio.app.auth.domain.model.CustomerRegistration
import com.bistrio.app.auth.domain.model.RegisterError
import com.bistrio.app.auth.domain.model.RegisterException
import com.bistrio.app.auth.domain.repository.CustomerRepository
import com.bistrio.app.core.data.audit.AuditStamper
import dev.gitlive.firebase.auth.FirebaseAuthUserCollisionException
import dev.gitlive.firebase.auth.FirebaseAuthWeakPasswordException
import kotlin.coroutines.cancellation.CancellationException

class CustomerRepositoryImpl(
    private val remote: AuthRemoteDataSource,
    private val auditStamper: AuditStamper
) : CustomerRepository {
    override suspend fun register(registration: CustomerRegistration): Result<Unit> {
        val uid = try {
            remote.register(registration.email, registration.password)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            return failure(RegisterError.EMAIL_IN_USE)
        } catch (e: FirebaseAuthWeakPasswordException) {
            return failure(RegisterError.WEAK_PASSWORD)
        } catch (e: Exception) {
            return failure(RegisterError.UNAVAILABLE)
        }
        return try {
            val audit = auditStamper.forCreate()
            remote.createUser(
                uid,
                UserDto(
                    name = registration.name,
                    role = "CUSTOMER",
                    active = true,
                    phone = registration.phone.value,
                    createdAt = audit.createdAt,
                    createdBy = audit.createdBy,
                    lastModifiedAt = audit.lastModifiedAt,
                    lastModifiedBy = audit.lastModifiedBy
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Roll back the account so the email is not left without a profile.
            runCatching { remote.deleteCurrentUser() }
            failure(RegisterError.UNAVAILABLE)
        }
    }

    private fun failure(error: RegisterError) = Result.failure<Unit>(RegisterException(error))
}
