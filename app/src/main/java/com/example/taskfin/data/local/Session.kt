package com.example.taskfin.data.local

import android.content.Context

/** Menyimpan user_id dan status login dari akun yang sedang aktif di server. */
class Session(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("taskfin_session", Context.MODE_PRIVATE)

    var userId: Long
        get() = prefs.getLong("user_id", -1L)
        set(v) = prefs.edit().putLong("user_id", v).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("logged_in", false)
        set(v) = prefs.edit().putBoolean("logged_in", v).apply()

    /** Logout biasa: tetap ingat akun terakhir di perangkat ini (Splash akan arahkan ke Login, bukan Onboarding). */
    fun logout() { isLoggedIn = false }

    /** Hapus semua jejak sesi (dipakai saat akun benar-benar dihapus permanen). */
    fun clearAll() = prefs.edit().clear().apply()
}