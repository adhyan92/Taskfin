package com.example.taskfin.ui

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

/** Dialog informasi. Kalau [positive] diisi, muncul tombol aksi + "Batal". */
fun Fragment.showInfoDialog(
    title: String,
    message: String,
    positive: String? = null,
    onPositive: () -> Unit = {}
) {
    val ctx = context ?: return
    AlertDialog.Builder(ctx)
        .setTitle(title)
        .setMessage(message)
        .apply {
            if (positive != null) {
                setPositiveButton(positive) { _, _ -> onPositive() }
                setNegativeButton("Batal", null)
            } else {
                setPositiveButton("OK", null)
            }
        }
        .show()
}