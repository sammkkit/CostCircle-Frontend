package com.samkit.costcircle.core.utils

import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import com.russhwolf.settings.SharedPreferencesSettings
import com.samkit.costcircle.data.auth.session.SessionManager
import org.json.JSONObject
import org.koin.android.ext.koin.androidContext
import org.koin.compose.getKoin
import org.koin.dsl.module

actual val platformModule = module {
    // Same prefs file as before the KMP migration, so existing sessions survive the update.
    single {
        SessionManager(
            SharedPreferencesSettings(androidContext().getSharedPreferences("session", Context.MODE_PRIVATE))
        )
    }
}

@Composable
actual fun rememberToast(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { message -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() } }
}

@Composable
actual fun BannerAd() {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-9133144750680406/9415464121"
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
actual fun rememberGoogleSignIn(): suspend () -> String? {
    val context = LocalContext.current
    return remember(context) { { googleSignIn(context) } }
}

private suspend fun googleSignIn(context: Context): String? = try {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId("1074495736310-cp1o1obftp2d8i0obplq4999o2cmoml9.apps.googleusercontent.com")
        .setAutoSelectEnabled(false)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    val credential = CredentialManager.create(context).getCredential(context, request).credential
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        GoogleIdTokenCredential.createFrom(credential.data).idToken
    } else {
        Log.e("GoogleAuth", "Unexpected credential type")
        null
    }
} catch (e: Exception) {
    Log.e("GoogleAuth", "Sign in failed: ${e.message}", e)
    null
}

@Composable
actual fun rememberBiometricPromptManager(): BiometricPromptManager {
    val activity = LocalContext.current as FragmentActivity
    return remember(activity) {
        BiometricPromptManager { title, description, onResult -> showBiometricPrompt(activity, title, description, onResult) }
    }
}

private fun showBiometricPrompt(
    activity: FragmentActivity,
    title: String,
    description: String,
    onResult: (BiometricPromptManager.BiometricResult) -> Unit
) {
    val manager = BiometricManager.from(activity)
    val authenticators = if (Build.VERSION.SDK_INT >= 30) {
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    } else {
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    }
    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setDescription(description)
        .setAllowedAuthenticators(authenticators)
    // Below API 30 DEVICE_CREDENTIAL can't be combined, so a negative button is required.
    if (Build.VERSION.SDK_INT < 30) promptInfo.setNegativeButtonText("Cancel")

    when (manager.canAuthenticate(authenticators)) {
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
            return onResult(BiometricPromptManager.BiometricResult.HardwareUnavailable)
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
            return onResult(BiometricPromptManager.BiometricResult.FeatureUnavailable)
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
            return onResult(BiometricPromptManager.BiometricResult.AuthenticationNotSet)
        else -> Unit
    }

    BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) =
                onResult(BiometricPromptManager.BiometricResult.AuthenticationError(errString.toString()))

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) =
                onResult(BiometricPromptManager.BiometricResult.AuthenticationSuccess)

            override fun onAuthenticationFailed() =
                onResult(BiometricPromptManager.BiometricResult.AuthenticationFailed)
        }
    ).authenticate(promptInfo.build())
}

/** Razorpay delivers results to the hosting Activity; MainActivity forwards them here. */
var razorpayListener: PaymentResultListener? = null

@Composable
actual fun rememberPaymentManager(): PaymentManager {
    val activity = LocalContext.current as Activity
    val keyId = getKoin().getProperty("RAZORPAY_KEY_ID", "")
    return remember(activity) {
        Checkout.preload(activity.applicationContext)
        PaymentManager { subscriptionId, email, phone ->
            razorpayListener = object : PaymentResultListener {
                override fun onPaymentSuccess(paymentId: String?) =
                    onResult(PaymentManager.PaymentResult.Success(paymentId ?: ""))

                override fun onPaymentError(code: Int, response: String?) {
                    Log.e("PaymentManager", "Error: $code - $response")
                    onResult(PaymentManager.PaymentResult.Error(response ?: "Payment failed"))
                }
            }
            try {
                val options = JSONObject().apply {
                    put("name", "CostCircle Pro")
                    put("description", "Premium Subscription")
                    put("subscription_id", subscriptionId) // subscription_id, not order_id
                    put("currency", "INR")
                    put("theme.color", "#667eea")
                    put("retry", JSONObject().put("enabled", true).put("max_count", 4))
                    put("prefill", JSONObject().apply {
                        put("email", email)
                        if (!phone.isNullOrEmpty()) put("contact", phone)
                    })
                }
                Checkout().apply { setKeyID(keyId) }.open(activity, options)
            } catch (e: Exception) {
                Log.e("PaymentManager", "Error starting payment", e)
                onResult(PaymentManager.PaymentResult.Error("Failed to open payment: ${e.message}"))
            }
        }
    }
}
