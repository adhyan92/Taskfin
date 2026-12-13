package com.example.taskfin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BalanceDao {
    @Query("SELECT * FROM balance_entries ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<BalanceEntry>>

    @Insert
    suspend fun insert(entry: BalanceEntry): Long

    @Query("DELETE FROM balance_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM balance_entries")
    suspend fun clear()
}