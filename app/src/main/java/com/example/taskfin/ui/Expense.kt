package com.example.taskfin.ui

import androidx.annotation.DrawableRes
import com.example.taskfin.R
import java.text.NumberFormat
import com.example.taskfin.data.local.Expense
import java.util.Calendar
import java.util.Locale


/** color = warna garis kartu & ikon, tint = warna latar ikon di kartu laporan. */
class ExpenseCategory(
    val name: String,
    @DrawableRes val icon: Int,
    val color: Int,
    val tint: Int
)

val expenseCategories = listOf(
    ExpenseCategory("Makan", R.drawable.ic_cat_food, 0xFF7A4B00.toInt(), 0xFFFDF1E3.toInt()),
    ExpenseCategory("Transport", R.drawable.ic_cat_transport, 0xFF006C49.toInt(), 0xFFC9F7E1.toInt()),
    ExpenseCategory("Kost", R.drawable.ic_cat_home, 0xFFBA1A1A.toInt(), 0xFFFFE3E0.toInt()),
    ExpenseCategory("Tabungan", R.drawable.ic_cat_savings, 0xFF3525CD.toInt(), 0xFFEEEBFF.toInt()),
    ExpenseCategory("Belanja", R.drawable.ic_cat_shopping, 0xFF0B6E99.toInt(), 0xFFDDF1FA.toInt()),
    ExpenseCategory("Hiburan", R.drawable.ic_cat_fun, 0xFF9C2A74.toInt(), 0xFFFBE3F1.toInt())
)

fun categoryOf(name: String): ExpenseCategory =
    expenseCategories.firstOrNull { it.name == name } ?: expenseCategories.last()

/** Pengeluaran yang tanggalnya berada di bulan ini. */
fun List<Expense>.thisMonth(): List<Expense> {
    val now = Calendar.getInstance()
    return filter {
        val c = Calendar.getInstance().apply { timeInMillis = it.date }
        c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }
}

fun Long.formatNumber(): String =
    NumberFormat.getInstance(Locale("id", "ID")).format(this)

fun Long.toRupiah(): String = "Rp " + formatNumber()