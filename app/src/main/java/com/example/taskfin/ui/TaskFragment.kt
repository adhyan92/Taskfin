package com.example.taskfin.ui

import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import com.example.taskfin.data.local.ThemePrefs
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskfin.R
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.local.TaskStatus
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.data.local.status
import com.example.taskfin.databinding.FragmentTaskBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.launch

class TaskFragment : Fragment() {

    private enum class Filter { ALL, SEGERA, MENDATANG, SELESAI }

    private var _binding: FragmentTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private var filter = Filter.ALL

    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        applyLogoGradient()
        binding.cardSegera.setCardAccent(0xFFBA1A1A.toInt())
        binding.cardMendatang.setCardAccent(0xFF3525CD.toInt())

        setupRecyclerView()

        binding.btnSettings.setOnClickListener { findNavController().navigate(R.id.action_toSettings) }
        binding.fabAddTask.setOnClickListener { findNavController().navigate(R.id.action_toAddTask) }

        binding.btnFilterAll.setOnClickListener { setFilter(Filter.ALL) }
        binding.btnFilterSegera.setOnClickListener { setFilter(Filter.SEGERA) }
        binding.btnFilterMendatang.setOnClickListener { setFilter(Filter.MENDATANG) }
        binding.btnFilterSelesai.setOnClickListener { setFilter(Filter.SELESAI) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.tasks.collect { render(it) }
        }

        setupBottomBar(binding.bottomBar, binding.bottomBar.navTask)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onEdit = { task ->
                findNavController().navigate(
                    R.id.action_toAddTask,
                    bundleOf(AddTaskFragment.ARG_TASK_ID to task.id)
                )
            },
            onToggleDone = { task ->
                val name = task.category.ifBlank { "Tugas" }
                viewModel.toggleDone(task.id)
                toast(if (task.done) "$name dibuka kembali" else "$name ditandai selesai")
            }
        )
        binding.rvTaskList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTaskList.adapter = adapter
        binding.rvTaskList.isNestedScrollingEnabled = false

        val swipeCallback = object : SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val task = adapter.taskAt(position)
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus tugas?")
                    .setMessage(task.title)
                    .setNegativeButton("Batal") { _, _ -> adapter.notifyItemChanged(position) }
                    .setOnCancelListener { adapter.notifyItemChanged(position) }
                    .setPositiveButton("Hapus") { _, _ -> viewModel.delete(task.id) }
                    .show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvTaskList)
    }

    private fun setFilter(new: Filter) {
        filter = new
        render(viewModel.tasks.value)
    }

    private fun render(tasks: List<Task>) {
        binding.tvCountSegera.text = tasks.count { it.status() == TaskStatus.SEGERA }.toString()
        binding.tvCountMendatang.text = tasks.count { it.status() == TaskStatus.MENDATANG }.toString()

        listOf(
            Filter.ALL to binding.btnFilterAll,
            Filter.SEGERA to binding.btnFilterSegera,
            Filter.MENDATANG to binding.btnFilterMendatang,
            Filter.SELESAI to binding.btnFilterSelesai
        ).forEach { (f, chip) ->
            val selected = f == filter
            chip.setBackgroundResource(
                if (selected) R.drawable.bg_filter_selected else R.drawable.bg_filter_unselected
            )
            chip.setTextColor(if (selected) 0xFFFFFFFF.toInt() else 0xFF4B5563.toInt())
        }

        val shown = tasks.filter {
            when (filter) {
                Filter.ALL -> true
                Filter.SEGERA -> it.status() == TaskStatus.SEGERA
                Filter.MENDATANG -> it.status() == TaskStatus.MENDATANG
                Filter.SELESAI -> it.status() == TaskStatus.SELESAI
            }
        }.sortedWith(compareBy<Task>({ it.done }, { it.deadline }))

        adapter.submitList(shown)

        binding.layoutEmptyState.isVisible = shown.isEmpty()
        if (tasks.isEmpty()) {
            binding.tvEmptyTitle.text = "Belum Ada Tugas"
            binding.tvEmptySub.text = "Ketuk tombol + di bawah untuk menambahkan tugas baru."
        } else {
            binding.tvEmptyTitle.text = "Tidak Ada Tugas"
            binding.tvEmptySub.text = "Tidak ada tugas pada filter ini."
        }
    }

    private fun applyLogoGradient() {
        binding.tvLogo.doOnLayout { v ->
            val tv = v as TextView
            val width = tv.paint.measureText(tv.text.toString())
            tv.paint.shader = LinearGradient(
                0f, 0f, width, tv.textSize,
                intArrayOf(0xFF3525CD.toInt(), 0xFF006C49.toInt()),
                null, Shader.TileMode.CLAMP
            )
            tv.invalidate()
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