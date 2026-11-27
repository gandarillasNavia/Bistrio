package com.bistrio.app.auth.domain.repository

import com.bistrio.app.auth.domain.model.CustomerRegistration

interface CustomerRepository {
    suspend fun register(registration: CustomerRegistration): Result<Unit>
}
