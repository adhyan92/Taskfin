package com.example.taskfin.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Satu catatan penambahan saldo (Tambah Saldo). */
@Entity(tableName = "balance_entries")
data class BalanceEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val date: Long
)