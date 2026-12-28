package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.AlgeriaRegion
import com.example.data.model.RegionalInsight
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors

@Composable
fun regionAccentColor(region: AlgeriaRegion): Color {
  val extra = LocalMeteoColors.current
  return when (region) {
    AlgeriaRegion.NORTH -> Color(0xFF38BDF8)
    AlgeriaRegion.HIGHLANDS -> Color(0xFF2DD4BF)
    AlgeriaRegion.SOUTH -> extra.sunAmber
    AlgeriaRegion.SAHARA -> Color(0xFFFB7185)
    AlgeriaRegion.NEW_WILAYAS -> extra.brandMagenta
    AlgeriaRegion.ALL -> extra.accentCyan
  }
}

fun regionIcon(region: AlgeriaRegion): ImageVector =
  when (region) {
    AlgeriaRegion.NORTH -> Icons.Rounded.Waves
    AlgeriaRegion.HIGHLANDS -> Icons.Rounded.Landscape
    AlgeriaRegion.SOUTH -> Icons.Rounded.WbTwilight
    AlgeriaRegion.SAHARA -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Map
  }

@Composable
fun MajorCitiesStrip(
  majorHubs: List<Wilaya>,
  snapshotsByCode: Map<Int, WilayaMapSnapshot>,
  selectedWilayaCode: Int,
  settings: UserSettings,
  strings: AppStrings,
  onSelectWilaya: (Wilaya) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (majorHubs.isEmpty()) return
  val extra = LocalMeteoColors.current

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Rounded.LocationCity,
          contentDescription = null,
          tint = extra.accentCyan,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          strings.majorCitiesTitle,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = extra.heroText,
        )
      }
      Text(
        "${majorHubs.size} ${strings.wilayasWord}",
        style = MaterialTheme.typography.labelSmall,
        color = extra.heroMuted,
      )
    }
    Spacer(Modifier.height(8.dp))
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
      items(majorHubs, key = { "hub_${it.code}" }) { wilaya ->
        val snap = snapshotsByCode[wilaya.code]
        val isSelected = wilaya.code == selectedWilayaCode
        val accent = regionAccentColor(wilaya.region)
        Surface(
          shape = RoundedCornerShape(18.dp),
          color =
            if (isSelected) extra.accentCyan.copy(alpha = if (extra.isDark) 0.24f else 0.16f)
            else extra.glassCard,
          border =
            BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) extra.accentCyan else extra.glassBorder,
            ),
          modifier =
            Modifier.clip(RoundedCornerShape(18.dp))
              .clickable { onSelectWilaya(wilaya) }
              .testTag("major_city_${wilaya.code}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (snap != null) {
              AnimatedWeatherIcon(
                weatherCode = snap.weatherCode,
                isDay = snap.isDay,
                size = 28.dp,
              )
            } else {
              Box(
                modifier = Modifier.size(10.dp).clip(CircleShape).background(accent.copy(alpha = 0.7f))
              )
            }
            Column {
              Text(
                if (strings.isArabic) wilaya.nameAr else wilaya.nameEn,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = extra.heroText,
                maxLines = 1,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accent))
                Text(
                  if (snap != null) {
                    Formatters.formatTemp(snap.temperatureC, settings.temperatureUnit)
                  } else {
                    "—"
                  },
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (isSelected) extra.accentCyan else extra.heroMuted,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AlgeriaRegionalInsightsCard(
  insights: List<RegionalInsight>,
  isLoading: Boolean,
  errorMessage: String?,
  lastUpdatedMillis: Long?,
  settings: UserSettings,
  strings: AppStrings,
  onSelectRegion: (AlgeriaRegion) -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current

  GlassCard(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(extra.accentCyan.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Rounded.Map,
            contentDescription = null,
            tint = extra.accentCyan,
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(Modifier.width(10.dp))
        Column {
          Text(
            strings.regionalInsightsTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = extra.heroText,
          )
          Text(
            strings.regionalInsightsSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = extra.heroMuted,
            maxLines = 2,
          )
        }
      }
      if (lastUpdatedMillis != null && lastUpdatedMillis > 0L) {
        Text(
          Formatters.formatUpdatedTime(lastUpdatedMillis, strings.isArabic),
          style = MaterialTheme.typography.labelSmall,
          color = extra.accentCyan,
          modifier =
            Modifier.padding(start = 8.dp)
              .clip(RoundedCornerShape(50))
              .background(extra.accentCyan.copy(alpha = 0.12f))
              .padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }

    Spacer(Modifier.height(14.dp))

    when {
      isLoading && insights.isEmpty() -> {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = extra.accentCyan,
          )
          Spacer(Modifier.width(10.dp))
          Text(
            strings.regionalInsightsLoading,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.heroMuted,
          )
        }
      }

      insights.isEmpty() -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            errorMessage?.let { strings.regionalInsightsUnavailable } ?: strings.regionalInsightsUnavailable,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.heroMuted,
          )
          Spacer(Modifier.height(10.dp))
          OutlinedButton(
            onClick = onRetry,
            modifier = Modifier.testTag("insights_retry_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.accentCyan),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.retry)
          }
        }
      }

      else -> {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          insights.forEach { insight ->
            RegionInsightRow(
              insight = insight,
              settings = settings,
              strings = strings,
              onClick = { onSelectRegion(insight.region) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RegionInsightRow(
  insight: RegionalInsight,
  settings: UserSettings,
  strings: AppStrings,
  onClick: () -> Unit,
) {
  val extra = LocalMeteoColors.current
  val accent = regionAccentColor(insight.region)
  val warmestName =
    if (strings.isArabic) insight.warmestWilaya.nameAr else insight.warmestWilaya.nameEn
  val coolestName =
    if (strings.isArabic) insight.coolestWilaya.nameAr else insight.coolestWilaya.nameEn

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = extra.heroText.copy(alpha = if (extra.isDark) 0.06f else 0.05f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("region_insight_${insight.region.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier.size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              regionIcon(insight.region),
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(Modifier.width(10.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                strings.regionName(insight.region),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = extra.heroText,
              )
              Spacer(Modifier.width(6.dp))
              Text(
                "${insight.stationCount} ${strings.stationsLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
              )
            }
            Text(
              strings.regionSubtitle(insight.region),
              style = MaterialTheme.typography.labelSmall,
              color = extra.heroMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(horizontalAlignment = Alignment.End) {
            Text(
              "${strings.avgTempLabel} ${Formatters.formatTemp(insight.avgTempC, settings.temperatureUnit)}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = accent,
            )
            Text(
              "${Formatters.formatTemp(insight.minTempC, settings.temperatureUnit)} – ${Formatters.formatTemp(insight.maxTempC, settings.temperatureUnit)}",
              style = MaterialTheme.typography.labelSmall,
              color = extra.heroMuted,
            )
          }
          Spacer(Modifier.width(4.dp))
          Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = strings.viewOnMap,
            tint = extra.heroMuted,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "${strings.warmestLabel}: $warmestName (${Formatters.formatTemp(insight.maxTempC, settings.temperatureUnit)})",
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroText.copy(alpha = 0.85f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          "${strings.coolestLabel}: $coolestName (${Formatters.formatTemp(insight.minTempC, settings.temperatureUnit)})",
          style = MaterialTheme.typography.labelSmall,
          color = extra.heroMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Rounded.Air,
            contentDescription = null,
            tint = extra.heroMuted,
            modifier = Modifier.size(13.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            "${strings.avgWindLabel}: ${Formatters.formatWind(insight.avgWindKmh, settings.windUnit, strings.isArabic)}",
            style = MaterialTheme.typography.labelSmall,
            color = extra.heroMuted,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = if (insight.rainyCount > 0) extra.rainBlue else extra.heroMuted,
            modifier = Modifier.size(13.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            when {
              insight.stormCount > 0 ->
                "${insight.rainyCount} ${strings.rainyStationsLabel} · ${insight.stormCount} ${strings.stormStationsLabel}"
              insight.rainyCount > 0 -> "${insight.rainyCount} ${strings.rainyStationsLabel}"
              else -> strings.allStationsDry
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (insight.rainyCount > 0) extra.rainBlue else extra.heroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
