package com.example.taskfin.data.local

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.taskfin.R
import java.util.Calendar
import kotlin.math.roundToInt
import androidx.room.ColumnInfo

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val category: String,
    val deadline: Long,
    val createdAt: Long,
    val done: Boolean = false,
    @ColumnInfo(defaultValue = "0") val completedAt: Long = 0
)

enum class TaskStatus { SEGERA, MENDATANG, SELESAI }

private fun startOfDay(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** Selisih hari kalender sampai deadline (0 = hari ini, negatif = terlambat). */
fun Task.daysLeft(): Int =
    ((startOfDay(deadline) - startOfDay(System.currentTimeMillis())) / 86_400_000.0).roundToInt()

/** Segera = deadline hari ini, besok, atau sudah lewat. */
fun Task.status(): TaskStatus = when {
    done -> TaskStatus.SELESAI
    daysLeft() <= 1 -> TaskStatus.SEGERA
    else -> TaskStatus.MENDATANG
}

/** Persentase waktu yang sudah berjalan dari dibuat sampai deadline. */
fun Task.progress(): Int {
    val total = deadline - createdAt
    if (total <= 0) return 100
    return (((System.currentTimeMillis() - createdAt) * 100) / total).toInt().coerceIn(0, 100)
}

/** Mengatur warna garis kiri pada background bg_card_accent. */
fun View.setCardAccent(color: Int) {
    val layers = background.mutate() as LayerDrawable
    (layers.findDrawableByLayerId(R.id.card_accent) as GradientDrawable).setColor(color)
}