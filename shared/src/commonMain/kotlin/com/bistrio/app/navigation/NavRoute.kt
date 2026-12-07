package com.bistrio.app.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute {
    @Serializable data object Splash : NavRoute()
    @Serializable data object Login : NavRoute()
    @Serializable data object CustomerHome : NavRoute()
    @Serializable data object StaffHome  : NavRoute()
    @Serializable data object AdminHome : NavRoute()
    @Serializable data object Register : NavRoute()
    @Serializable data object GuestHome : NavRoute()
    @Serializable data object AdminProducts : NavRoute()
    @Serializable data object AdminCategories : NavRoute()
    @Serializable data object Availability : NavRoute()
    @Serializable data object Cart : NavRoute()
    @Serializable data object Orders : NavRoute()
    @Serializable data object StaffOrders : NavRoute()
    @Serializable data class OrderTracking(val orderId: String) : NavRoute()
    @Serializable data class Payment(val orderId: String) : NavRoute()
    @Serializable data class MenuCategory(val categoryId: String, val guest: Boolean = false) : NavRoute()
    @Serializable data class ProductDetail(val productId: String, val guest: Boolean = false) : NavRoute()
    @Serializable data class ProductForm(val productId: String? = null) : NavRoute()
}
