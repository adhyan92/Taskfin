package com.example.taskfin.ui

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentAddExpenseBinding
import com.example.taskfin.databinding.ItemExpenseCategoryBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by activityViewModels()

    private val digits = StringBuilder()
    private var category = expenseCategories.first().name
    private var date = System.currentTimeMillis()

    private var editingId = NO_ID
    private val tiles = mutableMapOf<String, ItemExpenseCategoryBinding>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editingId = arguments?.getLong(ARG_EXPENSE_ID, NO_ID) ?: NO_ID

        savedInstanceState?.let {
            digits.append(it.getString(KEY_DIGITS).orEmpty())
            category = it.getString(KEY_CATEGORY) ?: category
            date = it.getLong(KEY_DATE, date)
        }

        // tombol simpan naik mengikuti keyboard dan bar navigasi
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            v.updatePadding(bottom = insets.getInsets(types).bottom)
            insets
        }

        buildCategories()
        bindKeypad()
        updateAmount()
        updateDate()
        updateNoteChip()

        if (editingId != NO_ID) {
            binding.tvTitle.text = "Edit Pengeluaran"
            binding.tvSaveLabel.text = "Simpan Perubahan"
            if (savedInstanceState == null) loadExpense()
        }

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnHelp.setOnClickListener {
            showInfoDialog(
                "Cara Input Pengeluaran",
                "1. Ketuk angka untuk mengisi nominal.\n2. Pilih kategori.\n3. Atur tanggal dan catatan (opsional).\n4. Ketuk Simpan Transaksi."
            )
        }
        binding.btnDate.setOnClickListener { pickDate() }
        binding.btnNoteChip.setOnClickListener {
            binding.edtNote.requestFocus()
            WindowCompat.getInsetsController(requireActivity().window, binding.edtNote)
                .show(WindowInsetsCompat.Type.ime())
        }
        binding.edtNote.doAfterTextChanged { updateNoteChip() }
        binding.tvMoreCategory.setOnClickListener {
            binding.scrollCategory.post { binding.scrollCategory.fullScroll(View.FOCUS_RIGHT) }
        }
        binding.btnSave.setOnClickListener { save() }
    }

    /** Mode edit: isi form dari data yang tersimpan di Room. */
    private fun loadExpense() {
        viewLifecycleOwner.lifecycleScope.launch {
            val expense = viewModel.getExpense(editingId)
            if (expense == null) {
                findNavController().popBackStack()
                return@launch
            }
            digits.clear()
            digits.append(expense.amount.toString())
            category = expense.category
            date = expense.date
            binding.edtNote.setText(expense.note)
            updateAmount()
            updateDate()
            updateNoteChip()
            refreshCategories()
        }
    }

    // ---------- kategori ----------

    private fun buildCategories() {
        binding.llCategories.removeAllViews()
        tiles.clear()
        expenseCategories.forEach { cat ->
            val item = ItemExpenseCategoryBinding.inflate(layoutInflater, binding.llCategories, false)
            item.imgIcon.setImageResource(cat.icon)
            item.tvName.text = cat.name
            item.tile.setOnClickListener {
                category = cat.name
                refreshCategories()
            }
            tiles[cat.name] = item
            binding.llCategories.addView(item.root)
        }
        refreshCategories()
    }

    private fun refreshCategories() {
        tiles.forEach { (name, item) ->
            val selected = name == category
            item.tile.setBackgroundResource(
                if (selected) R.drawable.bg_cat_selected else R.drawable.bg_cat_unselected
            )
            item.imgIcon.imageTintList = ColorStateList.valueOf(
                if (selected) 0xFF006C49.toInt() else 0xFF464555.toInt()
            )
            item.tvName.setTypeface(item.tvName.typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    // ---------- nominal ----------

    private fun bindKeypad() {
        binding.keypad.children.forEach { row ->
            (row as ViewGroup).children.forEach { key ->
                key.setOnClickListener { onKey(key.tag as String) }
            }
        }
    }

    private fun onKey(key: String) {
        when (key) {
            "del" -> if (digits.isNotEmpty()) digits.deleteCharAt(digits.length - 1)
            "000" -> if (digits.isNotEmpty()) digits.append("000")
            else -> if (!(digits.isEmpty() && key == "0")) digits.append(key)
        }
        if (digits.length > MAX_DIGITS) digits.setLength(MAX_DIGITS)
        updateAmount()
    }

    private fun updateAmount() {
        val text = (digits.toString().toLongOrNull() ?: 0L).formatNumber()
        binding.tvAmount.text = text
        // angka panjang dikecilkan supaya tidak keluar layar
        val size = when {
            text.length <= 9 -> 52f
            text.length <= 12 -> 42f
            else -> 32f
        }
        binding.tvAmount.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    }

    // ---------- tanggal & catatan ----------

    private fun updateDate() {
        val picked = Calendar.getInstance().apply { timeInMillis = date }
        val today = Calendar.getInstance()
        val isToday = picked.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                picked.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
        binding.tvDate.text = if (isToday) "Hari ini"
        else SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(picked.time)
    }

    private fun pickDate() {
        val current = Calendar.getInstance().apply { timeInMillis = date }
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                date = Calendar.getInstance().apply {
                    set(year, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                updateDate()
            },
            current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
    }

    private fun updateNoteChip() {
        val note = binding.edtNote.text.toString().trim()
        binding.tvNoteChip.text = when {
            note.isBlank() -> "Tanpa Catatan"
            note.length > 14 -> note.take(14) + "…"
            else -> note
        }
    }

    // ---------- simpan ----------

    private fun save() {
        val amount = digits.toString().toLongOrNull() ?: 0L
        if (amount <= 0L) {
            toast("Masukkan nominal pengeluaran")
            return
        }
        val note = binding.edtNote.text.toString()

        if (editingId == NO_ID) {
            viewModel.add(amount, category, note, date)
            toast("Pengeluaran berhasil disimpan")
        } else {
            viewModel.edit(editingId, amount, category, note, date)
            toast("Perubahan berhasil disimpan")
        }
        WindowCompat.getInsetsController(requireActivity().window, binding.root)
            .hide(WindowInsetsCompat.Type.ime())
        findNavController().popBackStack()
    }

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_DIGITS, digits.toString())
        outState.putString(KEY_CATEGORY, category)
        outState.putLong(KEY_DATE, date)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_EXPENSE_ID = "expenseId"
        private const val NO_ID = -1L
        private const val MAX_DIGITS = 11
        private const val KEY_DIGITS = "digits"
        private const val KEY_CATEGORY = "category"
        private const val KEY_DATE = "date"
    }
}