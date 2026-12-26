package com.samkit.costcircle.di

import com.samkit.costcircle.data.common.remote.createHttpClient
import org.koin.dsl.module

val networkModule = module {
    single { createHttpClient(get()) }
}
