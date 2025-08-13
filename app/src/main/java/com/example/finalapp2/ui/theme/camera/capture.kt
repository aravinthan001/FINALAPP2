package com.example.loginui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.finallogin.navigation.Screen
import com.example.finallogin.permissions.RequestCameraPermission
import com.example.finallogin.ui.common.AppBottomNavigationBar
import com.example.finallogin.ui.common.FloatingOrbsBackground
import java.io.File

@Composable
fun AnimatedCaptureScreen(navController: NavController) {
    val context = LocalContext.current
    val imageUris = remember { mutableStateListOf<Uri>() }
    val cameraImageUri = remember { mutableStateOf<Uri?>(null) }
    var hasCameraPermission by remember { mutableStateOf(false) }

    RequestCameraPermission {
        hasCameraPermission = true
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            cameraImageUri.value?.let {
                imageUris.add(it)
                Toast.makeText(context, "Photo captured successfully", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUris.add(it)
            Toast.makeText(context, "Selected: ${it.lastPathSegment}", Toast.LENGTH_SHORT).show()
        }
    }

    val docsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            Toast.makeText(context, "Opened: ${it.lastPathSegment}", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                navController = navController,
                selectedRoute = Screen.Capture.route,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            FloatingOrbsBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp)
            ) {
                CaptureHeader()

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    item {
                        QuickActionsSection(
                            onCameraClick = {
                                if (hasCameraPermission) {
                                    val photoFile = File.createTempFile("IMG_", ".jpg", context.cacheDir)
                                        .apply { createNewFile() }

                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.provider",
                                        photoFile
                                    )

                                    cameraImageUri.value = uri
                                    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                                        putExtra(MediaStore.EXTRA_OUTPUT, uri)
                                        addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                                    }
                                    cameraLauncher.launch(intent)
                                } else {
                                    Toast.makeText(context, "Camera permission not granted", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onGalleryClick = { galleryLauncher.launch("image/*") },
                            onDocsClick = { docsLauncher.launch(arrayOf("*/*")) }
                        )
                    }

                    item { AISection() }
                    item { RecentCapturesSection(imageUris) }
                }
            }
        }
    }
}

@Composable
fun CaptureHeader() {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Capture",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = {
            Toast.makeText(context, "Settings clicked", Toast.LENGTH_SHORT).show()
        }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More Options",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDocsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EnhancedQuickActionCard(
            title = "Camera",
            icon = Icons.Default.Camera,
            onClick = onCameraClick,
            modifier = Modifier.weight(1f).aspectRatio(1f)
        )
        EnhancedQuickActionCard(
            title = "Gallery",
            icon = Icons.Default.Image,
            onClick = onGalleryClick,
            modifier = Modifier.weight(1f).aspectRatio(1f)
        )
        EnhancedQuickActionCard(
            title = "Docs",
            icon = Icons.Default.DocumentScanner,
            onClick = onDocsClick,
            modifier = Modifier.weight(1f).aspectRatio(1f)
        )
    }
}

@Composable
fun EnhancedQuickActionCard(title: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AISection() {
    Column {
        Text(
            text = "AI Features",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Smart Crop", color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(
                    progress = 0.65f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun RecentCapturesSection(imageUris: MutableList<Uri>) {
    Column {
        Text(
            text = "Recent Captures",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            imageUris.takeLast(5).forEach { uri ->
                Box(modifier = Modifier.size(60.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Captured Image",
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    IconButton(
                        onClick = { imageUris.remove(uri) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(50)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

