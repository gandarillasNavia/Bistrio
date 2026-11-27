package com.bistrio.app.config.presentation.viewmodel

import com.bistrio.app.config.domain.model.UpdateStatus

data class AppUpdateState(
    val checking: Boolean = true,
    val status: UpdateStatus = UpdateStatus.UP_TO_DATE,
    val updateUrl: String = "",
    val recommendedDismissed: Boolean = false
)
