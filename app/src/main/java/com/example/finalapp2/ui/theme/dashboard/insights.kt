package com.example.loginui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finallogin.navigation.Screen
import com.example.finallogin.ui.common.AppBottomNavigationBar
import com.example.finallogin.ui.common.FloatingOrbsBackground
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalapp2.ui.theme.task.TaskViewModel


@Composable
fun AIInsightsScreen(
    navController: NavController,
    taskViewModel: TaskViewModel = viewModel()  // ✅ Use shared ViewModel
) {
    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                navController = navController,
                selectedRoute = Screen.Insights.route
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            FloatingOrbsBackground()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item { HeaderSection() }
                item { WeeklyStatsSection(taskViewModel) } // ✅ Pass ViewModel here
                item { PersonalizedInsightsSection() }
                item { GenerateInsightsSection() }
                item { DetailedInsightsSection() }
                item { TrendsSection() }
                item { RecommendationsSection() }
            }
        }
    }
}


@Composable
fun HeaderSection() {
    Column(
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        Text(
            text = "AI Insights",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Week of Jun 22 - Jun 28",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun WeeklyStatsSection(taskViewModel: TaskViewModel) {
    val tasks = taskViewModel.tasks.collectAsState().value
    val total = tasks.size
    val completed = tasks.count { it.isCompleted }
    val completionRate = if (total == 0) 0 else (completed * 100) / total

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WeeklyStatCard(
            title = "Completion Rate",
            value = "$completionRate%",
            icon = Icons.Default.RadioButtonChecked,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        WeeklyStatCard(
            title = "Tasks Completed",
            value = "$completed",
            icon = Icons.Default.BarChart,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
        WeeklyStatCard(
            title = "Avg. Time",
            value = "23m", // Replace with dynamic if available
            icon = Icons.Default.AccessTime,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
    }
}


@Composable
fun WeeklyStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = value,
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun PersonalizedInsightsSection() {
    Text(
        text = "Personalized Insights",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    // TODO: Add personalized insights list/cards
}

@Composable
fun GenerateInsightsSection() {
    Button(
        onClick = {
            // TODO: Generate insights logic here
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Generate Insights",
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun DetailedInsightsSection() {
    Text(
        text = "Detailed Insights",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    // TODO: Add bar chart, pie chart, etc.
}

@Composable
fun TrendsSection() {
    Text(
        text = "Trends",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    // TODO: Add trend graphs or animated cards
}

@Composable
fun RecommendationsSection() {
    Text(
        text = "Recommendations",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    // TODO: Add recommendation cards
}
