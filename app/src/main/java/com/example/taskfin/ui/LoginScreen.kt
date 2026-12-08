package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentLoginBinding
import com.example.taskfin.viewmodel.ProfileViewModel
import com.example.taskfin.viewmodel.ViewModelFactory

class LoginScreen : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan email dan kata sandi", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Login Berhasil!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(LoginScreenDirections.actionLoginFragmentToDashboardFragment())
            }
        }

        binding.btnGoogle.setOnClickListener {
            Toast.makeText(requireContext(), "Login Google Berhasil", Toast.LENGTH_SHORT).show()
            findNavController().navigate(LoginScreenDirections.actionLoginFragmentToDashboardFragment())
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(LoginScreenDirections.actionLoginFragmentToRegisterFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
