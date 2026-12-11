package com.bistrio.app.di

import com.bistrio.app.auth.presentation.viewmodel.LoginViewModel
import com.bistrio.app.auth.presentation.viewmodel.RegisterViewModel
import com.bistrio.app.auth.presentation.viewmodel.SplashViewModel
import com.bistrio.app.config.presentation.viewmodel.AppUpdateViewModel
import com.bistrio.app.core.presentation.viewmodel.ConnectivityViewModel
import com.bistrio.app.home.presentation.viewmodel.DashboardViewModel
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.menu.presentation.viewmodel.AvailabilityViewModel
import com.bistrio.app.navigation.PendingOrderLink
import com.bistrio.app.menu.presentation.viewmodel.CategoryListViewModel
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.menu.presentation.viewmodel.ProductFormViewModel
import com.bistrio.app.menu.presentation.viewmodel.ProductListViewModel
import com.bistrio.app.menu.presentation.viewmodel.PromotionViewModel
import com.bistrio.app.menu.presentation.viewmodel.StockViewModel
import com.bistrio.app.order.presentation.viewmodel.StaffOrdersViewModel
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.order.presentation.viewmodel.OrderTrackingViewModel
import com.bistrio.app.order.presentation.viewmodel.OrdersViewModel
import com.bistrio.app.payment.presentation.viewmodel.PaymentViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    single { PendingOrderLink() }
    viewModel { LoginViewModel(get()) }
    viewModel { SplashViewModel(get()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { DashboardViewModel(get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { AppUpdateViewModel(get()) }
    viewModel { ConnectivityViewModel(get()) }
    viewModel { ProductListViewModel(get(), get(), get()) }
    viewModel { params -> ProductFormViewModel(params.getOrNull<String>(), get(), get(), get(), get(), get()) }
    viewModel { CategoryListViewModel(get(), get(), get(), get()) }
    viewModel { MenuViewModel(get()) }
    viewModel { AvailabilityViewModel(get(), get()) }
    viewModel { StaffOrdersViewModel(get(), get()) }
    viewModel { PromotionViewModel(get(), get()) }
    viewModel { StockViewModel(get()) }
    viewModel { CartViewModel(get(), get()) }
    viewModel { OrdersViewModel(get()) }
    viewModel { params -> OrderTrackingViewModel(params.get(), get()) }
    viewModel { params -> PaymentViewModel(params.get(), get(), get(), get(), get(), get()) }
}
