package com.example.taskfin.data.remote

import android.content.Context
import com.example.taskfin.utils.GoogleAuthHelper

class RemoteDataSource(private val context: Context) {

    private val googleAuthHelper = GoogleAuthHelper(context)

    suspend fun signInWithGoogle(
        webClientId: String,
        onSuccess: (email: String, name: String) -> Unit,
        onError: (String) -> Unit
    ) {
        googleAuthHelper.signInWithGoogle(webClientId, onSuccess, onError)
    }
}
