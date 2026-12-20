package com.example.taskfin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.EventEntity
import com.example.taskfin.data.local.Session
import com.example.taskfin.data.remote.EventDto
import com.example.taskfin.data.remote.IdRequest
import com.example.taskfin.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EventViewModel(application: Application) : AndroidViewModel(application) {

    private val session = Session(application)

    private val _events = MutableStateFlow<List<EventEntity>>(emptyList())
    val events: StateFlow<List<EventEntity>> = _events.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching {
                RetrofitClient.api.getEvents(session.userId)
            }.onSuccess { response ->
                if (response.success) {
                    _events.value = response.events.map { it.toEntity() }
                }
            }
        }
    }

    fun getEvent(id: Long): EventEntity? =
        _events.value.firstOrNull { it.id == id }

    suspend fun add(
        title: String,
        category: String,
        date: Long,
        startTime: String,
        endTime: String,
        location: String,
        reminderEnabled: Boolean,
        note: String
    ): Pair<Long?, String?> {
        val dto = EventDto(
            id = 0,
            userId = session.userId,
            title = title,
            category = category,
            date = date,
            startTime = startTime,
            endTime = endTime,
            location = location,
            reminderEnabled = if (reminderEnabled) 1 else 0,
            note = note
        )
        return try {
            val response = RetrofitClient.api.addEvent(dto)
            if (response.success) {
                refresh()
                response.id to null
            } else {
                null to (response.message ?: "Gagal menyimpan event")
            }
        } catch (e: Exception) {
            null to "Tidak bisa terhubung ke server: ${e.message}"
        }
    }

    suspend fun edit(
        id: Long,
        title: String,
        category: String,
        date: Long,
        startTime: String,
        endTime: String,
        location: String,
        reminderEnabled: Boolean,
        note: String
    ): String? {
        val dto = EventDto(
            id = id,
            userId = session.userId,
            title = title,
            category = category,
            date = date,
            startTime = startTime,
            endTime = endTime,
            location = location,
            reminderEnabled = if (reminderEnabled) 1 else 0,
            note = note
        )
        return try {
            val response = RetrofitClient.api.updateEvent(dto)
            if (response.success) {
                refresh()
                null
            } else {
                response.message ?: "Gagal memperbarui event"
            }
        } catch (e: Exception) {
            "Tidak bisa terhubung ke server: ${e.message}"
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            runCatching { RetrofitClient.api.deleteEvent(IdRequest(id = id, userId = session.userId)) }
            refresh()
        }
    }

    /** Dipakai saat logout: kosongkan tampilan tanpa menghapus data di server. */
    fun clearLocalOnly() {
        _events.value = emptyList()
    }

    /** Dipakai saat akun dihapus permanen. */
    fun clearAll() {
        viewModelScope.launch {
            _events.value.forEach { event ->
                runCatching { RetrofitClient.api.deleteEvent(IdRequest(id = event.id, userId = session.userId)) }
            }
            _events.value = emptyList()
        }
    }

    private fun EventDto.toEntity() = EventEntity(
        id = id,
        title = title,
        category = category,
        date = date,
        startTime = startTime,
        endTime = endTime,
        location = location,
        reminderEnabled = reminderEnabled == 1,
        note = note
    )
}