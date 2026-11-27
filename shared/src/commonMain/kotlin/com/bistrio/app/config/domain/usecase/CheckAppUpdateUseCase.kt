package com.bistrio.app.config.domain.usecase

import com.bistrio.app.config.domain.model.AppUpdate
import com.bistrio.app.config.domain.model.UpdateStatus
import com.bistrio.app.config.domain.repository.AppConfigRepository

class CheckAppUpdateUseCase(private val repository: AppConfigRepository) {
    suspend operator fun invoke(): AppUpdate {
        val policy = repository.versionPolicy()
        val installed = repository.installedVersion()
        val status = when {
            installed < policy.minimum -> UpdateStatus.REQUIRED
            installed < policy.recommended -> UpdateStatus.RECOMMENDED
            else -> UpdateStatus.UP_TO_DATE
        }
        return AppUpdate(status, policy.updateUrl)
    }
}
