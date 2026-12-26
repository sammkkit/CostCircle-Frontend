package com.samkit.costcircle

import androidx.compose.ui.window.ComposeUIViewController
import com.samkit.costcircle.di.appModules
import com.samkit.costcircle.ui.App
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin { modules(appModules) }
}

fun MainViewController() = ComposeUIViewController { App() }
