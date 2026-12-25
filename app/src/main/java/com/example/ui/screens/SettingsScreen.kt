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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WindUnit
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.GlassCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalMeteoColors

@Composable
fun SettingsScreen(
  settings: UserSettings,
  cacheCount: Int,
  strings: AppStrings,
  onSetLanguage: (AppLanguage) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetTempUnit: (TemperatureUnit) -> Unit,
  onSetWindUnit: (WindUnit) -> Unit,
  onSetNotificationsEnabled: (Boolean) -> Unit,
  onSetRainAlertsEnabled: (Boolean) -> Unit,
  onSetSevereAlertsEnabled: (Boolean) -> Unit,
  onSendLiveAlertNow: () -> Unit,
  onClearCache: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          strings.settingsTitle,
          style = MaterialTheme.typography.headlineLarge,
          color = extra.heroText,
        )
      }

      // Language selector
      item {
        GlassCard {
          SectionTitle(Icons.Rounded.Language, strings.languageLabel)
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SegmentedOption(
              label = "English (LTR)",
              selected = settings.language == AppLanguage.EN,
              onClick = { onSetLanguage(AppLanguage.EN) },
              modifier = Modifier.weight(1f).testTag("settings_lang_en"),
            )
            SegmentedOption(
              label = "العربية (RTL)",
              selected = settings.language == AppLanguage.AR,
              onClick = { onSetLanguage(AppLanguage.AR) },
              modifier = Modifier.weight(1f).testTag("settings_lang_ar"),
            )
          }
        }
      }

      // Theme selector
      item {
        GlassCard {
          SectionTitle(Icons.Rounded.Palette, strings.themeLabel)
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SegmentedOption(
              label = strings.themeDark,
              selected = settings.themeMode == ThemeMode.DARK,
              onClick = { onSetThemeMode(ThemeMode.DARK) },
              modifier = Modifier.weight(1f).testTag("settings_theme_dark"),
            )
            SegmentedOption(
              label = strings.themeLight,
              selected = settings.themeMode == ThemeMode.LIGHT,
              onClick = { onSetThemeMode(ThemeMode.LIGHT) },
              modifier = Modifier.weight(1f).testTag("settings_theme_light"),
            )
            SegmentedOption(
              label = strings.themeSystem,
              selected = settings.themeMode == ThemeMode.SYSTEM,
              onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
              modifier = Modifier.weight(1f).testTag("settings_theme_system"),
            )
          }
        }
      }

      // Units selector
      item {
        GlassCard {
          SectionTitle(Icons.Rounded.Straighten, strings.unitsLabel)
          Spacer(Modifier.height(10.dp))
          Text(strings.tempUnitLabel, style = MaterialTheme.typography.labelLarge, color = extra.heroMuted)
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SegmentedOption(
              label = "°C",
              selected = settings.temperatureUnit == TemperatureUnit.CELSIUS,
              onClick = { onSetTempUnit(TemperatureUnit.CELSIUS) },
              modifier = Modifier.weight(1f).testTag("settings_temp_c"),
            )
            SegmentedOption(
              label = "°F",
              selected = settings.temperatureUnit == TemperatureUnit.FAHRENHEIT,
              onClick = { onSetTempUnit(TemperatureUnit.FAHRENHEIT) },
              modifier = Modifier.weight(1f).testTag("settings_temp_f"),
            )
          }
          Spacer(Modifier.height(12.dp))
          Text(strings.windUnitLabel, style = MaterialTheme.typography.labelLarge, color = extra.heroMuted)
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SegmentedOption(
              label = "km/h",
              selected = settings.windUnit == WindUnit.KMH,
              onClick = { onSetWindUnit(WindUnit.KMH) },
              modifier = Modifier.weight(1f).testTag("settings_wind_kmh"),
            )
            SegmentedOption(
              label = "m/s",
              selected = settings.windUnit == WindUnit.MS,
              onClick = { onSetWindUnit(WindUnit.MS) },
              modifier = Modifier.weight(1f).testTag("settings_wind_ms"),
            )
            SegmentedOption(
              label = "mph",
              selected = settings.windUnit == WindUnit.MPH,
              onClick = { onSetWindUnit(WindUnit.MPH) },
              modifier = Modifier.weight(1f).testTag("settings_wind_mph"),
            )
          }
        }
      }

      // Notifications
      item {
        GlassCard {
          SectionTitle(Icons.Rounded.NotificationsActive, strings.notificationsLabel)
          Spacer(Modifier.height(6.dp))
          ToggleRow(
            label = strings.enableNotifications,
            checked = settings.notificationsEnabled,
            onCheckedChange = onSetNotificationsEnabled,
            testTag = "settings_notif_toggle",
          )
          ToggleRow(
            label = strings.rainAlerts,
            checked = settings.rainAlertsEnabled,
            enabled = settings.notificationsEnabled,
            onCheckedChange = onSetRainAlertsEnabled,
            testTag = "settings_rain_toggle",
          )
          ToggleRow(
            label = strings.severeAlerts,
            checked = settings.severeAlertsEnabled,
            enabled = settings.notificationsEnabled,
            onCheckedChange = onSetSevereAlertsEnabled,
            testTag = "settings_severe_toggle",
          )
          Spacer(Modifier.height(8.dp))
          Button(
            onClick = onSendLiveAlertNow,
            enabled = settings.notificationsEnabled,
            modifier = Modifier.fillMaxWidth().testTag("settings_send_alert_button"),
          ) {
            Text(strings.sendLiveAlertNow)
          }
        }
      }

      // Offline cache management
      item {
        GlassCard {
          SectionTitle(Icons.Rounded.DeleteSweep, strings.cacheLabel)
          Spacer(Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(strings.cachedLocations, style = MaterialTheme.typography.bodyLarge, color = extra.heroText)
              Text("$cacheCount", style = MaterialTheme.typography.titleMedium, color = extra.accentCyan)
            }
            OutlinedButton(
              onClick = onClearCache,
              modifier = Modifier.testTag("settings_clear_cache_button"),
            ) {
              Text(strings.clearCache)
            }
          }
        }
      }

      // Official Brand About Card featuring intact CARLOS4QUALITY logo
      item {
        GlassCard(strong = true, cornerRadius = 26.dp) {
          SectionTitle(Icons.Rounded.Info, strings.aboutLabel)
          Spacer(Modifier.height(14.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            CarlosBrandLogo(size = 76.dp)
            Spacer(Modifier.width(14.dp))
            Column {
              Text(
                "${strings.appTitle} ${strings.appSubtitle}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = extra.heroText,
              )
              Text(
                strings.versionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = extra.accentCyan,
              )
              Spacer(Modifier.height(4.dp))
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .background(extra.brandMagenta.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
              ) {
                Text(
                  strings.coverageStat,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = extra.brandMagenta,
                )
              }
            }
          }
          Spacer(Modifier.height(12.dp))
          Text(
            strings.aboutDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.heroMuted,
          )
          Spacer(Modifier.height(10.dp))
          Text(
            strings.attributionText,
            style = MaterialTheme.typography.labelMedium,
            color = extra.accentCyan,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
  val extra = LocalMeteoColors.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, tint = extra.accentCyan, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, color = extra.heroText)
  }
}

@Composable
private fun SegmentedOption(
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
          else Brush.horizontalGradient(listOf(extra.heroText.copy(alpha = 0.06f), extra.heroText.copy(alpha = 0.06f)))
        )
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) Color.White else extra.heroText,
      maxLines = 1,
    )
  }
}

@Composable
private fun ToggleRow(
  label: String,
  checked: Boolean,
  enabled: Boolean = true,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val extra = LocalMeteoColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.bodyLarge,
      color = if (enabled) extra.heroText else extra.heroMuted,
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
      modifier = Modifier.testTag(testTag),
    )
  }
}
