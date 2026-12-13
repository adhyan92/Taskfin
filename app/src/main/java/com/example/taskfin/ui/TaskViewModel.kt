package com.example.taskfin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.AppDatabase
import com.example.taskfin.data.local.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).taskDao()

    /** Selalu terbarui otomatis setiap tabel berubah. */
    val tasks: StateFlow<List<Task>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    suspend fun getTask(id: Long): Task? = dao.getById(id)

    fun add(title: String, subject: String, category: String, deadline: Long) {
        viewModelScope.launch {
            dao.insert(
                Task(
                    title = title.trim(), subject = subject.trim(), category = category,
                    deadline = deadline, createdAt = System.currentTimeMillis()
                )
            )
        }
    }



    fun edit(id: Long, title: String, subject: String, category: String, deadline: Long) {
        viewModelScope.launch {
            dao.getById(id)?.let {
                dao.update(
                    it.copy(
                        title = title.trim(), subject = subject.trim(),
                        category = category, deadline = deadline
                    )
                )
            }
        }
    }

    fun toggleDone(id: Long) {
        viewModelScope.launch {
            dao.getById(id)?.let {
                val nowDone = !it.done
                dao.update(
                    it.copy(
                        done = nowDone,
                        completedAt = if (nowDone) System.currentTimeMillis() else 0L
                    )
                )
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { dao.deleteById(id) }
    }

    fun clearAll() {
        viewModelScope.launch { dao.clear() }
    }
}