package com.bistrio.app.home.presentation.viewmodel

sealed interface HomeEffect {
    data object SignedOut : HomeEffect
}
