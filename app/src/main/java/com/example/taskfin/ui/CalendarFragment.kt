package com.example.taskfin.ui

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.AppDatabase
import com.example.taskfin.data.local.EventEntity
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.data.local.categoryColorFor
import com.example.taskfin.data.local.startTimestamp
import com.example.taskfin.databinding.FragmentCalendarBinding
import com.example.taskfin.databinding.ItemCalendarEventBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class AgendaItem(
    val date: Long,
    val startTimestamp: Long,
    val title: String,
    val subtitle: String,
    val color: Int
) {
    class FromTask(val task: Task) : AgendaItem(
        date = task.deadline,
        startTimestamp = task.deadline,
        title = task.title,
        subtitle = task.subject,
        color = Color.parseColor("#7C3AED")
    )

    class FromEvent(val event: EventEntity) : AgendaItem(
        date = event.date,
        startTimestamp = event.startTimestamp(),
        title = event.title,
        subtitle = event.location.ifBlank { event.category },
        color = categoryColorFor(event.category)
    )
}

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val calendar = Calendar.getInstance()
    private var selectedDay: Long? = null
    private var agendaItems: List<AgendaItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.header) { v, insets ->
            val statusBarHeight = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars()).top
            val extraPx = (16 * resources.displayMetrics.density).toInt()
            v.setPadding(v.paddingLeft, statusBarHeight + extraPx, v.paddingRight, v.paddingBottom)
            insets
        }
        binding.header.requestApplyInsets()

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnPrevMonth.setOnClickListener { calendar.add(Calendar.MONTH, -1); renderMonth() }
        binding.btnNextMonth.setOnClickListener { calendar.add(Calendar.MONTH, 1); renderMonth() }
        binding.btnAddEvent.setOnClickListener { findNavController().navigate(R.id.action_toAddEvent) }
        binding.btnExport.setOnClickListener {
            Toast.makeText(requireContext(), "Fitur ekspor jadwal belum tersedia", Toast.LENGTH_SHORT).show()
        }
        binding.btnFilter.setOnClickListener { showFilterDialog() }

        renderWeekdayHeader()
        renderMonth()
        observeData()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
        }
    }

    private fun observeData() {
        val db = AppDatabase.get(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            combine(db.taskDao().observeAll(), db.eventDao().observeAll()) { tasks, events ->
                buildAgenda(tasks, events)
            }.collect { items ->
                agendaItems = items
                renderMonth()
                renderUpcoming(items)
            }
        }
    }

    private fun buildAgenda(tasks: List<Task>, events: List<EventEntity>): List<AgendaItem> {
        val fromTasks = tasks.filter { !it.done }.map { AgendaItem.FromTask(it) }
        val fromEvents = events.map { AgendaItem.FromEvent(it) }
        return (fromTasks + fromEvents).sortedBy { it.startTimestamp }
    }

    private fun startOfDay(time: Long): Long = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun renderWeekdayHeader() {
        val labels = listOf("S", "M", "T", "W", "T", "F", "S")
        binding.gridWeekdays.removeAllViews()
        labels.forEach { label ->
            val tv = TextView(requireContext()).apply {
                text = label
                textSize = 13f
                setTextColor(Color.parseColor("#777587"))
                gravity = Gravity.CENTER
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
            }
            binding.gridWeekdays.addView(tv)
        }
    }

    private fun renderMonth() {
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        binding.tvMonthYear.text = monthFormat.format(calendar.time).replaceFirstChar { it.uppercase() }

        val monthStart = calendar.clone() as Calendar
        monthStart.set(Calendar.DAY_OF_MONTH, 1)
        val firstWeekday = monthStart.get(Calendar.DAY_OF_WEEK) - 1

        val gridStart = monthStart.clone() as Calendar
        gridStart.add(Calendar.DAY_OF_MONTH, -firstWeekday)

        val today = startOfDay(System.currentTimeMillis())

        binding.gridDays.removeAllViews()
        val cursor = gridStart.clone() as Calendar
        repeat(42) {
            val cellDay = startOfDay(cursor.timeInMillis)
            val isCurrentMonth = cursor.get(Calendar.MONTH) == calendar.get(Calendar.MONTH)
            val dayNumber = cursor.get(Calendar.DAY_OF_MONTH)
            val cellColor = agendaItems.firstOrNull { startOfDay(it.date) == cellDay }?.color

            val cell = FrameLayout(requireContext()).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dpToPx(44)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
            }
            val tv = TextView(requireContext()).apply {
                text = dayNumber.toString()
                gravity = Gravity.CENTER
                textSize = 15f
                layoutParams = FrameLayout.LayoutParams(dpToPx(32), dpToPx(32), Gravity.CENTER)
                setTextColor(
                    when {
                        !isCurrentMonth -> Color.parseColor("#C7C6D6")
                        cellDay == today -> Color.WHITE
                        cellColor != null -> cellColor
                        else -> Color.parseColor("#1B1B24")
                    }
                )
                background = when {
                    cellDay == today -> GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.parseColor("#0F1729")) }
                    cellDay == selectedDay -> GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.parseColor("#7C3AED")) }
                    cellColor != null && isCurrentMonth -> GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(withAlpha(cellColor, 40)) }
                    else -> null
                }
            }
            cell.addView(tv)
            cell.setOnClickListener {
                selectedDay = if (selectedDay == cellDay) null else cellDay
                renderMonth()
                renderUpcoming(agendaItems)
            }
            binding.gridDays.addView(cell)
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private fun renderUpcoming(items: List<AgendaItem>) {
        val now = System.currentTimeMillis()
        val filtered = items.filter { item ->
            val matchesDay = selectedDay == null || startOfDay(item.date) == selectedDay
            val isUpcoming = selectedDay != null || item.startTimestamp >= now - 60_000
            matchesDay && isUpcoming
        }

        binding.llUpcomingEvents.removeAllViews()
        binding.tvEmptyEvents.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvEventCount.text = "${filtered.size} Acara"

        val timeFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
        filtered.forEach { item ->
            val itemBinding = ItemCalendarEventBinding.inflate(layoutInflater, binding.llUpcomingEvents, false)
            itemBinding.tvEventTitle.text = item.title
            itemBinding.tvEventSubtitle.text = item.subtitle
            itemBinding.accentBar.setBackgroundColor(item.color)
            when (item) {
                is AgendaItem.FromTask -> {
                    itemBinding.tvStartTime.text = "Tugas"
                    itemBinding.tvEndTime.text = timeFormat.format(Date(item.task.deadline))
                    itemBinding.root.setOnClickListener { findNavController().navigate(R.id.action_toTask) }
                }
                is AgendaItem.FromEvent -> {
                    itemBinding.tvStartTime.text = item.event.startTime
                    itemBinding.tvEndTime.text = item.event.endTime
                    itemBinding.root.setOnClickListener {
                        findNavController().navigate(
                            R.id.action_toAddEvent,
                            Bundle().apply { putLong("eventId", item.event.id) }
                        )
                    }
                }
            }
            binding.llUpcomingEvents.addView(itemBinding.root)
        }
    }

    private fun showFilterDialog() {
        val categories = arrayOf("Semua", "Akademik", "Organisasi", "Keuangan", "Lainnya")
        AlertDialog.Builder(requireContext())
            .setTitle("Filter berdasarkan kategori")
            .setItems(categories) { _, index ->
                val chosen = categories[index]
                renderUpcoming(
                    if (chosen == "Semua") agendaItems
                    else agendaItems.filter { (it as? AgendaItem.FromEvent)?.event?.category == chosen }
                )
            }
            .show()
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}