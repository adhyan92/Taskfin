package com.example.taskfin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.Session
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.remote.IdRequest
import com.example.taskfin.data.remote.RetrofitClient
import com.example.taskfin.data.remote.TaskDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val api = RetrofitClient.api
    private val session = Session(app)

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    init { refresh() }

    private fun TaskDto.toTask() = Task(
        id = id, title = title, subject = subject, category = category,
        deadline = deadline, createdAt = createdAt, done = done == 1, completedAt = completedAt
    )

    private fun Task.toDto() = TaskDto(
        id = id, userId = session.userId, title = title, subject = subject, category = category,
        deadline = deadline, createdAt = createdAt, done = if (done) 1 else 0, completedAt = completedAt
    )

    fun refresh() {
        if (!session.isLoggedIn) return
        viewModelScope.launch {
            runCatching { api.getTasks(session.userId) }
                .onSuccess { res -> if (res.success) _tasks.value = res.tasks.orEmpty().map { it.toTask() } }
        }
    }

    suspend fun getTask(id: Long): Task? = _tasks.value.find { it.id == id }

    fun add(title: String, subject: String, category: String, deadline: Long) {
        viewModelScope.launch {
            val dto = TaskDto(
                userId = session.userId, title = title.trim(), subject = subject.trim(),
                category = category, deadline = deadline,
                createdAt = System.currentTimeMillis(), done = 0, completedAt = 0L
            )
            runCatching { api.addTask(dto) }
            refresh()
        }
    }

    fun edit(id: Long, title: String, subject: String, category: String, deadline: Long) {
        viewModelScope.launch {
            val current = _tasks.value.find { it.id == id } ?: return@launch
            val dto = current.copy(
                title = title.trim(), subject = subject.trim(), category = category, deadline = deadline
            ).toDto()
            runCatching { api.updateTask(dto) }
            refresh()
        }
    }

    fun toggleDone(id: Long) {
        viewModelScope.launch {
            val current = _tasks.value.find { it.id == id } ?: return@launch
            val nowDone = !current.done
            val dto = current.copy(
                done = nowDone,
                completedAt = if (nowDone) System.currentTimeMillis() else 0L
            ).toDto()
            runCatching { api.updateTask(dto) }
            refresh()
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            runCatching { api.deleteTask(IdRequest(id, session.userId)) }
            refresh()
        }
    }

    /** Dipakai saat akun dihapus. */
    fun clearAll() {
        viewModelScope.launch {
            _tasks.value.forEach { runCatching { api.deleteTask(IdRequest(it.id, session.userId)) } }
            _tasks.value = emptyList()
        }
    }

    fun clearLocalOnly() { _tasks.value = emptyList() }
}