package com.example.finalapp2.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.util.Log
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.example.finalapp2.R

import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class GoogleAuthUiClient(
    private val context: Context
) {
    private val oneTapClient: SignInClient = Identity.getSignInClient(context)
    private val auth: FirebaseAuth = Firebase.auth

    private val signInRequest = BeginSignInRequest.builder()
        .setGoogleIdTokenRequestOptions(
            BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                .setSupported(true)
                .setServerClientId(context.getString(R.string.default_web_client_id)) // ✅ Correct way
                .setFilterByAuthorizedAccounts(false)
                .build()
        )
        .setAutoSelectEnabled(false) // Optional: can leave it false
        .build()


    fun signIn(
        activity: Activity,
        onIntent: (IntentSender) -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("GOOGLE_SIGN_IN", "Starting Google Sign-In")
        oneTapClient.beginSignIn(signInRequest)
            .addOnSuccessListener(activity) { result ->
                Log.d("GOOGLE_SIGN_IN", "Google Sign-In Intent Ready")
                onIntent(result.pendingIntent.intentSender)
            }
            .addOnFailureListener(activity) { e ->
                Log.e("GOOGLE_SIGN_IN", "Google Sign-In Error: ${e.localizedMessage}")
                onError(e.localizedMessage ?: "Google Sign-In failed")
            }
    }


    fun handleSignInResult(intent: Intent?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (intent == null) {
            onError("Intent is null")
            return
        }

        oneTapClient.getSignInCredentialFromIntent(intent).let { credential ->
            val idToken = credential.googleIdToken
            if (idToken != null) {
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(firebaseCredential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onSuccess()
                        } else {
                            onError(task.exception?.message ?: "Unknown error")
                        }
                    }
            } else {
                onError("No ID token found")
            }
        }
    }
}
