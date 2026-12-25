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
  val region: AlgeriaRegion
    get() =
      when {
        lat >= 35.8 -> AlgeriaRegion.NORTH
        lat >= 33.4 -> AlgeriaRegion.HIGHLANDS
        else -> AlgeriaRegion.SOUTH
      }
}

enum class AlgeriaRegion {
  ALL,
  NORTH,
  HIGHLANDS,
  SOUTH,
  NEW_WILAYAS,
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
