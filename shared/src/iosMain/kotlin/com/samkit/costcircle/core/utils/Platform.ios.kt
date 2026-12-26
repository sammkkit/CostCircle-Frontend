package com.samkit.costcircle.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.russhwolf.settings.NSUserDefaultsSettings
import com.samkit.costcircle.data.auth.session.SessionManager
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual val platformModule = module {
    // ponytail: JWT lives in NSUserDefaults (parity with Android prefs); move to Keychain if that matters.
    single { SessionManager(NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)) }
}

// ponytail: iOS has no toast; messages go to the console. Swap for a snackbar host if needed.
@Composable
actual fun rememberToast(): (String) -> Unit = remember { { println("CostCircle: $it") } }

// ponytail: no AdMob on iOS yet (needs the Google Mobile Ads pod).
@Composable
actual fun BannerAd() = Unit

// ponytail: Google sign-in on iOS needs the GoogleSignIn SDK + an iOS OAuth client id; returns null for now.
@Composable
actual fun rememberGoogleSignIn(): suspend () -> String? = remember { { null } }

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberBiometricPromptManager(): BiometricPromptManager = remember {
    BiometricPromptManager { _, description, onResult ->
        val context = LAContext()
        if (!context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, null)) {
            onResult(BiometricPromptManager.BiometricResult.AuthenticationNotSet)
            return@BiometricPromptManager
        }
        context.evaluatePolicy(LAPolicyDeviceOwnerAuthentication, description) { success, error ->
            dispatch_async(dispatch_get_main_queue()) {
                onResult(
                    if (success) BiometricPromptManager.BiometricResult.AuthenticationSuccess
                    else BiometricPromptManager.BiometricResult.AuthenticationError(error?.localizedDescription ?: "Failed")
                )
            }
        }
    }
}

// ponytail: Razorpay iOS SDK not wired; subscriptions are feature-flagged off anyway.
@Composable
actual fun rememberPaymentManager(): PaymentManager = remember {
    PaymentManager { _, _, _ -> onResult(PaymentManager.PaymentResult.Error("Payments aren't available on iOS yet")) }
}
