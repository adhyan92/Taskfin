package com.example.taskfin.ui

import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.databinding.ViewBottomBarBinding

fun Fragment.setupBottomBar(bar: ViewBottomBarBinding, current: View?) {
    val items = listOf(bar.navHome, bar.navTask, bar.navFinance, bar.navStatistic, bar.navProfile)

    fun select(selected: View?) = items.forEach { it.isSelected = it == selected }
    select(current)

    items.forEach { item ->
        item.setOnClickListener {
            if (item == current) return@setOnClickListener
            select(item)
            when (item) {
                bar.navHome -> findNavController().navigate(R.id.action_toDashboardRoot)
                bar.navTask -> findNavController().navigate(R.id.action_toTask)
                bar.navProfile -> findNavController().navigate(R.id.action_toProfile)
                bar.navFinance -> findNavController().navigate(R.id.action_toFinance)
                bar.navStatistic -> findNavController().navigate(R.id.action_toStatistic)
                else -> Toast.makeText(requireContext(), "Feature Coming Soon", Toast.LENGTH_SHORT).show()
            }
        }
    }
}