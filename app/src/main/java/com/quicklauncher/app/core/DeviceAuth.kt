package com.quicklauncher.app.core

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Asks for fingerprint, face or the screen lock (PIN, pattern, password) before something
 * private is shown. Uses Android's own prompt, so Vega never sees the PIN or the fingerprint.
 */
object DeviceAuth {
    fun isDeviceSecure(context: Context): Boolean =
        context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true

    fun Context.findActivity(): Activity? {
        var c: Context? = this
        while (c is ContextWrapper) {
            if (c is Activity) return c
            c = c.baseContext
        }
        return null
    }

    /** Runs [onSuccess] after the user proves it's them. With no screen lock set, it just runs. */
    fun authenticate(context: Context, title: String, subtitle: String, onSuccess: () -> Unit) {
        val activity = context.findActivity()
        if (activity == null || !isDeviceSecure(context)) {
            onSuccess()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val builder = BiometricPrompt.Builder(activity).setTitle(title).setSubtitle(subtitle)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) = onSuccess()
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        Toast.makeText(activity, errString ?: "Couldn't confirm it's you", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            runCatching {
                builder.build().authenticate(CancellationSignal(), activity.mainExecutor, callback)
            }.onFailure { Toast.makeText(activity, "Couldn't open the lock prompt", Toast.LENGTH_SHORT).show() }
            return
        }
        // Android 8–9: the screen-lock confirmation screen
        val km = activity.getSystemService(KeyguardManager::class.java)
        @Suppress("DEPRECATION")
        val intent = km?.createConfirmDeviceCredentialIntent(title, subtitle)
        val host = activity as? ComponentActivity
        if (intent == null || host == null) {
            onSuccess()
            return
        }
        val holder = arrayOfNulls<androidx.activity.result.ActivityResultLauncher<android.content.Intent>>(1)
        val launcher = host.activityResultRegistry.register(
            "vega_device_auth_${System.nanoTime()}",
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            holder[0]?.unregister()
            if (result.resultCode == Activity.RESULT_OK) onSuccess()
        }
        holder[0] = launcher
        launcher.launch(intent)
    }
}
