package com.example.taskfin.data.local

import android.content.Context

object IntegrationRequestPrefs {
    private const val PREFS_NAME = "taskfin_integration_requests"
    private const val KEY_REQUESTS = "requests"

    fun addRequest(context: Context, appName: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_REQUESTS, emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(appName)
        prefs.edit().putStringSet(KEY_REQUESTS, current).apply()
    }

    fun getAllRequests(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_REQUESTS, emptySet()) ?: emptySet()
    }
}