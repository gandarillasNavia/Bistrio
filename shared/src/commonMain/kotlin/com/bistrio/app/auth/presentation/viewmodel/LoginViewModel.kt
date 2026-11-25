package com.bistrio.app.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.usecase.SigInUseCase
import com.bistrio.app.auth.presentation.viewmodel.LoginEffect
import com.bistrio.app.auth.presentation.viewmodel.LoginEvent
import com.bistrio.app.auth.presentation.viewmodel.LoginState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(private val iniciarSesion: SigInUseCase) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.OnEmailChange -> _state.update { it.copy(email = event.valor, error = null) }
            is LoginEvent.OnPasswordChange -> _state.update { it.copy(password = event.valor, error = null) }
            LoginEvent.OnSigIn -> iniciar()
        }
    }

    private fun iniciar() {
        val actual = _state.value
        if (actual.cargando) return
        _state.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            iniciarSesion(actual.email.trim(), actual.password)
                .onSuccess {
                    _state.update { s -> s.copy(cargando = false) }
                    _effect.emit(LoginEffect.LoginSuccess)
                }
                .onFailure { e ->
                    val error = (e as? LoginException)?.error ?: LoginError.NO_DISPONIBLE
                    _state.update { s -> s.copy(cargando = false, error = error) }
                }
        }
    }
}