package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.databinding.FragmentIntegrationApiBinding
import com.example.taskfin.utils.ThemeUtils

class IntegrationApiFragment : Fragment() {

    private var _binding: FragmentIntegrationApiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIntegrationApiBinding.inflate(inflater, container, false)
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
        binding.btnSettingsIntegration.setOnClickListener {
            findNavController().navigate(R.id.action_toAddIntegration)
        }
        binding.btnAddIntegration.setOnClickListener {
            findNavController().navigate(R.id.action_toAddIntegration)
        }
        binding.tvSeeAllDocs.setOnClickListener {
            Toast.makeText(requireContext(), "Dokumentasi integrasi belum tersedia", Toast.LENGTH_SHORT).show()
        }

        // Jujur: belum ada integrasi pihak ketiga yang benar-benar tersambung di app ini.
        binding.tvApiCalls.text = "0"
        binding.tvActiveIntegrations.text = "0"
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}