package br.com.gconta.crm.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.crmPreferencesDataStore by preferencesDataStore(name = "gconta_crm_prefs")

class UserPreferencesStore(private val context: Context) {
    private val langKey = stringPreferencesKey("preferred_language")
    private val darkModeKey = stringPreferencesKey("dark_mode")

    val preferredLanguage: Flow<String> = context.crmPreferencesDataStore.data.map { prefs ->
        prefs[langKey] ?: "pt"
    }

    val darkMode: Flow<String> = context.crmPreferencesDataStore.data.map { prefs ->
        prefs[darkModeKey] ?: "system"
    }

    suspend fun setLanguage(code: String) {
        val normalized = if (code in listOf("pt", "en", "es")) code else "pt"
        context.crmPreferencesDataStore.edit { it[langKey] = normalized }
    }

    suspend fun setDarkMode(mode: String) {
        val normalized = if (mode in listOf("system", "light", "dark")) mode else "system"
        context.crmPreferencesDataStore.edit { it[darkModeKey] = normalized }
    }
}
