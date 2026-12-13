package com.example.taskfin

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.UserPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = UserPrefs(app)
    private var pendingPassword = ""   // sandi dari form Register, disimpan saat data diri selesai

    private val _fullName = MutableStateFlow("")
    private val _email = MutableStateFlow("")
    private val _university = MutableStateFlow("")
    private val _birthDate = MutableStateFlow("")
    private val _gender = MutableStateFlow("")
    private val _address = MutableStateFlow("")
    private val _phoneNumber = MutableStateFlow("")
    private val _semester = MutableStateFlow("")
    private val _jurusan = MutableStateFlow("")
    private val _userStatus = MutableStateFlow("")
    private val _company = MutableStateFlow("")
    private val _jobPosition = MutableStateFlow("")
    private val _profileImageUri = MutableStateFlow<Uri?>(null)

    val fullName: StateFlow<String> = _fullName.asStateFlow()
    val email: StateFlow<String> = _email.asStateFlow()
    val university: StateFlow<String> = _university.asStateFlow()
    val birthDate: StateFlow<String> = _birthDate.asStateFlow()
    val gender: StateFlow<String> = _gender.asStateFlow()
    val address: StateFlow<String> = _address.asStateFlow()
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()
    val semester: StateFlow<String> = _semester.asStateFlow()
    val jurusan: StateFlow<String> = _jurusan.asStateFlow()
    val userStatus: StateFlow<String> = _userStatus.asStateFlow()
    val company: StateFlow<String> = _company.asStateFlow()
    val jobPosition: StateFlow<String> = _jobPosition.asStateFlow()
    val profileImageUri: StateFlow<Uri?> = _profileImageUri.asStateFlow()

    init { refresh() }

    /** Muat ulang semua nilai dari penyimpanan. */
    private fun refresh() {
        _fullName.value = prefs.name
        _email.value = prefs.email
        _university.value = prefs.university
        _birthDate.value = prefs.birthDate
        _gender.value = prefs.gender
        _address.value = prefs.address
        _phoneNumber.value = prefs.phone
        _semester.value = prefs.semester
        _jurusan.value = prefs.jurusan
        _userStatus.value = prefs.userStatus
        _company.value = prefs.company
        _jobPosition.value = prefs.jobPosition
        _profileImageUri.value =
            prefs.photoPath.takeIf { it.isNotBlank() }?.let { Uri.fromFile(File(it)) }
    }

    // ---------- akun ----------

    fun hasAccount(): Boolean = prefs.hasAccount

    fun isEmailRegistered(email: String): Boolean =
        prefs.hasAccount && prefs.email.equals(email.trim(), ignoreCase = true)

    /** Menyimpan sementara data Register (di memori). Disimpan permanen saat data diri disimpan. */
    fun setRegisterData(name: String, email: String, password: String = "") {
        _fullName.value = name
        _email.value = email
        if (password.isNotBlank()) pendingPassword = password
    }

    fun login(email: String, password: String): Boolean {
        val ok = prefs.verify(email, password)
        if (ok) prefs.isLoggedIn = true
        return ok
    }

    fun markLoggedIn() { prefs.isLoggedIn = true }

    fun logout() { prefs.isLoggedIn = false }

    fun verifyPassword(password: String): Boolean = prefs.verifyPassword(password)

    fun updatePassword(new: String) = prefs.setPassword(new)

    /** Hapus akun dan semua data profil (termasuk foto). */
    fun deleteAccount() {
        prefs.photoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
        prefs.clearAll()
        pendingPassword = ""
        refresh()
    }

    // ---------- profil ----------

    fun updateProfileData(
        name: String, univ: String, bDate: String, gen: String,
        addr: String, phone: String, sem: String, jur: String,
        userStatus: String? = null,
        company: String = "",
        jobPosition: String = ""
    ) {
        // pertama kali (selesai mengisi data diri setelah Register): akun dibuat dan langsung login
        if (!prefs.hasAccount && pendingPassword.isNotBlank()) {
            prefs.saveAccount(name, _email.value, pendingPassword)
            pendingPassword = ""
            prefs.isLoggedIn = true
        }
        prefs.name = name
        prefs.university = univ
        prefs.birthDate = bDate
        prefs.gender = gen
        prefs.address = addr
        prefs.phone = phone
        prefs.semester = sem
        prefs.jurusan = jur
        if (userStatus != null) prefs.userStatus = userStatus
        prefs.company = company
        prefs.jobPosition = jobPosition
        refresh()
    }

    /** Salin foto ke penyimpanan aplikasi supaya tetap ada walau izin galeri hilang. */
    fun updateProfileImage(context: Context, uri: Uri) {
        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(appContext.filesDir, "profile_${System.currentTimeMillis()}.jpg")
            val copied = runCatching {
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { input.copyTo(it) }
                } != null
            }.getOrDefault(false)
            if (copied) {
                prefs.photoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
                prefs.photoPath = file.absolutePath
                _profileImageUri.value = Uri.fromFile(file)
            }
        }
    }
}