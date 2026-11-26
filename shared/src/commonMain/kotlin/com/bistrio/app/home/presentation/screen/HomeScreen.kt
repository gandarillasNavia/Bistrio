package com.bistrio.app.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.home_admin
import com.bistrio.app.resources.home_admin_extra
import com.bistrio.app.resources.home_customer
import com.bistrio.app.resources.home_partner
import com.bistrio.app.resources.home_sign_out
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Home by role. For now it only shows the role; each story adds its options here. */
@Composable
fun HomeScreen(
    role: Role,
    onSignedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.SignedOut -> onSignedOut()
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val title = when (role) {
            Role.CUSTOMER -> Res.string.home_customer
            Role.PARTNER -> Res.string.home_partner
            Role.ADMIN -> Res.string.home_admin
        }
        Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
        if (role == Role.ADMIN) Text(stringResource(Res.string.home_admin_extra))
        Spacer(Modifier.height(24.dp))
        Button(onClick = { viewModel.onEvent(HomeEvent.OnSignOut) }) {
            Text(stringResource(Res.string.home_sign_out))
        }
    }
}