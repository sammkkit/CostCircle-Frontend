package com.samkit.costcircle.di

import com.samkit.costcircle.data.subscription.remote.SubscriptionApi
import com.samkit.costcircle.data.subscription.repository.SubscriptionRepository
import com.samkit.costcircle.ui.subscription.SubscriptionViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val subscriptionModule = module{
    single<SubscriptionApi> {
        SubscriptionApi(get())
    }

    // 2. Repository
    single {
        SubscriptionRepository(get(), get()) // Injects SubscriptionApi and SessionManager
    }

    viewModel { SubscriptionViewModel(get(), get()) }
}