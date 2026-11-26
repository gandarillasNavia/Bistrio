package com.bistrio.app.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute {
    @Serializable data object Splash : NavRoute()
    @Serializable data object Login : NavRoute()
    @Serializable data object CustomerHome : NavRoute()
    @Serializable data object PartnerHome : NavRoute()
    @Serializable data object AdminHome : NavRoute()
}