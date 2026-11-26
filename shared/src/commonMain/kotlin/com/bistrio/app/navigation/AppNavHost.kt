package com.bistrio.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.usecase.StartDestination
import com.bistrio.app.auth.presentation.screen.LoginScreen
import com.bistrio.app.auth.presentation.screen.SplashScreen
import com.bistrio.app.home.presentation.screen.HomeScreen

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = NavRoute.Splash) {
        composable<NavRoute.Splash> {
            SplashScreen(onDestination = { destination ->
                nav.navigate(destination.toRoute()) { popUpTo<NavRoute.Splash> { inclusive = true } }
            })
        }
        composable<NavRoute.Login> {
            LoginScreen(onSignedIn = {
                nav.navigate(NavRoute.Splash) { popUpTo<NavRoute.Login> { inclusive = true } }
            })
        }
        composable<NavRoute.CustomerHome> { HomeScreen(Role.CUSTOMER, onSignedOut = { nav.goToLogin() }) }
        composable<NavRoute.PartnerHome> { HomeScreen(Role.PARTNER, onSignedOut = { nav.goToLogin() }) }
        composable<NavRoute.AdminHome> { HomeScreen(Role.ADMIN, onSignedOut = { nav.goToLogin() }) }
    }
}

private fun StartDestination.toRoute(): NavRoute = when (this) {
    StartDestination.LOGIN -> NavRoute.Login
    StartDestination.CUSTOMER -> NavRoute.CustomerHome
    StartDestination.PARTNER -> NavRoute.PartnerHome
    StartDestination.ADMIN -> NavRoute.AdminHome
}

private fun NavHostController.goToLogin() {
    navigate(NavRoute.Login) { popUpTo(graph.id) { inclusive = true } }
}