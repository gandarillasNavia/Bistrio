package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.CustomerRegistration
import com.bistrio.app.auth.domain.model.RegisterError
import com.bistrio.app.auth.domain.model.RegisterException
import com.bistrio.app.auth.domain.repository.CustomerRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RegisterCustomerUseCaseTest {
    private class FakeRepository : CustomerRepository {
        var received: CustomerRegistration? = null
        override suspend fun register(registration: CustomerRegistration): Result<Unit> {
            received = registration
            return Result.success(Unit)
        }
    }

    private suspend fun run(
        repo: FakeRepository,
        name: String = "Ana",
        phone: String = "71234567",
        email: String = "ana@mail.com",
        password: String = "clave1234",
        confirmation: String = "clave1234"
    ) = RegisterCustomerUseCase(repo)(name, phone, email, password, confirmation)

    private fun error(result: Result<Unit>) = (result.exceptionOrNull() as RegisterException).error

    @Test
    fun invalidInputs_failWithoutCallingRepository() = runTest {
        val repo = FakeRepository()
        assertEquals(RegisterError.EMPTY_NAME, error(run(repo, name = " a ")))
        assertEquals(RegisterError.INVALID_PHONE, error(run(repo, phone = "123")))
        assertEquals(RegisterError.INVALID_EMAIL, error(run(repo, email = "ana@mail")))
        assertEquals(RegisterError.WEAK_PASSWORD, error(run(repo, password = "corta", confirmation = "corta")))
        assertEquals(RegisterError.PASSWORDS_DONT_MATCH, error(run(repo, confirmation = "otra12345")))
        assertNull(repo.received)
    }

    @Test
    fun validData_isNormalizedBeforeSaving() = runTest {
        val repo = FakeRepository()
        run(repo, name = "  Ana ", phone = "712 34567", email = " Ana@Mail.com ")
        assertEquals("Ana", repo.received?.name)
        assertEquals("+59171234567", repo.received?.phone?.value)
        assertEquals("ana@mail.com", repo.received?.email)
    }
}
