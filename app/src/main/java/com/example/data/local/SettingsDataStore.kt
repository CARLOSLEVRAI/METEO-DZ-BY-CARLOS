package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.SelectedLocation
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WindUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "meteo_dz_settings")

data class UserSettings(
  val language: AppLanguage = AppLanguage.EN,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
  val windUnit: WindUnit = WindUnit.KMH,
  val notificationsEnabled: Boolean = true,
  val rainAlertsEnabled: Boolean = true,
  val severeAlertsEnabled: Boolean = true,
  val selectedLocation: SelectedLocation = DEFAULT_LOCATION,
) {
  companion object {
    val DEFAULT_LOCATION =
      SelectedLocation(
        id = "w16_algercentre",
        nameAr = "الجزائر الوسطى",
        nameEn = "Alger Centre",
        wilayaCode = 16,
        wilayaNameAr = "الجزائر",
        wilayaNameEn = "Alger",
        lat = 36.7538,
        lon = 3.0588,
        isGps = false,
      )
  }
}

class SettingsDataStore(private val context: Context) {
  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val TEMP_UNIT = stringPreferencesKey("temp_unit")
    val WIND_UNIT = stringPreferencesKey("wind_unit")
    val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
    val RAIN_ALERTS = booleanPreferencesKey("rain_alerts")
    val SEVERE_ALERTS = booleanPreferencesKey("severe_alerts")
    val LOC_ID = stringPreferencesKey("loc_id")
    val LOC_AR = stringPreferencesKey("loc_ar")
    val LOC_EN = stringPreferencesKey("loc_en")
    val LOC_WCODE = intPreferencesKey("loc_wcode")
    val LOC_WAR = stringPreferencesKey("loc_war")
    val LOC_WEN = stringPreferencesKey("loc_wen")
    val LOC_LAT = doublePreferencesKey("loc_lat")
    val LOC_LON = doublePreferencesKey("loc_lon")
    val LOC_IS_GPS = booleanPreferencesKey("loc_is_gps")
  }

  val settingsFlow: Flow<UserSettings> =
    context.settingsDataStore.data.map { prefs ->
      val lang =
        runCatching { AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.EN.name) }
          .getOrDefault(AppLanguage.EN)
      val theme =
        runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name) }
          .getOrDefault(ThemeMode.DARK)
      val tempUnit =
        runCatching {
            TemperatureUnit.valueOf(prefs[Keys.TEMP_UNIT] ?: TemperatureUnit.CELSIUS.name)
          }
          .getOrDefault(TemperatureUnit.CELSIUS)
      val windUnit =
        runCatching { WindUnit.valueOf(prefs[Keys.WIND_UNIT] ?: WindUnit.KMH.name) }
          .getOrDefault(WindUnit.KMH)
      val def = UserSettings.DEFAULT_LOCATION
      val selectedLoc =
        SelectedLocation(
          id = prefs[Keys.LOC_ID] ?: def.id,
          nameAr = prefs[Keys.LOC_AR] ?: def.nameAr,
          nameEn = prefs[Keys.LOC_EN] ?: def.nameEn,
          wilayaCode = prefs[Keys.LOC_WCODE] ?: def.wilayaCode,
          wilayaNameAr = prefs[Keys.LOC_WAR] ?: def.wilayaNameAr,
          wilayaNameEn = prefs[Keys.LOC_WEN] ?: def.wilayaNameEn,
          lat = prefs[Keys.LOC_LAT] ?: def.lat,
          lon = prefs[Keys.LOC_LON] ?: def.lon,
          isGps = prefs[Keys.LOC_IS_GPS] ?: def.isGps,
        )
      UserSettings(
        language = lang,
        themeMode = theme,
        temperatureUnit = tempUnit,
        windUnit = windUnit,
        notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
        rainAlertsEnabled = prefs[Keys.RAIN_ALERTS] ?: true,
        severeAlertsEnabled = prefs[Keys.SEVERE_ALERTS] ?: true,
        selectedLocation = selectedLoc,
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setTemperatureUnit(unit: TemperatureUnit) {
    context.settingsDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
  }

  suspend fun setWindUnit(unit: WindUnit) {
    context.settingsDataStore.edit { it[Keys.WIND_UNIT] = unit.name }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.NOTIF_ENABLED] = enabled }
  }

  suspend fun setRainAlertsEnabled(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.RAIN_ALERTS] = enabled }
  }

  suspend fun setSevereAlertsEnabled(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SEVERE_ALERTS] = enabled }
  }

  suspend fun setSelectedLocation(location: SelectedLocation) {
    context.settingsDataStore.edit {
      it[Keys.LOC_ID] = location.id
      it[Keys.LOC_AR] = location.nameAr
      it[Keys.LOC_EN] = location.nameEn
      it[Keys.LOC_WCODE] = location.wilayaCode
      it[Keys.LOC_WAR] = location.wilayaNameAr
      it[Keys.LOC_WEN] = location.wilayaNameEn
      it[Keys.LOC_LAT] = location.lat
      it[Keys.LOC_LON] = location.lon
      it[Keys.LOC_IS_GPS] = location.isGps
    }
  }
}
