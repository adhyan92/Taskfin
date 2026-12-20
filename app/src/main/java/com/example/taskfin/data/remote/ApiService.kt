package com.example.taskfin.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {
    @POST("register.php")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("update_profile.php")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiResponse

    @POST("verify_password.php")
    suspend fun verifyPassword(@Body body: VerifyPasswordRequest): ApiResponse

    @POST("change_password.php")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiResponse

    @POST("delete_account.php")
    suspend fun deleteAccount(@Body body: DeleteAccountRequest): ApiResponse

    @GET("tasks_list.php")
    suspend fun getTasks(@Query("user_id") userId: Long): TaskListResponse

    @POST("tasks_add.php")
    suspend fun addTask(@Body body: TaskDto): AddResponse

    @POST("tasks_update.php")
    suspend fun updateTask(@Body body: TaskDto): ApiResponse

    @POST("tasks_delete.php")
    suspend fun deleteTask(@Body body: IdRequest): ApiResponse

    @GET("expenses_list.php")
    suspend fun getExpenses(@Query("user_id") userId: Long): ExpenseListResponse

    @POST("expenses_add.php")
    suspend fun addExpense(@Body body: ExpenseDto): AddResponse

    @POST("expenses_delete.php")
    suspend fun deleteExpense(@Body body: IdRequest): ApiResponse

    @GET("balance_list.php")
    suspend fun getBalance(@Query("user_id") userId: Long): BalanceListResponse

    @POST("balance_add.php")
    suspend fun addBalance(@Body body: BalanceDto): AddResponse

    @GET("events_list.php")
    suspend fun getEvents(@Query("user_id") userId: Long): EventListResponse

    @POST("events_add.php")
    suspend fun addEvent(@Body body: EventDto): AddResponse

    @POST("events_update.php")
    suspend fun updateEvent(@Body body: EventDto): ApiResponse

    @POST("events_delete.php")
    suspend fun deleteEvent(@Body body: IdRequest): ApiResponse

    @GET("get_profile.php")
    suspend fun getProfile(@Query("user_id") userId: Long): LoginResponse

    @POST("expenses_update.php")
    suspend fun updateExpense(@Body body: ExpenseDto): ApiResponse

    @POST("balance_delete.php")
    suspend fun deleteBalance(@Body body: IdRequest): ApiResponse

    @Multipart
    @POST("upload_photo.php")
    suspend fun uploadPhoto(
        @Part("user_id") userId: okhttp3.RequestBody,
        @Part photo: okhttp3.MultipartBody.Part
    ): UploadPhotoResponse
}