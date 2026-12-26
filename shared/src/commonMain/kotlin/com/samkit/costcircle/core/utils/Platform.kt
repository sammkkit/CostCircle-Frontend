package com.samkit.costcircle.core.utils

import androidx.compose.runtime.Composable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.core.module.Module

/** Platform bindings (SessionManager storage etc.). */
expect val platformModule: Module

/** Short user-facing message (Toast on Android). */
@Composable
expect fun rememberToast(): (String) -> Unit

@Composable
expect fun BannerAd()

/** Launches Google sign-in and returns the ID token, or null if cancelled/failed. */
@Composable
expect fun rememberGoogleSignIn(): suspend () -> String?

@Composable
expect fun rememberBiometricPromptManager(): BiometricPromptManager

@Composable
expect fun rememberPaymentManager(): PaymentManager

class BiometricPromptManager(
    private val prompt: (title: String, description: String, onResult: (BiometricResult) -> Unit) -> Unit
) {
    private val resultChannel = Channel<BiometricResult>()
    val promptResults = resultChannel.receiveAsFlow()

    fun showBiometricPrompt(
        title: String = "App Lock",
        description: String = "Confirm your identity to proceed"
    ) = prompt(title, description) { resultChannel.trySend(it) }

    sealed interface BiometricResult {
        data object HardwareUnavailable : BiometricResult
        data object FeatureUnavailable : BiometricResult
        data object AuthenticationNotSet : BiometricResult
        data object AuthenticationSuccess : BiometricResult
        data object AuthenticationFailed : BiometricResult
        data class AuthenticationError(val error: String) : BiometricResult
    }
}

class PaymentManager(
    private val open: PaymentManager.(subscriptionId: String, email: String, phone: String?) -> Unit
) {
    private val _paymentResult = Channel<PaymentResult>(Channel.BUFFERED)
    val paymentResult = _paymentResult.receiveAsFlow()

    fun startSubscriptionPayment(subscriptionId: String, email: String, phone: String? = null) =
        open(subscriptionId, email, phone)

    fun onResult(result: PaymentResult) {
        _paymentResult.trySend(result)
    }

    sealed interface PaymentResult {
        data class Success(val paymentId: String) : PaymentResult
        data class Error(val message: String) : PaymentResult
    }
}
