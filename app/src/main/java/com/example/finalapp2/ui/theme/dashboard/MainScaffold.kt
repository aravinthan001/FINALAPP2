package com.example.finallogin.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.finallogin.navigation.NavGraph
import com.example.finallogin.navigation.Screen
import kotlin.math.roundToInt

@Composable
fun MainScaffold(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(modifier = Modifier.fillMaxSize()) {
        NavGraph(navController = navController)

        if (
            currentRoute != Screen.Login.route &&
            currentRoute != Screen.Signup.route &&
            currentRoute != Screen.Settings.route
        ) {
            DraggableChatbotFloatingButton()
        }
    }
}

@Composable
fun DraggableChatbotFloatingButton() {
    var offset by remember { mutableStateOf(Offset(300f, 1200f)) }
    var isOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Floating icon
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .size(56.dp)
                .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offset += dragAmount
                    }
                }
                .clickable { isOpen = !isOpen },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Chat, contentDescription = "Chatbot", tint = MaterialTheme.colorScheme.onPrimary)
        }

        if (isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.BottomCenter // ✅ align is used *inside* Box like this
            ) {
                ChatPopup(onClose = { isOpen = false })
            }
        }
    }
}

@Composable
fun ChatPopup(onClose: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(16.dp),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🥗 Nutrition Chatbot", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Ask about diet, nutrition, or healthy eating.")
        }
    }
}
