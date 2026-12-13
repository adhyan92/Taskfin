package com.example.taskfin.ui

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.method.HideReturnsTransformationMethod
import android.text.method.LinkMovementMethod
import android.text.method.PasswordTransformationMethod
import android.text.style.ClickableSpan
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.taskfin.utils.GoogleAuthHelper
import com.example.taskfin.R
import androidx.navigation.fragment.findNavController
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.databinding.FragmentRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()
    private var isSocialAccount = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.edtPassword.typeface = binding.edtEmail.typeface
        binding.edtKonfirmasi.typeface = binding.edtEmail.typeface
        if (isSocialAccount) lockAccountFields()
        setupAgreementText()

        binding.btnLihatPassword.setOnClickListener {
            togglePassword(binding.edtPassword, binding.btnLihatPassword)
        }
        binding.btnLihatKonfirmasi.setOnClickListener {
            togglePassword(binding.edtKonfirmasi, binding.btnLihatKonfirmasi)
        }
        binding.btnDaftar.setOnClickListener { register() }
        binding.btnGoogle.setOnClickListener { signInWithGoogle() }
        binding.btnApple.setOnClickListener { signInWithApple() }
        binding.tvMasuk.setOnClickListener { findNavController().popBackStack() }
    }

    private fun register() {
        val name = binding.edtNama.text.toString().trim()
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()

        when {
            name.isBlank() || email.isBlank() || password.isBlank() ->
                toast("Mohon lengkapi semua data")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                toast("Format email tidak valid")
            password.length < 6 ->
                toast("Kata sandi minimal 6 karakter")
            password != binding.edtKonfirmasi.text.toString() ->
                toast("Konfirmasi kata sandi tidak cocok")
            !binding.cbSetuju.isChecked ->
                toast("Anda harus menyetujui Syarat & Ketentuan")
            viewModel.hasAccount() ->
                showInfoDialog(
                    "Akun Sudah Terdaftar",
                    "Perangkat ini sudah memiliki akun. Silakan masuk, atau hapus akun lewat Pengaturan untuk mendaftar ulang.",
                    "Masuk"
                ) { findNavController().popBackStack() }
            else -> {
                viewModel.setRegisterData(name, email, password)
                findNavController().navigate(R.id.action_toInputPersonalData)
            }
        }
    }

    private fun togglePassword(field: EditText, icon: ImageView) {
        val show = field.transformationMethod is PasswordTransformationMethod
        field.transformationMethod =
            if (show) HideReturnsTransformationMethod.getInstance()
            else PasswordTransformationMethod.getInstance()
        icon.setImageResource(
            if (show) R.drawable.ic_visibilityon else R.drawable.ic_visibilityoff
        )
        field.setSelection(field.text.length)
    }

    private fun setupAgreementText() {
        val text = SpannableStringBuilder("Saya menyetujui ")
        appendLink(text, "Syarat & Ketentuan") { showPolicyDialog(termsPolicy) }
        text.append(" serta ")
        appendLink(text, "Kebijakan Privasi") { showPolicyDialog(privacyPolicy) }
        text.append(".")

        binding.tvSetuju.text = text
        binding.tvSetuju.movementMethod = LinkMovementMethod.getInstance()
        binding.tvSetuju.highlightColor = Color.TRANSPARENT
    }

    private fun appendLink(text: SpannableStringBuilder, label: String, onClick: () -> Unit) {
        val start = text.length
        text.append(label)
        val link = object : ClickableSpan() {
            override fun onClick(widget: View) = onClick()
            override fun updateDrawState(ds: TextPaint) {
                ds.color = Color.parseColor("#3525CD")
            }
        }
        text.setSpan(link, start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private fun signInWithGoogle() {
        viewLifecycleOwner.lifecycleScope.launch {
            GoogleAuthHelper(requireActivity()).signInWithGoogle(
                webClientId = WEB_CLIENT_ID,
                onSuccess = { googleEmail, googleName ->
                    fillAccount(googleName, googleEmail)
                    toast("Berhasil terhubung dengan Google!")
                },
                onError = { message -> toast(message) }
            )
        }
    }

    private fun signInWithApple() {
        val provider = OAuthProvider.newBuilder("apple.com")
        provider.scopes = listOf("email", "name")

        FirebaseAuth.getInstance()
            .startActivityForSignInWithProvider(requireActivity(), provider.build())
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null && _binding != null) {
                    fillAccount(user.displayName ?: "Pengguna Apple", user.email ?: "")
                    toast("Berhasil terhubung dengan Apple!")
                }
            }
            .addOnFailureListener { e -> toast("Gagal Masuk dengan Apple: ${e.message}") }
    }

    private fun fillAccount(name: String, email: String) {
        binding.edtNama.setText(name)
        binding.edtEmail.setText(email)
        isSocialAccount = true
        lockAccountFields()
    }

    private fun lockAccountFields() {
        listOf(binding.boxNama, binding.boxEmail, binding.edtNama, binding.edtEmail)
            .forEach { it.isEnabled = false }
        listOf(binding.icNama, binding.icEmail)
            .forEach { it.setColorFilter(Color.parseColor("#A09EB1")) }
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