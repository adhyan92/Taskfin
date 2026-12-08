package com.example.taskfin.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.TaskEntity
import com.example.taskfin.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskViewModel(private val taskRepository: TaskRepository) : ViewModel() {

    val allTasks: LiveData<List<TaskEntity>> = taskRepository.getAllTasks().asLiveData()

    fun insertTask(title: String, subject: String, deadline: String) {
        viewModelScope.launch {
            taskRepository.insertTask(
                TaskEntity(
                    title = title,
                    subject = subject,
                    deadline = deadline
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
        }
    }
}
