package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentRegisterBinding
import com.example.taskfin.viewmodel.ProfileViewModel
import com.example.taskfin.viewmodel.ViewModelFactory

class RegisterScreen : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Konfirmasi kata sandi tidak cocok", Toast.LENGTH_SHORT).show()
            } else if (!binding.cbTerms.isChecked) {
                Toast.makeText(requireContext(), "Anda harus menyetujui Syarat & Ketentuan", Toast.LENGTH_SHORT).show()
            } else {
                profileViewModel.setRegisterData(name, email, password)
                Toast.makeText(requireContext(), "Akun berhasil didaftarkan!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(RegisterScreenDirections.actionRegisterFragmentToInputPersonalDataFragment())
            }
        }

        binding.tvLogin.setOnClickListener {
            findNavController().navigate(RegisterScreenDirections.actionRegisterFragmentToLoginFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
