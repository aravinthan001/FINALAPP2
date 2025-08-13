package com.example.finalapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.example.finallogin.navigation.NavGraph
import com.example.finallogin.ui.theme.AppUnifiedTheme
import com.example.finalapp2.ui.screens.ChatScreen // ✅ Correct import
import androidx.lifecycle.compose.collectAsStateWithLifecycle

//
import com.google.firebase.FirebaseApp
class MainActivity : FragmentActivity() {
    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this) // Initialize Firebase
        setContent {
            AppUnifiedTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Track current route
                    val currentBackStack by navController.currentBackStackEntryFlow
                        .collectAsStateWithLifecycle(initialValue = null)

                    val currentRoute = currentBackStack?.destination?.route

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Main Navigation Graph
                        NavGraph(navController = navController)

                        // Floating Chatbot visible on all pages except login/signup/settings
                        if (currentRoute != "login" &&
                            currentRoute != "signup" &&
                            currentRoute != "settings"
                        ) {
                            ChatScreen()
                        }
                    }
                }
            }
        }
    }
}
