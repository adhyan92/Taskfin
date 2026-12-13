package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.BalanceEntry
import com.example.taskfin.data.local.Expense
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.databinding.FragmentExpenseHistoryBinding
import com.example.taskfin.databinding.ItemExpenseBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/** Satu baris di Riwayat Transaksi: bisa berupa pemasukan (saldo) atau pengeluaran. */
private sealed class HistoryItem(val date: Long) {
    data class Income(val entry: BalanceEntry) : HistoryItem(entry.date)
    data class Outcome(val expense: Expense) : HistoryItem(expense.date)
}

class ExpenseHistoryFragment : Fragment() {

    private var _binding: FragmentExpenseHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by activityViewModels()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.expenses, viewModel.balanceEntries) { expenses, income -> expenses to income }
                .collect { (expenses, income) -> render(expenses, income) }
        }
    }

    private fun render(expenses: List<Expense>, income: List<BalanceEntry>) {
        val combined: List<HistoryItem> =
            (income.map { HistoryItem.Income(it) } + expenses.map { HistoryItem.Outcome(it) })
                .sortedByDescending { it.date }

        binding.llExpenses.removeAllViews()
        binding.layoutEmpty.isVisible = combined.isEmpty()
        combined.forEach { binding.llExpenses.addView(createItem(it)) }
    }

    private fun createItem(item: HistoryItem): View = when (item) {
        is HistoryItem.Income -> createIncomeItem(item.entry)
        is HistoryItem.Outcome -> createExpenseItem(item.expense)
    }

    /** Baris pemasukan (Tambah Saldo): hanya bisa dihapus, tidak bisa diedit. */
    private fun createIncomeItem(entry: BalanceEntry): View {
        val item = ItemExpenseBinding.inflate(layoutInflater, binding.llExpenses, false)
        val green = 0xFF006C49.toInt()

        item.root.setCardAccent(green)
        ViewCompat.setBackgroundTintList(item.tile, ColorStateList.valueOf(0xFFE3F7ED.toInt()))
        item.imgIcon.setImageResource(R.drawable.ic_fin_add_circle)
        item.imgIcon.imageTintList = ColorStateList.valueOf(green)

        item.tvName.text = "Tambah Saldo"
        item.tvSub.text = dateFormat.format(entry.date)
        item.tvAmount.text = "+${entry.amount.toRupiah()}"
        item.tvAmount.setTextColor(green)

        item.root.setOnClickListener { toast("Pemasukan tidak dapat diedit, hanya dapat dihapus") }
        item.btnDelete.setOnClickListener {
            showInfoDialog(
                "Hapus pemasukan ini?",
                "Tambah Saldo: ${entry.amount.toRupiah()}",
                "Hapus"
            ) { viewModel.deleteBalance(entry.id) }
        }
        return item.root
    }

    /** Baris pengeluaran: ketuk untuk edit, ikon tempat sampah untuk hapus. */
    private fun createExpenseItem(expense: Expense): View {
        val item = ItemExpenseBinding.inflate(layoutInflater, binding.llExpenses, false)
        val category = categoryOf(expense.category)

        item.root.setCardAccent(category.color)
        ViewCompat.setBackgroundTintList(item.tile, ColorStateList.valueOf(category.tint))
        item.imgIcon.setImageResource(category.icon)
        item.imgIcon.imageTintList = ColorStateList.valueOf(category.color)

        item.tvName.text = expense.category
        item.tvSub.text = listOf(dateFormat.format(expense.date), expense.note)
            .filter { it.isNotBlank() }.joinToString(" • ")
        item.tvAmount.text = expense.amount.toRupiah()
        item.tvAmount.setTextColor(0xFF1B1B24.toInt())

        item.root.setOnClickListener {
            findNavController().navigate(
                R.id.action_toAddExpense,
                bundleOf(AddExpenseFragment.ARG_EXPENSE_ID to expense.id)
            )
        }
        item.btnDelete.setOnClickListener {
            showInfoDialog(
                "Hapus pengeluaran?",
                "${expense.category}: ${expense.amount.toRupiah()}",
                "Hapus"
            ) { viewModel.delete(expense.id) }
        }
        return item.root
    }

    private fun toast(message: String) {
        context?.let { android.widget.Toast.makeText(it, message, android.widget.Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}