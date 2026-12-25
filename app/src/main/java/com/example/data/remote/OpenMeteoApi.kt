package com.example.data.remote

import com.example.data.model.BatchWeatherDto
import com.example.data.model.OpenMeteoAirQualityResponse
import com.example.data.model.OpenMeteoForecastResponse
import com.example.data.model.OpenMeteoGeocodingResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoForecastApi {
  @GET("v1/forecast")
  suspend fun getForecast(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current")
    current: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m",
    @Query("hourly")
    hourly: String =
      "temperature_2m,relative_humidity_2m,precipitation_probability,precipitation,weather_code,visibility,wind_speed_10m,wind_direction_10m,uv_index,is_day",
    @Query("daily")
    daily: String =
      "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant",
    @Query("forecast_days") forecastDays: Int = 16,
    @Query("timezone") timezone: String = "Africa/Algiers",
  ): OpenMeteoForecastResponse

  @GET("v1/forecast")
  suspend fun getBatchCurrentWeather(
    @Query("latitude") latitudes: String,
    @Query("longitude") longitudes: String,
    @Query("current") current: String = "temperature_2m,weather_code,wind_speed_10m,is_day",
    @Query("timezone") timezone: String = "Africa/Algiers",
  ): List<BatchWeatherDto>
}

interface OpenMeteoAirQualityApi {
  @GET("v1/air-quality")
  suspend fun getAirQuality(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current")
    current: String = "european_aqi,us_aqi,pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,ozone",
    @Query("timezone") timezone: String = "Africa/Algiers",
  ): OpenMeteoAirQualityResponse
}

interface OpenMeteoGeocodingApi {
  @GET("v1/search")
  suspend fun searchLocation(
    @Query("name") name: String,
    @Query("count") count: Int = 10,
    @Query("language") language: String = "en",
    @Query("countryCode") countryCode: String = "DZ",
  ): OpenMeteoGeocodingResponse
}
