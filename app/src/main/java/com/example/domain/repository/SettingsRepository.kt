package com.example.domain.repository

import com.example.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settingsFlow: Flow<AppSettings>
    suspend fun updateSettings(settings: AppSettings)
    suspend fun getSettings(): AppSettings
}
