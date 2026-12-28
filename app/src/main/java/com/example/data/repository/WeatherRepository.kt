package com.example.data.repository

import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteEntity
import com.example.data.local.WeatherCacheDao
import com.example.data.local.WeatherCacheEntity
import com.example.data.model.AirQualityData
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertType
import com.example.data.model.AlgeriaRegion
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastPoint
import com.example.data.model.GeocodingResultDto
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.OpenMeteoAirQualityResponse
import com.example.data.model.OpenMeteoForecastResponse
import com.example.data.model.RegionalInsight
import com.example.data.model.SelectedLocation
import com.example.data.model.WeatherAlert
import com.example.data.model.WeatherBundle
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.data.model.WmoWeatherHelper
import com.example.data.remote.OpenMeteoAirQualityApi
import com.example.data.remote.OpenMeteoForecastApi
import com.example.data.remote.OpenMeteoGeocodingApi
import com.squareup.moshi.Moshi
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface WeatherFetchResult {
  data class Success(val bundle: WeatherBundle) : WeatherFetchResult
  data class Error(val isOffline: Boolean, val message: String) : WeatherFetchResult
}

class WeatherRepository(
  private val forecastApi: OpenMeteoForecastApi,
  private val airQualityApi: OpenMeteoAirQualityApi,
  private val geocodingApi: OpenMeteoGeocodingApi,
  private val cacheDao: WeatherCacheDao,
  private val favoriteDao: FavoriteDao,
  private val moshi: Moshi,
) {
  private val forecastAdapter = moshi.adapter(OpenMeteoForecastResponse::class.java)
  private val aqAdapter = moshi.adapter(OpenMeteoAirQualityResponse::class.java)

  @Volatile private var cachedBatchSnapshots: List<WilayaMapSnapshot> = emptyList()
  @Volatile private var cachedBatchTimestampMillis: Long = 0L

  val lastBatchUpdatedMillis: Long?
    get() = cachedBatchTimestampMillis.takeIf { it > 0L }

  companion object {
    private const val CACHE_TTL_MILLIS = 15 * 60 * 1000L // 15 min smart cache
    private const val BATCH_CACHE_TTL_MILLIS = 15 * 60 * 1000L // 15 min batch cache for map & insights
  }

  val favoritesFlow: Flow<List<SelectedLocation>> =
    favoriteDao.observeFavorites().map { list ->
      list.map {
        SelectedLocation(
          id = it.id,
          nameAr = it.nameAr,
          nameEn = it.nameEn,
          wilayaCode = it.wilayaCode,
          wilayaNameAr = it.wilayaNameAr,
          wilayaNameEn = it.wilayaNameEn,
          lat = it.lat,
          lon = it.lon,
          isGps = false,
        )
      }
    }

  val cacheCountFlow: Flow<Int> = cacheDao.observeCount()

  suspend fun toggleFavorite(location: SelectedLocation): Boolean {
    val existing = favoriteDao.getById(location.id)
    return if (existing != null) {
      favoriteDao.deleteById(location.id)
      false
    } else {
      favoriteDao.upsert(
        FavoriteEntity(
          id = location.id,
          nameAr = location.nameAr,
          nameEn = location.nameEn,
          wilayaCode = location.wilayaCode,
          wilayaNameAr = location.wilayaNameAr,
          wilayaNameEn = location.wilayaNameEn,
          lat = location.lat,
          lon = location.lon,
        )
      )
      true
    }
  }

  suspend fun removeFavorite(id: String) {
    favoriteDao.deleteById(id)
  }

  suspend fun clearCache() {
    cacheDao.clearAll()
    cachedBatchSnapshots = emptyList()
    cachedBatchTimestampMillis = 0L
  }

  suspend fun getCachedWeather(location: SelectedLocation): WeatherBundle? {
    val cached = cacheDao.getCache(location.id) ?: return null
    val forecast = runCatching { forecastAdapter.fromJson(cached.forecastJson) }.getOrNull()
      ?: return null
    val aq =
      cached.airQualityJson?.let { runCatching { aqAdapter.fromJson(it) }.getOrNull() }
    return mapToBundle(location.id, forecast, aq, cached.fetchedAtMillis, isFromCache = true)
  }

  suspend fun fetchWeather(
    location: SelectedLocation,
    forceRefresh: Boolean = false,
  ): WeatherFetchResult {
    val cached = cacheDao.getCache(location.id)
    val now = System.currentTimeMillis()
    if (!forceRefresh && cached != null && now - cached.fetchedAtMillis < CACHE_TTL_MILLIS) {
      val forecast = runCatching { forecastAdapter.fromJson(cached.forecastJson) }.getOrNull()
      if (forecast != null) {
        val aq =
          cached.airQualityJson?.let { runCatching { aqAdapter.fromJson(it) }.getOrNull() }
        return WeatherFetchResult.Success(
          mapToBundle(location.id, forecast, aq, cached.fetchedAtMillis, isFromCache = false)
        )
      }
    }

    return try {
      coroutineScope {
        val forecastDeferred = async {
          forecastApi.getForecast(latitude = location.lat, longitude = location.lon)
        }
        val aqDeferred = async {
          runCatching {
            airQualityApi.getAirQuality(latitude = location.lat, longitude = location.lon)
          }.getOrNull()
        }
        val forecast = forecastDeferred.await()
        val aq = aqDeferred.await()
        val fetchedAt = System.currentTimeMillis()

        cacheDao.putCache(
          WeatherCacheEntity(
            locationId = location.id,
            forecastJson = forecastAdapter.toJson(forecast),
            airQualityJson = aq?.let { aqAdapter.toJson(it) },
            fetchedAtMillis = fetchedAt,
          )
        )

        WeatherFetchResult.Success(
          mapToBundle(location.id, forecast, aq, fetchedAt, isFromCache = false)
        )
      }
    } catch (e: Exception) {
      if (cached != null) {
        val forecast = runCatching { forecastAdapter.fromJson(cached.forecastJson) }.getOrNull()
        if (forecast != null) {
          val aq =
            cached.airQualityJson?.let { runCatching { aqAdapter.fromJson(it) }.getOrNull() }
          return WeatherFetchResult.Success(
            mapToBundle(location.id, forecast, aq, cached.fetchedAtMillis, isFromCache = true)
          )
        }
      }
      val offline = e is IOException
      WeatherFetchResult.Error(
        isOffline = offline,
        message = e.localizedMessage ?: "Network error",
      )
    }
  }

  suspend fun fetchBatchForWilayas(
    wilayas: List<Wilaya>,
    forceRefresh: Boolean = false,
  ): Result<BatchWeatherResult> {
    if (wilayas.isEmpty()) {
      return Result.success(BatchWeatherResult(emptyList(), 0L, isFromCache = false))
    }
    val now = System.currentTimeMillis()
    if (!forceRefresh &&
      cachedBatchSnapshots.isNotEmpty() &&
      now - cachedBatchTimestampMillis < BATCH_CACHE_TTL_MILLIS
    ) {
      return Result.success(
        BatchWeatherResult(
          snapshots = cachedBatchSnapshots,
          fetchedAtMillis = cachedBatchTimestampMillis,
          isFromCache = true,
        )
      )
    }
    return runCatching {
      val chunks = wilayas.chunked(35)
      val out = ArrayList<WilayaMapSnapshot>(wilayas.size)
      for (chunk in chunks) {
        val lats = chunk.joinToString(",") { String.format(Locale.US, "%.4f", it.lat) }
        val lons = chunk.joinToString(",") { String.format(Locale.US, "%.4f", it.lon) }
        val response = forecastApi.getBatchCurrentWeather(latitudes = lats, longitudes = lons)
        chunk.forEachIndexed { idx, wilaya ->
          val curr = response.getOrNull(idx)?.current
          if (curr != null) {
            out.add(
              WilayaMapSnapshot(
                wilaya = wilaya,
                temperatureC = curr.temperature2m,
                weatherCode = curr.weatherCode,
                windSpeedKmh = curr.windSpeed10m,
                isDay = curr.isDay == 1,
              )
            )
          }
        }
      }
      if (out.isEmpty()) error("No station readings returned from Open-Meteo")
      val fetchedAt = System.currentTimeMillis()
      cachedBatchSnapshots = out
      cachedBatchTimestampMillis = fetchedAt
      BatchWeatherResult(snapshots = out, fetchedAtMillis = fetchedAt, isFromCache = false)
    }.recoverCatching { err ->
      if (cachedBatchSnapshots.isNotEmpty()) {
        BatchWeatherResult(
          snapshots = cachedBatchSnapshots,
          fetchedAtMillis = cachedBatchTimestampMillis,
          isFromCache = true,
        )
      } else {
        throw err
      }
    }
  }

  suspend fun fetchFavoritesSummary(
    favorites: List<SelectedLocation>
  ): Map<String, FavoriteWeatherSummary> {
    if (favorites.isEmpty()) return emptyMap()
    return runCatching {
      if (favorites.size == 1) {
        val res = fetchWeather(favorites.first(), forceRefresh = false)
        if (res is WeatherFetchResult.Success) {
          val c = res.bundle.current
          return@runCatching mapOf(
            favorites.first().id to
              FavoriteWeatherSummary(
                temperatureC = c.temperatureC,
                tempMaxC = c.tempMaxC,
                tempMinC = c.tempMinC,
                weatherCode = c.weatherCode,
                windSpeedKmh = c.windSpeedKmh,
                humidityPercent = c.humidityPercent,
                isDay = c.isDay,
              )
          )
        }
        return@runCatching emptyMap()
      }
      val lats = favorites.joinToString(",") { String.format(Locale.US, "%.4f", it.lat) }
      val lons = favorites.joinToString(",") { String.format(Locale.US, "%.4f", it.lon) }
      val response = forecastApi.getBatchCurrentWeather(latitudes = lats, longitudes = lons)
      val map = HashMap<String, FavoriteWeatherSummary>()
      favorites.forEachIndexed { idx, loc ->
        val curr = response.getOrNull(idx)?.current
        if (curr != null) {
          map[loc.id] =
            FavoriteWeatherSummary(
              temperatureC = curr.temperature2m,
              tempMaxC = null,
              tempMinC = null,
              weatherCode = curr.weatherCode,
              windSpeedKmh = curr.windSpeed10m,
              humidityPercent = null,
              isDay = curr.isDay == 1,
            )
        }
      }
      map
    }.getOrDefault(emptyMap())
  }

  suspend fun searchGeocoding(query: String, languageCode: String): List<GeocodingResultDto> {
    if (query.trim().length < 2) return emptyList()
    return runCatching {
      geocodingApi.searchLocation(name = query.trim(), count = 8, language = languageCode).results
        .orEmpty()
    }.getOrDefault(emptyList())
  }

  private fun mapToBundle(
    locationId: String,
    forecast: OpenMeteoForecastResponse,
    aqResponse: OpenMeteoAirQualityResponse?,
    fetchedAtMillis: Long,
    isFromCache: Boolean,
  ): WeatherBundle {
    val curDto = forecast.current ?: error("Missing current weather block")
    val hourlyDto = forecast.hourly
    val dailyDto = forecast.daily

    // Determine starting hourly index aligned to current observation hour
    val currentHourPrefix = curDto.time.take(13)
    val hourlyTimes = hourlyDto?.time.orEmpty()
    val startIdx =
      hourlyTimes.indexOfFirst { it.startsWith(currentHourPrefix) }.takeIf { it >= 0 } ?: 0

    val hourlyPoints =
      hourlyTimes
        .drop(startIdx)
        .take(24)
        .mapIndexed { offset, timeIso ->
          val i = startIdx + offset
          HourlyForecastPoint(
            timeIso = timeIso,
            hourLabel = timeIso.substringAfter('T', timeIso).take(5),
            temperatureC = hourlyDto?.temperature2m?.getOrNull(i) ?: curDto.temperature2m,
            humidityPercent = hourlyDto?.relativeHumidity2m?.getOrNull(i) ?: curDto.relativeHumidity2m,
            rainProbabilityPercent = hourlyDto?.precipitationProbability?.getOrNull(i) ?: 0,
            precipitationMm = hourlyDto?.precipitation?.getOrNull(i) ?: 0.0,
            weatherCode = hourlyDto?.weatherCode?.getOrNull(i) ?: curDto.weatherCode,
            windSpeedKmh = hourlyDto?.windSpeed10m?.getOrNull(i) ?: curDto.windSpeed10m,
            windDirectionDeg = hourlyDto?.windDirection10m?.getOrNull(i) ?: curDto.windDirection10m,
            uvIndex = hourlyDto?.uvIndex?.getOrNull(i) ?: 0.0,
            isDay = (hourlyDto?.isDay?.getOrNull(i) ?: curDto.isDay) == 1,
          )
        }

    val dailyTimes = dailyDto?.time.orEmpty()
    val dailyPoints =
      dailyTimes.mapIndexed { i, dateIso ->
        DailyForecastPoint(
          dateIso = dateIso,
          weatherCode = dailyDto?.weatherCode?.getOrNull(i) ?: 0,
          tempMaxC = dailyDto?.temperature2mMax?.getOrNull(i) ?: curDto.temperature2m,
          tempMinC = dailyDto?.temperature2mMin?.getOrNull(i) ?: curDto.temperature2m,
          sunriseIso = dailyDto?.sunrise?.getOrNull(i),
          sunsetIso = dailyDto?.sunset?.getOrNull(i),
          uvIndexMax = dailyDto?.uvIndexMax?.getOrNull(i) ?: 0.0,
          precipitationSumMm = dailyDto?.precipitationSum?.getOrNull(i) ?: 0.0,
          rainProbabilityMax = dailyDto?.precipitationProbabilityMax?.getOrNull(i) ?: 0,
          windSpeedMaxKmh = dailyDto?.windSpeed10mMax?.getOrNull(i) ?: 0.0,
          windGustsMaxKmh = dailyDto?.windGusts10mMax?.getOrNull(i) ?: 0.0,
          windDirectionDominantDeg = dailyDto?.windDirection10mDominant?.getOrNull(i) ?: 0,
        )
      }

    val today = dailyPoints.firstOrNull()
    val currentHourPoint = hourlyPoints.firstOrNull()
    val visibility = hourlyDto?.visibility?.getOrNull(startIdx)
    val currentUv = hourlyDto?.uvIndex?.getOrNull(startIdx)
    val aqCurrent = aqResponse?.current
    val aq =
      if (aqCurrent != null) {
        AirQualityData(
          europeanAqi = aqCurrent.europeanAqi,
          usAqi = aqCurrent.usAqi,
          pm25 = aqCurrent.pm25,
          pm10 = aqCurrent.pm10,
          carbonMonoxide = aqCurrent.carbonMonoxide,
          nitrogenDioxide = aqCurrent.nitrogenDioxide,
          ozone = aqCurrent.ozone,
          timeIso = aqCurrent.time,
        )
      } else {
        null
      }

    val current =
      CurrentWeather(
        temperatureC = curDto.temperature2m,
        feelsLikeC = curDto.apparentTemperature,
        tempMaxC = today?.tempMaxC ?: curDto.temperature2m,
        tempMinC = today?.tempMinC ?: curDto.temperature2m,
        humidityPercent = curDto.relativeHumidity2m,
        windSpeedKmh = curDto.windSpeed10m,
        windDirectionDeg = curDto.windDirection10m,
        windGustsKmh = curDto.windGusts10m,
        cloudCoverPercent = curDto.cloudCover,
        pressureHpa = if (curDto.pressureMsl > 0) curDto.pressureMsl else curDto.surfacePressure,
        visibilityMeters = visibility,
        uvIndex = currentUv,
        rainProbabilityPercent =
          currentHourPoint?.rainProbabilityPercent ?: today?.rainProbabilityMax ?: 0,
        precipitationMm = curDto.precipitation,
        weatherCode = curDto.weatherCode,
        isDay = curDto.isDay == 1,
        sunriseIso = today?.sunriseIso,
        sunsetIso = today?.sunsetIso,
        observationTimeIso = curDto.time,
      )

    val alerts = deriveRealAlerts(current, hourlyPoints, today, aq)

    return WeatherBundle(
      locationId = locationId,
      latitude = forecast.latitude,
      longitude = forecast.longitude,
      fetchedAtMillis = fetchedAtMillis,
      isFromCache = isFromCache,
      current = current,
      hourly = hourlyPoints,
      daily = dailyPoints,
      airQuality = aq,
      alerts = alerts,
    )
  }

  private fun deriveRealAlerts(
    current: CurrentWeather,
    hourly: List<HourlyForecastPoint>,
    today: DailyForecastPoint?,
    aq: AirQualityData?,
  ): List<WeatherAlert> {
    val alerts = mutableListOf<WeatherAlert>()
    if (WmoWeatherHelper.isStormCode(current.weatherCode) ||
      hourly.take(12).any { WmoWeatherHelper.isStormCode(it.weatherCode) }
    ) {
      alerts.add(WeatherAlert(AlertType.THUNDERSTORM, AlertSeverity.EXTREME, current.precipitationMm))
    }
    val maxRainNext12h = hourly.take(12).maxOfOrNull { it.rainProbabilityPercent } ?: 0
    val totalPrecip = today?.precipitationSumMm ?: 0.0
    if (totalPrecip >= 15.0) {
      alerts.add(WeatherAlert(AlertType.HEAVY_RAIN, AlertSeverity.HIGH, totalPrecip))
    } else if (maxRainNext12h >= 60 || WmoWeatherHelper.isRainCode(current.weatherCode)) {
      alerts.add(
        WeatherAlert(AlertType.RAIN_LIKELY, AlertSeverity.INFO, maxRainNext12h.toDouble())
      )
    }
    val maxTemp = today?.tempMaxC ?: current.temperatureC
    if (maxTemp >= 40.0) {
      alerts.add(WeatherAlert(AlertType.EXTREME_HEAT, AlertSeverity.EXTREME, maxTemp))
    }
    if ((today?.tempMinC ?: current.temperatureC) <= 2.0) {
      alerts.add(WeatherAlert(AlertType.FROST, AlertSeverity.MODERATE, today?.tempMinC ?: 0.0))
    }
    val maxWind = maxOf(current.windGustsKmh, today?.windGustsMaxKmh ?: 0.0, current.windSpeedKmh)
    if (maxWind >= 55.0) {
      alerts.add(WeatherAlert(AlertType.HIGH_WIND, AlertSeverity.HIGH, maxWind))
    }
    val maxUv = maxOf(current.uvIndex ?: 0.0, today?.uvIndexMax ?: 0.0)
    if (maxUv >= 8.0) {
      alerts.add(WeatherAlert(AlertType.HIGH_UV, AlertSeverity.MODERATE, maxUv))
    }
    val aqi = aq?.europeanAqi ?: 0
    if (aqi >= 80) {
      alerts.add(WeatherAlert(AlertType.POOR_AIR_QUALITY, AlertSeverity.HIGH, aqi.toDouble()))
    }
    return alerts
  }
}

data class FavoriteWeatherSummary(
  val temperatureC: Double,
  val tempMaxC: Double?,
  val tempMinC: Double?,
  val weatherCode: Int,
  val windSpeedKmh: Double,
  val humidityPercent: Int?,
  val isDay: Boolean,
)

data class BatchWeatherResult(
  val snapshots: List<WilayaMapSnapshot>,
  val fetchedAtMillis: Long,
  val isFromCache: Boolean,
)

object RegionalWeatherAnalyzer {
  private val orderedRegions =
    listOf(
      AlgeriaRegion.NORTH,
      AlgeriaRegion.HIGHLANDS,
      AlgeriaRegion.SOUTH,
      AlgeriaRegion.SAHARA,
    )

  /**
   * Computes factual regional weather summaries directly from live Open-Meteo wilaya readings.
   * Never fabricates data: regions without station readings are omitted.
   */
  fun computeInsights(snapshots: List<WilayaMapSnapshot>): List<RegionalInsight> {
    if (snapshots.isEmpty()) return emptyList()
    val grouped = snapshots.groupBy { it.wilaya.region }
    return orderedRegions.mapNotNull { region ->
      val stations = grouped[region].orEmpty()
      if (stations.isEmpty()) return@mapNotNull null
      val warmest = stations.maxBy { it.temperatureC }
      val coolest = stations.minBy { it.temperatureC }
      RegionalInsight(
        region = region,
        stationCount = stations.size,
        avgTempC = stations.map { it.temperatureC }.average(),
        minTempC = coolest.temperatureC,
        maxTempC = warmest.temperatureC,
        warmestWilaya = warmest.wilaya,
        coolestWilaya = coolest.wilaya,
        avgWindKmh = stations.map { it.windSpeedKmh }.average(),
        maxWindKmh = stations.maxOf { it.windSpeedKmh },
        rainyCount = stations.count { WmoWeatherHelper.isRainCode(it.weatherCode) },
        stormCount = stations.count { WmoWeatherHelper.isStormCode(it.weatherCode) },
      )
    }
  }
}

