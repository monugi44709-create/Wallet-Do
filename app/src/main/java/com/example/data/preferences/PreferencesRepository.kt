package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppCurrency
import com.example.core.DateFilter
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fb_creator_prefs")

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val currency: AppCurrency = AppCurrency.USD,
    val dateFilter: DateFilter = DateFilter.LAST_28_DAYS,
    val customStartDate: String? = null,
    val customEndDate: String? = null,
    val selectedPageId: String = "",
    val demoModeEnabled: Boolean = true, // First-launch shows clearly-labelled Demo Mode so charts shine immediately!
    val alertsEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY = stringPreferencesKey("currency_code")
        val DATE_FILTER = stringPreferencesKey("date_filter")
        val CUSTOM_START = stringPreferencesKey("custom_start_date")
        val CUSTOM_END = stringPreferencesKey("custom_end_date")
        val SELECTED_PAGE_ID = stringPreferencesKey("selected_page_id")
        val DEMO_MODE = booleanPreferencesKey("demo_mode_enabled")
        val ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE]
        val theme = AppThemeMode.entries.firstOrNull { it.name == themeStr } ?: AppThemeMode.DARK
        UserPreferences(
            themeMode = theme,
            currency = AppCurrency.fromCode(prefs[Keys.CURRENCY]),
            dateFilter = DateFilter.fromName(prefs[Keys.DATE_FILTER]),
            customStartDate = prefs[Keys.CUSTOM_START],
            customEndDate = prefs[Keys.CUSTOM_END],
            selectedPageId = prefs[Keys.SELECTED_PAGE_ID].orEmpty(),
            demoModeEnabled = prefs[Keys.DEMO_MODE] ?: true,
            alertsEnabled = prefs[Keys.ALERTS_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCurrency(currency: AppCurrency) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency.code }
    }

    suspend fun setDateFilter(filter: DateFilter) {
        context.dataStore.edit { it[Keys.DATE_FILTER] = filter.name }
    }

    suspend fun setCustomDateRange(start: String, end: String) {
        context.dataStore.edit {
            it[Keys.DATE_FILTER] = DateFilter.CUSTOM.name
            it[Keys.CUSTOM_START] = start
            it[Keys.CUSTOM_END] = end
        }
    }

    suspend fun setSelectedPageId(pageId: String) {
        context.dataStore.edit { it[Keys.SELECTED_PAGE_ID] = pageId }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALERTS_ENABLED] = enabled }
    }
}
