package com.example.taskfin.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse(val success: Boolean, val message: String? = null)

data class RegisterRequest(val name: String, val email: String, val password: String)
data class RegisterResponse(val success: Boolean, val message: String?, @SerializedName("user_id") val userId: Long?)

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String?, val user: UserDto?)

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val university: String?,
    @SerializedName("birth_date") val birthDate: String?,
    val gender: String?,
    val address: String?,
    val phone: String?,
    val semester: String?,
    val jurusan: String?,
    @SerializedName("user_status") val userStatus: String?,
    val company: String?,
    @SerializedName("job_position") val jobPosition: String?,
    @SerializedName("photo_path") val photoPath: String?,
    @SerializedName("created_at") val createdAt: Long?
)

data class UpdateProfileRequest(
    @SerializedName("user_id") val userId: Long,
    val name: String, val university: String, val birthDate: String, val gender: String,
    val address: String, val phone: String, val semester: String, val jurusan: String,
    val userStatus: String, val company: String, val jobPosition: String, val photoPath: String
)

data class VerifyPasswordRequest(@SerializedName("user_id") val userId: Long, val password: String)
data class ChangePasswordRequest(@SerializedName("user_id") val userId: Long, @SerializedName("new_password") val newPassword: String)
data class DeleteAccountRequest(@SerializedName("user_id") val userId: Long)

data class TaskDto(
    val id: Long = 0,
    val userId: Long,
    val title: String,
    val subject: String,
    val category: String,
    val deadline: Long,
    val createdAt: Long,
    val done: Int, // 0 = belum selesai, 1 = selesai (MySQL kirim angka, bukan true/false)
    val completedAt: Long
)
data class TaskListResponse(val success: Boolean, val tasks: List<TaskDto>?)
data class AddResponse(val success: Boolean, val id: Long?, val message: String?)

data class ExpenseDto(
    val id: Long = 0, val userId: Long, val amount: Long,
    val category: String, val note: String, val date: Long
)
data class ExpenseListResponse(val success: Boolean, val expenses: List<ExpenseDto>?)

data class BalanceDto(val id: Long = 0, val userId: Long, val amount: Long, val date: Long)
data class BalanceListResponse(val success: Boolean, val balances: List<BalanceDto>?)

data class EventDto(
    val id: Long = 0,
    @SerializedName("user_id") val userId: Long,
    val title: String,
    val category: String,
    val date: Long,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    val location: String,
    @SerializedName("reminder_enabled") val reminderEnabled: Int,
    val note: String,
    @SerializedName("created_at") val createdAt: Long = 0
)

data class EventListResponse(
    val success: Boolean,
    val events: List<EventDto> = emptyList(),
    val message: String? = null
)

data class UploadPhotoResponse(
    val success: Boolean,
    @SerializedName("photo_path") val photoPath: String? = null,
    val message: String? = null
)

data class IdRequest(val id: Long, val userId: Long)