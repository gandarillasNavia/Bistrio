package com.bistrio.app.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.core.domain.time.boliviaHour
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.home.presentation.viewmodel.DashboardEvent
import com.bistrio.app.home.presentation.viewmodel.DashboardViewModel
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.order.domain.model.TodaySummary
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.dashboard_earnings
import com.bistrio.app.resources.dashboard_greeting_afternoon
import com.bistrio.app.resources.dashboard_greeting_evening
import com.bistrio.app.resources.dashboard_greeting_morning
import com.bistrio.app.resources.dashboard_nav_home
import com.bistrio.app.resources.dashboard_nav_orders
import com.bistrio.app.resources.dashboard_nav_products
import com.bistrio.app.resources.dashboard_orders
import com.bistrio.app.resources.dashboard_pending
import com.bistrio.app.resources.dashboard_shortcuts_title
import com.bistrio.app.resources.dashboard_summary_title
import com.bistrio.app.resources.home_admin_categories
import com.bistrio.app.resources.home_admin_products
import com.bistrio.app.resources.home_availability
import com.bistrio.app.resources.home_sign_out
import com.bistrio.app.resources.home_staff_orders
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.icons.BistrioIcon
import com.bistrio.ds.icons.BistrioIcons
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val MORNING_END = 12
private const val AFTERNOON_END = 19
private val SummaryPlaceholderHeight = 160.dp

@Composable
fun HomeScreen(
    role: Role,
    onSignedOut: () -> Unit,
    onOpenOrders: () -> Unit = {},
    onOpenProducts: () -> Unit = {},
    onOpenCategories: () -> Unit = {},
    onOpenAvailability: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    dashboardViewModel: DashboardViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.SignedOut -> onSignedOut()
            }
        }
    }
    val dashboard by dashboardViewModel.state.collectAsState()
    val isAdmin = role == Role.ADMIN
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(greetingFor(rememberNow())),
                actions = {
                    TextButton(
                        onClick = { viewModel.onEvent(HomeEvent.OnSignOut) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) { Text(stringResource(Res.string.home_sign_out)) }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { BistrioIcon(BistrioIcons.Home) },
                    label = { Text(stringResource(Res.string.dashboard_nav_home)) }
                )
                if (isAdmin) {
                    NavigationBarItem(
                        selected = false,
                        onClick = onOpenProducts,
                        icon = { BistrioIcon(BistrioIcons.Products) },
                        label = { Text(stringResource(Res.string.dashboard_nav_products)) }
                    )
                }
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenOrders,
                    icon = { BistrioIcon(BistrioIcons.Orders) },
                    label = { Text(stringResource(Res.string.dashboard_nav_orders)) }
                )
            }
        }
    ) { padding ->
        val spacing = BistrioTheme.spacing
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            SectionHeading(stringResource(Res.string.dashboard_summary_title))
            ViewStateContent(
                state = dashboard.summary,
                onRetry = { dashboardViewModel.onEvent(DashboardEvent.OnRetry) },
                modifier = Modifier.height(SummaryPlaceholderHeight)
            ) { summary -> SummaryRow(summary, showEarnings = isAdmin) }
            SectionHeading(stringResource(Res.string.dashboard_shortcuts_title))
            Shortcut(stringResource(Res.string.home_staff_orders), onOpenOrders)
            Shortcut(stringResource(Res.string.home_availability), onOpenAvailability)
            if (isAdmin) {
                Shortcut(stringResource(Res.string.home_admin_products), onOpenProducts)
                Shortcut(stringResource(Res.string.home_admin_categories), onOpenCategories)
            }
        }
    }
}

private fun greetingFor(now: Long): StringResource = when (boliviaHour(now)) {
    in 0 until MORNING_END -> Res.string.dashboard_greeting_morning
    in MORNING_END until AFTERNOON_END -> Res.string.dashboard_greeting_afternoon
    else -> Res.string.dashboard_greeting_evening
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun SummaryRow(summary: TodaySummary, showEarnings: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)) {
        Stat(summary.orders.toString(), stringResource(Res.string.dashboard_orders), Modifier.weight(1f))
        if (showEarnings) {
            Stat(summary.earnings.format(), stringResource(Res.string.dashboard_earnings), Modifier.weight(1f))
        }
        Stat(summary.pending.toString(), stringResource(Res.string.dashboard_pending), Modifier.weight(1f))
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    BistrioCard(modifier) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Shortcut(text: String, onClick: () -> Unit) {
    BistrioCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}
