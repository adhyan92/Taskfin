package com.example.taskfin.data.local

import android.content.Context

/** Menyimpan kapan terakhir kali "Sinkronkan Sekarang" ditekan. Murni lokal —
 * tidak ada server, jadi ini sebenarnya menandai kapan data lokal terakhir dicek. */
object SyncPrefs {
    private const val PREFS_NAME = "taskfin_sync"
    private const val KEY_LAST_SYNC = "last_sync"

    fun getLastSync(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SYNC, 0L)

    fun setLastSync(context: Context, time: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SYNC, time)
            .apply()
    }
}