package com.example.finallogin.taskManager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finallogin.navigation.Screen
import com.example.finallogin.ui.common.AppBottomNavigationBar
import coil.compose.AsyncImage
import coil.request.ImageRequest


// Your app-specific imports:
import com.example.finalapp2.ui.theme.task.TaskViewModel
import com.example.finalapp2.ui.theme.voice.TTSManager
import com.example.finalapp2.ui.theme.voice.createVoiceInputIntent
import com.example.finalapp2.ui.theme.voice.rememberVoiceInputLauncher
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random


@Composable
fun DailyTasksScreen(
    navController: NavController,
    taskViewModel: TaskViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val ttsManager = remember { TTSManager(context) }

    var showDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val tasks by taskViewModel.tasks.collectAsState()

    val filteredTasks = tasks.filter {
        it.title.contains(searchQuery, ignoreCase = true)
    }

    // ✅ Voice input launcher using your correct setup
    val voiceLauncher = rememberVoiceInputLauncher { spokenText ->
        val newTask = Task(
            id = Random.nextInt(),
            title = spokenText,
            dueDate = "Today",
            category = "Voice"
        )
        taskViewModel.addTask(newTask)
        ttsManager.speak("Task added: $spokenText")
    }

    Scaffold(
        topBar = { Header(onSearch = { searchQuery = it }) },
        bottomBar = {
            AppBottomNavigationBar(
                navController = navController,
                selectedRoute = Screen.Tasks.route
            )
        },
        floatingActionButton = {
            Row(modifier = Modifier.padding(end = 16.dp)) {
                FloatingActionButton(
                    onClick = {
                        val intent = createVoiceInputIntent()
                        voiceLauncher.launch(intent)
                    },
                    modifier = Modifier.padding(end = 12.dp),
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Task")
                }

                FloatingActionButton(
                    onClick = {
                        val summary = tasks.joinToString(separator = ". ") { it.title }
                        if (summary.isNotBlank()) {
                            ttsManager.speak("You have ${tasks.size} tasks. $summary")
                        } else {
                            ttsManager.speak("You have no pending tasks.")
                        }
                    },
                    modifier = Modifier.padding(end = 12.dp),
                    containerColor = MaterialTheme.colorScheme.tertiary
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak Tasks")
                }

                FloatingActionButton(
                    onClick = { showDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredTasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onToggle = { taskViewModel.toggleTaskCompletion(task.id) },
                    onDelete = { taskViewModel.deleteTask(task.id) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        if (showDialog) {
            AddTaskDialog(
                onDismiss = { showDialog = false },
                onAddTask = { task -> taskViewModel.addTask(task) }
            )
        }
    }
}


@Composable
fun Header(onSearch: (String) -> Unit) {
    var text by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Daily Tasks",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Track your goals and tasks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = text,
                onValueChange = {
                    text = it
                    onSearch(it)
                },
                placeholder = { Text("Search tasks...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun TaskList(
    tasks: List<Task>,
    onToggleComplete: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(tasks, key = { it.id }) { task ->
            TaskItem(
                task = task,
                onToggle = { onToggleComplete(task.id) },
                onDelete = { onDelete(task.id) }
            )
        }
    }
}
@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ✅ Checkbox
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // ✅ Title and Time
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = task.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = task.dueDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            // ✅ Optional image
            if (!task.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(task.imageUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Task Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            // ✅ Delete button
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = MaterialTheme.colorScheme.error
                )
            }

            // ✅ Category dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(TaskCategory.from(task.category)?.color ?: Color.Gray, CircleShape)
            )
        }
    }
}


@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onAddTask: (Task) -> Unit) {
    val context = LocalContext.current
    val defaultTime = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()) }

    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(defaultTime) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Add New Task", style = MaterialTheme.typography.headlineSmall)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") })
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") })

                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Image, contentDescription = "Pick Image")
                    Spacer(Modifier.width(8.dp))
                    Text("Choose Image")
                }

                if (imageUri != null) {
                    Text("Image selected: ${imageUri.toString().take(30)}...", style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val newTask = Task(
                                    id = Random.nextInt(),
                                    title = title,
                                    dueDate = time,
                                    category = "Personal",
                                    imageUri = imageUri?.toString()
                                )
                                onAddTask(newTask)
                                onDismiss()
                            }
                        }
                    ) {
                        Text("Add Task")
                    }
                }
            }
        }
    }
}

