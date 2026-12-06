package com.bistrio.app.di

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.auth.data.repository.AuthRepositoryImpl
import com.bistrio.app.auth.data.repository.CustomerRepositoryImpl
import com.bistrio.app.auth.data.repository.SessionRepositoryImpl
import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.repository.CustomerRepository
import com.bistrio.app.auth.domain.repository.SessionRepository
import com.bistrio.app.config.data.datasource.remote.RemoteConfigDataSource
import com.bistrio.app.config.data.repository.AppConfigRepositoryImpl
import com.bistrio.app.config.domain.repository.AppConfigRepository
import com.bistrio.app.core.data.audit.AuditStamper
import com.bistrio.app.core.data.connectivity.DefaultConnectivityObserver
import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.menu.data.datasource.remote.CategoryRemoteDataSource
import com.bistrio.app.menu.data.datasource.remote.MenuRemoteDataSource
import com.bistrio.app.menu.data.repository.CategoryRepositoryImpl
import com.bistrio.app.menu.data.repository.MenuRepositoryImpl
import com.bistrio.app.menu.domain.repository.CategoryRepository
import com.bistrio.app.menu.domain.repository.MenuRepository
import com.bistrio.app.order.data.datasource.remote.OrderRemoteDataSource
import com.bistrio.app.order.data.repository.OrderRepositoryImpl
import com.bistrio.app.order.domain.repository.OrderRepository
import com.bistrio.app.core.data.image.PlatformImageProcessor
import com.bistrio.app.core.domain.image.ImageProcessor
import com.bistrio.app.menu.data.repository.ProductImageRepositoryImpl
import com.bistrio.app.menu.domain.repository.ProductImageRepository
import com.bistrio.app.payment.data.export.PlatformQrExporter
import com.bistrio.app.push.data.datasource.PushTokenRemoteDataSource
import com.bistrio.app.push.data.repository.PushTokenRepositoryImpl
import com.bistrio.app.push.domain.repository.PushTokenRepository
import com.bistrio.app.push.domain.service.PushService
import com.bistrio.app.push.domain.service.createPushService
import com.bistrio.app.payment.data.gateway.CloudFunctionsPaymentGateway
import com.bistrio.app.payment.domain.export.QrExporter
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import org.koin.dsl.module

val dataModule = module {
    single { AuthRemoteDataSource() }
    single { AuditStamper(currentUserId = { get<AuthRemoteDataSource>().currentUid() }) }
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<CustomerRepository> { CustomerRepositoryImpl(get(), get()) }
    single { RemoteConfigDataSource() }
    single<AppConfigRepository> { AppConfigRepositoryImpl(get()) }
    single<ConnectivityObserver> { DefaultConnectivityObserver() }
    single { MenuRemoteDataSource() }
    single<MenuRepository> { MenuRepositoryImpl(get(), get()) }
    single { CategoryRemoteDataSource() }
    single<CategoryRepository> { CategoryRepositoryImpl(get(), get()) }
    single { OrderRemoteDataSource() }
    single<OrderRepository> { OrderRepositoryImpl(get(), get(), get()) }
    single<PaymentGateway> { CloudFunctionsPaymentGateway() }
    single<QrExporter> { PlatformQrExporter() }
    single<PushService> { createPushService() }
    single { PushTokenRemoteDataSource() }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get()) }
    single<ImageProcessor> { PlatformImageProcessor() }
    single<ProductImageRepository> { ProductImageRepositoryImpl() }
}
