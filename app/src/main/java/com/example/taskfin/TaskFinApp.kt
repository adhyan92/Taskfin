package com.example.taskfin

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.taskfin.ui.SettingsFragment

class TaskFinApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val dark = getSharedPreferences(SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(SettingsFragment.KEY_DARK_MODE, false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}