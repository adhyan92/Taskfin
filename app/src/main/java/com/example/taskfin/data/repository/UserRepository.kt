package com.example.taskfin.data.repository

import com.example.taskfin.data.local.SettingPreference
import com.example.taskfin.data.local.UserDao
import com.example.taskfin.data.local.UserEntity
import com.example.taskfin.data.remote.RemoteDataSource
import kotlinx.coroutines.flow.Flow

class UserRepository private constructor(
    private val userDao: UserDao,
    private val settingPreference: SettingPreference,
    private val remoteDataSource: RemoteDataSource
) {

    fun getCurrentUser(): Flow<UserEntity?> = userDao.getCurrentUser()

    suspend fun saveUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    fun getThemeSetting(): Flow<Boolean> = settingPreference.getThemeSetting()

    suspend fun saveThemeSetting(isDarkMode: Boolean) {
        settingPreference.saveThemeSetting(isDarkMode)
    }

    fun getLanguageSetting(): Flow<String> = settingPreference.getLanguageSetting()

    suspend fun saveLanguageSetting(lang: String) {
        settingPreference.saveLanguageSetting(lang)
    }

    companion object {
        @Volatile
        private var INSTANCE: UserRepository? = null

        fun getInstance(
            userDao: UserDao,
            settingPreference: SettingPreference,
            remoteDataSource: RemoteDataSource
        ): UserRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = UserRepository(userDao, settingPreference, remoteDataSource)
                INSTANCE = instance
                instance
            }
        }
    }
}
