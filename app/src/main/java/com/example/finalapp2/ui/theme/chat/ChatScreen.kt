package com.example.finalapp2.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.finalapp2.network.ChatApiService
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ChatScreen() {
    val context = LocalContext.current
    val activity = context as? Activity

    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var isChatOpen by remember { mutableStateOf(false) }
    var userInput by remember { mutableStateOf("") }
    var offset by remember { mutableStateOf(Offset(100f, 600f)) }
    var chatHistory by remember { mutableStateOf(listOf<Pair<String, String>>()) }

    val scrollState = rememberScrollState()

    // Auto-scroll when chat updates
    LaunchedEffect(chatHistory.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // Voice input launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (!spokenText.isNullOrBlank()) {
                userInput = spokenText
            }
        } else {
            Toast.makeText(context, "Voice input cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount -> offset += dragAmount }
                }
                .zIndex(3f)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                // Floating Chat Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(6.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable { isChatOpen = !isChatOpen },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Chatbot",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Chat Window
                if (isChatOpen) {
                    Card(
                        modifier = Modifier
                            .width(320.dp)
                            .imePadding()
                            .zIndex(4f),
                        shape = MaterialTheme.shapes.medium,
                        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .heightIn(min = 300.dp, max = 450.dp), // prevent shrinking
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🧠 Ask about diet & nutrition", style = MaterialTheme.typography.titleMedium)

                            // Chat history
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(scrollState)
                                    .padding(vertical = 8.dp)
                            ) {
                                chatHistory.forEach { (user, bot) ->
                                    Text("🙋‍♂️ You: $user", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("🤖 Bot: $bot", style = MaterialTheme.typography.bodyMedium)
                                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                                }
                            }

                            // Input + Mic
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = userInput,
                                    onValueChange = { userInput = it },
                                    label = { Text("Your question") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now")
                                    }
                                    speechLauncher.launch(intent)
                                }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Mic")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    if (userInput.isNotBlank()) {
                                        val message = userInput
                                        scope.launch {
                                            val reply = ChatApiService.sendMessage(message)
                                            chatHistory = chatHistory + (message to reply)
                                            userInput = ""
                                        }
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Send")
                            }
                        }
                    }
                }
            }
        }
    }
}
