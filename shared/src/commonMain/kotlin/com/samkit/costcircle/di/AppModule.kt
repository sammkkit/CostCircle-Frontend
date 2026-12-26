package com.samkit.costcircle.di

import com.samkit.costcircle.core.utils.platformModule

val appModules = listOf(
    platformModule,
    authModule,
    networkModule,
    groupsModule,
    subscriptionModule
)
