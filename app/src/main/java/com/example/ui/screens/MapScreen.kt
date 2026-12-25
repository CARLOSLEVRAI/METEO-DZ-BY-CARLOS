package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.AlgeriaRegion
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.ui.MapState
import com.example.ui.components.AnimatedWeatherIcon
import com.example.ui.components.GlassCard
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors
import kotlin.math.hypot

@Composable
fun AlgeriaMapScreen(
  mapState: MapState,
  allWilayas: List<Wilaya>,
  favoriteIds: Set<String>,
  settings: UserSettings,
  strings: AppStrings,
  onSelectRegion: (AlgeriaRegion) -> Unit,
  onSelectWilaya: (Int) -> Unit,
  onOpenWeatherForWilaya: (Wilaya) -> Unit,
  onBrowseCommunesForWilaya: (Int) -> Unit,
  onToggleWilayaFavorite: (Wilaya) -> Unit,
  onRefreshMap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  var zoom by remember { mutableFloatStateOf(1f) }
  var pan by remember { mutableStateOf(Offset.Zero) }

  val snapshotsByCode = remember(mapState.snapshots) { mapState.snapshots.associateBy { it.wilaya.code } }
  val filteredWilayas =
    remember(allWilayas, mapState.regionFilter) {
      when (mapState.regionFilter) {
        AlgeriaRegion.ALL -> allWilayas
        AlgeriaRegion.NORTH -> allWilayas.filter { it.region == AlgeriaRegion.NORTH }
        AlgeriaRegion.HIGHLANDS -> allWilayas.filter { it.region == AlgeriaRegion.HIGHLANDS }
        AlgeriaRegion.SOUTH -> allWilayas.filter { it.region == AlgeriaRegion.SOUTH }
        AlgeriaRegion.NEW_WILAYAS -> allWilayas.filter { it.isNew }
      }
    }

  val selectedWilaya =
    remember(mapState.selectedWilayaCode, allWilayas) {
      allWilayas.firstOrNull { it.code == mapState.selectedWilayaCode } ?: allWilayas.firstOrNull { it.code == 16 }
    }
  val selectedSnapshot: WilayaMapSnapshot? = selectedWilaya?.let { snapshotsByCode[it.code] }

  // Algeria bounding box matching border polygon
  val minLon = -8.85
  val maxLon = 12.15
  val minLat = 18.85
  val maxLat = 37.35

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(strings.mapTitle, style = MaterialTheme.typography.headlineLarge, color = extra.heroText)
        Text(strings.mapSubtitle, style = MaterialTheme.typography.bodyMedium, color = extra.heroMuted)
      }
      Row {
        IconButton(
          onClick = {
            zoom = 1f
            pan = Offset.Zero
          },
          modifier = Modifier.testTag("map_reset_zoom_button"),
        ) {
          Icon(
            Icons.Rounded.CenterFocusStrong,
            contentDescription = "Reset zoom",
            tint = extra.heroText,
          )
        }
        IconButton(
          onClick = onRefreshMap,
          modifier = Modifier.testTag("map_refresh_button"),
        ) {
          if (mapState.isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.dp,
              color = extra.accentCyan,
            )
          } else {
            Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh, tint = extra.heroText)
          }
        }
      }
    }

    // Region filter chips
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf(
        AlgeriaRegion.ALL to strings.mapFilterAll,
        AlgeriaRegion.NORTH to strings.mapFilterNorth,
        AlgeriaRegion.HIGHLANDS to strings.mapFilterHighlands,
        AlgeriaRegion.SOUTH to strings.mapFilterSouth,
        AlgeriaRegion.NEW_WILAYAS to strings.mapFilterNew,
      ).forEach { (region, label) ->
        FilterChip(
          selected = mapState.regionFilter == region,
          onClick = { onSelectRegion(region) },
          label = { Text(label) },
          modifier = Modifier.testTag("map_filter_${region.name.lowercase()}"),
        )
      }
    }

    // Interactive Algeria Map Canvas
    GlassCard(
      cornerRadius = 26.dp,
      contentPadding = PaddingValues(0.dp),
      modifier = Modifier.fillMaxWidth().weight(1f),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
          modifier =
            Modifier.fillMaxSize()
              .pointerInput(Unit) {
                detectTransformGestures { _, panChange, zoomChange, _ ->
                  val newZoom = (zoom * zoomChange).coerceIn(1f, 4.5f)
                  zoom = newZoom
                  pan = if (newZoom <= 1.01f) Offset.Zero else pan + panChange
                }
              }
              .pointerInput(filteredWilayas, zoom, pan) {
                detectTapGestures { tapOffset ->
                  val pad = 22.dp.toPx()
                  val availW = size.width - pad * 2
                  val availH = size.height - pad * 2
                  val scaleBase = minOf(availW / (maxLon - minLon).toFloat(), availH / (maxLat - minLat).toFloat())
                  val drawW = (maxLon - minLon).toFloat() * scaleBase
                  val drawH = (maxLat - minLat).toFloat() * scaleBase
                  val originX = (size.width - drawW) / 2f
                  val originY = (size.height - drawH) / 2f
                  val cx = size.width / 2f
                  val cy = size.height / 2f

                  var bestCode: Int? = null
                  var bestDist = 40.dp.toPx()
                  for (w in filteredWilayas) {
                    val baseX = originX + (w.lon - minLon).toFloat() * scaleBase
                    val baseY = originY + (maxLat - w.lat).toFloat() * scaleBase
                    val sx = cx + (baseX - cx) * zoom + pan.x
                    val sy = cy + (baseY - cy) * zoom + pan.y
                    val d = hypot(tapOffset.x - sx, tapOffset.y - sy)
                    if (d < bestDist) {
                      bestDist = d
                      bestCode = w.code
                    }
                  }
                  if (bestCode != null) onSelectWilaya(bestCode)
                }
              }
        ) {
          val pad = 22.dp.toPx()
          val availW = size.width - pad * 2
          val availH = size.height - pad * 2
          val scaleBase = minOf(availW / (maxLon - minLon).toFloat(), availH / (maxLat - minLat).toFloat())
          val drawW = (maxLon - minLon).toFloat() * scaleBase
          val drawH = (maxLat - minLat).toFloat() * scaleBase
          val originX = (size.width - drawW) / 2f
          val originY = (size.height - drawH) / 2f
          val cx = size.width / 2f
          val cy = size.height / 2f

          fun project(lon: Double, lat: Double): Offset {
            val bx = originX + (lon - minLon).toFloat() * scaleBase
            val by = originY + (maxLat - lat).toFloat() * scaleBase
            return Offset(cx + (bx - cx) * zoom + pan.x, cy + (by - cy) * zoom + pan.y)
          }

          // Subtle coordinate grid lines
          val gridColor = extra.heroMuted.copy(alpha = 0.08f)
          for (latLine in listOf(20.0, 24.0, 28.0, 32.0, 36.0)) {
            val p1 = project(minLon, latLine)
            val p2 = project(maxLon, latLine)
            drawLine(gridColor, p1, p2, strokeWidth = 1.dp.toPx())
          }
          for (lonLine in listOf(-6.0, -2.0, 2.0, 6.0, 10.0)) {
            val p1 = project(lonLine, minLat)
            val p2 = project(lonLine, maxLat)
            drawLine(gridColor, p1, p2, strokeWidth = 1.dp.toPx())
          }

          // Real Algeria border polygon
          if (mapState.border.isNotEmpty()) {
            val borderPath =
              Path().apply {
                val first = project(mapState.border.first().lon, mapState.border.first().lat)
                moveTo(first.x, first.y)
                for (i in 1 until mapState.border.size) {
                  val pt = project(mapState.border[i].lon, mapState.border[i].lat)
                  lineTo(pt.x, pt.y)
                }
                close()
              }
            drawPath(
              path = borderPath,
              brush =
                Brush.verticalGradient(
                  if (extra.isDark) listOf(Color(0xFF153063), Color(0xFF0E2144), Color(0xFF191F3D))
                  else listOf(Color(0xFFBFD9F8), Color(0xFFD5E6FA))
                ),
            )
            drawPath(
              path = borderPath,
              color = extra.accentCyan.copy(alpha = if (extra.isDark) 0.72f else 0.85f),
              style = Stroke(width = 2.dp.toPx()),
            )
          }

          // Wilaya markers color-coded by live Open-Meteo temperature
          filteredWilayas.forEach { w ->
            val pos = project(w.lon, w.lat)
            val snap = snapshotsByCode[w.code]
            val isSelected = w.code == selectedWilaya?.code
            val dotColor =
              when {
                snap == null -> if (w.isNew) extra.brandMagenta else extra.accentCyan
                else -> tempToColor(snap.temperatureC)
              }
            if (isSelected) {
              drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 16.dp.toPx(), center = pos)
              drawCircle(
                color = dotColor,
                radius = 9.dp.toPx(),
                center = pos,
              )
              drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = pos,
                style = Stroke(width = 2.dp.toPx()),
              )
            } else {
              drawCircle(
                color = dotColor.copy(alpha = 0.92f),
                radius = (if (w.isNew) 5.5f else 4.6f).dp.toPx(),
                center = pos,
              )
              if (w.isNew) {
                drawCircle(
                  color = Color.White.copy(alpha = 0.75f),
                  radius = 5.5.dp.toPx(),
                  center = pos,
                  style = Stroke(width = 1.dp.toPx()),
                )
              }
            }
          }
        }

        // Loading chip overlay
        if (mapState.isLoading) {
          Surface(
            shape = RoundedCornerShape(50),
            color = extra.glassCardStrong,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = extra.accentCyan,
              )
              Spacer(Modifier.width(8.dp))
              Text(strings.mapLoading, style = MaterialTheme.typography.labelMedium, color = extra.heroText)
            }
          }
        }

        // Temperature legend pill
        Row(
          modifier =
            Modifier.align(Alignment.BottomStart)
              .padding(12.dp)
              .clip(RoundedCornerShape(50))
              .background(extra.glassCardStrong)
              .border(1.dp, extra.glassBorder, RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
            Color(0xFF38BDF8) to "<12°",
            Color(0xFF34D399) to "20°",
            Color(0xFFFBBF24) to "30°",
            Color(0xFFFB7185) to "38°+",
          ).forEach { (c, label) ->
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(c))
            Text(label, style = MaterialTheme.typography.labelSmall, color = extra.heroMuted)
          }
        }

        // Pin count chip
        Surface(
          shape = RoundedCornerShape(50),
          color = extra.glassCardStrong,
          modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        ) {
          Text(
            "${filteredWilayas.size} ${strings.wilayasWord}",
            style = MaterialTheme.typography.labelSmall,
            color = extra.heroText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }

    // Selected Wilaya Preview Card
    if (selectedWilaya != null) {
      val favKey = "w${selectedWilaya.code}_capital"
      val isFav = favoriteIds.contains(favKey)
      GlassCard(cornerRadius = 24.dp, strong = true, contentPadding = PaddingValues(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (selectedSnapshot != null) {
              AnimatedWeatherIcon(
                weatherCode = selectedSnapshot.weatherCode,
                isDay = selectedSnapshot.isDay,
                size = 46.dp,
              )
              Spacer(Modifier.width(10.dp))
            }
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  "${selectedWilaya.formattedCode} · ${if (strings.isArabic) selectedWilaya.nameAr else selectedWilaya.nameEn}",
                  style = MaterialTheme.typography.titleLarge,
                  color = extra.heroText,
                )
                if (selectedWilaya.isNew) {
                  Spacer(Modifier.width(6.dp))
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(6.dp))
                        .background(extra.brandMagenta.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      strings.newBadgeShort,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = extra.brandMagenta,
                    )
                  }
                }
              }
              Text(
                if (selectedSnapshot != null) {
                  "${strings.weatherDescription(selectedSnapshot.weatherCode)} · ${Formatters.formatWind(selectedSnapshot.windSpeedKmh, settings.windUnit, strings.isArabic)}"
                } else {
                  "${selectedWilaya.communes.size} ${strings.communesCountLabel}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = extra.heroMuted,
              )
            }
          }
          if (selectedSnapshot != null) {
            Text(
              Formatters.formatTemp(selectedSnapshot.temperatureC, settings.temperatureUnit),
              style = MaterialTheme.typography.headlineLarge,
              color = tempToColor(selectedSnapshot.temperatureC),
            )
          }
          IconButton(onClick = { onToggleWilayaFavorite(selectedWilaya) }) {
            Icon(
              if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              contentDescription = strings.addFavorite,
              tint = if (isFav) extra.brandMagenta else extra.heroMuted,
            )
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onOpenWeatherForWilaya(selectedWilaya) },
            modifier = Modifier.weight(1f).testTag("map_open_weather_button"),
          ) {
            Text(strings.viewWeather)
          }
          OutlinedButton(
            onClick = { onBrowseCommunesForWilaya(selectedWilaya.code) },
            modifier = Modifier.weight(1f).testTag("map_browse_communes_button"),
          ) {
            Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("${strings.viewCommunes} (${selectedWilaya.communes.size})")
          }
        }
      }
    }
  }
}

private fun tempToColor(tempC: Double): Color =
  when {
    tempC < 10.0 -> Color(0xFF38BDF8)
    tempC < 18.0 -> Color(0xFF22D3EE)
    tempC < 25.0 -> Color(0xFF34D399)
    tempC < 32.0 -> Color(0xFFFBBF24)
    tempC < 38.0 -> Color(0xFFF97316)
    else -> Color(0xFFFB7185)
  }
