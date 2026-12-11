package com.bistrio.app.di

import com.bistrio.app.auth.domain.usecase.GetStartDestinationUseCase
import com.bistrio.app.auth.domain.usecase.RegisterCustomerUseCase
import com.bistrio.app.auth.domain.usecase.SignInUseCase
import com.bistrio.app.auth.domain.usecase.SignOutUseCase
import com.bistrio.app.push.domain.usecase.RegisterPushUseCase
import com.bistrio.app.push.domain.usecase.UnregisterPushUseCase
import com.bistrio.app.config.domain.usecase.CheckAppUpdateUseCase
import com.bistrio.app.core.domain.usecase.ObserveConnectivityUseCase
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.usecase.DeleteCategoryUseCase
import com.bistrio.app.menu.domain.usecase.GetProductUseCase
import com.bistrio.app.menu.domain.usecase.ObserveCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.DecrementStockUseCase
import com.bistrio.app.menu.domain.usecase.ObserveMenuUseCase
import com.bistrio.app.menu.domain.usecase.ObserveAllProductsUseCase
import com.bistrio.app.menu.domain.usecase.RemoveProductPromotionUseCase
import com.bistrio.app.menu.domain.usecase.ReorderCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.SaveCategoryUseCase
import com.bistrio.app.core.domain.image.PrepareImageUseCase
import com.bistrio.app.menu.domain.usecase.SaveProductUseCase
import com.bistrio.app.menu.domain.usecase.UploadProductImageUseCase
import com.bistrio.app.menu.domain.usecase.SetProductActiveUseCase
import com.bistrio.app.menu.domain.usecase.SetProductAvailableUseCase
import com.bistrio.app.menu.domain.usecase.SetProductPromotionUseCase
import com.bistrio.app.menu.domain.usecase.SetProductStockUseCase
import com.bistrio.app.menu.domain.usecase.ValidateProductUseCase
import com.bistrio.app.order.domain.usecase.AdvanceOrderStatusUseCase
import com.bistrio.app.order.domain.usecase.ObserveActiveOrdersUseCase
import com.bistrio.app.order.domain.usecase.ObserveTodaySummaryUseCase
import com.bistrio.app.order.domain.usecase.GetOrderUseCase
import com.bistrio.app.order.domain.usecase.ObserveMyOrdersUseCase
import com.bistrio.app.order.domain.usecase.ObserveOrderUseCase
import com.bistrio.app.order.domain.usecase.PlaceOrderUseCase
import com.bistrio.app.payment.domain.usecase.AwaitPaymentUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { ObserveActiveOrdersUseCase(get()) }
    factory { ObserveTodaySummaryUseCase(get()) }
    factory { AdvanceOrderStatusUseCase(get()) }
    factory { SignInUseCase(get()) }
    factory { GetStartDestinationUseCase(get()) }
    factory { SignOutUseCase(get(), get()) }
    factory { RegisterPushUseCase(get(), get(), get()) }
    factory { UnregisterPushUseCase(get(), get()) }
    factory { RegisterCustomerUseCase(get()) }
    factory { CheckAppUpdateUseCase(get()) }
    factory { ObserveConnectivityUseCase(get()) }
    factory { RequireOnlineUseCase(get()) }
    factory { ValidateProductUseCase() }
    factory { PlaceOrderUseCase(get(), get()) }
    factory { GetOrderUseCase(get(), get()) }
    factory { AwaitPaymentUseCase(get(), get()) }
    factory { ObserveOrderUseCase(get()) }
    factory { ObserveMyOrdersUseCase(get()) }
    factory { ObserveAllProductsUseCase(get()) }
    factory { GetProductUseCase(get()) }
    factory { SaveProductUseCase(get(), get(), get()) }
    factory { PrepareImageUseCase(get()) }
    factory { UploadProductImageUseCase(get(), get()) }
    factory { SetProductActiveUseCase(get(), get()) }
    factory { SetProductAvailableUseCase(get(), get()) }
    factory { SetProductPromotionUseCase(get(), get()) }
    factory { RemoveProductPromotionUseCase(get(), get()) }
    factory { SetProductStockUseCase(get(), get()) }
    factory { DecrementStockUseCase(get(), get()) }
    factory { ObserveCategoriesUseCase(get()) }
    factory { ObserveMenuUseCase(get(), get()) }
    factory { SaveCategoryUseCase(get(), get()) }
    factory { DeleteCategoryUseCase(get(), get(), get()) }
    factory { ReorderCategoriesUseCase(get(), get()) }
}
