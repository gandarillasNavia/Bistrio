package com.bistrio.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.usecase.StartDestination
import com.bistrio.app.auth.presentation.screen.LoginScreen
import com.bistrio.app.auth.presentation.screen.RegisterScreen
import com.bistrio.app.auth.presentation.screen.SplashScreen
import com.bistrio.app.home.presentation.screen.HomeScreen
import com.bistrio.app.menu.presentation.screen.AvailabilityScreen
import com.bistrio.app.menu.presentation.screen.CategoryListScreen
import com.bistrio.app.menu.presentation.screen.CustomerCategoryScreen
import com.bistrio.app.menu.presentation.screen.CustomerMenuScreen
import com.bistrio.app.menu.presentation.screen.CustomerProductScreen
import com.bistrio.app.menu.presentation.screen.GuestCategoryScreen
import com.bistrio.app.menu.presentation.screen.GuestMenuScreen
import com.bistrio.app.menu.presentation.screen.GuestProductScreen
import com.bistrio.app.menu.presentation.screen.ProductFormScreen
import com.bistrio.app.menu.presentation.screen.ProductListScreen
import com.bistrio.app.order.presentation.screen.CartScreen
import com.bistrio.app.order.presentation.screen.OrderTrackingScreen
import com.bistrio.app.order.presentation.screen.OrdersScreen
import com.bistrio.app.order.presentation.screen.StaffOrdersScreen
import com.bistrio.app.payment.presentation.screen.PaymentScreen
import com.bistrio.app.order.presentation.viewmodel.CartEvent
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val cartViewModel: CartViewModel = koinViewModel()
    OpenOrderFromNotice(nav)
    NavHost(navController = nav, startDestination = NavRoute.Splash) {
        composable<NavRoute.Splash> {
            SplashScreen(onDestination = { destination ->
                nav.navigate(destination.toRoute()) { popUpTo<NavRoute.Splash> { inclusive = true } }
            })
        }
        composable<NavRoute.Login> {
            LoginScreen(
                onSignedIn = {
                    nav.navigate(NavRoute.Splash) { popUpTo<NavRoute.Login> { inclusive = true } }
                },
                onRegister = { nav.navigate(NavRoute.Register) },
                onGuest = { nav.navigate(NavRoute.GuestHome) }
            )
        }
        composable<NavRoute.Register> {
            RegisterScreen(onRegistered = {
                nav.navigate(NavRoute.Splash) { popUpTo<NavRoute.Login> { inclusive = true } }
            })
        }
        composable<NavRoute.GuestHome> {
            GuestMenuScreen(
                onSignIn = { nav.popBackStack(NavRoute.Login, inclusive = false) },
                onOpenCategory = { nav.navigate(NavRoute.MenuCategory(it, guest = true)) }
            )
        }
        composable<NavRoute.CustomerHome> {
            CustomerMenuScreen(
                onSignedOut = {
                    cartViewModel.onEvent(CartEvent.OnClear)
                    nav.goToLogin()
                },
                onOpenCart = { nav.navigate(NavRoute.Cart) },
                onOpenCategory = { nav.navigate(NavRoute.MenuCategory(it)) },
                onOpenOrders = { nav.navigate(NavRoute.Orders) },
                cartViewModel = cartViewModel
            )
        }
        composable<NavRoute.MenuCategory> { entry ->
            val route = entry.toRoute<NavRoute.MenuCategory>()
            if (route.guest) {
                GuestCategoryScreen(
                    categoryId = route.categoryId,
                    onBack = { nav.popBackStack() },
                    onOpenProduct = { nav.navigate(NavRoute.ProductDetail(it, guest = true)) }
                )
            } else {
                CustomerCategoryScreen(
                    categoryId = route.categoryId,
                    onBack = { nav.popBackStack() },
                    onOpenCart = { nav.navigate(NavRoute.Cart) },
                    onOpenProduct = { nav.navigate(NavRoute.ProductDetail(it)) },
                    cartViewModel = cartViewModel
                )
            }
        }
        composable<NavRoute.ProductDetail> { entry ->
            val route = entry.toRoute<NavRoute.ProductDetail>()
            if (route.guest) {
                GuestProductScreen(
                    productId = route.productId,
                    onBack = { nav.popBackStack() },
                    onSignIn = { nav.popBackStack(NavRoute.Login, inclusive = false) }
                )
            } else {
                CustomerProductScreen(
                    productId = route.productId,
                    onBack = { nav.popBackStack() },
                    onOpenCart = { nav.navigate(NavRoute.Cart) },
                    cartViewModel = cartViewModel
                )
            }
        }
        composable<NavRoute.Cart> {
            CartScreen(
                onBack = { nav.popBackStack() },
                onAddMore = { nav.popBackStack() },
                onOrderPlaced = { orderId ->
                    nav.navigate(NavRoute.Payment(orderId)) { popUpTo<NavRoute.Cart> { inclusive = true } }
                },
                viewModel = cartViewModel
            )
        }
        composable<NavRoute.Payment> { entry ->
            val orderId = entry.toRoute<NavRoute.Payment>().orderId
            PaymentScreen(
                orderId = orderId,
                onDone = { nav.popBackStack(NavRoute.CustomerHome, inclusive = false) },
                onViewOrder = {
                    nav.navigate(NavRoute.OrderTracking(orderId)) { popUpTo<NavRoute.Payment> { inclusive = true } }
                }
            )
        }
        composable<NavRoute.Orders> {
            OrdersScreen(
                onBack = { nav.popBackStack() },
                onOpenOrder = { orderId -> nav.navigate(NavRoute.OrderTracking(orderId)) }
            )
        }
        composable<NavRoute.OrderTracking> { entry ->
            val orderId = entry.toRoute<NavRoute.OrderTracking>().orderId
            OrderTrackingScreen(
                orderId = orderId,
                onBack = { nav.popBackStack() },
                onPay = {
                    nav.navigate(NavRoute.Payment(orderId)) { popUpTo<NavRoute.OrderTracking> { inclusive = true } }
                }
            )
        }
        composable<NavRoute.StaffHome> {
            HomeScreen(
                role = Role.STAFF,
                onSignedOut = { nav.goToLogin() },
                onOpenOrders = { nav.navigate(NavRoute.StaffOrders) },
                onOpenAvailability = { nav.navigate(NavRoute.Availability) }
            )
        }
        composable<NavRoute.AdminHome> {
            HomeScreen(
                role = Role.ADMIN,
                onSignedOut = { nav.goToLogin() },
                onOpenOrders = { nav.navigate(NavRoute.StaffOrders) },
                onOpenProducts = { nav.navigate(NavRoute.AdminProducts) },
                onOpenCategories = { nav.navigate(NavRoute.AdminCategories) },
                onOpenAvailability = { nav.navigate(NavRoute.Availability) }
            )
        }
        composable<NavRoute.StaffOrders> { StaffOrdersScreen(onBack = { nav.popBackStack() }) }
        composable<NavRoute.Availability> { AvailabilityScreen(onBack = { nav.popBackStack() }) }
        composable<NavRoute.AdminCategories> { CategoryListScreen(onBack = { nav.popBackStack() }) }
        composable<NavRoute.AdminProducts> {
            ProductListScreen(
                onBack = { nav.popBackStack() },
                onOpenForm = { productId -> nav.navigate(NavRoute.ProductForm(productId)) }
            )
        }
        composable<NavRoute.ProductForm> { entry ->
            ProductFormScreen(
                productId = entry.toRoute<NavRoute.ProductForm>().productId,
                onDone = { nav.popBackStack() }
            )
        }
    }
}

private fun StartDestination.toRoute(): NavRoute = when (this) {
    StartDestination.LOGIN -> NavRoute.Login
    StartDestination.CUSTOMER -> NavRoute.CustomerHome
    StartDestination.STAFF -> NavRoute.StaffHome
    StartDestination.ADMIN -> NavRoute.AdminHome
}

private fun NavHostController.goToLogin() {
    navigate(NavRoute.Login) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
private fun OpenOrderFromNotice(nav: NavHostController) {
    val link: PendingOrderLink = koinInject()
    val orderId by link.orderId.collectAsState()
    val current by nav.currentBackStackEntryAsState()
    LaunchedEffect(orderId, current) {
        val id = orderId ?: return@LaunchedEffect
        val destination = current?.destination ?: return@LaunchedEffect
        when {
            destination.hasRoute<NavRoute.CustomerHome>() || current.isCustomerBrowsing() -> {
                link.consume()
                nav.navigate(NavRoute.OrderTracking(id))
            }
            !destination.hasRoute<NavRoute.Splash>() -> link.consume()
        }
    }
}

private fun NavBackStackEntry?.isCustomerBrowsing(): Boolean {
    val destination = this?.destination ?: return false
    return when {
        destination.hasRoute<NavRoute.MenuCategory>() -> !toRoute<NavRoute.MenuCategory>().guest
        destination.hasRoute<NavRoute.ProductDetail>() -> !toRoute<NavRoute.ProductDetail>().guest
        else -> false
    }
}
