package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.AlertSeverity
import com.example.data.model.AlgeriaRegion
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.RegionalInsight
import com.example.data.model.WeatherAlert
import com.example.data.model.WeatherBundle
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.ui.WeatherUiState
import com.example.ui.components.AirQualityCard
import com.example.ui.components.AlgeriaRegionalInsightsCard
import com.example.ui.components.AnimatedWeatherIcon
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.MajorCitiesStrip
import com.example.ui.components.SunriseSunsetCard
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors
import androidx.compose.runtime.remember
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
  weatherState: WeatherUiState,
  settings: UserSettings,
  isFavorite: Boolean,
  isRefreshing: Boolean,
  isLocatingGps: Boolean,
  majorHubs: List<Wilaya>,
  mapSnapshots: List<WilayaMapSnapshot>,
  regionalInsights: List<RegionalInsight>,
  isInsightsLoading: Boolean,
  insightsError: String?,
  insightsLastUpdatedMillis: Long?,
  strings: AppStrings,
  onOpenSearch: () -> Unit,
  onRequestGps: () -> Unit,
  onRefresh: () -> Unit,
  onRetryInsights: () -> Unit,
  onSelectMajorCity: (Wilaya) -> Unit,
  onOpenMapRegion: (AlgeriaRegion) -> Unit,
  onToggleFavorite: () -> Unit,
  onShareCard: (WeatherBundle) -> Unit,
  onOpenForecast: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  val location = settings.selectedLocation
  val snapshotsByCode = remember(mapSnapshots) { mapSnapshots.associateBy { it.wilaya.code } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Branded top header with intact CARLOS4QUALITY logo + quick controls
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CarlosBrandLogo(size = 42.dp)
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                strings.appTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = extra.heroText,
              )
              Text(
                "${strings.appSubtitle} · ${strings.algeriaWeatherCenter}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = extra.accentCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onRequestGps,
              modifier = Modifier.testTag("home_gps_button"),
            ) {
              if (isLocatingGps) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = extra.accentCyan,
                )
              } else {
                Icon(
                  Icons.Rounded.MyLocation,
                  contentDescription = strings.gpsDetect,
                  tint = extra.heroText,
                )
              }
            }
            IconButton(
              onClick = onRefresh,
              modifier = Modifier.testTag("home_refresh_button"),
            ) {
              if (isRefreshing) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = extra.accentCyan,
                )
              } else {
                Icon(
                  Icons.Rounded.Refresh,
                  contentDescription = strings.refresh,
                  tint = extra.heroText,
                )
              }
            }
            if (weatherState is WeatherUiState.Success) {
              IconButton(
                onClick = { onShareCard(weatherState.bundle) },
                modifier = Modifier.testTag("home_share_button"),
              ) {
                Icon(
                  Icons.Rounded.Share,
                  contentDescription = strings.shareWeather,
                  tint = extra.heroText,
                )
              }
            }
          }
        }
      }

      // Location selector bar
      item {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .clickable(onClick = onOpenSearch)
              .testTag("home_location_selector"),
          shape = RoundedCornerShape(20.dp),
          color = extra.glassCard,
          border = androidx.compose.foundation.BorderStroke(1.dp, extra.glassBorder),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = extra.accentCyan,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                location.displayName(strings.isArabic),
                style = MaterialTheme.typography.titleMedium,
                color = extra.heroText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                location.displayWilaya(strings.isArabic),
                style = MaterialTheme.typography.labelMedium,
                color = extra.heroMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier.testTag("home_favorite_toggle"),
            ) {
              Icon(
                if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = if (isFavorite) strings.removeFavorite else strings.addFavorite,
                tint = if (isFavorite) extra.brandMagenta else extra.heroMuted,
              )
            }
            Icon(
              Icons.Rounded.KeyboardArrowDown,
              contentDescription = strings.searchTitle,
              tint = extra.heroMuted,
              modifier = Modifier.padding(end = 10.dp),
            )
          }
        }
      }

      // Quick-access Major Algerian Cities strip with live batch temperatures
      if (majorHubs.isNotEmpty()) {
        item {
          MajorCitiesStrip(
            majorHubs = majorHubs,
            snapshotsByCode = snapshotsByCode,
            selectedWilayaCode = location.wilayaCode,
            settings = settings,
            strings = strings,
            onSelectWilaya = onSelectMajorCity,
          )
        }
      }

      when (weatherState) {
        is WeatherUiState.Loading -> {
          item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                CircularProgressIndicator(color = extra.accentCyan)
                Spacer(Modifier.height(14.dp))
                Text(strings.loadingWeather, color = extra.heroMuted)
              }
            }
          }
        }

        is WeatherUiState.Error -> {
          item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  Icons.Rounded.CloudOff,
                  contentDescription = null,
                  tint = extra.heatCoral,
                  modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                  strings.noInternetTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = extra.heroText,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  strings.noInternetBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = extra.heroMuted,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Button(
                  onClick = onRefresh,
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                  modifier = Modifier.testTag("home_retry_button"),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(strings.retry)
                }
              }
            }
          }
        }

        is WeatherUiState.Success -> {
          val bundle = weatherState.bundle
          val curr = bundle.current

          // Offline cache banner
          if (bundle.isFromCache) {
            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.sunAmber.copy(alpha = 0.16f),
                border = androidx.compose.foundation.BorderStroke(1.dp, extra.sunAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = extra.sunAmber,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(8.dp))
                  Text(
                    strings.offlineBanner,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.heroText,
                  )
                }
              }
            }
          }

          // Hero Weather Section
          item {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(30.dp))
                  .background(
                    Brush.linearGradient(
                      if (extra.isDark) {
                        listOf(Color(0x6611244D), Color(0x400E1B3A), Color(0x383A145E))
                      } else {
                        listOf(Color(0xD9FFFFFF), Color(0xCCEDF5FF))
                      }
                    )
                  )
                  .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      Formatters.formatTemp(curr.temperatureC, settings.temperatureUnit),
                      style = MaterialTheme.typography.displayLarge,
                      color = extra.heroText,
                    )
                    Text(
                      strings.weatherDescription(curr.weatherCode),
                      style = MaterialTheme.typography.headlineMedium,
                      color = extra.accentCyan,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                      "${strings.feelsLike} ${Formatters.formatTemp(curr.feelsLikeC, settings.temperatureUnit)}  ·  ${strings.highShort} ${Formatters.formatTemp(curr.tempMaxC, settings.temperatureUnit)} / ${strings.lowShort} ${Formatters.formatTemp(curr.tempMinC, settings.temperatureUnit)}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = extra.heroMuted,
                    )
                  }
                  AnimatedWeatherIcon(
                    weatherCode = curr.weatherCode,
                    isDay = curr.isDay,
                    size = 112.dp,
                  )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    "${strings.lastUpdated} ${Formatters.formatUpdatedTime(bundle.fetchedAtMillis, strings.isArabic)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.heroMuted,
                  )
                  Row(
                    modifier =
                      Modifier.clip(RoundedCornerShape(50))
                        .background(extra.accentCyan.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      Icons.Rounded.WaterDrop,
                      contentDescription = null,
                      tint = extra.rainBlue,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      "${curr.rainProbabilityPercent}%",
                      style = MaterialTheme.typography.labelMedium,
                      color = extra.heroText,
                    )
                  }
                }
              }
            }
          }

          // Active Real Weather Alerts (only rendered when live thresholds trigger)
          if (bundle.alerts.isNotEmpty()) {
            item {
              AlertsBannerCard(
                alerts = bundle.alerts,
                settings = settings,
                strings = strings,
              )
            }
          }

          // Hourly 24h strip
          if (bundle.hourly.isNotEmpty()) {
            item {
              GlassCard(contentPadding = PaddingValues(vertical = 14.dp)) {
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .padding(horizontal = 16.dp)
                      .clickable(onClick = onOpenForecast),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    strings.hourlyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.heroText,
                  )
                  Text(
                    strings.forecast16Days,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.accentCyan,
                  )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  itemsIndexed(bundle.hourly) { idx, pt ->
                    HourlyChip(point = pt, isNow = idx == 0, settings = settings, strings = strings)
                  }
                }
              }
            }
          }

          // Atmospheric Detail Grid (2 columns)
          item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                MetricTile(
                  icon = Icons.Rounded.WaterDrop,
                  iconTint = extra.rainBlue,
                  label = strings.humidity,
                  value = "${curr.humidityPercent}%",
                  sub = "${strings.precipitation}: ${String.format(java.util.Locale.US, "%.1f", curr.precipitationMm)} mm",
                  modifier = Modifier.weight(1f),
                )
                WindMetricTile(
                  speedText = Formatters.formatWind(curr.windSpeedKmh, settings.windUnit, strings.isArabic),
                  directionDeg = curr.windDirectionDeg,
                  directionLabel = strings.windDirection(curr.windDirectionDeg),
                  gustText = "${strings.gusts} ${Formatters.formatWind(curr.windGustsKmh, settings.windUnit, strings.isArabic)}",
                  strings = strings,
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                MetricTile(
                  icon = Icons.Rounded.Cloud,
                  iconTint = extra.heroMuted,
                  label = strings.clouds,
                  value = "${curr.cloudCoverPercent}%",
                  sub = "${strings.rainProb}: ${curr.rainProbabilityPercent}%",
                  modifier = Modifier.weight(1f),
                )
                MetricTile(
                  icon = Icons.Rounded.Compress,
                  iconTint = extra.accentCyan,
                  label = strings.pressure,
                  value = "${curr.pressureHpa.roundToInt()} hPa",
                  sub = "MSL",
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                MetricTile(
                  icon = Icons.Rounded.Visibility,
                  iconTint = Color(0xFFA78BFA),
                  label = strings.visibility,
                  value = Formatters.formatVisibility(curr.visibilityMeters, strings.isArabic),
                  sub = if (curr.visibilityMeters == null) strings.unavailable else "",
                  modifier = Modifier.weight(1f),
                )
                val uv = curr.uvIndex
                MetricTile(
                  icon = Icons.Rounded.WbSunny,
                  iconTint = extra.sunAmber,
                  label = strings.uvIndex,
                  value = if (uv != null) String.format(java.util.Locale.US, "%.1f", uv) else "—",
                  sub = if (uv != null) strings.uvLabel(uv) else strings.unavailable,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }

          // Daily Algeria Regional Weather Insights (real Open-Meteo data)
          item {
            AlgeriaRegionalInsightsCard(
              insights = regionalInsights,
              isLoading = isInsightsLoading,
              errorMessage = insightsError,
              lastUpdatedMillis = insightsLastUpdatedMillis,
              settings = settings,
              strings = strings,
              onSelectRegion = onOpenMapRegion,
              onRetry = onRetryInsights,
            )
          }

          // Sunrise & Sunset Gauge
          item {
            SunriseSunsetCard(
              sunriseIso = curr.sunriseIso,
              sunsetIso = curr.sunsetIso,
              observationIso = curr.observationTimeIso,
              strings = strings,
            )
          }

          // Air Quality Card
          item {
            AirQualityCard(airQuality = bundle.airQuality, strings = strings)
          }

          // Open-Meteo Attribution footer
          item {
            Text(
              strings.openMeteoCredit,
              style = MaterialTheme.typography.labelMedium,
              color = extra.heroMuted,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HourlyChip(
  point: HourlyForecastPoint,
  isNow: Boolean,
  settings: UserSettings,
  strings: AppStrings,
) {
  val extra = LocalMeteoColors.current
  Column(
    modifier =
      Modifier.width(66.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(
          if (isNow) extra.accentCyan.copy(alpha = 0.22f)
          else extra.heroText.copy(alpha = if (extra.isDark) 0.06f else 0.05f)
        )
        .padding(vertical = 10.dp, horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      if (isNow) strings.now else point.hourLabel,
      style = MaterialTheme.typography.labelMedium,
      color = if (isNow) extra.accentCyan else extra.heroMuted,
      fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium,
    )
    Spacer(Modifier.height(6.dp))
    AnimatedWeatherIcon(weatherCode = point.weatherCode, isDay = point.isDay, size = 34.dp)
    Spacer(Modifier.height(4.dp))
    Text(
      Formatters.formatTemp(point.temperatureC, settings.temperatureUnit),
      style = MaterialTheme.typography.titleMedium,
      color = extra.heroText,
    )
    Spacer(Modifier.height(2.dp))
    Text(
      "${point.rainProbabilityPercent}%",
      style = MaterialTheme.typography.labelSmall,
      color = if (point.rainProbabilityPercent >= 30) extra.rainBlue else extra.heroMuted,
    )
  }
}

@Composable
private fun MetricTile(
  icon: ImageVector,
  iconTint: Color,
  label: String,
  value: String,
  sub: String,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp), cornerRadius = 22.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(30.dp)
            .clip(CircleShape)
            .background(iconTint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
      }
      Spacer(Modifier.width(8.dp))
      Text(label, style = MaterialTheme.typography.labelLarge, color = extra.heroMuted)
    }
    Spacer(Modifier.height(10.dp))
    Text(value, style = MaterialTheme.typography.headlineMedium, color = extra.heroText)
    if (sub.isNotBlank()) {
      Spacer(Modifier.height(2.dp))
      Text(
        sub,
        style = MaterialTheme.typography.labelSmall,
        color = extra.heroMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun WindMetricTile(
  speedText: String,
  directionDeg: Int,
  directionLabel: String,
  gustText: String,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp), cornerRadius = 22.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(30.dp)
            .clip(CircleShape)
            .background(extra.accentCyan.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          Icons.Rounded.Air,
          contentDescription = null,
          tint = extra.accentCyan,
          modifier = Modifier.size(16.dp),
        )
      }
      Spacer(Modifier.width(8.dp))
      Text(strings.wind, style = MaterialTheme.typography.labelLarge, color = extra.heroMuted)
    }
    Spacer(Modifier.height(10.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(speedText, style = MaterialTheme.typography.titleLarge, color = extra.heroText)
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Rounded.Navigation,
          contentDescription = directionLabel,
          tint = extra.accentCyan,
          modifier = Modifier.size(16.dp).rotate(directionDeg.toFloat()),
        )
        Spacer(Modifier.width(3.dp))
        Text(directionLabel, style = MaterialTheme.typography.labelMedium, color = extra.heroText)
      }
    }
    Spacer(Modifier.height(2.dp))
    Text(
      gustText,
      style = MaterialTheme.typography.labelSmall,
      color = extra.heroMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun AlertsBannerCard(
  alerts: List<WeatherAlert>,
  settings: UserSettings,
  strings: AppStrings,
) {
  val extra = LocalMeteoColors.current
  val topSeverity = alerts.maxOf { it.severity }
  val accent =
    when (topSeverity) {
      AlertSeverity.EXTREME -> extra.heatCoral
      AlertSeverity.HIGH -> Color(0xFFF97316)
      AlertSeverity.MODERATE -> extra.sunAmber
      AlertSeverity.INFO -> extra.rainBlue
    }

  GlassCard(
    cornerRadius = 22.dp,
    strong = true,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(strings.alertsTitle, style = MaterialTheme.typography.titleMedium, color = accent)
    }
    Spacer(Modifier.height(8.dp))
    alerts.take(3).forEach { alert ->
      Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
          strings.alertTitle(alert.type),
          style = MaterialTheme.typography.labelLarge,
          color = extra.heroText,
        )
        Text(
          strings.alertDescription(
            alert.type,
            alert.value,
            settings.temperatureUnit,
            settings.windUnit,
          ),
          style = MaterialTheme.typography.bodyMedium,
          color = extra.heroMuted,
        )
      }
    }
  }
}
