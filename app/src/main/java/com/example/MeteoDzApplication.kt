package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.remote.OpenMeteoAirQualityApi
import com.example.data.remote.OpenMeteoForecastApi
import com.example.data.remote.OpenMeteoGeocodingApi
import com.example.data.repository.AlgeriaLocationRepository
import com.example.data.repository.WeatherRepository
import com.example.util.LocationProvider
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer(context: Application) {
  val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val okHttpClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .writeTimeout(15, TimeUnit.SECONDS)
      .build()

  private val forecastRetrofit: Retrofit =
    Retrofit.Builder()
      .baseUrl("https://api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()

  private val airQualityRetrofit: Retrofit =
    Retrofit.Builder()
      .baseUrl("https://air-quality-api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()

  private val geocodingRetrofit: Retrofit =
    Retrofit.Builder()
      .baseUrl("https://geocoding-api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()

  val database: AppDatabase = AppDatabase.getInstance(context)
  val settingsDataStore: SettingsDataStore = SettingsDataStore(context)
  val locationProvider: LocationProvider = LocationProvider(context)
  val algeriaLocationRepository: AlgeriaLocationRepository =
    AlgeriaLocationRepository(context, moshi)
  val weatherRepository: WeatherRepository =
    WeatherRepository(
      forecastApi = forecastRetrofit.create(OpenMeteoForecastApi::class.java),
      airQualityApi = airQualityRetrofit.create(OpenMeteoAirQualityApi::class.java),
      geocodingApi = geocodingRetrofit.create(OpenMeteoGeocodingApi::class.java),
      cacheDao = database.weatherCacheDao(),
      favoriteDao = database.favoriteDao(),
      moshi = moshi,
    )
}

class MeteoDzApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
