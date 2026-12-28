package com.example

import com.example.data.model.AlgeriaGeography
import com.example.data.model.AlgeriaRegion
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.data.repository.RegionalWeatherAnalyzer
import com.example.ui.strings.ArabicStrings
import com.example.ui.strings.EnglishStrings
import com.example.ui.strings.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalWeatherLogicTest {

  private fun wilaya(code: Int, en: String, ar: String, lat: Double, lon: Double, isNew: Boolean = false) =
    Wilaya(
      code = code,
      nameAr = ar,
      nameEn = en,
      lat = lat,
      lon = lon,
      isNew = isNew,
      communes = emptyList(),
    )

  @Test
  fun classifiesMajorAlgerianWilayasIntoAccurateRegions() {
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(16, 36.75)) // Algiers
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(31, 35.71)) // Oran (coastal!)
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(23, 36.90)) // Annaba
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(25, 36.37)) // Constantine
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(6, 36.75)) // Bejaia
    assertEquals(AlgeriaRegion.NORTH, AlgeriaGeography.regionForWilaya(13, 34.88)) // Tlemcen

    assertEquals(AlgeriaRegion.HIGHLANDS, AlgeriaGeography.regionForWilaya(19, 36.19)) // Setif
    assertEquals(AlgeriaRegion.HIGHLANDS, AlgeriaGeography.regionForWilaya(5, 35.56)) // Batna
    assertEquals(AlgeriaRegion.HIGHLANDS, AlgeriaGeography.regionForWilaya(59, 34.11)) // Aflou
    assertEquals(AlgeriaRegion.HIGHLANDS, AlgeriaGeography.regionForWilaya(68, 35.22)) // Bou Saada

    assertEquals(AlgeriaRegion.SOUTH, AlgeriaGeography.regionForWilaya(47, 32.48)) // Ghardaia
    assertEquals(AlgeriaRegion.SOUTH, AlgeriaGeography.regionForWilaya(30, 31.95)) // Ouargla
    assertEquals(AlgeriaRegion.SOUTH, AlgeriaGeography.regionForWilaya(8, 31.62)) // Bechar
    assertEquals(AlgeriaRegion.SOUTH, AlgeriaGeography.regionForWilaya(69, 32.90)) // El Abiodh Sidi Cheikh

    assertEquals(AlgeriaRegion.SAHARA, AlgeriaGeography.regionForWilaya(1, 27.87)) // Adrar
    assertEquals(AlgeriaRegion.SAHARA, AlgeriaGeography.regionForWilaya(11, 22.79)) // Tamanrasset
    assertEquals(AlgeriaRegion.SAHARA, AlgeriaGeography.regionForWilaya(37, 27.67)) // Tindouf
    assertEquals(AlgeriaRegion.SAHARA, AlgeriaGeography.regionForWilaya(56, 24.55)) // Djanet
    assertEquals(AlgeriaRegion.SAHARA, AlgeriaGeography.regionForWilaya(33, 26.48)) // Illizi

    assertTrue(wilaya(16, "Alger", "الجزائر", 36.75, 3.06).isCoastal)
    assertTrue(wilaya(31, "Oran", "وهران", 35.71, -0.63).isCoastal)
    assertFalse(wilaya(11, "Tamanrasset", "تمنراست", 22.79, 5.52).isCoastal)
  }

  @Test
  fun computesRegionalInsightsStrictlyFromLiveSnapshots() {
    val algiers = wilaya(16, "Alger", "الجزائر", 36.75, 3.06)
    val oran = wilaya(31, "Oran", "وهران", 35.71, -0.63)
    val tamanrasset = wilaya(11, "Tamanrasset", "تمنراست", 22.79, 5.52)

    val snapshots =
      listOf(
        WilayaMapSnapshot(algiers, temperatureC = 20.0, weatherCode = 61, windSpeedKmh = 18.0, isDay = true),
        WilayaMapSnapshot(oran, temperatureC = 24.0, weatherCode = 95, windSpeedKmh = 30.0, isDay = true),
        WilayaMapSnapshot(tamanrasset, temperatureC = 36.0, weatherCode = 0, windSpeedKmh = 12.0, isDay = true),
      )

    val insights = RegionalWeatherAnalyzer.computeInsights(snapshots)
    // Only NORTH and SAHARA have data; empty HIGHLANDS & SOUTH must be omitted (never fabricated)
    assertEquals(listOf(AlgeriaRegion.NORTH, AlgeriaRegion.SAHARA), insights.map { it.region })

    val north = insights[0]
    assertEquals(2, north.stationCount)
    assertEquals(22.0, north.avgTempC, 0.001)
    assertEquals(20.0, north.minTempC, 0.001)
    assertEquals(24.0, north.maxTempC, 0.001)
    assertEquals(31, north.warmestWilaya.code)
    assertEquals(16, north.coolestWilaya.code)
    assertEquals(24.0, north.avgWindKmh, 0.001)
    assertEquals(30.0, north.maxWindKmh, 0.001)
    assertEquals(2, north.rainyCount)
    assertEquals(1, north.stormCount)

    val sahara = insights[1]
    assertEquals(1, sahara.stationCount)
    assertEquals(36.0, sahara.avgTempC, 0.001)
    assertEquals(0, sahara.rainyCount)
    assertEquals(0, sahara.stormCount)
  }

  @Test
  fun emptySnapshotsReturnEmptyInsightsAndNullVisibilityIsMarkedDash() {
    assertTrue(RegionalWeatherAnalyzer.computeInsights(emptyList()).isEmpty())
    assertEquals("—", Formatters.formatVisibility(null, isArabic = false))
    assertEquals("—", Formatters.formatVisibility(null, isArabic = true))
  }

  @Test
  fun allRegionNamesExistInEnglishAndArabic() {
    AlgeriaRegion.entries.forEach { region ->
      assertTrue(EnglishStrings.regionName(region).isNotBlank())
      assertTrue(ArabicStrings.regionName(region).isNotBlank())
    }
  }
}
