package com.bistrio.app.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.auth.domain.model.RegisterError
import com.bistrio.app.auth.domain.model.RegisterException
import com.bistrio.app.auth.domain.usecase.RegisterCustomerUseCase
import com.bistrio.app.auth.presentation.viewmodel.RegisterEffect
import com.bistrio.app.auth.presentation.viewmodel.RegisterEvent
import com.bistrio.app.auth.presentation.viewmodel.RegisterState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(private val registerCustomer: RegisterCustomerUseCase) : ViewModel() {
    private val _state = MutableStateFlow(RegisterState())
    val state = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.OnNameChange -> _state.update { it.copy(name = event.value, error = null) }
            is RegisterEvent.OnPhoneChange -> _state.update { it.copy(phone = event.value, error = null) }
            is RegisterEvent.OnEmailChange -> _state.update { it.copy(email = event.value, error = null) }
            is RegisterEvent.OnPasswordChange -> _state.update { it.copy(password = event.value, error = null) }
            is RegisterEvent.OnConfirmationChange ->
                _state.update { it.copy(confirmation = event.value, error = null) }
            RegisterEvent.OnSubmit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.loading) return
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            registerCustomer(current.name, current.phone, current.email, current.password, current.confirmation)
                .onSuccess {
                    _state.update { s -> s.copy(loading = false) }
                    _effect.send(RegisterEffect.Registered)
                }
                .onFailure { e ->
                    val error = (e as? RegisterException)?.error ?: RegisterError.UNAVAILABLE
                    _state.update { s -> s.copy(loading = false, error = error) }
                }
        }
    }
}
