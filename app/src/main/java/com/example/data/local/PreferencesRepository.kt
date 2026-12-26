package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.AppCurrency
import com.example.data.CurrencySettings
import com.example.data.HouseModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "solar_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val CURRENCY = stringPreferencesKey("active_currency")
        val CUP_PER_USD = doublePreferencesKey("cup_per_usd")
        val EUR_PER_USD = doublePreferencesKey("eur_per_usd")
        val USER_NAME = stringPreferencesKey("user_name")
        val TARIFF_USD_PER_KWH = doublePreferencesKey("tariff_usd_per_kwh")
        val OFFLINE_GUIDES = stringSetPreferencesKey("offline_guides")
        val LAST_WEATHER_JSON = stringPreferencesKey("last_weather_json")
        val LAST_WEATHER_PROVINCE = stringPreferencesKey("last_weather_province")
        val HOUSE_MODEL = stringPreferencesKey("house_model")
        val SHOW_ENERGY_PULSE = booleanPreferencesKey("show_energy_pulse")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val currencySettings: Flow<CurrencySettings> = context.dataStore.data.map { prefs ->
        val code = prefs[Keys.CURRENCY] ?: AppCurrency.USD.code
        val currency = AppCurrency.entries.firstOrNull { it.code == code } ?: AppCurrency.USD
        CurrencySettings(
            active = currency,
            cupPerUsd = prefs[Keys.CUP_PER_USD] ?: 320.0,
            eurPerUsd = prefs[Keys.EUR_PER_USD] ?: 0.92
        )
    }

    val userName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_NAME] ?: "Propietario Solar"
    }

    val tariffUsdPerKwh: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[Keys.TARIFF_USD_PER_KWH] ?: 0.18
    }

    val offlineGuideIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_GUIDES] ?: setOf("elegir_inversor", "litio_vs_agm", "calcular_autonomia")
    }

    val cachedWeather: Flow<Pair<String, String>?> = context.dataStore.data.map { prefs ->
        val province = prefs[Keys.LAST_WEATHER_PROVINCE]
        val json = prefs[Keys.LAST_WEATHER_JSON]
        if (province != null && json != null) province to json else null
    }

    val houseModel: Flow<HouseModel> = context.dataStore.data.map { prefs ->
        HouseModel.fromId(prefs[Keys.HOUSE_MODEL])
    }

    val showEnergyPulse: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHOW_ENERGY_PULSE] ?: true
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: false
    }

    val hasCompletedOnboarding: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setHouseModel(model: HouseModel) {
        context.dataStore.edit { it[Keys.HOUSE_MODEL] = model.id }
    }

    suspend fun setShowEnergyPulse(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ENERGY_PULSE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setCurrency(currency: AppCurrency) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency.code }
    }

    suspend fun updateRates(cupPerUsd: Double, eurPerUsd: Double) {
        context.dataStore.edit {
            it[Keys.CUP_PER_USD] = cupPerUsd.coerceAtLeast(1.0)
            it[Keys.EUR_PER_USD] = eurPerUsd.coerceIn(0.1, 10.0)
        }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Propietario Solar" } }
    }

    suspend fun setTariffUsdPerKwh(value: Double) {
        context.dataStore.edit { it[Keys.TARIFF_USD_PER_KWH] = value.coerceIn(0.01, 2.0) }
    }

    suspend fun toggleOfflineGuide(guideId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_GUIDES] ?: emptySet()
            prefs[Keys.OFFLINE_GUIDES] = if (guideId in current) current - guideId else current + guideId
        }
    }

    suspend fun saveWeatherCache(province: String, payload: String) {
        context.dataStore.edit {
            it[Keys.LAST_WEATHER_PROVINCE] = province
            it[Keys.LAST_WEATHER_JSON] = payload
        }
    }
}
