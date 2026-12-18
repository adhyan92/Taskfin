package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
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
import com.example.taskfin.R
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.local.TaskStatus
import com.example.taskfin.data.local.daysLeft
import com.example.taskfin.data.local.progress
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.data.local.status
import com.example.taskfin.databinding.FragmentTaskBinding
import com.example.taskfin.databinding.ItemTaskBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class TaskFragment : Fragment() {

    private enum class Filter { ALL, SEGERA, MENDATANG, SELESAI }

    private var _binding: FragmentTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private var filter = Filter.ALL
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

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

        binding.llTaskList.removeAllViews()
        shown.forEach { binding.llTaskList.addView(createItem(it)) }

        binding.layoutEmptyState.isVisible = shown.isEmpty()
        if (tasks.isEmpty()) {
            binding.tvEmptyTitle.text = "Belum Ada Tugas"
            binding.tvEmptySub.text = "Ketuk tombol + di bawah untuk menambahkan tugas baru."
        } else {
            binding.tvEmptyTitle.text = "Tidak Ada Tugas"
            binding.tvEmptySub.text = "Tidak ada tugas pada filter ini."
        }
    }

    private fun createItem(task: Task): View {
        val item = ItemTaskBinding.inflate(layoutInflater, binding.llTaskList, false)
        val status = task.status()
        val days = task.daysLeft()

        val accent: Int
        val badgeBg: Int
        val badgeFg: Int
        val badgeText: String
        val badgeIcon: Int
        when (status) {
            TaskStatus.SEGERA -> {
                accent = 0xFFBA1A1A.toInt(); badgeBg = 0xFFFFDAD6.toInt(); badgeFg = 0xFFBA1A1A.toInt()
                badgeText = "SEGERA"; badgeIcon = R.drawable.ic_task_bolt
            }
            TaskStatus.MENDATANG -> {
                accent = 0xFF3525CD.toInt(); badgeBg = 0xFF5B4FE9.toInt(); badgeFg = 0xFFE2DFFF.toInt()
                badgeText = "MENDATANG"; badgeIcon = R.drawable.ic_task_clock
            }
            TaskStatus.SELESAI -> {
                accent = 0xFF1E824C.toInt(); badgeBg = 0xFF92F7C9.toInt(); badgeFg = 0xFF006C49.toInt()
                badgeText = "SELESAI"; badgeIcon = R.drawable.ic_task_check
            }
        }

        item.root.setCardAccent(accent)
        ViewCompat.setBackgroundTintList(item.layoutBadge, ColorStateList.valueOf(badgeBg))
        item.imgBadge.setImageResource(badgeIcon)
        item.imgBadge.imageTintList = ColorStateList.valueOf(badgeFg)
        item.tvBadge.text = badgeText
        item.tvBadge.setTextColor(badgeFg)

        item.tvTitle.text = task.title
        item.tvSubtitle.text = listOf(task.subject, task.category)
            .filter { it.isNotBlank() }.joinToString(" • ")

        if (status == TaskStatus.SELESAI) {
            item.tvTitle.paintFlags = item.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            item.tvTitle.setTextColor(0xFF6B7280.toInt())
        }

        item.tvStatusLabel.text = when {
            task.done -> "SUBMITTED"
            days < 0 -> "TERLAMBAT"
            days == 0 -> "HARI INI"
            days == 1 -> "BESOK"
            else -> "$days HARI LAGI"
        }
        item.tvStatusLabel.setTextColor(accent)
        item.tvDate.text =
            if (!task.done && days == 0) "23:59 WIB" else dateFormat.format(task.deadline)

        item.progress.isVisible = status != TaskStatus.SELESAI
        val progress = task.progress()
        item.progress.progress = progress
        val barColor = when {
            status == TaskStatus.SEGERA -> 0xFFBA1A1A.toInt()
            progress >= 30 -> 0xFF3525CD.toInt()
            else -> 0xFFC7C4F8.toInt()
        }
        item.progress.progressTintList = ColorStateList.valueOf(barColor)

        bindDoneButton(item, task, accent)

        // pensil = edit data (form Tambah Tugas dalam mode edit)
        item.btnEdit.setOnClickListener {
            findNavController().navigate(
                R.id.action_toAddTask,
                bundleOf(AddTaskFragment.ARG_TASK_ID to task.id)
            )
        }

        // tekan lama kartu = hapus
        item.root.setOnLongClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus tugas?")
                .setMessage(task.title)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ -> viewModel.delete(task.id) }
                .show()
            true
        }
        return item.root
    }

    /** Tombol bawah kartu: teksnya mengikuti kategori, mis. "Tugas selesai" / "Proyek selesai". */
    private fun bindDoneButton(item: ItemTaskBinding, task: Task, accent: Int) {
        val name = task.category.ifBlank { "Tugas" }
        val fg = if (task.done) 0xFF6B7280.toInt() else accent
        val bg = when {
            task.done -> 0xFFE5E7EB.toInt()
            accent == 0xFFBA1A1A.toInt() -> 0xFFFFDAD6.toInt()
            else -> 0xFFE2DFFF.toInt()
        }

        item.btnDone.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * resources.displayMetrics.density
            setColor(bg)
        }
        item.tvDone.text = if (task.done) "Batalkan selesai" else "$name selesai"
        item.tvDone.setTextColor(fg)
        item.imgDone.imageTintList = ColorStateList.valueOf(fg)

        item.btnDone.setOnClickListener {
            viewModel.toggleDone(task.id)
            toast(if (task.done) "$name dibuka kembali" else "$name ditandai selesai")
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