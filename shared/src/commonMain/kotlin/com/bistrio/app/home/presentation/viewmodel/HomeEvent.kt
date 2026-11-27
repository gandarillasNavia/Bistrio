package com.bistrio.app.home.presentation.viewmodel

sealed interface HomeEvent {
    data object OnSignOut : HomeEvent
}
