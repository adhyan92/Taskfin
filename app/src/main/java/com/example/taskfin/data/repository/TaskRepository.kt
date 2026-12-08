package com.example.taskfin.data.repository

import com.example.taskfin.data.local.TaskDao
import com.example.taskfin.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository private constructor(
    private val taskDao: TaskDao
) {

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    companion object {
        @Volatile
        private var INSTANCE: TaskRepository? = null

        fun getInstance(taskDao: TaskDao): TaskRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = TaskRepository(taskDao)
                INSTANCE = instance
                instance
            }
        }
    }
}
