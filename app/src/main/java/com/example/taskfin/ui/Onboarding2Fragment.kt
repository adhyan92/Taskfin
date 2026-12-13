package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentOnboarding2Binding

class Onboarding2Fragment : Fragment() {

    private var _binding: FragmentOnboarding2Binding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboarding2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lanjut dan Lewati sama-sama menuju Login
        val toLogin = View.OnClickListener {
            findNavController().navigate(R.id.loginFragment)
        }
        binding.btnLanjut.setOnClickListener(toLogin)
        binding.tvLewati.setOnClickListener(toLogin)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}