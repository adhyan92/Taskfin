package com.example.taskfin.ui

import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.R
import com.example.taskfin.data.local.ThemePrefs
import com.example.taskfin.databinding.DialogLanguageBinding
import com.example.taskfin.databinding.FragmentSettingsBinding
import com.example.taskfin.databinding.ItemLanguageBinding
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()
    private val taskViewModel: TaskViewModel by activityViewModels()

    private val expenseViewModel: ExpenseViewModel by activityViewModels()

    private var isDarkMode = false
    private var isChangingPassword = false
    private var isOldPasswordVerified = false
    private lateinit var backToNormal: OnBackPressedCallback

    private val languages = linkedMapOf(
        "Indonesia" to "id",
        "Inggris" to "en",
        "Jepang" to "ja",
        "China" to "zh",
        "Spanyol" to "es"
    )

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) viewModel.updateProfileImage(requireContext(), uri)
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Pulihkan pilihan dark mode (tetap ada setelah ganti bahasa / app dibuka ulang)
        isDarkMode = ThemePrefs.isDarkMode(requireContext())

        // Pulihkan state form ganti sandi setelah layar diputar
        savedInstanceState?.let {
            isChangingPassword = it.getBoolean(KEY_CHANGING_PASSWORD)
            isOldPasswordVerified = it.getBoolean(KEY_OLD_VERIFIED)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            v.updatePadding(bottom = insets.getInsets(types).bottom)
            insets
        }

        binding.imgAvatar.clipToOutline = true
        observeProfile()

        // tombol back sistem: dari mode ubah sandi kembali ke pengaturan
        backToNormal = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = resetPasswordForm()
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backToNormal)

        binding.tvBahasa.text = currentLanguage()
        binding.switchDark.isChecked = isDarkMode

        binding.btnKembali.setOnClickListener {
            if (isChangingPassword) resetPasswordForm() else findNavController().popBackStack()
        }
        binding.btnFoto.setOnClickListener { imagePicker.launch("image/*") }
        binding.rowEditProfile.setOnClickListener {
            val nav = findNavController()
            // kalau Settings dibuka dari Profil, cukup kembali ke Profil
            if (!nav.popBackStack(R.id.profileFragment, false)) {
                nav.navigate(R.id.action_toProfile)
            }
        }
        binding.rowChangePassword.setOnClickListener {
            isChangingPassword = true
            render()
        }
        binding.rowDark.setOnClickListener { binding.switchDark.toggle() }
        binding.switchDark.setOnCheckedChangeListener { _, checked ->
            isDarkMode = checked
            ThemePrefs.setDarkMode(requireContext(), checked)
            applyTheme()
        }
        binding.rowLanguage.setOnClickListener { showLanguageDialog() }
        binding.btnVerify.setOnClickListener { verifyOldPassword() }
        binding.btnSimpanSandi.setOnClickListener { saveNewPassword() }

        binding.rowLogout.setOnClickListener { confirmLogout() }
        binding.rowDelete.setOnClickListener { confirmDelete() }

        listOf(
            binding.rowNotifTask, binding.rowNotifFinance,
            binding.rowReminder, binding.rowData, binding.rowPermission,
            binding.rowPrivacy, binding.rowTerms,
            binding.rowSupport, binding.btnSimpan
        ).forEach { it.setOnClickListener { comingSoon() } }

        render()
        applyTheme()
        setupBottomBar(binding.bottomBar, null)
    }

    private fun observeProfile() {
        val scope = viewLifecycleOwner.lifecycleScope
        scope.launch {
            viewModel.fullName.collect { if (it.isNotBlank()) binding.tvName.text = it }
        }
        scope.launch {
            viewModel.email.collect { if (it.isNotBlank()) binding.tvEmail.text = it }
        }
        scope.launch {
            viewModel.profileImageUri.collect { uri ->
                if (uri != null) {
                    binding.imgAvatar.setPadding(0, 0, 0, 0)
                    binding.imgAvatar.load(uri) { crossfade(true) }
                }
                binding.viewAvatarRing.setBackgroundResource(
                    if (uri != null) R.drawable.bg_avatar_ring_active else R.drawable.bg_avatar_ring
                )
            }
        }
    }

    private fun render() {
        binding.layoutNormal.isVisible = !isChangingPassword
        binding.cardPassword.isVisible = isChangingPassword
        binding.layoutNewPassword.isVisible = isOldPasswordVerified
        binding.tvTitle.setText(
            if (isChangingPassword) R.string.change_password else R.string.settings_title
        )
        backToNormal.isEnabled = isChangingPassword
    }

    // ---------- keluar & hapus akun ----------

    private fun confirmLogout() {
        showInfoDialog(
            "Keluar dari akun?",
            "Kamu akan kembali ke halaman login. Data akunmu tetap tersimpan.",
            "Keluar"
        ) {
            viewModel.logout()
            findNavController().navigate(R.id.action_toLoginRoot)
        }
    }

    private fun confirmDelete() {
        showInfoDialog(
            "Hapus akun?",
            "Semua data akun, profil, dan tugas akan dihapus permanen dan tidak bisa dikembalikan.",
            "Hapus"
        ) {
            viewModel.deleteAccount()
            taskViewModel.clearAll()
            expenseViewModel.clearAll()
            findNavController().navigate(R.id.action_toOnboarding1Root)
        }
    }

    // ---------- ubah sandi ----------

    private fun verifyOldPassword() {
        val old = binding.edtOld.text.toString()
        val confirm = binding.edtOldConfirm.text.toString()
        when {
            old.isBlank() || confirm.isBlank() ->
                toast("Mohon isi sandi lama terlebih dahulu")
            old == confirm && viewModel.verifyPassword(old) -> {
                isOldPasswordVerified = true
                toast("Sandi lama benar")
                render()
            }
            else -> toast("Sandi lama salah atau tidak cocok")
        }
    }

    private fun saveNewPassword() {
        val new = binding.edtNew.text.toString()
        val confirm = binding.edtNewConfirm.text.toString()
        when {
            new.isBlank() || confirm.isBlank() -> toast("Sandi baru tidak boleh kosong")
            new.length < 6 -> toast("Kata sandi minimal 6 karakter")
            new == confirm -> {
                viewModel.updatePassword(new)
                toast("Kata sandi berhasil diperbarui!")
                resetPasswordForm()
            }
            else -> toast("Konfirmasi sandi baru tidak cocok")
        }
    }

    private fun resetPasswordForm() {
        isChangingPassword = false
        isOldPasswordVerified = false
        listOf(binding.edtOld, binding.edtOldConfirm, binding.edtNew, binding.edtNewConfirm)
            .forEach { it.text.clear() }
        render()
    }

    // ---------- bahasa ----------

    private fun currentLanguage(): String {
        val tag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        return languages.entries.firstOrNull { tag.startsWith(it.value) }?.key ?: "Indonesia"
    }

    private fun showLanguageDialog() {
        val dialog = Dialog(requireContext())
        val content = DialogLanguageBinding.inflate(layoutInflater)
        val selected = currentLanguage()

        if (isDarkMode) {
            ViewCompat.setBackgroundTintList(
                content.root, ColorStateList.valueOf(0xFF1E1E2C.toInt())
            )
        }

        languages.forEach { (name, code) ->
            val row = ItemLanguageBinding.inflate(layoutInflater, content.layoutBahasa, true)
            val isSelected = name == selected

            row.tvBahasa.text = name
            row.tvBahasa.setTypeface(row.tvBahasa.typeface, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            row.tvBahasa.setTextColor(
                when {
                    isSelected -> 0xFF3525CD.toInt()
                    isDarkMode -> 0xFFE0E0E0.toInt()
                    else -> 0xFF1B1B24.toInt()
                }
            )
            row.imgCheck.isVisible = isSelected
            row.root.setBackgroundResource(
                if (isSelected) R.drawable.bg_language_selected else R.drawable.bg_language
            )
            if (isDarkMode && !isSelected) {
                ViewCompat.setBackgroundTintList(
                    row.root, ColorStateList.valueOf(0x662A2A3D)
                )
            }

            row.root.setOnClickListener {
                dialog.dismiss()
                binding.tvBahasa.text = name
                toast("Bahasa diubah ke $name")
                // activity dibuat ulang otomatis, layar tetap di Pengaturan
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
            }
        }

        dialog.setContentView(content.root)
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout((resources.displayMetrics.widthPixels * 0.9).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    // ---------- mode gelap (hanya untuk layar ini, seperti versi Compose) ----------

    private val lightToDark = mapOf(
        0xFF1B1B24.toInt() to 0xFFE0E0E0.toInt(),
        0xFF777587.toInt() to 0xFFA0A0AB.toInt(),
        0xFFF3F3F6.toInt() to 0xFF2A2A3D.toInt(),
        0x66F3F3F6 to 0x662A2A3D
    )
    private val darkToLight = lightToDark.entries.associate { (k, v) -> v to k }

    private fun applyTheme() {
        val dark = isDarkMode
        binding.root.setBackgroundColor(if (dark) 0xFF121212.toInt() else 0xFFF8F7FF.toInt())
        binding.header.setBackgroundColor(if (dark) 0xFF1E1E2C.toInt() else Color.WHITE)

        val surface = if (dark) ColorStateList.valueOf(0xFF1E1E2C.toInt()) else null
        listOf(
            binding.cardAccount, binding.cardPreference, binding.cardPassword,
            binding.cardSecurity, binding.cardAbout
        ).forEach { ViewCompat.setBackgroundTintList(it, surface) }

        recolor(binding.root, if (dark) lightToDark else darkToLight)
    }

    private fun recolor(view: View, map: Map<Int, Int>) {
        if (view is TextView && view !is EditText) {
            map[view.currentTextColor]?.let { view.setTextColor(it) }
        }
        (view.background as? ColorDrawable)?.let { d ->
            map[d.color]?.let { view.setBackgroundColor(it) }
        }
        if (view is ViewGroup) view.children.forEach { recolor(it, map) }
    }

    private fun comingSoon() = toast("Feature Coming Soon")

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_CHANGING_PASSWORD, isChangingPassword)
        outState.putBoolean(KEY_OLD_VERIFIED, isOldPasswordVerified)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_CHANGING_PASSWORD = "changing_password"
        private const val KEY_OLD_VERIFIED = "old_password_verified"
    }
}