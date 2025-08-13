package com.example.finallogin.taskManager

import android.net.Uri
import androidx.compose.ui.graphics.Color

data class Task(
    val id: Int,
    val title: String,
    val dueDate: String,
    val category: String,
    val imageUri: String? = null,  // <-- NEW FIELD
    val isCompleted: Boolean = false
)


enum class TaskCategory(val color: Color) {
    Work(Color(0xFF42A5F5)),
    Personal(Color(0xFF66BB6A)),
    Health(Color(0xFFFF7043));

    companion object {
        fun from(name: String): TaskCategory? =
            values().firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
