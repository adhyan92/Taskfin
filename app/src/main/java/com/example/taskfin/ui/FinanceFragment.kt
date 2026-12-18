package com.example.taskfin.ui

import android.app.Dialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Space
import androidx.core.view.ViewCompat
import com.example.taskfin.data.local.ThemePrefs
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.Expense
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.databinding.DialogAddBalanceBinding
import com.example.taskfin.databinding.DialogBalanceSuccessBinding
import com.example.taskfin.databinding.FragmentFinanceBinding
import com.example.taskfin.databinding.ItemFinCategoryBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.widget.TextView
import com.example.taskfin.databinding.DialogAllCategoriesBinding
import com.example.taskfin.databinding.ItemFinCategoryDetailBinding
import com.example.taskfin.utils.ThemeUtils

class FinanceFragment : Fragment() {

    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        binding.btnHistory.setOnClickListener {
            findNavController().navigate(R.id.action_toExpenseHistory)
        }

        binding.btnInputSaldo.setOnClickListener { showAddBalanceSheet() }
        binding.btnInputExpense.setOnClickListener {
            findNavController().navigate(R.id.action_toAddExpense)
        }
        binding.tvOtherCategories.setOnClickListener { showAllCategories() }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.expenses, viewModel.budget) { e, b -> e to b }
                .collect { (expenses, budget) -> render(expenses, budget) }
        }

        setupBottomBar(binding.bottomBar, binding.bottomBar.navFinance)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    private fun render(all: List<Expense>, budget: Long) {
        val month = all.thisMonth()
        val spent = month.sumOf { it.amount }
        val balance = budget - spent
        val percent = if (budget > 0) ((spent * 100) / budget).toInt().coerceIn(0, 100) else 0

        binding.tvBalance.text = balance.formatNumber()
        binding.tvPercent.text = "$percent%"
        binding.progressBudget.progress = percent
        binding.tvRemaining.text = balance.toRupiah()
        binding.tvRemaining.setTextColor(if (balance >= 0) 0xFF006C49.toInt() else 0xFFBA1A1A.toInt())

        val now = Calendar.getInstance()
        val daysLeft = now.getActualMaximum(Calendar.DAY_OF_MONTH) - now.get(Calendar.DAY_OF_MONTH)
        binding.tvDaysLeft.text = "$daysLeft Hari"
        binding.tvMonth.text = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(Date())

        val totals = month.groupBy { it.category }
            .map { (name, list) -> name to list.sumOf { it.amount } }
            .sortedByDescending { it.second }

        binding.layoutEmptyState.isVisible = month.isEmpty()
        binding.llCategories.isVisible = month.isNotEmpty()
        binding.llCategories.removeAllViews()

        totals.take(2).chunked(2).forEach { pair ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(16) }
            }
            pair.forEachIndexed { index, (name, amount) ->
                val card = createCategoryCard(name, amount, row)
                card.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { if (index == 0) marginEnd = dp(8) else marginStart = dp(8) }
                row.addView(card)
            }
            if (pair.size == 1) {
                row.addView(Space(requireContext()), LinearLayout.LayoutParams(0, 0, 1f))
            }
            binding.llCategories.addView(row)
        }
    }

    private fun createCategoryCard(name: String, amount: Long, parent: ViewGroup): View {
        val item = ItemFinCategoryBinding.inflate(layoutInflater, parent, false)
        val category = categoryOf(name)

        item.root.setCardAccent(category.color)
        ViewCompat.setBackgroundTintList(item.tile, ColorStateList.valueOf(category.tint))
        item.imgIcon.setImageResource(category.icon)
        item.imgIcon.imageTintList = ColorStateList.valueOf(category.color)
        item.tvName.text = name
        item.tvAmount.text = amount.toRupiah()
        return item.root
    }

    /** Sama persis dengan hitungan "TOTAL SALDO TERSEDIA": saldo dikurangi pengeluaran bulan ini. */
    private fun currentBalance(): Long {
        val spent = viewModel.expenses.value.thisMonth().sumOf { it.amount }
        return viewModel.budget.value - spent
    }

    /** Sheet "Tambah Saldo": isi manual lewat keyboard, atau pilih nominal cepat. */
    private fun showAddBalanceSheet() {
        val sheet = DialogAddBalanceBinding.inflate(layoutInflater)
        val dialog = bottomSheetDialog(sheet.root)

        var amount = 0L
        var updatingFromChip = false
        val chips = listOf(
            sheet.chip50rb to 50_000L, sheet.chip100rb to 100_000L, sheet.chip250rb to 250_000L,
            sheet.chip500rb to 500_000L, sheet.chip1jt to 1_000_000L, sheet.chip2jt to 2_000_000L
        )

        fun refreshChips() {
            chips.forEach { (chip, value) ->
                val selected = value == amount && amount > 0
                chip.setBackgroundResource(if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
                chip.setTextColor(if (selected) 0xFF006C49.toInt() else 0xFF1B1B24.toInt())
            }
        }

        fun refreshSave() {
            val enabled = amount > 0
            sheet.btnSaveBalance.isEnabled = enabled
            sheet.btnSaveBalance.setBackgroundResource(
                if (enabled) R.drawable.bg_btn_save_green else R.drawable.bg_btn_disabled
            )
            sheet.btnSaveBalance.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFF9CA3AF.toInt())
        }

        sheet.tvCurrentBalance.text = currentBalance().toRupiah()

        // input manual lewat keyboard
        sheet.edtAmount.doAfterTextChanged { text ->
            if (updatingFromChip) return@doAfterTextChanged
            amount = text?.toString()?.toLongOrNull() ?: 0L
            refreshChips()
            refreshSave()
        }

        // pilihan cepat tetap bisa dipakai, mengisi kolom yang sama
        chips.forEach { (chip, value) ->
            chip.setOnClickListener {
                updatingFromChip = true
                sheet.edtAmount.setText(value.toString())
                sheet.edtAmount.setSelection(sheet.edtAmount.text.length)
                updatingFromChip = false
                amount = value
                refreshChips()
                refreshSave()
            }
        }

        sheet.btnClose.setOnClickListener { dialog.dismiss() }
        sheet.btnSaveBalance.setOnClickListener {
            if (amount <= 0) return@setOnClickListener
            val before = currentBalance()
            viewModel.addBalance(amount)
            dialog.dismiss()
            showBalanceSuccessSheet(before, amount)
        }
        dialog.show()
    }

    /** Sheet konfirmasi setelah saldo berhasil ditambahkan. */
    private fun showBalanceSuccessSheet(before: Long, amount: Long) {
        val sheet = DialogBalanceSuccessBinding.inflate(layoutInflater)
        val dialog = bottomSheetDialog(sheet.root)

        sheet.tvAddedAmount.text = "+${amount.toRupiah()}"
        sheet.tvPrevBalance.text = before.toRupiah()
        sheet.tvRecordedAt.text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        sheet.tvNewBalance.text = (before + amount).toRupiah()

        sheet.btnCloseSuccess.setOnClickListener { dialog.dismiss() }
        sheet.btnDoneSuccess.setOnClickListener { dialog.dismiss() }
        sheet.btnAddAgain.setOnClickListener {
            dialog.dismiss()
            showAddBalanceSheet()
        }
        dialog.show()
    }

    /** Dialog polos yang menempel di bagian bawah layar, dibuat tanpa library Material. */
    private fun bottomSheetDialog(content: View): Dialog =
        Dialog(requireContext()).apply {
            setContentView(content)
            window?.apply {
                setBackgroundDrawableResource(android.R.color.transparent)
                setGravity(Gravity.BOTTOM)
                setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

    private fun showAllCategories() {
        val totals = viewModel.expenses.value.thisMonth()
            .groupBy { it.category }
            .map { (name, list) -> name to list.sumOf { it.amount } }
            .sortedByDescending { it.second }
        val totalSpent = totals.sumOf { it.second }

        val sheet = DialogAllCategoriesBinding.inflate(layoutInflater)
        val dialog = bottomSheetDialog(sheet.root)

        sheet.tvSubtitle.text = "${totals.size} kategori aktif • " +
                SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(Date())
        sheet.btnClose.setOnClickListener { dialog.dismiss() }

        sheet.llAllCategories.removeAllViews()
        if (totals.isEmpty()) {
            val empty = TextView(requireContext()).apply {
                text = "Belum ada pengeluaran bulan ini."
                setTextColor(0xFF777587.toInt())
                gravity = Gravity.CENTER
                setPadding(0, dp(24), 0, dp(24))
            }
            sheet.llAllCategories.addView(empty)
        } else {
            totals.chunked(2).forEach { pair ->
                val row = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(16) }
                }
                pair.forEachIndexed { index, (name, amount) ->
                    val card = createCategoryDetailCard(name, amount, row)
                    card.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        .apply { if (index == 0) marginEnd = dp(8) else marginStart = dp(8) }
                    row.addView(card)
                }
                if (pair.size == 1) {
                    row.addView(Space(requireContext()), LinearLayout.LayoutParams(0, 0, 1f))
                }
                sheet.llAllCategories.addView(row)
            }
        }
        dialog.show()
    }

    private fun createCategoryDetailCard(name: String, amount: Long, parent: ViewGroup): View {
        val item = ItemFinCategoryDetailBinding.inflate(layoutInflater, parent, false)
        val category = categoryOf(name)

        item.root.setCardAccent(category.color)
        ViewCompat.setBackgroundTintList(item.tile, ColorStateList.valueOf(category.tint))
        item.imgIcon.setImageResource(category.icon)
        item.imgIcon.imageTintList = ColorStateList.valueOf(category.color)
        item.tvName.text = name
        item.tvAmount.text = amount.toRupiah()
        return item.root
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}