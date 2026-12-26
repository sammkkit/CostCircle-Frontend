package com.samkit.costcircle.di

import com.samkit.costcircle.data.auth.remote.AuthApiService
import com.samkit.costcircle.data.auth.repository.AuthRepository
import com.samkit.costcircle.ui.screens.auth.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {

    single<AuthApiService> {
        AuthApiService(get())
    }

    single {
        AuthRepository(
            api = get(),
            sessionManager = get()
        )
    }

    viewModel {
        LoginViewModel(
            authRepository = get(),
            sessionManager = get()
        )
    }
}
