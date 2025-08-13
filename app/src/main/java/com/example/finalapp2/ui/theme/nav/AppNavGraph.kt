package com.example.finallogin.navigation

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.activitydashboard.ActivityScreen
import com.example.finalapp2.ui.theme.login.ModernLoginScreen
import com.example.finallogin.ModernSignupScreen
import com.example.finallogin.SettingsScreen
import com.example.finallogin.taskManager.DailyTasksScreen
import com.example.finalapp2.ui.theme.task.TaskViewModel
import com.example.loginui.AIInsightsScreen
import com.example.loginui.AnimatedCaptureScreen
import androidx.lifecycle.viewmodel.compose.viewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Login : Screen("login", "Login", Icons.Default.Lock)
    object Signup : Screen("signup", "Signup", Icons.Default.PersonAdd)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.ListAlt)
    object Activity : Screen("activity", "Activity", Icons.Default.Timeline)
    object Capture : Screen("capture", "Capture", Icons.Default.CameraAlt)
    object Insights : Screen("insights", "Insights", Icons.Default.BarChart)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavGraph(navController: NavHostController) {

    val taskViewModel: TaskViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // ✅ Login screen using FirebaseAuth
        composable(Screen.Login.route) {
            ModernLoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Activity.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                }
            )
        }

        // ✅ Signup screen using FirebaseAuth
        composable(Screen.Signup.route) {
            ModernSignupScreen(
                onSignupSuccess = {
                    navController.popBackStack() // Go back to Login after successful signup
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Tasks.route) {
            DailyTasksScreen(navController = navController, taskViewModel = taskViewModel)
        }

        composable(Screen.Activity.route) {
            ActivityScreen(navController = navController, taskViewModel = taskViewModel)
        }

        composable(Screen.Capture.route) {
            AnimatedCaptureScreen(navController = navController)
        }

        composable(Screen.Insights.route) {
            AIInsightsScreen(navController = navController, taskViewModel = taskViewModel)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
