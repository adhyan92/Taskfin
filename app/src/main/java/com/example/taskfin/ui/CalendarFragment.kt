package com.example.taskfin.ui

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
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskfin.R
import com.example.taskfin.data.local.EventEntity
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.data.local.categoryColorFor
import com.example.taskfin.data.local.startTimestamp
import com.example.taskfin.databinding.FragmentCalendarBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val eventViewModel: EventViewModel by activityViewModels()

    private val calendar = Calendar.getInstance()
    private var selectedDay: Long? = null
    private var events: List<EventEntity> = emptyList()

    private lateinit var adapter: EventAdapter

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

        setupRecyclerView()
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

    private fun setupRecyclerView() {
        adapter = EventAdapter { event ->
            findNavController().navigate(
                R.id.action_toAddEvent,
                Bundle().apply { putLong("eventId", event.id) }
            )
        }
        binding.rvUpcomingEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcomingEvents.adapter = adapter
        binding.rvUpcomingEvents.isNestedScrollingEnabled = false

        val swipeCallback = object : SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val event = adapter.eventAt(position)
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus event?")
                    .setMessage(event.title)
                    .setNegativeButton("Batal") { _, _ -> adapter.notifyItemChanged(position) }
                    .setOnCancelListener { adapter.notifyItemChanged(position) }
                    .setPositiveButton("Hapus") { _, _ -> eventViewModel.delete(event.id) }
                    .show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvUpcomingEvents)
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            eventViewModel.events.collect { list ->
                events = list.sortedBy { it.startTimestamp() }
                renderMonth()
                renderUpcoming(events)
            }
        }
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
            val cellColor = events.firstOrNull { startOfDay(it.date) == cellDay }
                ?.let { categoryColorFor(it.category) }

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
                renderUpcoming(events)
            }
            binding.gridDays.addView(cell)
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private fun renderUpcoming(items: List<EventEntity>) {
        val now = System.currentTimeMillis()
        val filtered = items.filter { event ->
            val matchesDay = selectedDay == null || startOfDay(event.date) == selectedDay
            val isUpcoming = selectedDay != null || event.startTimestamp() >= now - 60_000
            matchesDay && isUpcoming
        }

        binding.tvEmptyEvents.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvEventCount.text = "${filtered.size} Acara"
        adapter.submitList(filtered)
    }

    private fun showFilterDialog() {
        val categories = arrayOf("Semua", "Akademik", "Organisasi", "Keuangan", "Lainnya")
        AlertDialog.Builder(requireContext())
            .setTitle("Filter berdasarkan kategori")
            .setItems(categories) { _, index ->
                val chosen = categories[index]
                renderUpcoming(
                    if (chosen == "Semua") events
                    else events.filter { it.category == chosen }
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