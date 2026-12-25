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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.data.model.SelectedLocation
import com.example.data.model.Wilaya
import com.example.data.repository.FavoriteWeatherSummary
import com.example.ui.components.AnimatedWeatherIcon
import com.example.ui.components.GlassCard
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import com.example.ui.theme.LocalMeteoColors

@Composable
fun FavoritesScreen(
  favorites: List<SelectedLocation>,
  summaries: Map<String, FavoriteWeatherSummary>,
  popularWilayas: List<Wilaya>,
  settings: UserSettings,
  strings: AppStrings,
  onSelectLocation: (SelectedLocation) -> Unit,
  onRemoveFavorite: (String) -> Unit,
  onQuickAddWilaya: (Wilaya) -> Unit,
  onOpenSearch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extra = LocalMeteoColors.current
  val favoriteIds = favorites.map { it.id }.toSet()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              strings.savedFavorites,
              style = MaterialTheme.typography.headlineLarge,
              color = extra.heroText,
            )
            Text(
              "${favorites.size} ${strings.communesWord}",
              style = MaterialTheme.typography.bodyMedium,
              color = extra.heroMuted,
            )
          }
          Button(
            onClick = onOpenSearch,
            modifier = Modifier.testTag("favorites_add_button"),
          ) {
            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.addFavorite)
          }
        }
      }

      if (favorites.isEmpty()) {
        item {
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = extra.accentCyan,
                modifier = Modifier.size(48.dp),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                strings.favoritesEmptyTitle,
                style = MaterialTheme.typography.titleLarge,
                color = extra.heroText,
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                strings.favoritesEmptyBody,
                style = MaterialTheme.typography.bodyMedium,
                color = extra.heroMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(favorites, key = { it.id }) { loc ->
          val summary = summaries[loc.id]
          val isCurrent = settings.selectedLocation.id == loc.id
          GlassCard(
            cornerRadius = 22.dp,
            strong = isCurrent,
            contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onSelectLocation(loc) }
                .testTag("favorite_item_${loc.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (summary != null) {
                AnimatedWeatherIcon(
                  weatherCode = summary.weatherCode,
                  isDay = summary.isDay,
                  size = 44.dp,
                )
                Spacer(Modifier.width(12.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  loc.displayName(strings.isArabic),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = extra.heroText,
                )
                Text(
                  loc.displayWilaya(strings.isArabic),
                  style = MaterialTheme.typography.labelMedium,
                  color = extra.heroMuted,
                )
                if (summary != null) {
                  Text(
                    strings.weatherDescription(summary.weatherCode),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.accentCyan,
                  )
                }
              }
              if (summary != null) {
                Text(
                  Formatters.formatTemp(summary.temperatureC, settings.temperatureUnit),
                  style = MaterialTheme.typography.headlineMedium,
                  color = extra.heroText,
                )
              }
              IconButton(
                onClick = { onRemoveFavorite(loc.id) },
                modifier = Modifier.testTag("favorite_delete_${loc.id}"),
              ) {
                Icon(
                  Icons.Rounded.DeleteOutline,
                  contentDescription = strings.removeFavorite,
                  tint = extra.heroMuted,
                )
              }
            }
          }
        }
      }

      // Popular Algerian wilayas quick-add section
      if (popularWilayas.isNotEmpty()) {
        item {
          Spacer(Modifier.height(6.dp))
          Text(
            strings.quickAddTitle,
            style = MaterialTheme.typography.titleMedium,
            color = extra.heroText,
          )
        }
        items(popularWilayas.chunked(2)) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            pair.forEach { w ->
              val saved = favoriteIds.contains("w${w.code}_capital")
              GlassCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp),
                modifier =
                  Modifier.weight(1f)
                    .clickable { onQuickAddWilaya(w) }
                    .testTag("quick_add_wilaya_${w.code}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        w.formattedCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (w.isNew) extra.brandMagenta else extra.accentCyan,
                      )
                      if (w.isNew) {
                        Spacer(Modifier.width(4.dp))
                        Box(
                          modifier =
                            Modifier.clip(RoundedCornerShape(4.dp))
                              .background(extra.brandMagenta.copy(alpha = 0.2f))
                              .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                          Text(
                            strings.newBadgeShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.brandMagenta,
                          )
                        }
                      }
                    }
                    Text(
                      if (strings.isArabic) w.nameAr else w.nameEn,
                      style = MaterialTheme.typography.titleMedium,
                      color = extra.heroText,
                      maxLines = 1,
                    )
                  }
                  Icon(
                    Icons.Rounded.Add,
                    contentDescription = strings.addFavorite,
                    tint = if (saved) extra.brandMagenta else extra.accentCyan,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }
    }
  }
}
