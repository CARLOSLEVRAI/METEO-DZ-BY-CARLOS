package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CommuneJson(
  val ar: String,
  val en: String,
  val lat: Double,
  val lon: Double,
)

@JsonClass(generateAdapter = true)
data class WilayaJson(
  val code: Int,
  val ar: String,
  val en: String,
  val lat: Double,
  val lon: Double,
  val isNew: Boolean,
  val communes: List<CommuneJson>,
)

data class Commune(
  val id: String,
  val wilayaCode: Int,
  val wilayaNameAr: String,
  val wilayaNameEn: String,
  val nameAr: String,
  val nameEn: String,
  val lat: Double,
  val lon: Double,
  val isNewWilaya: Boolean,
)

data class Wilaya(
  val code: Int,
  val nameAr: String,
  val nameEn: String,
  val lat: Double,
  val lon: Double,
  val isNew: Boolean,
  val communes: List<Commune>,
) {
  val formattedCode: String get() = code.toString().padStart(2, '0')
  val isCoastal: Boolean get() = code in AlgeriaGeography.coastalWilayaCodes
  val region: AlgeriaRegion get() = AlgeriaGeography.regionForWilaya(code, lat)
}

enum class AlgeriaRegion {
  ALL,
  NORTH,
  HIGHLANDS,
  SOUTH,
  SAHARA,
  NEW_WILAYAS,
}

object AlgeriaGeography {
  val coastalWilayaCodes: Set<Int> =
    setOf(2, 6, 13, 15, 16, 18, 21, 23, 27, 31, 35, 36, 42, 46)

  // Key national hubs shown in quick-access strips and prioritized map labels
  val majorHubOrder: List<Int> = listOf(16, 31, 25, 23, 6, 13, 19, 5, 47, 11, 1, 7, 30, 8)
  val majorMapLabelCodes: Set<Int> = setOf(16, 31, 25, 23, 6, 13, 19, 5, 47, 11, 1, 8, 30, 33, 37, 56)

  private val northWilayaCodes: Set<Int> =
    setOf(2, 6, 9, 10, 13, 15, 16, 18, 21, 22, 23, 24, 25, 26, 27, 29, 31, 35, 36, 42, 43, 44, 46, 48)

  private val highlandsWilayaCodes: Set<Int> =
    setOf(3, 4, 5, 12, 14, 17, 19, 20, 28, 32, 34, 38, 40, 41, 45, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68)

  private val southWilayaCodes: Set<Int> =
    setOf(7, 8, 30, 39, 47, 51, 55, 57, 58, 69)

  private val saharaWilayaCodes: Set<Int> =
    setOf(1, 11, 33, 37, 49, 50, 52, 53, 54, 56)

  fun regionForWilaya(code: Int, lat: Double): AlgeriaRegion =
    when (code) {
      in northWilayaCodes -> AlgeriaRegion.NORTH
      in highlandsWilayaCodes -> AlgeriaRegion.HIGHLANDS
      in southWilayaCodes -> AlgeriaRegion.SOUTH
      in saharaWilayaCodes -> AlgeriaRegion.SAHARA
      else ->
        when {
          lat >= 35.6 -> AlgeriaRegion.NORTH
          lat >= 33.6 -> AlgeriaRegion.HIGHLANDS
          lat >= 30.5 -> AlgeriaRegion.SOUTH
          else -> AlgeriaRegion.SAHARA
        }
    }
}

data class SelectedLocation(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val wilayaCode: Int,
  val wilayaNameAr: String,
  val wilayaNameEn: String,
  val lat: Double,
  val lon: Double,
  val isGps: Boolean = false,
) {
  fun displayName(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
  fun displayWilaya(isArabic: Boolean): String =
    if (wilayaCode > 0) {
      val codeStr = wilayaCode.toString().padStart(2, '0')
      val wName = if (isArabic) wilayaNameAr else wilayaNameEn
      "$codeStr · $wName"
    } else {
      if (isArabic) wilayaNameAr else wilayaNameEn
    }
}

data class GeoPoint(val lon: Double, val lat: Double)

data class WilayaMapSnapshot(
  val wilaya: Wilaya,
  val temperatureC: Double,
  val weatherCode: Int,
  val windSpeedKmh: Double,
  val isDay: Boolean,
)

data class RegionalInsight(
  val region: AlgeriaRegion,
  val stationCount: Int,
  val avgTempC: Double,
  val minTempC: Double,
  val maxTempC: Double,
  val warmestWilaya: Wilaya,
  val coolestWilaya: Wilaya,
  val avgWindKmh: Double,
  val maxWindKmh: Double,
  val rainyCount: Int,
  val stormCount: Int,
)

