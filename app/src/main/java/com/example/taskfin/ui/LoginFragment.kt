package com.example.taskfin.ui

import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentLoginBinding
import com.example.taskfin.utils.GoogleAuthHelper
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()
    private var isPasswordVisible = false

    private val taskViewModel: TaskViewModel by activityViewModels()
    private val expenseViewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isPasswordVisible = false
        binding.edtPassword.typeface = binding.edtEmail.typeface

        // tombol back di Lupa Password kembali ke Login
        val backToLogin = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                showForgot(false)
                isEnabled = false
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backToLogin)

        binding.tvLupa.setOnClickListener {
            showForgot(true)
            backToLogin.isEnabled = true
        }

        binding.btnKirimReset.setOnClickListener {
            val email = binding.edtForgotEmail.text.toString()
            if (email.isBlank()) {
                toast("Masukkan alamat email terlebih dahulu")
            } else {
                toast("Tautan pemulihan dikirim ke $email")
                showForgot(false)
                backToLogin.isEnabled = false
            }
        }

        binding.btnTogglePassword.setOnClickListener { togglePassword() }
        binding.btnMasuk.setOnClickListener { login() }
        binding.tvDaftar.setOnClickListener { openRegister() }
        binding.btnGoogle.setOnClickListener { signInWithGoogle() }
    }

    private fun login() {
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()

        if (email.isBlank() || password.isBlank()) {
            toast("Mohon isi email dan kata sandi")
            return
        }

        binding.btnMasuk.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val error = viewModel.login(email, password)
            if (_binding == null) return@launch
            binding.btnMasuk.isEnabled = true
            if (error == null) {
                taskViewModel.refresh()
                expenseViewModel.refresh()
                openDashboard()
            } else {
                showInfoDialog("Gagal Masuk", error)
            }
        }
    }

    private fun openDashboard() {
        findNavController().navigate(R.id.action_toDashboardRoot)
    }

    private fun openRegister() {
        findNavController().navigate(R.id.action_toRegister)
    }

    private fun showForgot(show: Boolean) {
        binding.layoutForgot.isVisible = show
        binding.layoutLogin.isVisible = !show
    }

    private fun togglePassword() {
        isPasswordVisible = !isPasswordVisible
        binding.edtPassword.transformationMethod =
            if (isPasswordVisible) HideReturnsTransformationMethod.getInstance()
            else PasswordTransformationMethod.getInstance()
        binding.btnTogglePassword.setImageResource(
            if (isPasswordVisible) R.drawable.ic_visibilityon else R.drawable.ic_visibilityoff
        )
        binding.edtPassword.setSelection(binding.edtPassword.text.length)
    }

    private fun signInWithGoogle() {
        viewLifecycleOwner.lifecycleScope.launch {
            GoogleAuthHelper(requireActivity()).signInWithGoogle(
                webClientId = WEB_CLIENT_ID,
                onSuccess = { googleEmail, googleName ->
                    // layar sudah ditutup saat Google merespons: jangan lanjut
                    if (_binding == null) return@signInWithGoogle

                    viewModel.setRegisterData(googleName, googleEmail)
                    if (viewModel.isEmailRegistered(googleEmail)) {
                        viewModel.markLoggedIn()
                        toast("Selamat datang kembali, $googleName!")
                        openDashboard()
                    } else {
                        toast("Akun belum terdaftar. Silakan lengkapi pendaftaran.")
                        openRegister()
                    }
                },
                onError = { message -> toast(message) }
            )
        }
    }

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val WEB_CLIENT_ID =
            "836256864311-t7skmj5mes5sd98jtni2pbtnpm1qfmst.apps.googleusercontent.com"
    }
}