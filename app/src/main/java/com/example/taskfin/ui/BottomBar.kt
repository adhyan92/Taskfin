package com.example.taskfin.ui

import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.taskfin.databinding.ViewBottomBarBinding

fun Fragment.setupBottomBar(bar: ViewBottomBarBinding, current: View) {
    val items = listOf(bar.navHome, bar.navTask, bar.navFinance, bar.navStatistic, bar.navProfile)

    fun select(selected: View) = items.forEach { it.isSelected = it == selected }
    select(current)

    items.forEach { item ->
        item.setOnClickListener {
            select(item)
            when (item) {
                bar.navHome ->
                    if (current != bar.navHome) navigateAsRoot(DashboardFragment())
                bar.navProfile ->
                    if (current != bar.navProfile) navigateTo(ProfileFragment())
                else ->
                    Toast.makeText(requireContext(), "Feature Coming Soon", Toast.LENGTH_SHORT).show()
            }
        }
    }
}