package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.savingsPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "savings_preferences",
)

class PreferencesRepository(private val context: Context) {
    private val currencySymbolKey = stringPreferencesKey("currency_symbol")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    /** Empty string displays clean plain numbers matching the minimalist aesthetic. */
    val currencySymbol: Flow<String> = context.savingsPrefsDataStore.data.map { prefs ->
        prefs[currencySymbolKey] ?: ""
    }

    /** Light mode is the default appearance. */
    val isDarkTheme: Flow<Boolean> = context.savingsPrefsDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: false
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.savingsPrefsDataStore.edit { prefs ->
            prefs[currencySymbolKey] = symbol
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.savingsPrefsDataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
        }
    }
}
