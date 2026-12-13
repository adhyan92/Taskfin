package com.example.taskfin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.AppDatabase
import com.example.taskfin.data.local.BalanceEntry
import com.example.taskfin.data.local.Expense
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).expenseDao()
    private val balanceDao = AppDatabase.get(app).balanceDao()

    val expenses: StateFlow<List<Expense>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Riwayat setiap penambahan saldo, dipakai juga di Riwayat Transaksi. */
    val balanceEntries: StateFlow<List<BalanceEntry>> =
        balanceDao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Saldo saat ini = jumlah seluruh catatan Tambah Saldo. */
    val budget: StateFlow<Long> = balanceEntries
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    suspend fun getExpense(id: Long): Expense? = dao.getById(id)

    fun add(amount: Long, category: String, note: String, date: Long) {
        viewModelScope.launch {
            dao.insert(Expense(amount = amount, category = category, note = note.trim(), date = date))
        }
    }

    fun edit(id: Long, amount: Long, category: String, note: String, date: Long) {
        viewModelScope.launch {
            dao.getById(id)?.let {
                dao.update(it.copy(amount = amount, category = category, note = note.trim(), date = date))
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { dao.deleteById(id) }
    }

    /** Catat penambahan saldo baru (Tambah Saldo), tersimpan sebagai riwayat. */
    fun addBalance(amount: Long) {
        viewModelScope.launch {
            balanceDao.insert(BalanceEntry(amount = amount, date = System.currentTimeMillis()))
        }
    }

    fun deleteBalance(id: Long) {
        viewModelScope.launch { balanceDao.deleteById(id) }
    }

    /** Dipakai saat akun dihapus. */
    fun clearAll() {
        viewModelScope.launch {
            dao.clear()
            balanceDao.clear()
        }
    }
}