package com.example.taskfin.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 = alamat localhost LAPTOP dilihat dari DALAM emulator Android Studio.
    // Kalau nanti test pakai HP fisik (bukan emulator), ganti ini dengan IP laptop
    // di jaringan WiFi yang sama, misalnya "http://192.168.1.5/taskfin_api/"
    private const val BASE_URL = "http://10.0.2.2/taskfin_api/"

    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logger)
        .build()

    fun photoUrl(photoPath: String?): String? {
        if (photoPath.isNullOrBlank()) return null
        return if (photoPath.startsWith("http")) photoPath else BASE_URL + photoPath
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}