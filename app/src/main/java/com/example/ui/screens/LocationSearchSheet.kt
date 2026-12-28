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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import com.example.data.model.AlgeriaRegion
import com.example.data.model.Commune
import com.example.data.model.GeocodingResultDto
import com.example.data.model.Wilaya
import com.example.ui.SearchSheetState
import com.example.ui.components.regionAccentColor
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalMeteoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSearchSheet(
  state: SearchSheetState,
  majorHubs: List<Wilaya>,
  totalCommunes: Int,
  favoriteIds: Set<String>,
  strings: AppStrings,
  onQueryChange: (String) -> Unit,
  onSelectRegionFilter: (AlgeriaRegion) -> Unit,
  onToggleExpandWilaya: (Int) -> Unit,
  onSelectWilaya: (Wilaya) -> Unit,
  onSelectCommune: (Commune) -> Unit,
  onSelectGeocoding: (GeocodingResultDto) -> Unit,
  onToggleWilayaFavorite: (Wilaya) -> Unit,
  onRequestGps: () -> Unit,
  onDismiss: () -> Unit,
) {
  val extra = LocalMeteoColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .fillMaxHeight(0.88f)
          .padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            strings.searchTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            "69 ${strings.wilayasWord} · $totalCommunes ${strings.communesWord}",
            style = MaterialTheme.typography.labelMedium,
            color = extra.accentCyan,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("search_close_button")) {
          Icon(Icons.Rounded.Close, contentDescription = strings.close)
        }
      }

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = state.query,
        onValueChange = onQueryChange,
        placeholder = { Text(strings.searchPlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (state.query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = strings.close)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("search_location_input"),
      )

      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(
            AlgeriaRegion.ALL to strings.mapFilterAll,
            AlgeriaRegion.NORTH to strings.mapFilterNorth,
            AlgeriaRegion.HIGHLANDS to strings.mapFilterHighlands,
            AlgeriaRegion.SOUTH to strings.mapFilterSouth,
            AlgeriaRegion.SAHARA to strings.mapFilterSahara,
            AlgeriaRegion.NEW_WILAYAS to strings.mapFilterNew,
          ).forEach { (region, label) ->
            FilterChip(
              selected = state.regionFilter == region,
              onClick = { onSelectRegionFilter(region) },
              label = { Text(label) },
              modifier = Modifier.testTag("search_filter_${region.name.lowercase()}"),
            )
          }
        }
        IconButton(onClick = onRequestGps, modifier = Modifier.testTag("search_gps_button")) {
          Icon(
            Icons.Rounded.MyLocation,
            contentDescription = strings.gpsDetect,
            tint = extra.accentCyan,
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Quick-access major cities when not searching
        if (state.query.isBlank() && state.regionFilter == AlgeriaRegion.ALL && majorHubs.isNotEmpty()) {
          item {
            Text(
              strings.majorCitiesTitle,
              style = MaterialTheme.typography.labelLarge,
              color = extra.accentCyan,
              modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
            )
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              items(majorHubs, key = { "search_hub_${it.code}" }) { hub ->
                AssistChip(
                  onClick = { onSelectWilaya(hub) },
                  label = { Text(if (strings.isArabic) hub.nameAr else hub.nameEn) },
                  modifier = Modifier.testTag("search_major_city_${hub.code}"),
                )
              }
            }
          }
        }
        // Direct Commune Matches when searching
        if (state.matchedCommunes.isNotEmpty() && state.query.trim().length >= 2) {
          item {
            Text(
              "${strings.communesCountLabel.replaceFirstChar { it.uppercase() }} (${state.matchedCommunes.size})",
              style = MaterialTheme.typography.labelLarge,
              color = extra.accentCyan,
              modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
            )
          }
          items(state.matchedCommunes, key = { "match_${it.id}" }) { commune ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                  .clickable { onSelectCommune(commune) }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = extra.accentCyan,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  if (strings.isArabic) commune.nameAr else commune.nameEn,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  "${commune.wilayaCode.toString().padStart(2, '0')} · ${if (strings.isArabic) commune.wilayaNameAr else commune.wilayaNameEn}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                if (strings.isArabic) commune.nameEn else commune.nameAr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Wilaya list (expandable to show all communes belonging to each wilaya)
        item {
          val sectionLabel =
            if (state.regionFilter == AlgeriaRegion.ALL) strings.allWilayas
            else strings.regionName(state.regionFilter)
          Text(
            "$sectionLabel (${state.filteredWilayas.size})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
          )
        }

        if (state.filteredWilayas.isEmpty()) {
          item {
            Text(
              strings.noMatches,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 16.dp),
            )
          }
        } else {
          items(state.filteredWilayas, key = { "w_${it.code}" }) { wilaya ->
            val expanded = state.expandedWilayaCode == wilaya.code
            val isFav = favoriteIds.contains("w${wilaya.code}_capital")
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (expanded) 0.55f else 0.35f))
            ) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onSelectWilaya(wilaya) }
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(36.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(
                        if (wilaya.isNew) extra.brandMagenta.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    wilaya.formattedCode,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (wilaya.isNew) extra.brandMagenta else extra.accentCyan,
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      if (strings.isArabic) wilaya.nameAr else wilaya.nameEn,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (wilaya.isNew) {
                      Spacer(Modifier.width(6.dp))
                      Box(
                        modifier =
                          Modifier.clip(RoundedCornerShape(5.dp))
                            .background(extra.brandMagenta.copy(alpha = 0.2f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                      ) {
                        Text(
                          strings.newBadgeShort,
                          style = MaterialTheme.typography.labelSmall,
                          color = extra.brandMagenta,
                        )
                      }
                    }
                  }
                  val regAccent = regionAccentColor(wilaya.region)
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      "${if (strings.isArabic) wilaya.nameEn else wilaya.nameAr} · ${wilaya.communes.size} ${strings.communesCountLabel}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      strings.regionName(wilaya.region),
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = regAccent,
                    )
                  }
                }
                IconButton(onClick = { onToggleWilayaFavorite(wilaya) }) {
                  Icon(
                    if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = strings.addFavorite,
                    tint = if (isFav) extra.brandMagenta else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { onToggleExpandWilaya(wilaya.code) }) {
                  Icon(
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = strings.expandForCommunes,
                  )
                }
              }

              AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 12.dp, bottom = 10.dp)) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                  Spacer(Modifier.height(6.dp))
                  wilaya.communes.forEach { commune ->
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .clip(RoundedCornerShape(10.dp))
                          .clickable { onSelectCommune(commune) }
                          .padding(horizontal = 10.dp, vertical = 9.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        if (strings.isArabic) commune.nameAr else commune.nameEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        if (strings.isArabic) commune.nameEn else commune.nameAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Open-Meteo Geocoding Supplementary Results
        if (state.isGeocodingLoading || state.geocodingResults.isNotEmpty()) {
          item {
            Row(
              modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.Public,
                contentDescription = null,
                tint = extra.accentCyan,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                strings.globalSearchResults,
                style = MaterialTheme.typography.labelLarge,
                color = extra.accentCyan,
              )
              if (state.isGeocodingLoading) {
                Spacer(Modifier.width(8.dp))
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
              }
            }
          }
          items(state.geocodingResults, key = { "geo_${it.id}" }) { geo ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectGeocoding(geo) }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  geo.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  listOfNotNull(geo.admin1, geo.countryCode).joinToString(" · "),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}
