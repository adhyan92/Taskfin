package com.example.taskfin.ui

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.taskfin.data.local.SyncPrefs
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.databinding.FragmentSyncBinding
import com.example.taskfin.utils.ThemeUtils
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

class SyncFragment : Fragment() {

    private var _binding: FragmentSyncBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSyncBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnKembali.setOnClickListener { findNavController().popBackStack() }
        binding.btnSyncNow.setOnClickListener {
            SyncPrefs.setLastSync(requireContext(), System.currentTimeMillis())
            render()
        }

        render()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    private fun render() {
        binding.tvDevice.text = "${Build.MANUFACTURER} ${Build.MODEL}"
            .replaceFirstChar { it.uppercase() }
        binding.tvStorage.text = formatFileSize(calculateStorageSize())

        val lastSync = SyncPrefs.getLastSync(requireContext())
        binding.tvLastSync.text = if (lastSync <= 0L) {
            "Data tersimpan di perangkat ini sejak pertama kali dibuka"
        } else {
            "Terakhir disinkronkan: ${relativeTime(lastSync)}"
        }
    }

    /** Ukuran total data aplikasi (database + preferensi) yang tersimpan di perangkat. */
    private fun calculateStorageSize(): Long {
        val dataDir = requireContext().filesDir.parentFile ?: return 0L
        return dataDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.size - 1)
        val value = bytes / 1024.0.pow(digitGroups.toDouble())
        return String.format(Locale("id", "ID"), "%.1f %s", value, units[digitGroups])
    }

    private fun relativeTime(timestamp: Long): String {
        val minutes = (System.currentTimeMillis() - timestamp) / 60000
        return when {
            minutes < 1 -> "baru saja"
            minutes < 60 -> "$minutes menit yang lalu"
            minutes < 1440 -> "${minutes / 60} jam yang lalu"
            else -> "${minutes / 1440} hari yang lalu"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}