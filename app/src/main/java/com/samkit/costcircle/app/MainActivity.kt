package com.samkit.costcircle.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.messaging.FirebaseMessaging
import com.razorpay.PaymentResultListener
import com.samkit.costcircle.core.utils.razorpayListener
import com.samkit.costcircle.data.auth.session.SessionManager
import com.samkit.costcircle.data.group.repository.GroupRepository
import com.samkit.costcircle.ui.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity(), PaymentResultListener {

    // Razorpay calls back on the hosting Activity; forward to the shared PaymentManager.
    override fun onPaymentSuccess(p0: String?) {
        razorpayListener?.onPaymentSuccess(p0)
    }

    override fun onPaymentError(p0: Int, p1: String?) {
        razorpayListener?.onPaymentError(p0, p1)
    }

    private val sessionManager: SessionManager by inject()
    private val repository: GroupRepository by inject()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("FCM", "Notification permission granted")
            syncFcmToken()
        } else {
            Log.w("FCM", "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askNotificationPermission()
        setContent { App() }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            syncFcmToken()
        }
    }

    private fun syncFcmToken() {
        if (sessionManager.getToken() != null) {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }
                val token = task.result
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repository.updateFcmToken(token)
                        Log.d("FCM", "Token synced with backend")
                    } catch (e: Exception) {
                        Log.e("FCM", "Failed to sync token", e)
                    }
                }
            }
        }
    }
}
