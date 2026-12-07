package com.bistrio.app.home.presentation.viewmodel

sealed interface DashboardEvent {
    data object OnRetry : DashboardEvent
}
