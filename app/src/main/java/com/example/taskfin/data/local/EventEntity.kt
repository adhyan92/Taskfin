package com.example.taskfin.data.local

import android.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Akademik" | "Organisasi" | "Keuangan" | "Lainnya"
    val date: Long,        // tengah malam tanggal event
    val startTime: String, // "09:00"
    val endTime: String,   // "11:30"
    val location: String,
    val reminderEnabled: Boolean,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** Gabungan tanggal + jam mulai, dipakai untuk sorting & penjadwalan alarm. */
fun EventEntity.startTimestamp(): Long {
    val parts = startTime.split(":")
    val cal = Calendar.getInstance().apply {
        timeInMillis = date
        set(Calendar.HOUR_OF_DAY, parts.getOrNull(0)?.toIntOrNull() ?: 0)
        set(Calendar.MINUTE, parts.getOrNull(1)?.toIntOrNull() ?: 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

fun categoryColorFor(category: String): Int = Color.parseColor(
    when (category) {
        "Akademik" -> "#7C3AED"
        "Organisasi" -> "#0D9488"
        "Keuangan" -> "#D946EF"
        else -> "#64748B"
    }
)