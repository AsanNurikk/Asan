package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "asan_vpn_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val SELECTED_SERVER_ID = stringPreferencesKey("selected_server_id")
        val AD_SHIELD = booleanPreferencesKey("ad_shield_enabled")
        val AUTO_CONNECT = booleanPreferencesKey("auto_connect_on_launch")
        val EXCLUDED_PACKAGES = stringSetPreferencesKey("excluded_packages")
    }

    val language: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val saved = prefs[Keys.LANGUAGE]
        if (saved != null) {
            AppLanguage.fromCode(saved)
        } else {
            val sysLang = Locale.getDefault().language
            when (sysLang) {
                "kk" -> AppLanguage.KK
                "en" -> AppLanguage.EN
                else -> AppLanguage.RU
            }
        }
    }

    val selectedServerId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_SERVER_ID] ?: "auto_fastest"
    }

    val adShieldEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AD_SHIELD] ?: false
    }

    val autoConnectOnLaunch: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_CONNECT] ?: false
    }

    val excludedPackages: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.EXCLUDED_PACKAGES] ?: emptySet()
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSelectedServerId(serverId: String) {
        context.dataStore.edit { it[Keys.SELECTED_SERVER_ID] = serverId }
    }

    suspend fun setAdShieldEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AD_SHIELD] = enabled }
    }

    suspend fun setAutoConnectOnLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CONNECT] = enabled }
    }

    suspend fun toggleExcludedPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EXCLUDED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.EXCLUDED_PACKAGES] = current
        }
    }
}
