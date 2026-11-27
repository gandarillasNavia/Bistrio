package com.bistrio.app.auth.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bistrio.app.auth.domain.usecase.StartDestination
import com.bistrio.app.auth.presentation.viewmodel.SplashViewModel
import com.bistrio.app.auth.presentation.viewmodel.SplashEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SplashScreen(
    onDestination: (StartDestination) -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SplashEffect.NavigateTo -> onDestination(effect.destination)
            }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}
