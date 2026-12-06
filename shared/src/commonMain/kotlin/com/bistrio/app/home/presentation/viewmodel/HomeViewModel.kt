package com.bistrio.app.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.auth.domain.usecase.SignOutUseCase
import com.bistrio.app.push.domain.usecase.RegisterPushUseCase
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val signOut: SignOutUseCase,
    private val registerPush: RegisterPushUseCase
) : ViewModel() {
    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch { registerPush() }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OnSignOut -> viewModelScope.launch {
                signOut()
                _effect.send(HomeEffect.SignedOut)
            }
        }
    }
}
