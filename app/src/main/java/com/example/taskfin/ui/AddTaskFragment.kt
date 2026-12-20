package com.example.taskfin.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentAddTaskBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskFragment : Fragment() {

    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private var editingId = NO_ID
    private var deadline: Long? = null
    private var category = ""
    private val categories =
        listOf("Tugas", "Laporan", "Praktikum", "Ujian", "Proyek", "Presentasi", "Lainnya")
    private val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            v.updatePadding(bottom = insets.getInsets(types).bottom)
            insets
        }

        editingId = arguments?.getLong(ARG_TASK_ID, NO_ID) ?: NO_ID
        binding.btnDeleteTask.isVisible = editingId != NO_ID

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnSelectSubject.setOnClickListener { binding.etTaskSubject.requestFocus() }
        binding.btnSelectDeadline.setOnClickListener { pickDeadline() }
        binding.btnSelectCategory.setOnClickListener { pickCategory() }
        binding.btnSaveTask.setOnClickListener { save() }
        binding.btnDeleteTask.setOnClickListener { confirmDeleteTask() }

        if (editingId != NO_ID) {
            binding.tvHeaderTitle.text = "Edit Tugas"
            binding.tvSaveLabel.text = "Simpan Perubahan"
        }

        if (savedInstanceState != null) {
            deadline = savedInstanceState.getLong(KEY_DEADLINE).takeIf { it != 0L }
            category = savedInstanceState.getString(KEY_CATEGORY).orEmpty()
            showDeadline()
            if (category.isNotEmpty()) binding.tvCategory.text = category
            updateDeleteLabel()
        } else if (editingId != NO_ID) {
            loadTask()
        }
    }

    private fun loadTask() {
        viewLifecycleOwner.lifecycleScope.launch {
            val task = viewModel.getTask(editingId)
            if (task == null) {
                findNavController().popBackStack()
                return@launch
            }
            binding.etTaskTitle.setText(task.title)
            binding.etTaskSubject.setText(task.subject)
            deadline = task.deadline
            category = task.category
            showDeadline()
            if (category.isNotEmpty()) binding.tvCategory.text = category
            updateDeleteLabel()
        }
    }

    private fun showDeadline() {
        deadline?.let { binding.tvDeadline.text = dateFormat.format(it) }
    }

    private fun pickDeadline() {
        val start = Calendar.getInstance().apply { deadline?.let { timeInMillis = it } }
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, day, 23, 59, 59)
                    set(Calendar.MILLISECOND, 0)
                }
                deadline = picked.timeInMillis
                showDeadline()
            },
            start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH)
        ).apply {
            if (editingId == NO_ID) datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    private fun pickCategory() {
        PopupMenu(requireContext(), binding.btnSelectCategory).apply {
            categories.forEach { menu.add(it) }
            setOnMenuItemClickListener { item ->
                category = item.title.toString()
                binding.tvCategory.text = category
                updateDeleteLabel()
                true
            }
            show()
        }
    }

    /** Teks tombol hapus ikut kategori: "Hapus Laporan", "Hapus Ujian", dst. */
    private fun updateDeleteLabel() {
        val name = category.ifBlank { "Tugas" }
        binding.tvDeleteLabel.text = "Hapus $name"
    }

    private fun confirmDeleteTask() {
        if (editingId == NO_ID) return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus tugas ini?")
            .setMessage(binding.etTaskTitle.text.toString())
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.delete(editingId)
                toast("Tugas dihapus")
                findNavController().popBackStack()
            }
            .show()
    }

    private fun save() {
        val title = binding.etTaskTitle.text.toString()
        val subject = binding.etTaskSubject.text.toString()
        val due = deadline

        when {
            title.isBlank() -> toast("Judul tugas wajib diisi")
            subject.isBlank() -> toast("Mata kuliah wajib diisi")
            due == null -> toast("Pilih deadline terlebih dahulu")
            else -> {
                if (editingId == NO_ID) {
                    viewModel.add(title, subject, category, due)
                    toast("Tugas berhasil ditambahkan")
                } else {
                    viewModel.edit(editingId, title, subject, category, due)
                    toast("Perubahan berhasil disimpan")
                }
                WindowCompat.getInsetsController(requireActivity().window, binding.root)
                    .hide(WindowInsetsCompat.Type.ime())
                findNavController().popBackStack()
            }
        }
    }

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_DEADLINE, deadline ?: 0L)
        outState.putString(KEY_CATEGORY, category)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_TASK_ID = "taskId"
        private const val NO_ID = -1L
        private const val KEY_DEADLINE = "deadline"
        private const val KEY_CATEGORY = "category"
    }
}