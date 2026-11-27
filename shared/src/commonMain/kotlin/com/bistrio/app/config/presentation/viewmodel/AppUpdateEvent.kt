package com.bistrio.app.config.presentation.viewmodel

sealed interface AppUpdateEvent {
    data object OnDismissRecommended : AppUpdateEvent
}
