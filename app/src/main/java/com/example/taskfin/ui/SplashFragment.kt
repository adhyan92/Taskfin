package com.example.taskfin.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.data.local.UserPrefs
import com.example.taskfin.databinding.FragmentSplashBinding
import com.example.taskfin.util.NetworkSimulator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private lateinit var networkSimulator: NetworkSimulator

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        networkSimulator = NetworkSimulator(requireContext().applicationContext)
        startLoading()
    }

    private fun startLoading() {
        binding.progressSplash.progress = 0
        binding.tvProgressStatus.text = "Memuat 0%"
        binding.tvProgressStatus.setTextColor(Color.parseColor("#CCFFFFFF"))
        binding.tvProgressStatus.setOnClickListener(null)

        viewLifecycleOwner.lifecycleScope.launch {
            var reachedFull = false

            networkSimulator.fetchRealtimeData()
                .catch { error -> handleConnectionError(error) }
                .collect { percent ->
                    if (_binding == null) return@collect
                    binding.progressSplash.progress = percent
                    binding.tvProgressStatus.text = "Memuat $percent%"
                    if (percent >= 100) reachedFull = true
                }

            if (reachedFull && _binding != null) {
                delay(500) // jeda sejenak di 100% sebelum pindah halaman
                navigateNext()
            }
        }
    }

    private fun handleConnectionError(error: Throwable) {
        if (_binding == null) return
        binding.tvProgressStatus.text = "Koneksi terputus. Ketuk untuk mencoba lagi."
        binding.tvProgressStatus.setTextColor(Color.parseColor("#FF6B6B"))
        binding.tvProgressStatus.setOnClickListener { startLoading() }
    }

    private fun navigateNext() {
        val session = com.example.taskfin.data.local.Session(requireContext())
        val target = when {
            session.isLoggedIn -> R.id.action_toDashboardRoot
            session.userId != -1L -> R.id.action_toLoginRoot
            else -> R.id.action_toOnboarding1Root
        }
        findNavController().navigate(target)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}