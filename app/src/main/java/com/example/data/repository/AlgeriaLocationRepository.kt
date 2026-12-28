package com.example.data.repository

import android.content.Context
import com.example.data.model.AlgeriaGeography
import com.example.data.model.AlgeriaRegion
import com.example.data.model.Commune
import com.example.data.model.GeoPoint
import com.example.data.model.SelectedLocation
import com.example.data.model.Wilaya
import com.example.data.model.WilayaJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.text.Normalizer
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AlgeriaLocationRepository(
  private val context: Context,
  private val moshi: Moshi,
) {
  private val loadMutex = Mutex()
  @Volatile private var loaded = false

  var wilayas: List<Wilaya> = emptyList()
    private set

  var allCommunes: List<Commune> = emptyList()
    private set

  var algeriaBorder: List<GeoPoint> = emptyList()
    private set

  private var wilayaByCode: Map<Int, Wilaya> = emptyMap()

  suspend fun ensureLoaded() {
    if (loaded) return
    loadMutex.withLock {
      if (loaded) return
      withContext(Dispatchers.IO) {
        val raw =
          context.assets.open("algeria_locations.json").bufferedReader().use { it.readText() }
        val listType = Types.newParameterizedType(List::class.java, WilayaJson::class.java)
        val adapter = moshi.adapter<List<WilayaJson>>(listType)
        val parsed = adapter.fromJson(raw).orEmpty()

        val communesFlat = ArrayList<Commune>(1600)
        val mappedWilayas =
          parsed.map { wj ->
            val communes =
              wj.communes.mapIndexed { idx, cj ->
                val c =
                  Commune(
                    id = "w${wj.code}_c${idx}_${normalizeAscii(cj.en).take(16)}",
                    wilayaCode = wj.code,
                    wilayaNameAr = wj.ar,
                    wilayaNameEn = wj.en,
                    nameAr = cj.ar,
                    nameEn = cj.en,
                    lat = cj.lat,
                    lon = cj.lon,
                    isNewWilaya = wj.isNew,
                  )
                communesFlat.add(c)
                c
              }
            Wilaya(
              code = wj.code,
              nameAr = wj.ar,
              nameEn = wj.en,
              lat = wj.lat,
              lon = wj.lon,
              isNew = wj.isNew,
              communes = communes,
            )
          }

        val borderRaw =
          context.assets.open("algeria_border.json").bufferedReader().use { it.readText() }
        val pairType = Types.newParameterizedType(List::class.java, Double::class.javaObjectType)
        val borderType = Types.newParameterizedType(List::class.java, pairType)
        val borderAdapter = moshi.adapter<List<List<Double>>>(borderType)
        val borderPts =
          borderAdapter
            .fromJson(borderRaw)
            .orEmpty()
            .filter { it.size >= 2 }
            .map { GeoPoint(lon = it[0], lat = it[1]) }

        wilayas = mappedWilayas
        allCommunes = communesFlat
        wilayaByCode = mappedWilayas.associateBy { it.code }
        algeriaBorder = borderPts
        loaded = true
      }
    }
  }

  fun getWilayaByCode(code: Int): Wilaya? = wilayaByCode[code]

  fun toSelectedLocation(wilaya: Wilaya): SelectedLocation =
    SelectedLocation(
      id = "w${wilaya.code}_capital",
      nameAr = wilaya.nameAr,
      nameEn = wilaya.nameEn,
      wilayaCode = wilaya.code,
      wilayaNameAr = wilaya.nameAr,
      wilayaNameEn = wilaya.nameEn,
      lat = wilaya.lat,
      lon = wilaya.lon,
      isGps = false,
    )

  fun toSelectedLocation(commune: Commune): SelectedLocation =
    SelectedLocation(
      id = commune.id,
      nameAr = commune.nameAr,
      nameEn = commune.nameEn,
      wilayaCode = commune.wilayaCode,
      wilayaNameAr = commune.wilayaNameAr,
      wilayaNameEn = commune.wilayaNameEn,
      lat = commune.lat,
      lon = commune.lon,
      isGps = false,
    )

  fun wilayasByRegion(region: AlgeriaRegion): List<Wilaya> =
    when (region) {
      AlgeriaRegion.ALL -> wilayas
      AlgeriaRegion.NORTH -> wilayas.filter { it.region == AlgeriaRegion.NORTH }
      AlgeriaRegion.HIGHLANDS -> wilayas.filter { it.region == AlgeriaRegion.HIGHLANDS }
      AlgeriaRegion.SOUTH -> wilayas.filter { it.region == AlgeriaRegion.SOUTH }
      AlgeriaRegion.SAHARA -> wilayas.filter { it.region == AlgeriaRegion.SAHARA }
      AlgeriaRegion.NEW_WILAYAS -> wilayas.filter { it.isNew }
    }

  fun searchWilayas(query: String, regionFilter: AlgeriaRegion = AlgeriaRegion.ALL): List<Wilaya> {
    val base = wilayasByRegion(regionFilter)
    val q = query.trim()
    if (q.isEmpty()) return base
    val qAscii = normalizeAscii(q)
    val qAr = normalizeArabic(q)
    return base.filter { w ->
      w.formattedCode.contains(q) ||
        w.code.toString() == q ||
        (qAscii.isNotEmpty() && normalizeAscii(w.nameEn).contains(qAscii)) ||
        (qAr.isNotEmpty() && normalizeArabic(w.nameAr).contains(qAr)) ||
        w.communes.any { c ->
          (qAscii.isNotEmpty() && normalizeAscii(c.nameEn).contains(qAscii)) ||
            (qAr.isNotEmpty() && normalizeArabic(c.nameAr).contains(qAr))
        }
    }
  }

  fun searchCommunes(query: String, wilayaCode: Int? = null, limit: Int = 60): List<Commune> {
    val q = query.trim()
    val pool =
      if (wilayaCode != null) wilayaByCode[wilayaCode]?.communes.orEmpty() else allCommunes
    if (q.isEmpty()) return pool.take(limit)
    val qAscii = normalizeAscii(q)
    val qAr = normalizeArabic(q)
    return pool
      .asSequence()
      .filter { c ->
        (qAscii.isNotEmpty() &&
          (normalizeAscii(c.nameEn).contains(qAscii) ||
            normalizeAscii(c.wilayaNameEn).contains(qAscii))) ||
          (qAr.isNotEmpty() &&
            (normalizeArabic(c.nameAr).contains(qAr) ||
              normalizeArabic(c.wilayaNameAr).contains(qAr))) ||
          c.wilayaCode.toString().padStart(2, '0') == q
      }
      .sortedBy { c ->
        when {
          qAscii.isNotEmpty() && normalizeAscii(c.nameEn).startsWith(qAscii) -> 0
          qAr.isNotEmpty() && normalizeArabic(c.nameAr).startsWith(qAr) -> 0
          else -> 1
        }
      }
      .take(limit)
      .toList()
  }

  fun findNearestLocation(lat: Double, lon: Double): SelectedLocation {
    val nearest = allCommunes.minByOrNull { haversineKm(lat, lon, it.lat, it.lon) }
    return if (nearest != null && haversineKm(lat, lon, nearest.lat, nearest.lon) < 180.0) {
      SelectedLocation(
        id = nearest.id,
        nameAr = nearest.nameAr,
        nameEn = nearest.nameEn,
        wilayaCode = nearest.wilayaCode,
        wilayaNameAr = nearest.wilayaNameAr,
        wilayaNameEn = nearest.wilayaNameEn,
        lat = lat,
        lon = lon,
        isGps = true,
      )
    } else {
      SelectedLocation(
        id = "gps_${String.format(java.util.Locale.US, "%.2f_%.2f", lat, lon)}",
        nameAr = "موقعي الحالي",
        nameEn = "Current Location",
        wilayaCode = 0,
        wilayaNameAr = "الجزائر",
        wilayaNameEn = "GPS",
        lat = lat,
        lon = lon,
        isGps = true,
      )
    }
  }

  fun majorHubWilayas(): List<Wilaya> =
    AlgeriaGeography.majorHubOrder.mapNotNull { wilayaByCode[it] }

  fun popularWilayas(): List<Wilaya> {
    val codes = listOf(16, 31, 25, 23, 6, 13, 19, 5, 47, 11, 1, 7, 30, 8, 59, 60, 68, 56)
    return codes.mapNotNull { wilayaByCode[it] }
  }

  private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a =
      sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * r * asin(sqrt(a.coerceIn(0.0, 1.0)))
  }

  private fun normalizeAscii(s: String): String {
    val normalized = Normalizer.normalize(s, Normalizer.Form.NFKD)
    return normalized
      .replace(Regex("[^\\p{ASCII}]"), "")
      .lowercase()
      .replace(Regex("[^a-z0-9]"), "")
  }

  private fun normalizeArabic(s: String): String {
    return s
      .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
      .replace('أ', 'ا')
      .replace('إ', 'ا')
      .replace('آ', 'ا')
      .replace('ة', 'ه')
      .replace('ى', 'ي')
      .replace(Regex("[^\\u0621-\\u064A0-9]"), "")
  }
}
