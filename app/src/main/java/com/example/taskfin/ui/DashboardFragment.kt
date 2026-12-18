package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.taskfin.data.local.ThemePrefs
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
import coil.load
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.R
import com.example.taskfin.data.local.Expense
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.local.TaskStatus
import com.example.taskfin.data.local.progress
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.data.local.status
import com.example.taskfin.databinding.FragmentDashboardBinding
import com.example.taskfin.databinding.ItemTaskBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()
    private val taskViewModel: TaskViewModel by activityViewModels()
    private val expenseViewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // bar bawah tidak tertutup tombol navigasi sistem
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        binding.tvGreeting.text = greeting()
        applyLogoGradient()
        showProfilePhoto()

        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_toSettings)
        }
        binding.imgAvatar.setOnClickListener {
            findNavController().navigate(R.id.action_toProfile)
        }

        // Tambah Tugas -> form tambah tugas, Daftar Tugas / Lihat Semua -> daftar tugas
        binding.btnTambahTugas.setOnClickListener {
            findNavController().navigate(R.id.action_toAddTask)
        }
        val openTaskList = View.OnClickListener {
            findNavController().navigate(R.id.action_toTask)
        }
        binding.btnDaftarTugas.setOnClickListener(openTaskList)
        binding.tvLihatSemua.setOnClickListener(openTaskList)
        listOf(
            binding.featureSharing, binding.featureIntegrasi, binding.featureAnalisis
        ).forEach { it.setOnClickListener { comingSoon() } }
        binding.featureSync.setOnClickListener {
            findNavController().navigate(R.id.action_toSync)
        }

        binding.btnLaporan.setOnClickListener {
            findNavController().navigate(R.id.action_toFinance)
        }
        binding.btnInputBaru.setOnClickListener {
            findNavController().navigate(R.id.action_toFinance)
        }

        binding.featureIntegrasi.setOnClickListener {
            findNavController().navigate(R.id.action_toIntegrationApi)
        }

        binding.featureCalendar.setOnClickListener {
            findNavController().navigate(R.id.action_toCalendar)
        }

        showTaskSummary()
        showTodayTasks()
        showFinanceCard()

        setupBottomBar(binding.bottomBar, binding.bottomBar.navHome)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    /** Ringkasan di kartu Tugas Kuliah, ikut berubah saat tugas ditambah/dihapus. */
    private fun showTaskSummary() {
        viewLifecycleOwner.lifecycleScope.launch {
            taskViewModel.tasks.collect { tasks ->
                val active = tasks.filter { !it.done }
                val urgent = active.count { it.status() == TaskStatus.SEGERA }

                binding.tvTugasJudul.text =
                    if (active.isEmpty()) getString(R.string.task_empty)
                    else getString(R.string.task_active_count, active.size)
                binding.tvTugasSub.text = active.minByOrNull { it.deadline }?.title.orEmpty()
                binding.tvTugasJumlah.text = if (active.isEmpty()) "" else active.size.toString()
                binding.tvDeadlineBadge.text = when {
                    active.isEmpty() -> getString(R.string.badge_no_deadline)
                    urgent == 0 -> getString(R.string.badge_not_urgent)
                    else -> getString(R.string.badge_urgent_count, urgent)
                }
            }
        }
    }

    /** Daftar Tugas Hari Ini: hanya tugas yang deadline-nya hari ini. */
    private fun showTodayTasks() {
        viewLifecycleOwner.lifecycleScope.launch {
            taskViewModel.tasks.collect { tasks ->
                val today = tasks.filter { isToday(it.deadline) }
                    .sortedWith(compareBy({ it.done }, { it.title }))

                binding.llTodayTasks.removeAllViews()
                today.forEach { binding.llTodayTasks.addView(createTodayItem(it)) }
                binding.tvNoTaskToday.isVisible = today.isEmpty()
            }
        }
    }

    private fun isToday(time: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = time }
        val b = Calendar.getInstance()
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun createTodayItem(task: Task): View {
        val item = ItemTaskBinding.inflate(layoutInflater, binding.llTodayTasks, false)
        val status = task.status()

        val accent: Int
        val badgeBg: Int
        val badgeFg: Int
        val badgeText: String
        val badgeIcon: Int
        when (status) {
            TaskStatus.SEGERA -> {
                accent = 0xFFBA1A1A.toInt(); badgeBg = 0xFFFFDAD6.toInt(); badgeFg = 0xFFBA1A1A.toInt()
                badgeText = getString(R.string.status_segera); badgeIcon = R.drawable.ic_task_bolt
            }
            TaskStatus.MENDATANG -> {
                accent = 0xFF3525CD.toInt(); badgeBg = 0xFF5B4FE9.toInt(); badgeFg = 0xFFE2DFFF.toInt()
                badgeText = getString(R.string.status_mendatang); badgeIcon = R.drawable.ic_task_clock
            }
            TaskStatus.SELESAI -> {
                accent = 0xFF1E824C.toInt(); badgeBg = 0xFF92F7C9.toInt(); badgeFg = 0xFF006C49.toInt()
                badgeText = getString(R.string.status_selesai); badgeIcon = R.drawable.ic_task_check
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

        item.tvStatusLabel.text = if (task.done) getString(R.string.label_submitted) else getString(R.string.label_hari_ini)
        item.tvStatusLabel.setTextColor(accent)
        item.tvDate.text = if (task.done) getString(R.string.label_today_date) else getString(R.string.label_today_time)

        item.progress.isVisible = status != TaskStatus.SELESAI
        val progress = task.progress()
        item.progress.progress = progress
        item.progress.progressTintList = ColorStateList.valueOf(
            if (status == TaskStatus.SEGERA) 0xFFBA1A1A.toInt() else 0xFF3525CD.toInt()
        )

        bindTodayDoneButton(item, task, accent)

        item.btnEdit.setOnClickListener {
            findNavController().navigate(
                R.id.action_toAddTask,
                bundleOf(AddTaskFragment.ARG_TASK_ID to task.id)
            )
        }
        item.root.setOnLongClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.confirm_delete_task_title))
                .setMessage(task.title)
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .setPositiveButton(getString(R.string.btn_delete)) { _, _ -> taskViewModel.delete(task.id) }
                .show()
            true
        }
        return item.root
    }

    private fun bindTodayDoneButton(item: ItemTaskBinding, task: Task, accent: Int) {
        val name = task.category.ifBlank { getString(R.string.default_task_category) }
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
        item.tvDone.text = if (task.done) getString(R.string.btn_cancel_done) else getString(R.string.done_suffix, name)
        item.tvDone.setTextColor(fg)
        item.imgDone.imageTintList = ColorStateList.valueOf(fg)
        item.btnDone.setOnClickListener { taskViewModel.toggleDone(task.id) }
    }

    /** Kartu Keuangan: sisa saldo dan alokasi, sama perhitungannya dengan halaman Keuangan. */
    private fun showFinanceCard() {
        viewLifecycleOwner.lifecycleScope.launch {
            combine(expenseViewModel.expenses, expenseViewModel.budget) { e, b -> e to b }
                .collect { (expenses, budget) -> renderFinanceCard(expenses, budget) }
        }
    }

    private fun renderFinanceCard(expenses: List<Expense>, budget: Long) {
        val month = expenses.thisMonth()
        val spent = month.sumOf { it.amount }
        val remaining = (budget - spent).coerceAtLeast(0L)
        val usedPercent = if (budget > 0) ((spent * 100) / budget).toInt().coerceIn(0, 100) else 0

        binding.tvSaldo.text = remaining.toRupiah()
        binding.tvAnggaran.text = getString(R.string.budget_used_percent, usedPercent)
        binding.progressAnggaran.progress = usedPercent
    }

    private fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 11 -> getString(R.string.greeting_morning)
            hour < 15 -> getString(R.string.greeting_afternoon)
            hour < 18 -> getString(R.string.greeting_evening)
            else -> getString(R.string.greeting_night)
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

    private fun showProfilePhoto() {
        binding.imgAvatar.clipToOutline = true
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.profileImageUri.collect { uri ->
                if (uri != null) {
                    binding.imgAvatar.setPadding(0, 0, 0, 0)
                    binding.imgAvatar.load(uri)
                }
                binding.viewAvatarRing.setBackgroundResource(
                    if (uri != null) R.drawable.bg_avatar_ring_active else R.drawable.bg_avatar_ring
                )
            }
        }
    }

    private fun comingSoon() {
        Toast.makeText(requireContext(), getString(R.string.feature_coming_soon), Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}