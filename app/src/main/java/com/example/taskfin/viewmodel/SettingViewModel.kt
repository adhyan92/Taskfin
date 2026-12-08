package com.example.taskfin.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.taskfin.data.repository.UserRepository
import kotlinx.coroutines.launch

class SettingViewModel(private val userRepository: UserRepository) : ViewModel() {

    fun getThemeSettings(): LiveData<Boolean> {
        return userRepository.getThemeSetting().asLiveData()
    }

    fun saveThemeSetting(isDarkModeActive: Boolean) {
        viewModelScope.launch {
            userRepository.saveThemeSetting(isDarkModeActive)
        }
    }

    fun getLanguageSettings(): LiveData<String> {
        return userRepository.getLanguageSetting().asLiveData()
    }

    fun saveLanguageSetting(languageCode: String) {
        viewModelScope.launch {
            userRepository.saveLanguageSetting(languageCode)
        }
    }
}
