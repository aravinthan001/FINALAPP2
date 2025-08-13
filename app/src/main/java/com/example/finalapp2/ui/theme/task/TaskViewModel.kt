package com.example.finalapp2.ui.theme.task

import androidx.lifecycle.ViewModel
import com.example.finallogin.taskManager.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TaskViewModel : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(listOf())
    val tasks: StateFlow<List<Task>> = _tasks

    fun addTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    fun toggleTaskCompletion(taskId: Int) {
        _tasks.value = _tasks.value.map {
            if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
        }
    }

    fun getCompletedPercentage(): Float {
        val total = _tasks.value.size
        if (total == 0) return 0f
        val completed = _tasks.value.count { it.isCompleted }
        return completed.toFloat() / total
    }

    // ✅ ADD THIS FUNCTION TO ENABLE DELETION
    fun deleteTask(taskId: Int) {
        _tasks.value = _tasks.value.filterNot { it.id == taskId }
    }
}