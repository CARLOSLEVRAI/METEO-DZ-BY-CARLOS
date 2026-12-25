package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// --- Open-Meteo Forecast API DTOs ---

@JsonClass(generateAdapter = true)
data class OpenMeteoForecastResponse(
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val timezone: String? = null,
  val current: CurrentDto? = null,
  val hourly: HourlyDto? = null,
  val daily: DailyDto? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentDto(
  val time: String = "",
  @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
  @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
  @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
  @Json(name = "is_day") val isDay: Int = 1,
  val precipitation: Double = 0.0,
  @Json(name = "weather_code") val weatherCode: Int = 0,
  @Json(name = "cloud_cover") val cloudCover: Int = 0,
  @Json(name = "pressure_msl") val pressureMsl: Double = 1013.0,
  @Json(name = "surface_pressure") val surfacePressure: Double = 1013.0,
  @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
  @Json(name = "wind_direction_10m") val windDirection10m: Int = 0,
  @Json(name = "wind_gusts_10m") val windGusts10m: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class HourlyDto(
  val time: List<String> = emptyList(),
  @Json(name = "temperature_2m") val temperature2m: List<Double?> = emptyList(),
  @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int?> = emptyList(),
  @Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
  val precipitation: List<Double?> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  val visibility: List<Double?> = emptyList(),
  @Json(name = "wind_speed_10m") val windSpeed10m: List<Double?> = emptyList(),
  @Json(name = "wind_direction_10m") val windDirection10m: List<Int?> = emptyList(),
  @Json(name = "uv_index") val uvIndex: List<Double?> = emptyList(),
  @Json(name = "is_day") val isDay: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyDto(
  val time: List<String> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  @Json(name = "temperature_2m_max") val temperature2mMax: List<Double?> = emptyList(),
  @Json(name = "temperature_2m_min") val temperature2mMin: List<Double?> = emptyList(),
  val sunrise: List<String?> = emptyList(),
  val sunset: List<String?> = emptyList(),
  @Json(name = "uv_index_max") val uvIndexMax: List<Double?> = emptyList(),
  @Json(name = "precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
  @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
  @Json(name = "wind_speed_10m_max") val windSpeed10mMax: List<Double?> = emptyList(),
  @Json(name = "wind_gusts_10m_max") val windGusts10mMax: List<Double?> = emptyList(),
  @Json(name = "wind_direction_10m_dominant") val windDirection10mDominant: List<Int?> = emptyList(),
)

// --- Open-Meteo Batch Map Forecast DTO ---

@JsonClass(generateAdapter = true)
data class BatchWeatherDto(
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val current: BatchCurrentDto? = null,
)

@JsonClass(generateAdapter = true)
data class BatchCurrentDto(
  @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
  @Json(name = "weather_code") val weatherCode: Int = 0,
  @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
  @Json(name = "is_day") val isDay: Int = 1,
)

// --- Open-Meteo Air Quality API DTOs ---

@JsonClass(generateAdapter = true)
data class OpenMeteoAirQualityResponse(
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val current: AirQualityCurrentDto? = null,
)

@JsonClass(generateAdapter = true)
data class AirQualityCurrentDto(
  val time: String = "",
  @Json(name = "european_aqi") val europeanAqi: Int? = null,
  @Json(name = "us_aqi") val usAqi: Int? = null,
  val pm10: Double? = null,
  @Json(name = "pm2_5") val pm25: Double? = null,
  @Json(name = "carbon_monoxide") val carbonMonoxide: Double? = null,
  @Json(name = "nitrogen_dioxide") val nitrogenDioxide: Double? = null,
  val ozone: Double? = null,
)

// --- Open-Meteo Geocoding API DTOs ---

@JsonClass(generateAdapter = true)
data class OpenMeteoGeocodingResponse(
  val results: List<GeocodingResultDto>? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
  val id: Long = 0L,
  val name: String = "",
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  @Json(name = "country_code") val countryCode: String? = null,
  val admin1: String? = null,
)

// --- Domain Models ---

data class WeatherBundle(
  val locationId: String,
  val latitude: Double,
  val longitude: Double,
  val fetchedAtMillis: Long,
  val isFromCache: Boolean,
  val current: CurrentWeather,
  val hourly: List<HourlyForecastPoint>,
  val daily: List<DailyForecastPoint>,
  val airQuality: AirQualityData?,
  val alerts: List<WeatherAlert>,
)

data class CurrentWeather(
  val temperatureC: Double,
  val feelsLikeC: Double,
  val tempMaxC: Double,
  val tempMinC: Double,
  val humidityPercent: Int,
  val windSpeedKmh: Double,
  val windDirectionDeg: Int,
  val windGustsKmh: Double,
  val cloudCoverPercent: Int,
  val pressureHpa: Double,
  val visibilityMeters: Double?,
  val uvIndex: Double?,
  val rainProbabilityPercent: Int,
  val precipitationMm: Double,
  val weatherCode: Int,
  val isDay: Boolean,
  val sunriseIso: String?,
  val sunsetIso: String?,
  val observationTimeIso: String,
)

data class HourlyForecastPoint(
  val timeIso: String,
  val hourLabel: String,
  val temperatureC: Double,
  val humidityPercent: Int,
  val rainProbabilityPercent: Int,
  val precipitationMm: Double,
  val weatherCode: Int,
  val windSpeedKmh: Double,
  val windDirectionDeg: Int,
  val uvIndex: Double,
  val isDay: Boolean,
)

data class DailyForecastPoint(
  val dateIso: String,
  val weatherCode: Int,
  val tempMaxC: Double,
  val tempMinC: Double,
  val sunriseIso: String?,
  val sunsetIso: String?,
  val uvIndexMax: Double,
  val precipitationSumMm: Double,
  val rainProbabilityMax: Int,
  val windSpeedMaxKmh: Double,
  val windGustsMaxKmh: Double,
  val windDirectionDominantDeg: Int,
)

data class AirQualityData(
  val europeanAqi: Int?,
  val usAqi: Int?,
  val pm25: Double?,
  val pm10: Double?,
  val carbonMonoxide: Double?,
  val nitrogenDioxide: Double?,
  val ozone: Double?,
  val timeIso: String,
) {
  val primaryAqi: Int? get() = europeanAqi ?: usAqi
}

enum class AlertSeverity {
  INFO,
  MODERATE,
  HIGH,
  EXTREME,
}

enum class AlertType {
  THUNDERSTORM,
  HEAVY_RAIN,
  EXTREME_HEAT,
  HIGH_WIND,
  HIGH_UV,
  POOR_AIR_QUALITY,
  FROST,
  RAIN_LIKELY,
}

data class WeatherAlert(
  val type: AlertType,
  val severity: AlertSeverity,
  val value: Double,
)

enum class WeatherAtmosphere {
  CLEAR_DAY,
  CLEAR_NIGHT,
  HOT_SAHARA,
  PARTLY_CLOUDY_DAY,
  CLOUDY_NIGHT,
  OVERCAST,
  FOG,
  RAIN,
  THUNDERSTORM,
  SNOW,
}

object WmoWeatherHelper {
  fun atmosphereFor(code: Int, isDay: Boolean, tempC: Double): WeatherAtmosphere =
    when (code) {
      0, 1 ->
        when {
          !isDay -> WeatherAtmosphere.CLEAR_NIGHT
          tempC >= 34.0 -> WeatherAtmosphere.HOT_SAHARA
          else -> WeatherAtmosphere.CLEAR_DAY
        }
      2 -> if (isDay) WeatherAtmosphere.PARTLY_CLOUDY_DAY else WeatherAtmosphere.CLOUDY_NIGHT
      3 -> WeatherAtmosphere.OVERCAST
      45, 48 -> WeatherAtmosphere.FOG
      51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherAtmosphere.RAIN
      71, 73, 75, 77, 85, 86 -> WeatherAtmosphere.SNOW
      95, 96, 99 -> WeatherAtmosphere.THUNDERSTORM
      else -> if (isDay) WeatherAtmosphere.CLEAR_DAY else WeatherAtmosphere.CLEAR_NIGHT
    }

  fun isRainCode(code: Int): Boolean =
    code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)

  fun isStormCode(code: Int): Boolean = code in listOf(95, 96, 99)
}

enum class TemperatureUnit {
  CELSIUS,
  FAHRENHEIT,
}

enum class WindUnit {
  KMH,
  MS,
  MPH,
}

enum class AppLanguage(val code: String) {
  EN("en"),
  AR("ar"),
}

enum class ThemeMode {
  DARK,
  LIGHT,
  SYSTEM,
}
