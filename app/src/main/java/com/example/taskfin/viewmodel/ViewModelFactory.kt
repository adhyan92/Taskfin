package com.example.taskfin.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.taskfin.data.local.AppDatabase
import com.example.taskfin.data.local.SettingPreference
import com.example.taskfin.data.local.dataStore
import com.example.taskfin.data.remote.RemoteDataSource
import com.example.taskfin.data.repository.TaskRepository
import com.example.taskfin.data.repository.UserRepository

class ViewModelFactory(
    private val userRepository: UserRepository,
    private val taskRepository: TaskRepository
) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(userRepository) as T
        }
        if (modelClass.isAssignableFrom(SettingViewModel::class.java)) {
            return SettingViewModel(userRepository) as T
        }
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(taskRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
    }

    companion object {
        @Volatile
        private var instance: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory =
            instance ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val pref = SettingPreference.getInstance(context.dataStore)
                val remote = RemoteDataSource(context)
                val userRepo = UserRepository.getInstance(db.userDao(), pref, remote)
                val taskRepo = TaskRepository.getInstance(db.taskDao())
                instance ?: ViewModelFactory(userRepo, taskRepo)
            }.also { instance = it }
    }
}
