package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.taskfin.data.local.ThemePrefs
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.databinding.FragmentStatisticBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class StatisticFragment : Fragment() {

    private var _binding: FragmentStatisticBinding? = null
    private val binding get() = _binding!!

    private val taskViewModel: TaskViewModel by activityViewModels()
    private val expenseViewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        binding.cardDone.setCardAccent(0xFF3525CD.toInt())
        binding.cardBudget.setCardAccent(0xFF006C49.toInt())

        binding.btnBell.setOnClickListener { toast("Belum ada notifikasi") }
        binding.tvDetail.setOnClickListener { findNavController().navigate(R.id.action_toFinance) }

        // statistik dihitung ulang setiap tugas, pengeluaran, atau anggaran berubah
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    taskViewModel.tasks,
                    expenseViewModel.expenses,
                    expenseViewModel.budget
                ) { tasks, expenses, budget -> buildStatistic(tasks, expenses, budget) }
                    .collect { render(it) }
            }
        }

        setupBottomBar(binding.bottomBar, binding.bottomBar.navStatistic)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    private fun render(d: StatisticData) {
        // kartu ringkasan
        binding.tvDoneCount.text = d.doneTotal.toString()
        val delta = d.doneDelta
        binding.tvDoneDelta.isVisible = delta != null
        if (delta != null) {
            binding.tvDoneDelta.text = if (delta >= 0) "+$delta%" else "$delta%"
            binding.tvDoneDelta.setTextColor(
                if (delta >= 0) 0xFF006C49.toInt() else 0xFFBA1A1A.toInt()
            )
        }
        binding.tvRemaining.text = d.remaining.toCompact()

        // produktivitas mingguan
        binding.barChart.setData(d.weekly)
        binding.tvWeekEmpty.isVisible = d.weekly.all { it == 0 }

        // tren keuangan
        binding.tvSaving.text = "Rp ${d.remaining.toCompact()}"
        binding.lineChart.setData(d.savingTrend)
        binding.tvIncome.text = "+${d.budget.toCompact()}"
        binding.tvExpense.text = "-${d.spent.toCompact()}"

        // alokasi anggaran
        val donutColor = if (d.usedPercent >= 90) 0xFFBA1A1A.toInt() else 0xFF3525CD.toInt()
        binding.donut.setPercent(d.usedPercent, donutColor)
        binding.tvUsedPercent.text = "${d.usedPercent}%"
        renderLegend(d.legend)
    }

    private fun renderLegend(items: List<LegendItem>) {
        val rows = listOf(
            listOf(binding.rowLegend1, binding.dotLegend1, binding.tvLegendName1, binding.tvLegendPct1),
            listOf(binding.rowLegend2, binding.dotLegend2, binding.tvLegendName2, binding.tvLegendPct2),
            listOf(binding.rowLegend3, binding.dotLegend3, binding.tvLegendName3, binding.tvLegendPct3)
        )
        rows.forEachIndexed { i, views ->
            val row = views[0]
            val dot = views[1]
            val name = views[2] as android.widget.TextView
            val pct = views[3] as android.widget.TextView
            val item = items.getOrNull(i)

            when {
                item != null -> {
                    row.isVisible = true
                    dot.backgroundTintList = ColorStateList.valueOf(item.color)
                    name.text = item.name
                    pct.text = "${item.percent}%"
                }
                i == 0 -> { // belum ada pengeluaran sama sekali
                    row.isVisible = true
                    dot.backgroundTintList = ColorStateList.valueOf(0xFFC7C4F8.toInt())
                    name.text = "Belum ada pengeluaran"
                    pct.text = "0%"
                }
                else -> row.isVisible = false
            }
        }
    }

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}