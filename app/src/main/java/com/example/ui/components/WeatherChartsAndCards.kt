package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AirQualityData
import com.example.data.model.DailyForecastPoint
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.TemperatureUnit
import com.example.data.model.WindUnit
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SunriseSunsetCard(
  sunriseIso: String?,
  sunsetIso: String?,
  observationIso: String,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  val riseStr = Formatters.formatTime(sunriseIso)
  val setStr = Formatters.formatTime(sunsetIso)
  val progress = computeDaylightProgress(riseStr, setStr, Formatters.formatTime(observationIso))

  GlassCard(modifier = modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Rounded.WbSunny,
        contentDescription = null,
        tint = extra.sunAmber,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        "${strings.sunrise} & ${strings.sunset}",
        style = MaterialTheme.typography.titleMedium,
        color = extra.heroText,
      )
    }
    Spacer(Modifier.height(12.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(84.dp)) {
      val pad = 28.dp.toPx()
      val arcW = size.width - pad * 2
      val arcH = size.height - 20.dp.toPx()
      val topLeft = Offset(pad, 10.dp.toPx())
      val arcSize = Size(arcW, arcH * 1.65f)

      // Horizon line
      drawLine(
        color = extra.heroMuted.copy(alpha = 0.25f),
        start = Offset(pad - 10.dp.toPx(), size.height - 10.dp.toPx()),
        end = Offset(size.width - pad + 10.dp.toPx(), size.height - 10.dp.toPx()),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Inactive arc
      drawArc(
        color = extra.heroMuted.copy(alpha = 0.25f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
      )

      // Elapsed daylight arc
      drawArc(
        brush = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFDE047))),
        startAngle = 180f,
        sweepAngle = 180f * progress,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
      )

      // Sun marker position along ellipse
      val angleRad = Math.toRadians((180.0 + 180.0 * progress))
      val cx = topLeft.x + arcSize.width / 2f + cos(angleRad).toFloat() * (arcSize.width / 2f)
      val cy = topLeft.y + arcSize.height / 2f + sin(angleRad).toFloat() * (arcSize.height / 2f)
      drawCircle(color = Color(0x55FBBF24), radius = 12.dp.toPx(), center = Offset(cx, cy))
      drawCircle(color = Color(0xFFFDE047), radius = 6.dp.toPx(), center = Offset(cx, cy))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Column {
        Text(strings.sunrise, style = MaterialTheme.typography.labelMedium, color = extra.heroMuted)
        Text(riseStr, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(strings.sunset, style = MaterialTheme.typography.labelMedium, color = extra.heroMuted)
        Text(setStr, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
      }
    }
  }
}

private fun computeDaylightProgress(rise: String, set: String, now: String): Float {
  fun toMinutes(hhmm: String): Int? {
    val parts = hhmm.split(":")
    if (parts.size < 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
  }
  val r = toMinutes(rise) ?: return 0.5f
  val s = toMinutes(set) ?: return 0.5f
  val n = toMinutes(now) ?: return 0.5f
  if (s <= r) return 0.5f
  return ((n - r).toFloat() / (s - r).toFloat()).coerceIn(0f, 1f)
}

@Composable
fun AirQualityCard(
  airQuality: AirQualityData?,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  GlassCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Rounded.Air,
          contentDescription = null,
          tint = extra.accentCyan,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          strings.airQualityTitle,
          style = MaterialTheme.typography.titleMedium,
          color = extra.heroText,
        )
      }
      val primaryAqi = airQuality?.primaryAqi
      if (primaryAqi != null) {
        val badgeColor = aqiColor(primaryAqi)
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .background(badgeColor.copy(alpha = 0.2f))
              .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
          Text(
            "${strings.aqi} $primaryAqi · ${strings.aqiLevel(primaryAqi)}",
            style = MaterialTheme.typography.labelLarge,
            color = badgeColor,
          )
        }
      }
    }

    Spacer(Modifier.height(10.dp))
    val primaryAqi = airQuality?.primaryAqi
    val hasAnyPollutant =
      airQuality != null &&
        listOf(
          airQuality.pm25,
          airQuality.pm10,
          airQuality.nitrogenDioxide,
          airQuality.ozone,
          airQuality.carbonMonoxide,
        ).any { it != null }

    if (airQuality == null || (primaryAqi == null && !hasAnyPollutant)) {
      Text(
        strings.aqiUnavailable,
        style = MaterialTheme.typography.bodyMedium,
        color = extra.heroMuted,
      )
    } else {
      if (primaryAqi != null) {
        Text(
          strings.aqiAdvice(primaryAqi),
          style = MaterialTheme.typography.bodyMedium,
          color = extra.heroMuted,
        )
        Spacer(Modifier.height(12.dp))
        // Smooth AQI spectrum bar
        val fraction = (primaryAqi / 120f).coerceIn(0.03f, 1f)
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(8.dp)
              .clip(CircleShape)
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color(0xFF10B981),
                    Color(0xFFFBBF24),
                    Color(0xFFF97316),
                    Color(0xFFEF4444),
                    Color(0xFF9333EA),
                  )
                )
              )
        ) {
          Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
            val x = size.width * fraction
            drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(x, size.height / 2f))
            drawCircle(aqiColor(primaryAqi), radius = 3.5.dp.toPx(), center = Offset(x, size.height / 2f))
          }
        }
      } else {
        Text(
          strings.aqiPartialNote,
          style = MaterialTheme.typography.bodyMedium,
          color = extra.heroMuted,
        )
      }

      Spacer(Modifier.height(14.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PollutantChip(strings.pm25, strings.pm25Desc, airQuality.pm25, "µg/m³", strings.unavailable, Modifier.weight(1f))
        PollutantChip(strings.pm10, strings.pm10Desc, airQuality.pm10, "µg/m³", strings.unavailable, Modifier.weight(1f))
        PollutantChip(strings.o3, strings.o3Desc, airQuality.ozone, "µg/m³", strings.unavailable, Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PollutantChip(strings.no2, strings.no2Desc, airQuality.nitrogenDioxide, "µg/m³", strings.unavailable, Modifier.weight(1f))
        PollutantChip(strings.co, strings.coDesc, airQuality.carbonMonoxide, "µg/m³", strings.unavailable, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun PollutantChip(
  label: String,
  description: String,
  value: Double?,
  unit: String,
  unavailableLabel: String,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(extra.heroText.copy(alpha = if (extra.isDark) 0.06f else 0.05f))
        .padding(horizontal = 10.dp, vertical = 9.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = extra.accentCyan)
    Spacer(Modifier.height(2.dp))
    Text(
      if (value != null) String.format(java.util.Locale.US, "%.1f", value) else "—",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = if (value != null) extra.heroText else extra.heroMuted,
    )
    Text(
      if (value != null) unit else unavailableLabel,
      style = MaterialTheme.typography.labelSmall,
      color = extra.heroMuted,
      maxLines = 1,
    )
    Spacer(Modifier.height(2.dp))
    Text(
      description,
      style = MaterialTheme.typography.labelSmall,
      color = extra.heroMuted.copy(alpha = 0.8f),
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

fun aqiColor(aqi: Int): Color =
  when {
    aqi <= 20 -> Color(0xFF34D399)
    aqi <= 40 -> Color(0xFF84CC16)
    aqi <= 60 -> Color(0xFFFBBF24)
    aqi <= 80 -> Color(0xFFF97316)
    aqi <= 100 -> Color(0xFFEF4444)
    else -> Color(0xFFA855F7)
  }

@Composable
fun TemperatureTrendChart(
  daily: List<DailyForecastPoint>,
  tempUnit: TemperatureUnit,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  if (daily.size < 2) return

  val highs = daily.map { Formatters.convertTemp(it.tempMaxC, tempUnit) }
  val lows = daily.map { Formatters.convertTemp(it.tempMinC, tempUnit) }
  val maxVal = (highs.maxOrNull() ?: 30.0) + 2.0
  val minVal = (lows.minOrNull() ?: 10.0) - 2.0
  val span = (maxVal - minVal).coerceAtLeast(4.0)

  GlassCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(strings.temperatureChart, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        LegendDot(color = extra.sunAmber, label = strings.highShort)
        LegendDot(color = extra.accentCyan, label = strings.lowShort)
      }
    }
    Spacer(Modifier.height(14.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
      val padX = 16.dp.toPx()
      val padTop = 18.dp.toPx()
      val padBottom = 18.dp.toPx()
      val usableW = size.width - padX * 2
      val usableH = size.height - padTop - padBottom
      val stepX = usableW / (daily.size - 1).coerceAtLeast(1)

      fun yFor(v: Double): Float = padTop + ((maxVal - v) / span).toFloat() * usableH

      // Grid lines
      for (g in 0..2) {
        val gy = padTop + usableH * (g / 2f)
        drawLine(
          color = extra.heroMuted.copy(alpha = 0.14f),
          start = Offset(padX, gy),
          end = Offset(size.width - padX, gy),
          strokeWidth = 1.dp.toPx(),
        )
      }

      val highPts = highs.mapIndexed { i, v -> Offset(padX + i * stepX, yFor(v)) }
      val lowPts = lows.mapIndexed { i, v -> Offset(padX + i * stepX, yFor(v)) }

      val areaPath =
        Path().apply {
          moveTo(highPts.first().x, highPts.first().y)
          for (i in 1 until highPts.size) {
            val prev = highPts[i - 1]
            val cur = highPts[i]
            cubicTo((prev.x + cur.x) / 2f, prev.y, (prev.x + cur.x) / 2f, cur.y, cur.x, cur.y)
          }
          for (i in lowPts.indices.reversed()) {
            val cur = lowPts[i]
            if (i == lowPts.lastIndex) {
              lineTo(cur.x, cur.y)
            } else {
              val prev = lowPts[i + 1]
              cubicTo((prev.x + cur.x) / 2f, prev.y, (prev.x + cur.x) / 2f, cur.y, cur.x, cur.y)
            }
          }
          close()
        }
      drawPath(
        path = areaPath,
        brush =
          Brush.verticalGradient(
            listOf(extra.sunAmber.copy(alpha = 0.25f), extra.accentCyan.copy(alpha = 0.14f))
          ),
      )

      val highPath = buildSmoothPath(highPts)
      val lowPath = buildSmoothPath(lowPts)
      drawPath(highPath, color = extra.sunAmber, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
      drawPath(lowPath, color = extra.accentCyan, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))

      highPts.forEach {
        drawCircle(extra.sunAmber, radius = 3.5.dp.toPx(), center = it)
      }
      lowPts.forEach {
        drawCircle(extra.accentCyan, radius = 3.5.dp.toPx(), center = it)
      }
    }
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      val shownIndices =
        if (daily.size <= 7) daily.indices.toList()
        else listOf(0, daily.size / 3, (daily.size * 2) / 3, daily.lastIndex)
      shownIndices.forEach { idx ->
        Text(
          Formatters.formatDayName(daily[idx].dateIso, idx, strings),
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroMuted,
        )
      }
    }
    Spacer(Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(
        "${strings.highShort} ${highs.maxOrNull()?.roundToInt()}°",
        style = MaterialTheme.typography.labelMedium,
        color = extra.sunAmber,
      )
      Text(
        "${strings.lowShort} ${lows.minOrNull()?.roundToInt()}°",
        style = MaterialTheme.typography.labelMedium,
        color = extra.accentCyan,
      )
    }
  }
}

@Composable
fun RainProbabilityChart(
  hourly: List<HourlyForecastPoint>,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  val slice = hourly.take(16)
  if (slice.isEmpty()) return

  GlassCard(modifier = modifier) {
    val peak = slice.maxOfOrNull { it.rainProbabilityPercent } ?: 0
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(strings.rainChart, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
      Text(
        "$peak%",
        style = MaterialTheme.typography.labelLarge,
        color = extra.rainBlue,
      )
    }
    Spacer(Modifier.height(12.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
      val count = slice.size
      val slotW = size.width / count
      val barW = (slotW * 0.56f).coerceAtLeast(4.dp.toPx())
      slice.forEachIndexed { idx, pt ->
        val pct = pt.rainProbabilityPercent.coerceIn(0, 100) / 100f
        val h = (size.height - 6.dp.toPx()) * pct.coerceAtLeast(0.04f)
        val x = idx * slotW + (slotW - barW) / 2f
        val y = size.height - h
        drawRoundRect(
          brush =
            Brush.verticalGradient(
              listOf(
                extra.rainBlue.copy(alpha = if (pct > 0.05f) 0.95f else 0.22f),
                extra.accentCyan.copy(alpha = if (pct > 0.05f) 0.5f else 0.12f),
              ),
              startY = y,
              endY = size.height,
            ),
          topLeft = Offset(x, y),
          size = Size(barW, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
      }
    }
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      listOf(0, slice.size / 3, (slice.size * 2) / 3, slice.lastIndex).distinct().forEach { idx ->
        Text(
          slice[idx].hourLabel,
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroMuted,
        )
      }
    }
  }
}

@Composable
fun WindForecastChart(
  hourly: List<HourlyForecastPoint>,
  windUnit: WindUnit,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  val slice = hourly.take(16)
  if (slice.size < 2) return
  val maxWind = (slice.maxOfOrNull { it.windSpeedKmh } ?: 20.0).coerceAtLeast(15.0)

  GlassCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(strings.windChart, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
      Text(
        Formatters.formatWind(slice.maxOf { it.windSpeedKmh }, windUnit, strings.isArabic),
        style = MaterialTheme.typography.labelLarge,
        color = extra.accentCyan,
      )
    }
    Spacer(Modifier.height(12.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
      val pad = 8.dp.toPx()
      val stepX = (size.width - pad * 2) / (slice.size - 1)
      val pts =
        slice.mapIndexed { i, pt ->
          val norm = (pt.windSpeedKmh / maxWind).toFloat().coerceIn(0f, 1f)
          Offset(pad + i * stepX, pad + (1f - norm) * (size.height - pad * 2))
        }
      val path = buildSmoothPath(pts)
      val fillPath =
        Path().apply {
          addPath(path)
          lineTo(pts.last().x, size.height)
          lineTo(pts.first().x, size.height)
          close()
        }
      drawPath(
        fillPath,
        brush =
          Brush.verticalGradient(listOf(extra.accentCyan.copy(alpha = 0.28f), Color.Transparent)),
      )
      drawPath(path, color = extra.accentCyan, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    }
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      listOf(0, slice.size / 3, (slice.size * 2) / 3, slice.lastIndex).distinct().forEach { idx ->
        Text(
          slice[idx].hourLabel,
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroMuted,
        )
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  val extra = LocalMeteoColors.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = extra.heroMuted)
  }
}

private fun buildSmoothPath(pts: List<Offset>): Path {
  return Path().apply {
    if (pts.isEmpty()) return@apply
    moveTo(pts.first().x, pts.first().y)
    for (i in 1 until pts.size) {
      val prev = pts[i - 1]
      val cur = pts[i]
      cubicTo((prev.x + cur.x) / 2f, prev.y, (prev.x + cur.x) / 2f, cur.y, cur.x, cur.y)
    }
  }
}
