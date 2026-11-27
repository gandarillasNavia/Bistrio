package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.repository.SessionRepository

enum class StartDestination { LOGIN, CUSTOMER, STAFF, ADMIN }

class GetStartDestinationUseCase(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke(): StartDestination = when (sessionRepository.currentSession()?.role) {
        null -> StartDestination.LOGIN
        Role.CUSTOMER -> StartDestination.CUSTOMER
        Role.STAFF -> StartDestination.STAFF
        Role.ADMIN -> StartDestination.ADMIN
    }
}
