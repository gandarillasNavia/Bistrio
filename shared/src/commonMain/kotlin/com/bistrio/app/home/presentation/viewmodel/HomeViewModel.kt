package com.bistrio.app.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.bistrio.app.auth.domain.usecase.SignOutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class HomeViewModel(private val signOut: SignOutUseCase) : ViewModel() {
    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OnSignOut -> {
                signOut()
                _effect.trySend(HomeEffect.SignedOut)
            }
        }
    }
}