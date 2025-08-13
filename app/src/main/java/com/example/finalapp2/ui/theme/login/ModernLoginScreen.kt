package com.example.finalapp2.ui.theme.login

import android.app.Activity
import android.util.Log
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.finalapp2.auth.GoogleAuthUiClient
import com.example.finalapp2.auth.isBiometricAvailable
import com.example.finalapp2.auth.showBiometricPrompt
import com.example.finallogin.ui.theme.PinkAccent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay


@Composable
fun ModernLoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToSignup: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val googleClient = remember { GoogleAuthUiClient(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            googleClient.handleSignInResult(
                intent = result.data,
                onSuccess = onLoginSuccess,
                onError = { loginError = it }
            )
        } else {
            loginError = "Google Sign-In canceled"
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "login_background")
    val color1 by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.primary,
        targetValue = MaterialTheme.colorScheme.secondary,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "color1"
    )
    val color2 by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.secondary,
        targetValue = MaterialTheme.colorScheme.tertiary,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "color2"
    )

    val passwordStrength = calculatePasswordStrength(password)
    val (strengthLabel, strengthEmoji) = getPasswordStrengthEmoji(passwordStrength)
    val strengthColor = when (passwordStrength) {
        "Strong" -> MaterialTheme.colorScheme.primary
        "Medium" -> MaterialTheme.colorScheme.tertiary
        "Weak" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(color1, color2))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Welcome Back", style = MaterialTheme.typography.headlineMedium)

                ModernTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        loginError = null
                    },
                    label = "Email",
                    icon = Icons.Default.Email
                )
                emailError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                ModernTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        loginError = null
                    },
                    label = "Password",
                    icon = Icons.Default.Lock,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle Password",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                )
                passwordError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                if (password.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Strength: $strengthLabel", color = strengthColor, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strengthEmoji, fontSize = 16.sp)
                    }
                }

                loginError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
                        val isPasswordValid = password.length >= 6

                        emailError = when {
                            email.isBlank() -> "Email is required"
                            !isEmailValid -> "Enter a valid email"
                            else -> null
                        }

                        passwordError = when {
                            password.isBlank() -> "Password is required"
                            !isPasswordValid -> "Password must be at least 6 characters"
                            else -> null
                        }

                        if (emailError == null && passwordError == null) {
                            isLoading = true
                            val auth = FirebaseAuth.getInstance()
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful && auth.currentUser?.isEmailVerified == true) {
                                        onLoginSuccess()
                                    } else {
                                        loginError = "Please verify your email before logging in"
                                        auth.signOut()
                                    }
                                }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Login", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                if (!isLoading && activity != null && isBiometricAvailable(context)) {
                    ElevatedButton(
                        onClick = {
                            showBiometricPrompt(
                                activity = activity,
                                onSuccess = { onLoginSuccess() },
                                onError = { loginError = it }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = "Fingerprint")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Login with Fingerprint", color = MaterialTheme.colorScheme.onSecondary)
                    }
                }

                // 🔐 Google Sign-In Button
                // 🔐 Google Sign-In Button
                Button(
                    onClick = {
                        Log.d("GOOGLE_SIGN_IN", "Google Sign-In button clicked")

                        if (activity != null) {
                            googleClient.signIn(
                                activity = activity,
                                onIntent = { intentSender ->
                                    Log.d("GOOGLE_SIGN_IN", "Launching Google Sign-In Intent")
                                    launcher.launch(IntentSenderRequest.Builder(intentSender).build())
                                },
                                onError = { error ->
                                    Log.e("GOOGLE_SIGN_IN", "Error during sign-in: $error")
                                    loginError = error
                                }
                            )
                        } else {
                            Log.e("GOOGLE_SIGN_IN", "Activity is null")
                            loginError = "Unable to sign in: Activity is null"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign in with Google")
                }

                ClickableText(
                    text = AnnotatedString("Don't have an account? Sign Up"),
                    onClick = { onNavigateToSignup() },
                    style = TextStyle(
                        color = PinkAccent,
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

// 🧠 Function to detect password strength
fun calculatePasswordStrength(password: String): String {
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }

    return when {
        password.length >= 10 && hasUpper && hasLower && hasDigit && hasSymbol -> "Strong"
        password.length >= 6 && (hasUpper || hasDigit || hasSymbol) -> "Medium"
        password.isNotBlank() -> "Weak"
        else -> ""
    }
}

// 🟩 Emoji + label
fun getPasswordStrengthEmoji(strength: String): Pair<String, String> {
    return when (strength) {
        "Strong" -> "Strong 💪" to "💚"
        "Medium" -> "Medium 🤔" to "🟡"
        "Weak" -> "Weak 😟" to "🔴"
        else -> "" to ""
    }
}

@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    )
}
