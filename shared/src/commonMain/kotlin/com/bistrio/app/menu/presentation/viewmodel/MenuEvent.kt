package com.bistrio.app.menu.presentation.viewmodel

sealed interface MenuEvent {
    data object OnRetry : MenuEvent
}
