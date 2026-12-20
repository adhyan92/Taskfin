package com.example.taskfin

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.local.Session
import com.example.taskfin.data.remote.ChangePasswordRequest
import com.example.taskfin.data.remote.DeleteAccountRequest
import com.example.taskfin.data.remote.LoginRequest
import com.example.taskfin.data.remote.RegisterRequest
import com.example.taskfin.data.remote.RetrofitClient
import com.example.taskfin.data.remote.UpdateProfileRequest
import com.example.taskfin.data.remote.UserDto
import com.example.taskfin.data.remote.VerifyPasswordRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val api = RetrofitClient.api
    private val session = Session(app)

    // data Register sementara (nama, email, password) sebelum InputPersonalData selesai
    private var pendingEmail = ""
    private var pendingPassword = ""

    // path foto relatif dari server (contoh: "uploads/user_1_123.jpg"), dikirim balik saat update profil
    private var rawPhotoPath: String? = null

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
    private val _profileImageUri = MutableStateFlow<String?>(null)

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
    val profileImageUri: StateFlow<String?> = _profileImageUri.asStateFlow()

    init {
        if (session.isLoggedIn) viewModelScope.launch { refreshFromServer() }
    }

    private fun applyUser(user: UserDto) {
        session.userId = user.id
        _fullName.value = user.name
        _email.value = user.email
        _university.value = user.university.orEmpty()
        _birthDate.value = user.birthDate.orEmpty()
        _gender.value = user.gender.orEmpty()
        _address.value = user.address.orEmpty()
        _phoneNumber.value = user.phone.orEmpty()
        _semester.value = user.semester.orEmpty()
        _jurusan.value = user.jurusan.orEmpty()
        _userStatus.value = user.userStatus.orEmpty()
        _company.value = user.company.orEmpty()
        _jobPosition.value = user.jobPosition.orEmpty()
        rawPhotoPath = user.photoPath
        _profileImageUri.value = RetrofitClient.photoUrl(user.photoPath)
    }

    private suspend fun refreshFromServer() {
        runCatching { api.getProfile(session.userId) }
            .onSuccess { res -> if (res.success && res.user != null) applyUser(res.user) }
    }

    // ---------- akun ----------

    /** true kalau ada sesi login aktif di perangkat ini. */
    fun hasAccount(): Boolean = session.isLoggedIn

    fun isEmailRegistered(email: String): Boolean =
        session.isLoggedIn && this.email.value.equals(email.trim(), ignoreCase = true)

    /** Menyimpan sementara data Register (di memori). Akun baru benar-benar dibuat di server saat data diri disimpan. */
    fun setRegisterData(name: String, email: String, password: String = "") {
        _fullName.value = name
        _email.value = email
        pendingEmail = email
        if (password.isNotBlank()) pendingPassword = password
    }

    /** null = berhasil login, selain itu = pesan error untuk ditampilkan ke user. */
    suspend fun login(email: String, password: String): String? = withContext(Dispatchers.IO) {
        try {
            val res = api.login(LoginRequest(email.trim(), password))
            if (res.success && res.user != null) {
                applyUser(res.user)
                session.isLoggedIn = true
                null
            } else {
                res.message ?: "Email atau kata sandi salah"
            }
        } catch (e: Exception) {
            "Tidak bisa terhubung ke server. Pastikan XAMPP aktif dan internet/WiFi tersambung."
        }
    }

    fun markLoggedIn() { session.isLoggedIn = true }

    fun logout() { session.logout() }

    suspend fun verifyPassword(password: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { api.verifyPassword(VerifyPasswordRequest(session.userId, password)) }
            .getOrNull()?.success == true
    }

    suspend fun updatePassword(new: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { api.changePassword(ChangePasswordRequest(session.userId, new)) }
            .getOrNull()?.success == true
    }

    /** Hapus akun di server; tasks/expenses/events ikut terhapus otomatis (ON DELETE CASCADE). */
    suspend fun deleteAccount(): Boolean = withContext(Dispatchers.IO) {
        val ok = runCatching { api.deleteAccount(DeleteAccountRequest(session.userId)) }
            .getOrNull()?.success == true
        if (ok) {
            session.clearAll()
            pendingPassword = ""
            rawPhotoPath = null
            _profileImageUri.value = null
        }
        ok
    }

    // ---------- profil ----------

    /**
     * Pertama kali (setelah Register + lengkapi data diri): daftar akun baru ke server, lalu simpan profilnya.
     * Selanjutnya (edit profil biasa): langsung update ke server.
     * Return null kalau berhasil, atau pesan error untuk ditampilkan.
     */
    suspend fun updateProfileData(
        name: String, univ: String, bDate: String, gen: String,
        addr: String, phone: String, sem: String, jur: String,
        userStatus: String? = null,
        company: String = "",
        jobPosition: String = ""
    ): String? = withContext(Dispatchers.IO) {
        try {
            if (!session.isLoggedIn && pendingPassword.isNotBlank()) {
                val reg = api.register(RegisterRequest(name, pendingEmail, pendingPassword))
                if (!reg.success || reg.userId == null) {
                    return@withContext reg.message ?: "Registrasi gagal"
                }
                session.userId = reg.userId
                session.isLoggedIn = true
                pendingPassword = ""
            }

            val req = UpdateProfileRequest(
                userId = session.userId, name = name, university = univ, birthDate = bDate,
                gender = gen, address = addr, phone = phone, semester = sem, jurusan = jur,
                userStatus = userStatus ?: _userStatus.value, company = company, jobPosition = jobPosition,
                photoPath = rawPhotoPath.orEmpty()
            )
            val res = api.updateProfile(req)
            if (res.success) {
                _fullName.value = name
                _university.value = univ
                _birthDate.value = bDate
                _gender.value = gen
                _address.value = addr
                _phoneNumber.value = phone
                _semester.value = sem
                _jurusan.value = jur
                if (userStatus != null) _userStatus.value = userStatus
                _company.value = company
                _jobPosition.value = jobPosition
                null
            } else {
                res.message ?: "Gagal menyimpan data"
            }
        } catch (e: Exception) {
            "Tidak bisa terhubung ke server. Pastikan XAMPP aktif dan internet/WiFi tersambung."
        }
    }

    /** Upload foto sungguhan ke server, lalu simpan path dan URL-nya. */
    suspend fun updateProfileImage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return "Gagal membaca file foto"
            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            tempFile.outputStream().use { output -> inputStream.copyTo(output) }
            inputStream.close()

            val requestFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
            val photoPart = MultipartBody.Part.createFormData("photo", tempFile.name, requestFile)
            val userIdBody = session.userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val response = RetrofitClient.api.uploadPhoto(userIdBody, photoPart)
            tempFile.delete()

            if (response.success) {
                rawPhotoPath = response.photoPath
                _profileImageUri.value = RetrofitClient.photoUrl(response.photoPath)
                null
            } else {
                response.message ?: "Gagal mengunggah foto ke server"
            }
        } catch (e: Exception) {
            "Gagal mengunggah foto: ${e.message}"
        }
    }
}