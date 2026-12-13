package com.example.taskfin.data.local

import android.content.Context
import java.security.MessageDigest
import java.util.UUID

/** Penyimpanan akun dan profil. Kata sandi disimpan sebagai hash. */
class UserPrefs(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("taskfin_user", Context.MODE_PRIVATE)

    private fun read(key: String) = prefs.getString(key, "").orEmpty()
    private fun write(key: String, value: String) = prefs.edit().putString(key, value).apply()

    var name: String get() = read("name"); set(v) = write("name", v)
    var email: String get() = read("email"); set(v) = write("email", v)
    var university: String get() = read("university"); set(v) = write("university", v)
    var birthDate: String get() = read("birthDate"); set(v) = write("birthDate", v)
    var gender: String get() = read("gender"); set(v) = write("gender", v)
    var address: String get() = read("address"); set(v) = write("address", v)
    var phone: String get() = read("phone"); set(v) = write("phone", v)
    var semester: String get() = read("semester"); set(v) = write("semester", v)
    var jurusan: String get() = read("jurusan"); set(v) = write("jurusan", v)
    var userStatus: String get() = read("userStatus"); set(v) = write("userStatus", v)
    var company: String get() = read("company"); set(v) = write("company", v)
    var jobPosition: String get() = read("jobPosition"); set(v) = write("jobPosition", v)
    var photoPath: String get() = read("photoPath"); set(v) = write("photoPath", v)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("loggedIn", false)
        set(v) = prefs.edit().putBoolean("loggedIn", v).apply()

    val hasAccount: Boolean
        get() = email.isNotBlank() && read("passwordHash").isNotBlank()

    fun saveAccount(name: String, email: String, password: String) {
        this.name = name
        this.email = email.trim()
        setPassword(password)
    }

    fun setPassword(password: String) {
        val salt = UUID.randomUUID().toString()
        write("salt", salt)
        write("passwordHash", hash(salt, password))
    }

    fun verify(email: String, password: String): Boolean =
        hasAccount &&
                email.trim().equals(this.email, ignoreCase = true) &&
                hash(read("salt"), password) == read("passwordHash")

    fun verifyPassword(password: String): Boolean =
        hasAccount && hash(read("salt"), password) == read("passwordHash")

    fun clearAll() = prefs.edit().clear().apply()

    private fun hash(salt: String, password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray())
            .joinToString("") { "%02x".format(it) }
}