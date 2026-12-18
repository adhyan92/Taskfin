package com.example.taskfin.ui

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.IntegrationRequestPrefs
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.databinding.FragmentAddIntegrationBinding
import com.example.taskfin.databinding.ItemIntegrationCardBinding
import com.example.taskfin.databinding.ItemIntegrationEducationBinding
import com.example.taskfin.databinding.ItemIntegrationFinanceBinding
import com.example.taskfin.utils.ThemeUtils

data class IntegrationApp(
    val name: String,
    val description: String,
    val iconRes: Int,
    val popular: Boolean = false
)

class AddIntegrationFragment : Fragment() {

    private var _binding: FragmentAddIntegrationBinding? = null
    private val binding get() = _binding!!

    private val productivityApps = listOf(
        IntegrationApp("Google Calendar", "Sinkronisasi tugas dan tenggat waktu langsung ke kalender Anda.", R.drawable.ic_calendar, popular = true),
        IntegrationApp("Slack", "Dapatkan notifikasi real-time dan update status tugas di channel tim.", R.drawable.ic_chat),
        IntegrationApp("Notion", "Impor database proyek dan hubungkan dengan alur kerja TaskFin.", R.drawable.ic_puzzle)
    )

    private val financeApps = listOf(
        IntegrationApp("BCA", "Rekonsiliasi transaksi otomatis dari rekening BCA.", R.drawable.ic_bank),
        IntegrationApp("Mandiri", "Pantau arus kas bisnis langsung dari dashboard.", R.drawable.ic_bank),
        IntegrationApp("PayPal", "Terima pembayaran internasional dan catat otomatis.", R.drawable.ic_cat_keuangan),
        IntegrationApp("Xero", "Sinkronisasi invoice dan laporan keuangan bulanan.", R.drawable.ic_grid)
    )

    private val educationApps = listOf(
        IntegrationApp("Canvas", "Ambil jadwal tugas kuliah.", R.drawable.ic_book),
        IntegrationApp("Moodle", "Sinkronisasi materi pembelajaran.", R.drawable.ic_cat_akademik),
        IntegrationApp("Google Classroom", "Update pengumuman kelas.", R.drawable.ic_cat_organisasi)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddIntegrationBinding.inflate(inflater, container, false)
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

        renderAll("")

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderAll(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnRequest.setOnClickListener { submitRequest() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
        }
    }

    private fun renderAll(query: String) {
        val q = query.trim().lowercase()

        val filteredProductivity = productivityApps.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
        val filteredFinance = financeApps.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
        val filteredEducation = educationApps.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }

        binding.sectionProductivity.visibility = if (filteredProductivity.isEmpty()) View.GONE else View.VISIBLE
        binding.sectionFinance.visibility = if (filteredFinance.isEmpty()) View.GONE else View.VISIBLE
        binding.sectionEducation.visibility = if (filteredEducation.isEmpty()) View.GONE else View.VISIBLE

        binding.llProductivity.removeAllViews()
        filteredProductivity.forEach { app ->
            val item = ItemIntegrationCardBinding.inflate(layoutInflater, binding.llProductivity, false)
            item.imgIcon.setImageResource(app.iconRes)
            item.tvTitle.text = app.name
            item.tvDesc.text = app.description
            item.tvBadge.visibility = if (app.popular) View.VISIBLE else View.GONE
            item.btnConnect.setOnClickListener { showComingSoonDialog(app.name) }
            binding.llProductivity.addView(item.root)
        }

        binding.llFinance.removeAllViews()
        filteredFinance.forEach { app ->
            val item = ItemIntegrationFinanceBinding.inflate(layoutInflater, binding.llFinance, false)
            item.imgIcon.setImageResource(app.iconRes)
            item.tvTitle.text = app.name
            item.tvDesc.text = app.description
            item.btnPlus.setOnClickListener { showComingSoonDialog(app.name) }
            binding.llFinance.addView(item.root)
        }

        binding.llEducation.removeAllViews()
        filteredEducation.forEach { app ->
            val item = ItemIntegrationEducationBinding.inflate(layoutInflater, binding.llEducation, false)
            item.imgIcon.setImageResource(app.iconRes)
            item.tvTitle.text = app.name
            item.tvDesc.text = app.description
            item.btnLink.setOnClickListener { showComingSoonDialog(app.name) }
            binding.llEducation.addView(item.root)
        }
    }

    private fun showComingSoonDialog(appName: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(appName)
            .setMessage("Integrasi dengan $appName belum tersedia di versi TaskFin ini. Fitur ini akan hadir di pembaruan mendatang.")
            .setPositiveButton("Oke", null)
            .show()
    }

    private fun submitRequest() {
        val appName = binding.etRequestApp.text.toString().trim()
        if (appName.isEmpty()) {
            binding.etRequestApp.error = "Tulis nama aplikasi dulu"
            return
        }
        IntegrationRequestPrefs.addRequest(requireContext(), appName)
        binding.etRequestApp.setText("")
        Toast.makeText(requireContext(), "Permintaan \"$appName\" disimpan, terima kasih!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}