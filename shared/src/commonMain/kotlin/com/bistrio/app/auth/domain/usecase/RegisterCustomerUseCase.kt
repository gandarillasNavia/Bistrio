package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.CustomerRegistration
import com.bistrio.app.auth.domain.model.RegisterError
import com.bistrio.app.auth.domain.model.RegisterException
import com.bistrio.app.auth.domain.repository.CustomerRepository
import com.bistrio.app.core.domain.valueobject.Phone

class RegisterCustomerUseCase(private val repository: CustomerRepository) {
    suspend operator fun invoke(
        name: String,
        rawPhone: String,
        email: String,
        password: String,
        confirmation: String
    ): Result<Unit> {
        val cleanName = name.trim()
        if (cleanName.length < MIN_NAME_LENGTH) return failure(RegisterError.EMPTY_NAME)
        val phone = Phone.parse(rawPhone) ?: return failure(RegisterError.INVALID_PHONE)
        val cleanEmail = email.trim().lowercase()
        if (!EMAIL_REGEX.matches(cleanEmail)) return failure(RegisterError.INVALID_EMAIL)
        if (password.length < MIN_PASSWORD_LENGTH) return failure(RegisterError.WEAK_PASSWORD)
        if (password != confirmation) return failure(RegisterError.PASSWORDS_DONT_MATCH)
        return repository.register(CustomerRegistration(cleanName, phone, cleanEmail, password))
    }

    private fun failure(error: RegisterError) = Result.failure<Unit>(RegisterException(error))

    private companion object {
        const val MIN_NAME_LENGTH = 2
        const val MIN_PASSWORD_LENGTH = 8
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
