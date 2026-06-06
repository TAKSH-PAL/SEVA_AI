package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppSettings
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "seva_settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private object PreferencesKeys {
        val LAPTOP_IP = stringPreferencesKey("laptop_ip")
        val LAPTOP_PORT = stringPreferencesKey("laptop_port")
        val IS_MOCK_MODE = booleanPreferencesKey("is_mock_mode")
        val IS_ON_DEVICE_PARSING = booleanPreferencesKey("is_on_device_parsing")
        val IS_TTS_ENABLED = booleanPreferencesKey("is_tts_enabled")
    }

    override val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            AppSettings(
                laptopIp = preferences[PreferencesKeys.LAPTOP_IP] ?: "192.168.1.100",
                laptopPort = preferences[PreferencesKeys.LAPTOP_PORT] ?: "8000",
                isMockMode = preferences[PreferencesKeys.IS_MOCK_MODE] ?: true,
                isOnDeviceParsing = preferences[PreferencesKeys.IS_ON_DEVICE_PARSING] ?: true,
                isTtsEnabled = preferences[PreferencesKeys.IS_TTS_ENABLED] ?: false
            )
        }

    override suspend fun updateSettings(settings: AppSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAPTOP_IP] = settings.laptopIp
            preferences[PreferencesKeys.LAPTOP_PORT] = settings.laptopPort
            preferences[PreferencesKeys.IS_MOCK_MODE] = settings.isMockMode
            preferences[PreferencesKeys.IS_ON_DEVICE_PARSING] = settings.isOnDeviceParsing
            preferences[PreferencesKeys.IS_TTS_ENABLED] = settings.isTtsEnabled
        }
    }

    override suspend fun getSettings(): AppSettings {
        return settingsFlow.first()
    }
}
