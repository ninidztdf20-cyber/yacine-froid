package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "yacine_prefs")

data class UserPrefsState(
    val hasSeenOnboarding: Boolean = false,
    val language: String = "ar",
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val accentId: String = "royal_blue",
    val useDynamicColor: Boolean = false,
    val favoriteServiceIds: Set<String> = emptySet(),
    val savedAddresses: List<String> = listOf("حي القصابي، تندوف", "حي النصر، تندوف"),
    val prayerLockEnabled: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val technicianModeActive: Boolean = false,
    val streakDays: Int = 1,
    val lastVisitEpochDay: Long = 0L,
    val cachedOrderCount: Int = 0
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_ID = stringPreferencesKey("accent_id")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val FAVORITE_SERVICES = stringSetPreferencesKey("favorite_services")
        val SAVED_ADDRESSES = stringSetPreferencesKey("saved_addresses")
        val PRAYER_LOCK = booleanPreferencesKey("prayer_lock")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val TECH_MODE = booleanPreferencesKey("tech_mode")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_VISIT_DAY = longPreferencesKey("last_visit_day")
        val CACHED_ORDER_COUNT = intPreferencesKey("cached_order_count")
    }

    val prefsFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.AUTO.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.AUTO
        val addrs = prefs[Keys.SAVED_ADDRESSES]?.toList()?.ifEmpty {
            listOf("حي القصابي، تندوف", "حي النصر، تندوف")
        } ?: listOf("حي القصابي، تندوف", "حي النصر، تندوف")

        UserPrefsState(
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "ar",
            themeMode = theme,
            accentId = prefs[Keys.ACCENT_ID] ?: "royal_blue",
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            favoriteServiceIds = prefs[Keys.FAVORITE_SERVICES] ?: emptySet(),
            savedAddresses = addrs,
            prayerLockEnabled = prefs[Keys.PRAYER_LOCK] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            technicianModeActive = prefs[Keys.TECH_MODE] ?: false,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastVisitEpochDay = prefs[Keys.LAST_VISIT_DAY] ?: 0L,
            cachedOrderCount = prefs[Keys.CACHED_ORDER_COUNT] ?: 0
        )
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentId(accentId: String) {
        context.dataStore.edit { it[Keys.ACCENT_ID] = accentId }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun toggleFavoriteService(serviceId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_SERVICES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(serviceId)) current.remove(serviceId)
            prefs[Keys.FAVORITE_SERVICES] = current
        }
    }

    suspend fun addSavedAddress(address: String) {
        val clean = address.trim()
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_ADDRESSES]?.toMutableSet() ?: mutableSetOf("حي القصابي، تندوف")
            current.add(clean)
            prefs[Keys.SAVED_ADDRESSES] = current.take(8).toSet()
        }
    }

    suspend fun setPrayerLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_LOCK] = enabled }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun setTechnicianModeActive(active: Boolean) {
        context.dataStore.edit { it[Keys.TECH_MODE] = active }
    }

    suspend fun recordDailyVisit() {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_VISIT_DAY] ?: 0L
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            when {
                last == today -> Unit
                last == today - 1L -> {
                    prefs[Keys.STREAK_DAYS] = currentStreak + 1
                    prefs[Keys.LAST_VISIT_DAY] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_VISIT_DAY] = today
                }
            }
        }
    }

    suspend fun setCachedOrderCount(count: Int) {
        context.dataStore.edit { it[Keys.CACHED_ORDER_COUNT] = count }
    }
}
