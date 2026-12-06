package com.bistrio.app.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.home_admin
import com.bistrio.app.resources.home_admin_extra
import com.bistrio.app.resources.home_admin_categories
import com.bistrio.app.resources.home_admin_products
import com.bistrio.app.resources.home_availability
import com.bistrio.app.resources.home_customer
import com.bistrio.app.resources.home_partner
import com.bistrio.app.resources.home_staff_orders
import com.bistrio.app.resources.home_sign_out
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    role: Role,
    onSignedOut: () -> Unit,
    onOpenOrders: () -> Unit = {},
    onOpenProducts: () -> Unit = {},
    onOpenCategories: () -> Unit = {},
    onOpenAvailability: () -> Unit = {},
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
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(BistrioTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val title = when (role) {
            Role.CUSTOMER -> Res.string.home_customer
            Role.STAFF -> Res.string.home_partner
            Role.ADMIN -> Res.string.home_admin
        }
        Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
        if (role != Role.CUSTOMER) {
            Spacer(Modifier.height(BistrioTheme.spacing.large))
            PrimaryButton(
                text = stringResource(Res.string.home_staff_orders),
                onClick = onOpenOrders
            )
            Spacer(Modifier.height(BistrioTheme.spacing.medium))
            PrimaryButton(
                text = stringResource(Res.string.home_availability),
                onClick = onOpenAvailability
            )
        }
        if (role == Role.ADMIN) {
            Text(stringResource(Res.string.home_admin_extra))
            Spacer(Modifier.height(BistrioTheme.spacing.large))
            PrimaryButton(
                text = stringResource(Res.string.home_admin_products),
                onClick = onOpenProducts
            )
            Spacer(Modifier.height(BistrioTheme.spacing.medium))
            PrimaryButton(
                text = stringResource(Res.string.home_admin_categories),
                onClick = onOpenCategories
            )
        }
        Spacer(Modifier.height(BistrioTheme.spacing.extraLarge))
        PrimaryButton(
            text = stringResource(Res.string.home_sign_out),
            onClick = { viewModel.onEvent(HomeEvent.OnSignOut) }
        )
    }
}
