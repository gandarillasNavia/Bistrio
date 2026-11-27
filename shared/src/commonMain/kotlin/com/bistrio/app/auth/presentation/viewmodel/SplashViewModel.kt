package com.bistrio.app.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.auth.domain.usecase.GetStartDestinationUseCase
import com.bistrio.app.auth.presentation.viewmodel.SplashEffect
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class SplashViewModel(getStartDestination: GetStartDestinationUseCase) : ViewModel() {
    private val _effect = Channel<SplashEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch { _effect.send(SplashEffect.NavigateTo(getStartDestination())) }
    }
}
