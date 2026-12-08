package com.pemmob.schedulyy.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pemmob.schedulyy.data.local.SchedulyyDatabase
import com.pemmob.schedulyy.data.local.entity.SpaceEntity
import com.pemmob.schedulyy.data.security.CryptoEngine
import com.pemmob.schedulyy.domain.model.SpaceType
import com.pemmob.schedulyy.domain.repository.SettingsRepository
import com.pemmob.schedulyy.domain.repository.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "schedulyy_user_settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val cryptoEngine: CryptoEngine,
    private val database: SchedulyyDatabase
) : SettingsRepository {

    private val dataStore = context.dataStore

    override fun getUserSettings(): Flow<UserSettings> {
        return dataStore.data
            .catch { exception ->
                // Tangani error IO pembacaan disk dengan mengembalikan preferensi kosong
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                val encKey = prefs[KEY_ENCRYPTED_API_KEY].orEmpty()
                val maskedKey = prefs[KEY_MASKED_API_KEY].orEmpty()
                UserSettings(
                    hasApiKey = encKey.isNotBlank(),
                    maskedApiKey = maskedKey,
                    selectedModel = prefs[KEY_SELECTED_MODEL] ?: "gemini-2.5-flash",
                    defaultReminderMinutes = prefs[KEY_DEFAULT_REMINDER] ?: 60,
                    notificationsEnabled = prefs[KEY_NOTIF_ENABLED] ?: true,
                    studentName = prefs[KEY_STUDENT_NAME] ?: "Dimas Pratama",
                    nim = prefs[KEY_NIM] ?: "2310101049",
                    major = prefs[KEY_MAJOR] ?: "Informatika",
                    university = prefs[KEY_UNIVERSITY] ?: "Universitas Jenderal Soedirman",
                    semesterName = prefs[KEY_SEMESTER_NAME] ?: "5",
                    cardColorKey = prefs[KEY_CARD_COLOR] ?: "pastelButter",
                    hasCompletedOnboarding = prefs[KEY_ONBOARDING_COMPLETED] ?: false,
                    campusPortalConnected = prefs[KEY_CAMPUS_CONNECTED] ?: false,
                    campusPortalName = prefs[KEY_CAMPUS_PORTAL_NAME].orEmpty(),
                    lastCampusSyncEpochMs = prefs[KEY_CAMPUS_LAST_SYNC] ?: 0L,
                    teraversaConnected = prefs[KEY_TERAVERSA_CONNECTED] ?: false,
                    lastTeraversaSyncEpochMs = prefs[KEY_TERAVERSA_LAST_SYNC] ?: 0L,
                    eldiruConnected = prefs[KEY_ELDIRU_CONNECTED] ?: false,
                    lastEldiruSyncEpochMs = prefs[KEY_ELDIRU_LAST_SYNC] ?: 0L,
                    eldiruSessionExpired = prefs[KEY_ELDIRU_SESSION_EXPIRED] ?: false,
                    hasEldiruToken = prefs[KEY_ELDIRU_TOKEN_ENC].orEmpty().isNotBlank(),
                    hasEldiruIcalUrl = prefs[KEY_ELDIRU_ICAL_ENC].orEmpty().isNotBlank()
                )
            }
    }

    override suspend fun getDecryptedApiKey(): String {
        val prefs = dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        val encKey = prefs[KEY_ENCRYPTED_API_KEY].orEmpty()
        return if (encKey.isBlank()) "" else cryptoEngine.decrypt(encKey)
    }

    override suspend fun saveApiKey(apiKey: String) {
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            clearApiKey()
            return
        }
        val encKey = cryptoEngine.encrypt(trimmed)
        val masked = if (trimmed.length > 4) {
            "••••••••" + trimmed.takeLast(4)
        } else {
            "••••••••"
        }
        dataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_API_KEY] = encKey
            prefs[KEY_MASKED_API_KEY] = masked
        }
    }

    override suspend fun clearApiKey() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_API_KEY)
            prefs.remove(KEY_MASKED_API_KEY)
        }
    }

    override suspend fun setSelectedModel(model: String) {
        dataStore.edit { prefs ->
            prefs[KEY_SELECTED_MODEL] = model
        }
    }

    override suspend fun setDefaultReminderMinutes(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_REMINDER] = minutes
        }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_NOTIF_ENABLED] = enabled
        }
    }

    override suspend fun updateProfile(
        name: String,
        nim: String,
        major: String,
        university: String,
        semester: String,
        cardColorKey: String
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_STUDENT_NAME] = name
            prefs[KEY_NIM] = nim
            prefs[KEY_MAJOR] = major
            prefs[KEY_UNIVERSITY] = university
            prefs[KEY_SEMESTER_NAME] = semester
            prefs[KEY_CARD_COLOR] = cardColorKey
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun saveCampusConnection(portalName: String, lastSyncEpochMs: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_CAMPUS_CONNECTED] = true
            prefs[KEY_CAMPUS_PORTAL_NAME] = portalName
            prefs[KEY_CAMPUS_LAST_SYNC] = lastSyncEpochMs
            if (portalName.contains("Teraversa", ignoreCase = true)) {
                prefs[KEY_TERAVERSA_CONNECTED] = true
                prefs[KEY_TERAVERSA_LAST_SYNC] = lastSyncEpochMs
            }
            if (portalName.contains("eLDirU", ignoreCase = true)) {
                prefs[KEY_ELDIRU_CONNECTED] = true
                prefs[KEY_ELDIRU_LAST_SYNC] = lastSyncEpochMs
                prefs[KEY_ELDIRU_SESSION_EXPIRED] = false
            }
        }
    }

    override suspend fun markEldiruSessionExpired(expired: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ELDIRU_SESSION_EXPIRED] = expired
        }
    }

    override suspend fun saveEldiruToken(token: String) {
        val trimmed = token.trim()
        dataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(KEY_ELDIRU_TOKEN_ENC)
            } else {
                prefs[KEY_ELDIRU_TOKEN_ENC] = cryptoEngine.encrypt(trimmed)
            }
        }
    }

    override suspend fun getDecryptedEldiruToken(): String {
        val prefs = dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        val enc = prefs[KEY_ELDIRU_TOKEN_ENC].orEmpty()
        return if (enc.isBlank()) "" else cryptoEngine.decrypt(enc)
    }

    override suspend fun saveEldiruIcalUrl(url: String) {
        val trimmed = url.trim()
        dataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(KEY_ELDIRU_ICAL_ENC)
            } else {
                prefs[KEY_ELDIRU_ICAL_ENC] = cryptoEngine.encrypt(trimmed)
            }
        }
    }

    override suspend fun getDecryptedEldiruIcalUrl(): String {
        val prefs = dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        val enc = prefs[KEY_ELDIRU_ICAL_ENC].orEmpty()
        return if (enc.isBlank()) "" else cryptoEngine.decrypt(enc)
    }

    override suspend fun disconnectCampusPortal() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_CAMPUS_CONNECTED)
            prefs.remove(KEY_CAMPUS_PORTAL_NAME)
            prefs.remove(KEY_CAMPUS_LAST_SYNC)
            prefs.remove(KEY_TERAVERSA_CONNECTED)
            prefs.remove(KEY_TERAVERSA_LAST_SYNC)
            prefs.remove(KEY_ELDIRU_CONNECTED)
            prefs.remove(KEY_ELDIRU_LAST_SYNC)
            prefs.remove(KEY_ELDIRU_SESSION_EXPIRED)
            prefs.remove(KEY_ELDIRU_TOKEN_ENC)
            prefs.remove(KEY_ELDIRU_ICAL_ENC)
        }
    }

    override suspend fun clearAllData() {
        database.clearAllTables()
        database.spaceDao().insertAll(
            listOf(
                SpaceEntity(
                    id = 1L,
                    type = SpaceType.PRIBADI,
                    name = "Pribadi",
                    colorKey = "pastelButter",
                    iconKey = "person"
                ),
                SpaceEntity(
                    id = 2L,
                    type = SpaceType.KULIAH,
                    name = "Kuliah",
                    colorKey = "pastelSky",
                    iconKey = "school"
                )
            )
        )
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    companion object {
        private val KEY_ENCRYPTED_API_KEY = stringPreferencesKey("gemini_api_key_enc")
        private val KEY_MASKED_API_KEY = stringPreferencesKey("gemini_api_key_masked")
        private val KEY_SELECTED_MODEL = stringPreferencesKey("gemini_selected_model")
        private val KEY_DEFAULT_REMINDER = intPreferencesKey("default_reminder_minutes")
        private val KEY_NOTIF_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_STUDENT_NAME = stringPreferencesKey("profile_student_name")
        private val KEY_NIM = stringPreferencesKey("profile_nim")
        private val KEY_MAJOR = stringPreferencesKey("profile_major")
        private val KEY_UNIVERSITY = stringPreferencesKey("profile_university")
        private val KEY_SEMESTER_NAME = stringPreferencesKey("profile_semester_name")
        private val KEY_CARD_COLOR = stringPreferencesKey("profile_card_color")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_CAMPUS_CONNECTED = booleanPreferencesKey("campus_portal_connected")
        private val KEY_CAMPUS_PORTAL_NAME = stringPreferencesKey("campus_portal_name")
        private val KEY_CAMPUS_LAST_SYNC = longPreferencesKey("campus_last_sync_epoch_ms")
        private val KEY_TERAVERSA_CONNECTED = booleanPreferencesKey("teraversa_connected")
        private val KEY_TERAVERSA_LAST_SYNC = longPreferencesKey("teraversa_last_sync_epoch_ms")
        private val KEY_ELDIRU_CONNECTED = booleanPreferencesKey("eldiru_connected")
        private val KEY_ELDIRU_LAST_SYNC = longPreferencesKey("eldiru_last_sync_epoch_ms")
        private val KEY_ELDIRU_SESSION_EXPIRED = booleanPreferencesKey("eldiru_session_expired")
        private val KEY_ELDIRU_TOKEN_ENC = stringPreferencesKey("eldiru_token_enc")
        private val KEY_ELDIRU_ICAL_ENC = stringPreferencesKey("eldiru_ical_enc")
    }
}
