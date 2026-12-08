package com.example.taskfin.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val email: String,
    val fullName: String,
    val status: String = "",
    val university: String = "",
    val semester: String = "",
    val jurusan: String = "",
    val birthDate: String = "",
    val gender: String = "",
    val address: String = "",
    val phoneNumber: String = "",
    val imageUri: String? = null
)
