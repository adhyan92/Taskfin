package com.example.taskfin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.BalanceEntry
import com.example.taskfin.data.local.Expense
import com.example.taskfin.data.local.Session
import com.example.taskfin.data.remote.BalanceDto
import com.example.taskfin.data.remote.ExpenseDto
import com.example.taskfin.data.remote.IdRequest
import com.example.taskfin.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val api = RetrofitClient.api
    private val session = Session(app)

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _balanceEntries = MutableStateFlow<List<BalanceEntry>>(emptyList())
    val balanceEntries: StateFlow<List<BalanceEntry>> = _balanceEntries.asStateFlow()

    val budget: StateFlow<Long> = _balanceEntries
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    init { refresh() }

    private fun ExpenseDto.toExpense() = Expense(id = id, amount = amount, category = category, note = note, date = date)
    private fun Expense.toDto() = ExpenseDto(id = id, userId = session.userId, amount = amount, category = category, note = note, date = date)
    private fun BalanceDto.toEntry() = BalanceEntry(id = id, amount = amount, date = date)

    fun refresh() {
        if (!session.isLoggedIn) return
        viewModelScope.launch {
            runCatching { api.getExpenses(session.userId) }
                .onSuccess { res -> if (res.success) _expenses.value = res.expenses.orEmpty().map { it.toExpense() } }
            runCatching { api.getBalance(session.userId) }
                .onSuccess { res -> if (res.success) _balanceEntries.value = res.balances.orEmpty().map { it.toEntry() } }
        }
    }

    suspend fun getExpense(id: Long): Expense? = _expenses.value.find { it.id == id }

    fun add(amount: Long, category: String, note: String, date: Long) {
        viewModelScope.launch {
            val dto = ExpenseDto(userId = session.userId, amount = amount, category = category, note = note.trim(), date = date)
            runCatching { api.addExpense(dto) }
            refresh()
        }
    }

    fun edit(id: Long, amount: Long, category: String, note: String, date: Long) {
        viewModelScope.launch {
            val dto = ExpenseDto(id = id, userId = session.userId, amount = amount, category = category, note = note.trim(), date = date)
            runCatching { api.updateExpense(dto) }
            refresh()
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            runCatching { api.deleteExpense(IdRequest(id, session.userId)) }
            refresh()
        }
    }

    fun addBalance(amount: Long) {
        viewModelScope.launch {
            val dto = BalanceDto(userId = session.userId, amount = amount, date = System.currentTimeMillis())
            runCatching { api.addBalance(dto) }
            refresh()
        }
    }

    fun deleteBalance(id: Long) {
        viewModelScope.launch {
            runCatching { api.deleteBalance(IdRequest(id, session.userId)) }
            refresh()
        }
    }

    /** Dipakai saat akun dihapus. */
    fun clearAll() {
        viewModelScope.launch {
            _expenses.value.forEach { runCatching { api.deleteExpense(IdRequest(it.id, session.userId)) } }
            _balanceEntries.value.forEach { runCatching { api.deleteBalance(IdRequest(it.id, session.userId)) } }
            _expenses.value = emptyList()
            _balanceEntries.value = emptyList()
        }
    }

    fun clearLocalOnly() {
        _expenses.value = emptyList()
        _balanceEntries.value = emptyList()
    }
}