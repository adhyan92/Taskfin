package com.example.taskfin.ui

import com.example.taskfin.data.local.Expense
import com.example.taskfin.data.local.Task
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class LegendItem(val name: String, val percent: Int, val color: Int)

data class StatisticData(
    val doneTotal: Int,
    val doneDelta: Int?,            // null = belum ada pembanding minggu lalu
    val weekly: List<Int>,          // 7 nilai: Senin sampai Minggu
    val budget: Long,
    val spent: Long,
    val remaining: Long,
    val savingTrend: List<Long>,    // 7 nilai: sisa anggaran akhir tiap hari
    val usedPercent: Int,
    val legend: List<LegendItem>
)

private const val DAY_MS = 86_400_000L
private const val OTHER_COLOR = 0xFFC7C4F8.toInt()

private fun startOfDay(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** Awal minggu = hari Senin pukul 00:00. */
private fun startOfWeek(time: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = startOfDay(time) }
    val sinceMonday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7   // Senin = 0 ... Minggu = 6
    cal.add(Calendar.DAY_OF_YEAR, -sinceMonday)
    return cal.timeInMillis
}

fun buildStatistic(
    tasks: List<Task>,
    expenses: List<Expense>,
    budget: Long,
    now: Long = System.currentTimeMillis()
): StatisticData {
    // ---- tugas ----
    val done = tasks.filter { it.done }
    val weekStart = startOfWeek(now)
    val weekly = (0..6).map { i ->
        val from = weekStart + i * DAY_MS
        done.count { it.completedAt >= from && it.completedAt < from + DAY_MS }
    }
    val thisWeek = weekly.sum()
    val lastWeek = done.count {
        it.completedAt >= weekStart - 7 * DAY_MS && it.completedAt < weekStart
    }
    val delta = if (lastWeek > 0) ((thisWeek - lastWeek) * 100f / lastWeek).roundToInt() else null

    // ---- keuangan (bulan ini) ----
    val month = expenses.thisMonth()
    val spent = month.sumOf { it.amount }
    val remaining = (budget - spent).coerceAtLeast(0L)
    val used = if (budget > 0) (spent * 100 / budget).toInt().coerceIn(0, 100) else 0

    val today = startOfDay(now)
    val trend = (0..6).map { i ->
        val dayEnd = today - (6 - i) * DAY_MS + DAY_MS - 1
        val spentUntil = month.filter { it.date <= dayEnd }.sumOf { it.amount }
        (budget - spentUntil).coerceAtLeast(0L)
    }

    // ---- legenda alokasi ----
    val totals = month.groupBy { it.category }
        .map { (name, list) -> name to list.sumOf { it.amount } }
        .sortedByDescending { it.second }
    val legend = mutableListOf<LegendItem>()
    if (spent > 0) {
        var used100 = 0
        totals.take(2).forEach { (name, sum) ->
            val pct = (sum * 100.0 / spent).roundToInt()
            used100 += pct
            legend += LegendItem(name, pct, categoryOf(name).color)
        }
        if (totals.size > 2) legend += LegendItem("Lainnya", (100 - used100).coerceAtLeast(0), OTHER_COLOR)
    }

    return StatisticData(
        doneTotal = done.size, doneDelta = delta, weekly = weekly,
        budget = budget, spent = spent, remaining = remaining,
        savingTrend = trend, usedPercent = used, legend = legend
    )
}

/** 1.250.000 -> "1.2jt", 850.000 -> "850k". */
fun Long.toCompact(): String = when {
    this >= 1_000_000 ->
        String.format(Locale.US, "%.1f", this / 1_000_000.0).removeSuffix(".0") + "jt"
    this >= 1_000 -> (this / 1_000).toString() + "k"
    else -> toString()
}