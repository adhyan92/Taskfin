package com.example.taskfin.utils

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.children

/** Menerapkan mode gelap ke halaman mana pun dengan menelusuri semua child view
 * dan mengganti warna teks/latar yang cocok dengan peta di bawah — cara yang sama
 * seperti yang sudah dipakai di halaman Pengaturan. */
object ThemeUtils {

    private val lightToDark = mapOf(
        0xFFF8F7FF.toInt() to 0xFF121212.toInt(),
        0xFFFBF8FF.toInt() to 0xFF121212.toInt(),
        Color.WHITE to 0xFF1E1E2C.toInt(),
        0xFF1B1B24.toInt() to 0xFFE0E0E0.toInt(),
        0xFF2E2C3D.toInt() to 0xFFE0E0E0.toInt(),
        0xFF464555.toInt() to 0xFFA0A0AB.toInt(),
        0xFF777587.toInt() to 0xFFA0A0AB.toInt(),
        0xFF9795A6.toInt() to 0xFFA0A0AB.toInt(),
        0xFFA09EB1.toInt() to 0xFFA0A0AB.toInt(),
        0xFFE4E1EE.toInt() to 0xFF2A2A3D.toInt(),
        0x66F3F3F6 to 0x662A2A3D
    )
    private val darkToLight = lightToDark.entries.associate { (k, v) -> v to k }

    fun apply(root: View, isDark: Boolean) {
        recolor(root, if (isDark) lightToDark else darkToLight)
    }

    private fun recolor(view: View, map: Map<Int, Int>) {
        if (view is TextView && view !is EditText) {
            map[view.currentTextColor]?.let { view.setTextColor(it) }
        }
        (view.background as? ColorDrawable)?.let { d ->
            map[d.color]?.let { view.setBackgroundColor(it) }
        }
        if (view is ViewGroup) view.children.forEach { recolor(it, map) }
    }
}