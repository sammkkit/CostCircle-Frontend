package com.samkit.costcircle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.samkit.costcircle.core.utils.BiometricPromptManager
import com.samkit.costcircle.core.utils.rememberBiometricPromptManager
import com.samkit.costcircle.data.auth.session.SessionManager
import com.samkit.costcircle.ui.navigation.AppNavHost
import com.samkit.costcircle.ui.theme.CostCircleTheme
import org.koin.compose.koinInject

/** Shared root: app-lock gate + navigation. Hosted by MainActivity and MainViewController. */
@Composable
fun App() {
    CostCircleTheme {
        val sessionManager: SessionManager = koinInject()
        val biometricManager = rememberBiometricPromptManager()
        val isLockEnabled = remember { sessionManager.isBiometricEnabled() }
        var isUnlocked by remember { mutableStateOf(!isLockEnabled) }

        LaunchedEffect(Unit) {
            if (isLockEnabled) {
                biometricManager.showBiometricPrompt(
                    title = "Unlock CostCircle",
                    description = "Verify your identity to access your expenses"
                )
                biometricManager.promptResults.collect { result ->
                    if (result is BiometricPromptManager.BiometricResult.AuthenticationSuccess) {
                        isUnlocked = true
                    }
                }
            }
        }

        if (isUnlocked) {
            AppNavHost()
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }
    }
}
