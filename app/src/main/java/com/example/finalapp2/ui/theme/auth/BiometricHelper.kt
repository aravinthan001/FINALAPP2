package com.example.finalapp2.auth

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

private const val TAG = "BiometricHelper"

/**
 * Checks whether biometric or device credential authentication is available.
 */
fun isBiometricAvailable(context: Context): Boolean {
    val biometricManager = BiometricManager.from(context)
    val result = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )

    Log.d(TAG, "Biometric availability result: $result")

    return result == BiometricManager.BIOMETRIC_SUCCESS
}

/**
 * Shows the biometric prompt with fallback to device credential (PIN/Pattern/Password).
 *
 * @param activity The FragmentActivity context
 * @param title The title shown in the biometric dialog
 * @param subtitle The subtitle shown in the biometric dialog
 * @param onSuccess Callback on success
 * @param onError Callback on failure or cancel with error message
 */
fun showBiometricPrompt(
    activity: FragmentActivity,
    title: String = "Biometric Login",
    subtitle: String = "Use your fingerprint or device credentials",
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val executor = ContextCompat.getMainExecutor(activity)

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        .build()

    val biometricPrompt = BiometricPrompt(activity, executor,
        object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Log.d(TAG, "Authentication succeeded")
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Log.e(TAG, "Authentication error [$errorCode]: $errString")
                onError(errString.toString())
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Log.w(TAG, "Authentication failed (not recognized)")
                onError("Fingerprint not recognized. Try again.")
            }
        })

    Log.d(TAG, "Launching biometric prompt...")
    biometricPrompt.authenticate(promptInfo)
}
