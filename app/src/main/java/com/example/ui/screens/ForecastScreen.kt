package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.DailyForecastPoint
import com.example.ui.WeatherUiState
import com.example.ui.components.AnimatedWeatherIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.RainProbabilityChart
import com.example.ui.components.TemperatureTrendChart
import com.example.ui.components.WindForecastChart
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors
import kotlin.math.roundToInt

@Composable
fun ForecastScreen(
  weatherState: WeatherUiState,
  settings: UserSettings,
  forecastDaysMode: Int,
  strings: AppStrings,
  onSelectDaysMode: (Int) -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  var expandedIndex by remember { mutableStateOf<Int?>(0) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    when (weatherState) {
      is WeatherUiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = extra.accentCyan)
        }
      }
      is WeatherUiState.Error -> {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          GlassCard {
            Text(strings.noInternetTitle, style = MaterialTheme.typography.titleLarge, color = extra.heroText)
            Spacer(Modifier.height(6.dp))
            Text(strings.noInternetBody, style = MaterialTheme.typography.bodyMedium, color = extra.heroMuted)
            Spacer(Modifier.height(12.dp))
            androidx.compose.material3.Button(onClick = onRetry) { Text(strings.retry) }
          }
        }
      }
      is WeatherUiState.Success -> {
        val bundle = weatherState.bundle
        val shownDaily = bundle.daily.take(forecastDaysMode)
        val globalMin = shownDaily.minOfOrNull { it.tempMinC } ?: 0.0
        val globalMax = shownDaily.maxOfOrNull { it.tempMaxC } ?: 35.0

        LazyColumn(
          modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  strings.dailyTitle,
                  style = MaterialTheme.typography.headlineLarge,
                  color = extra.heroText,
                )
                Text(
                  "${settings.selectedLocation.displayName(strings.isArabic)} · ${settings.selectedLocation.displayWilaya(strings.isArabic)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = extra.heroMuted,
                )
              }
            }
          }

          // 7 / 16 day toggle pill
          item {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(extra.glassCard)
                  .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              DayRangeChip(
                label = strings.forecast7Days,
                selected = forecastDaysMode == 7,
                onClick = { onSelectDaysMode(7) },
                modifier = Modifier.weight(1f).testTag("forecast_7_days_tab"),
              )
              DayRangeChip(
                label = strings.forecast16Days,
                selected = forecastDaysMode == 16,
                onClick = { onSelectDaysMode(16) },
                modifier = Modifier.weight(1f).testTag("forecast_16_days_tab"),
              )
            }
          }

          // Temperature Trend Chart
          item {
            TemperatureTrendChart(
              daily = shownDaily,
              tempUnit = settings.temperatureUnit,
              strings = strings,
            )
          }

          // Rain & Wind Charts
          item {
            RainProbabilityChart(hourly = bundle.hourly, strings = strings)
          }
          item {
            WindForecastChart(
              hourly = bundle.hourly,
              windUnit = settings.windUnit,
              strings = strings,
            )
          }

          // Expandable Daily List
          itemsIndexed(shownDaily) { idx, day ->
            DailyForecastRow(
              index = idx,
              day = day,
              globalMin = globalMin,
              globalMax = globalMax,
              expanded = expandedIndex == idx,
              settings = settings,
              strings = strings,
              onToggleExpand = { expandedIndex = if (expandedIndex == idx) null else idx },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DayRangeChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(
          if (selected) Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, extra.accentCyan))
          else Brush.horizontalGradient(listOf(androidx.compose.ui.graphics.Color.Transparent, androidx.compose.ui.graphics.Color.Transparent))
        )
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.titleMedium,
      color = if (selected) androidx.compose.ui.graphics.Color.White else extra.heroMuted,
    )
  }
}

@Composable
private fun DailyForecastRow(
  index: Int,
  day: DailyForecastPoint,
  globalMin: Double,
  globalMax: Double,
  expanded: Boolean,
  settings: UserSettings,
  strings: AppStrings,
  onToggleExpand: () -> Unit,
) {
  val extra = LocalMeteoColors.current
  val span = (globalMax - globalMin).coerceAtLeast(1.0)
  val startFrac = ((day.tempMinC - globalMin) / span).toFloat().coerceIn(0f, 1f)
  val endFrac = ((day.tempMaxC - globalMin) / span).toFloat().coerceIn(startFrac + 0.08f, 1f)

  GlassCard(
    cornerRadius = 20.dp,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.width(68.dp)) {
        Text(
          Formatters.formatDayName(day.dateIso, index, strings),
          style = MaterialTheme.typography.titleMedium,
          color = extra.heroText,
        )
        Text(
          Formatters.formatDayShortDate(day.dateIso, strings.isArabic),
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroMuted,
        )
      }
      AnimatedWeatherIcon(weatherCode = day.weatherCode, isDay = true, size = 34.dp)
      Spacer(Modifier.width(8.dp))
      Column(modifier = Modifier.width(38.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          "${day.rainProbabilityMax}%",
          style = MaterialTheme.typography.labelMedium,
          color = if (day.rainProbabilityMax >= 25) extra.rainBlue else extra.heroMuted,
        )
      }
      Spacer(Modifier.width(6.dp))
      Text(
        Formatters.formatTemp(day.tempMinC, settings.temperatureUnit),
        style = MaterialTheme.typography.bodyMedium,
        color = extra.heroMuted,
        modifier = Modifier.width(30.dp),
      )
      // Temperature range bar accurately positioned from startFrac to endFrac
      androidx.compose.foundation.Canvas(
        modifier = Modifier.weight(1f).height(6.dp)
      ) {
        val r = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
        drawRoundRect(
          color = extra.heroMuted.copy(alpha = 0.2f),
          size = size,
          cornerRadius = r,
        )
        val xStart = size.width * startFrac
        val xEnd = size.width * endFrac
        drawRoundRect(
          brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(extra.accentCyan, extra.sunAmber),
            startX = xStart,
            endX = xEnd,
          ),
          topLeft = androidx.compose.ui.geometry.Offset(xStart, 0f),
          size = androidx.compose.ui.geometry.Size((xEnd - xStart).coerceAtLeast(6.dp.toPx()), size.height),
          cornerRadius = r,
        )
      }
      Spacer(Modifier.width(8.dp))
      Text(
        Formatters.formatTemp(day.tempMaxC, settings.temperatureUnit),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = extra.heroText,
        modifier = Modifier.width(32.dp),
      )
      Icon(
        if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
        contentDescription = null,
        tint = extra.heroMuted,
        modifier = Modifier.size(18.dp),
      )
    }

    AnimatedVisibility(visible = expanded) {
      Column(modifier = Modifier.padding(top = 12.dp)) {
        Text(
          strings.weatherDescription(day.weatherCode),
          style = MaterialTheme.typography.bodyMedium,
          color = extra.accentCyan,
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          MiniStat(Icons.Rounded.WaterDrop, extra.rainBlue, "${String.format(java.util.Locale.US, "%.1f", day.precipitationSumMm)} mm")
          MiniStat(Icons.Rounded.Air, extra.accentCyan, Formatters.formatWind(day.windSpeedMaxKmh, settings.windUnit, strings.isArabic))
          MiniStat(Icons.Rounded.WbSunny, extra.sunAmber, "UV ${day.uvIndexMax.roundToInt()}")
        }
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            "${strings.sunrise}: ${Formatters.formatTime(day.sunriseIso)}",
            style = MaterialTheme.typography.labelMedium,
            color = extra.heroMuted,
          )
          Text(
            "${strings.sunset}: ${Formatters.formatTime(day.sunsetIso)}",
            style = MaterialTheme.typography.labelMedium,
            color = extra.heroMuted,
          )
        }
      }
    }
  }
}

@Composable
private fun MiniStat(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: androidx.compose.ui.graphics.Color,
  text: String,
) {
  val extra = LocalMeteoColors.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
    Spacer(Modifier.width(4.dp))
    Text(text, style = MaterialTheme.typography.labelMedium, color = extra.heroText)
  }
}
