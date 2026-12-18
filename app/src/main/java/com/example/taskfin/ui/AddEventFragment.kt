package com.example.taskfin.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.AppDatabase
import com.example.taskfin.data.local.EventEntity
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.databinding.FragmentAddEventBinding
import com.example.taskfin.util.ReminderScheduler
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEventFragment : Fragment() {

    private var _binding: FragmentAddEventBinding? = null
    private val binding get() = _binding!!

    private var editingEventId: Long? = null
    private var selectedCategory = "Akademik"
    private val dateCalendar = Calendar.getInstance()
    private var startHour = 9
    private var startMinute = 0
    private var endHour = 11
    private var endMinute = 30

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEventBinding.inflate(inflater, container, false)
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

        updateDateText()
        updateTimeText()
        selectCategory("Akademik")

        val eventId = arguments?.getLong("eventId", -1L) ?: -1L
        if (eventId > 0) {
            editingEventId = eventId
            loadExistingEvent(eventId)
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.chipAkademik.setOnClickListener { selectCategory("Akademik") }
        binding.chipOrganisasi.setOnClickListener { selectCategory("Organisasi") }
        binding.chipKeuangan.setOnClickListener { selectCategory("Keuangan") }
        binding.chipLainnya.setOnClickListener { selectCategory("Lainnya") }

        binding.fieldDate.setOnClickListener { showDatePicker() }
        binding.fieldStartTime.setOnClickListener { showTimePicker(isStart = true) }
        binding.fieldEndTime.setOnClickListener { showTimePicker(isStart = false) }

        binding.btnSaveEvent.setOnClickListener { saveEvent() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
        }
    }

    private fun loadExistingEvent(id: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            val event = AppDatabase.get(requireContext()).eventDao().getById(id) ?: return@launch
            binding.etTitle.setText(event.title)
            binding.etLocation.setText(event.location)
            binding.etNote.setText(event.note)
            binding.switchReminder.isChecked = event.reminderEnabled
            selectCategory(event.category)

            dateCalendar.timeInMillis = event.date
            updateDateText()

            val start = event.startTime.split(":")
            startHour = start.getOrNull(0)?.toIntOrNull() ?: 9
            startMinute = start.getOrNull(1)?.toIntOrNull() ?: 0
            val end = event.endTime.split(":")
            endHour = end.getOrNull(0)?.toIntOrNull() ?: 11
            endMinute = end.getOrNull(1)?.toIntOrNull() ?: 30
            updateTimeText()
        }
    }

    private fun selectCategory(category: String) {
        selectedCategory = category
        val chips = listOf(
            Triple(binding.chipAkademik, binding.imgChipAkademik, binding.tvChipAkademik) to "Akademik",
            Triple(binding.chipOrganisasi, binding.imgChipOrganisasi, binding.tvChipOrganisasi) to "Organisasi",
            Triple(binding.chipKeuangan, binding.imgChipKeuangan, binding.tvChipKeuangan) to "Keuangan",
            Triple(binding.chipLainnya, binding.imgChipLainnya, binding.tvChipLainnya) to "Lainnya"
        )
        chips.forEach { (triple, name) ->
            val (container, icon, text) = triple
            val isSelected = name == category
            container.setBackgroundResource(
                if (isSelected) R.drawable.bg_chip_category_selected
                else R.drawable.bg_chip_category_unselected
            )
            val iconColor = if (isSelected) Color.WHITE else Color.parseColor("#7C3AED")
            val textColor = if (isSelected) Color.WHITE else Color.parseColor("#1B1B24")
            icon.setColorFilter(iconColor)
            text.setTextColor(textColor)
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                dateCalendar.set(year, month, day)
                updateDateText()
            },
            dateCalendar.get(Calendar.YEAR),
            dateCalendar.get(Calendar.MONTH),
            dateCalendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(isStart: Boolean) {
        val hour = if (isStart) startHour else endHour
        val minute = if (isStart) startMinute else endMinute
        TimePickerDialog(
            requireContext(),
            { _, h, m ->
                if (isStart) {
                    startHour = h; startMinute = m
                } else {
                    endHour = h; endMinute = m
                }
                updateTimeText()
            },
            hour, minute, true
        ).show()
    }

    private fun updateDateText() {
        val format = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
        binding.tvDate.text = format.format(dateCalendar.time)
    }

    private fun updateTimeText() {
        binding.tvStartTime.text = "%02d:%02d".format(startHour, startMinute)
        binding.tvEndTime.text = "%02d:%02d".format(endHour, endMinute)
    }

    private fun saveEvent() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.etTitle.error = "Judul event wajib diisi"
            return
        }
        val startTotal = startHour * 60 + startMinute
        val endTotal = endHour * 60 + endMinute
        if (endTotal <= startTotal) {
            Toast.makeText(requireContext(), "Waktu selesai harus setelah waktu mulai", Toast.LENGTH_SHORT).show()
            return
        }

        val dayOnly = Calendar.getInstance().apply {
            timeInMillis = dateCalendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val event = EventEntity(
            id = editingEventId ?: 0,
            title = title,
            category = selectedCategory,
            date = dayOnly,
            startTime = "%02d:%02d".format(startHour, startMinute),
            endTime = "%02d:%02d".format(endHour, endMinute),
            location = binding.etLocation.text.toString().trim(),
            reminderEnabled = binding.switchReminder.isChecked,
            note = binding.etNote.text.toString().trim()
        )

        viewLifecycleOwner.lifecycleScope.launch {
            val dao = AppDatabase.get(requireContext()).eventDao()
            val savedId = if (editingEventId != null) {
                dao.update(event)
                editingEventId!!
            } else {
                dao.insert(event)
            }
            val savedEvent = event.copy(id = savedId)
            ReminderScheduler.schedule(requireContext(), savedEvent)
            Toast.makeText(requireContext(), "Event disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}