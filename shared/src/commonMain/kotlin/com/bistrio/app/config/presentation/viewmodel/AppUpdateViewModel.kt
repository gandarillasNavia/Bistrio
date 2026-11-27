package com.bistrio.app.config.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.config.domain.usecase.CheckAppUpdateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppUpdateViewModel(private val checkAppUpdate: CheckAppUpdateUseCase) : ViewModel() {
    private val _state = MutableStateFlow(AppUpdateState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val update = checkAppUpdate()
            _state.update { it.copy(checking = false, status = update.status, updateUrl = update.updateUrl) }
        }
    }

    fun onEvent(event: AppUpdateEvent) {
        when (event) {
            AppUpdateEvent.OnDismissRecommended -> _state.update { it.copy(recommendedDismissed = true) }
        }
    }
}
