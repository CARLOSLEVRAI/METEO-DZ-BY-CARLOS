package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherAtmosphere
import com.example.data.model.WmoWeatherHelper
import com.example.ui.MainTab
import com.example.ui.MeteoViewModel
import com.example.ui.WeatherUiState
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.WeatherAtmosphereBackground
import com.example.ui.screens.AlgeriaMapScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.ForecastScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocationSearchSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.strings.Formatters
import com.example.ui.strings.stringsFor
import com.example.ui.theme.LocalMeteoColors
import com.example.ui.theme.MeteoDzTheme
import com.example.util.WeatherNotificationHelper
import com.example.util.WeatherShareCardHelper

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as MeteoDzApplication).container
    setContent {
      val vm: MeteoViewModel = viewModel(factory = MeteoViewModel.Factory(container))
      MeteoDzApp(vm)
    }
  }
}

private data class NavDestinationItem(
  val tab: MainTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

@Composable
private fun MeteoDzApp(vm: MeteoViewModel) {
  val context = LocalContext.current
  val settings by vm.settings.collectAsStateWithLifecycle()
  val uiState by vm.uiState.collectAsStateWithLifecycle()
  val favorites by vm.favorites.collectAsStateWithLifecycle()
  val cacheCount by vm.cacheCount.collectAsStateWithLifecycle()

  val isArabic = settings.language == AppLanguage.AR
  val strings = remember(settings.language) { stringsFor(settings.language) }
  val isDarkTheme =
    when (settings.themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
  val snackbarHostState = remember { SnackbarHostState() }

  val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
      val granted =
        result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        vm.detectGpsLocation { vm.showMessage("gps_failed") }
      } else {
        vm.showMessage("gps_denied")
      }
    }

  val postLiveNotification: () -> Unit = {
    val ws = uiState.weatherState
    if (ws is WeatherUiState.Success) {
      val curr = ws.bundle.current
      val topAlert = ws.bundle.alerts.firstOrNull()
      val title =
        if (topAlert != null) {
          "${strings.alertTitle(topAlert.type)} · ${settings.selectedLocation.displayName(isArabic)}"
        } else {
          "${settings.selectedLocation.displayName(isArabic)} · ${Formatters.formatTemp(curr.temperatureC, settings.temperatureUnit)}"
        }
      val body =
        if (topAlert != null) {
          strings.alertDescription(topAlert.type, topAlert.value, settings.temperatureUnit, settings.windUnit)
        } else {
          "${strings.weatherDescription(curr.weatherCode)} · ${strings.humidity} ${curr.humidityPercent}% · ${strings.wind} ${Formatters.formatWind(curr.windSpeedKmh, settings.windUnit, isArabic)}"
        }
      val posted =
        WeatherNotificationHelper.postNotification(
          context = context,
          title = title,
          body = body,
          isArabic = isArabic,
          isSevere = topAlert != null,
        )
      vm.showMessage(if (posted) "notif_sent" else "notif_denied")
    }
  }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) postLiveNotification() else vm.showMessage("notif_denied")
    }

  val requestGps: () -> Unit = {
    val fine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if (fine || coarse) {
      vm.detectGpsLocation { vm.showMessage("gps_failed") }
    } else {
      locationPermissionLauncher.launch(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
      )
    }
  }

  val triggerNotification: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !WeatherNotificationHelper.hasPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      postLiveNotification()
    }
  }

  LaunchedEffect(uiState.statusMessage) {
    val code = uiState.statusMessage ?: return@LaunchedEffect
    val msg =
      when (code) {
        "gps_failed" -> strings.gpsFailed
        "gps_denied" -> strings.gpsDenied
        "notif_sent" -> strings.notifSent
        "notif_denied" -> strings.notifPermissionNeeded
        "cache_cleared" -> strings.cacheCleared
        else -> code
      }
    snackbarHostState.showSnackbar(msg)
    vm.clearMessage()
  }

  // Back button from secondary tabs returns to Home tab
  BackHandler(enabled = uiState.activeTab != MainTab.HOME && !uiState.searchState.isVisible) {
    vm.selectTab(MainTab.HOME)
  }

  val atmosphere =
    when (val ws = uiState.weatherState) {
      is WeatherUiState.Success ->
        WmoWeatherHelper.atmosphereFor(
          ws.bundle.current.weatherCode,
          ws.bundle.current.isDay,
          ws.bundle.current.temperatureC,
        )
      else -> if (isDarkTheme) WeatherAtmosphere.CLEAR_NIGHT else WeatherAtmosphere.CLEAR_DAY
    }

  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    MeteoDzTheme(darkTheme = isDarkTheme, isArabic = isArabic) {
      val extra = LocalMeteoColors.current
      val navItems =
        remember(strings) {
          listOf(
            NavDestinationItem(MainTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavDestinationItem(MainTab.MAP, strings.navMap, Icons.Rounded.Map, Icons.Outlined.Map, "nav_map"),
            NavDestinationItem(
              MainTab.FORECAST,
              strings.navForecast,
              Icons.Rounded.CalendarMonth,
              Icons.Outlined.CalendarMonth,
              "nav_forecast",
            ),
            NavDestinationItem(
              MainTab.FAVORITES,
              strings.navFavorites,
              Icons.Rounded.Bookmark,
              Icons.Outlined.BookmarkBorder,
              "nav_favorites",
            ),
            NavDestinationItem(
              MainTab.SETTINGS,
              strings.navSettings,
              Icons.Rounded.Settings,
              Icons.Outlined.Settings,
              "nav_settings",
            ),
          )
        }

      Box(modifier = Modifier.fillMaxSize()) {
        WeatherAtmosphereBackground(atmosphere = atmosphere, isDarkTheme = isDarkTheme)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useRail = maxWidth >= 700.dp

          Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
              if (!useRail) {
                NavigationBar(
                  containerColor = extra.navBarBg,
                  tonalElevation = 0.dp,
                ) {
                  navItems.forEach { item ->
                    val selected = uiState.activeTab == item.tab
                    NavigationBarItem(
                      selected = selected,
                      onClick = { vm.selectTab(item.tab) },
                      icon = {
                        Icon(
                          if (selected) item.selectedIcon else item.unselectedIcon,
                          contentDescription = item.label,
                        )
                      },
                      label = { Text(item.label, maxLines = 1) },
                      colors =
                        NavigationBarItemDefaults.colors(
                          selectedIconColor = extra.accentCyan,
                          selectedTextColor = extra.accentCyan,
                          unselectedIconColor = extra.heroMuted,
                          unselectedTextColor = extra.heroMuted,
                          indicatorColor = extra.accentCyan.copy(alpha = 0.16f),
                        ),
                      modifier = Modifier.testTag(item.tag),
                    )
                  }
                }
              }
            },
          ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
              if (useRail) {
                NavigationRail(
                  containerColor = extra.navBarBg,
                  modifier = Modifier.fillMaxHeight(),
                ) {
                  Spacer(Modifier.height(12.dp))
                  CarlosBrandLogo(size = 40.dp)
                  Spacer(Modifier.height(18.dp))
                  navItems.forEach { item ->
                    val selected = uiState.activeTab == item.tab
                    NavigationRailItem(
                      selected = selected,
                      onClick = { vm.selectTab(item.tab) },
                      icon = {
                        Icon(
                          if (selected) item.selectedIcon else item.unselectedIcon,
                          contentDescription = item.label,
                        )
                      },
                      label = { Text(item.label, maxLines = 1) },
                      modifier = Modifier.testTag(item.tag),
                    )
                  }
                }
              }

              Crossfade(
                targetState = uiState.activeTab,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                label = "tab_crossfade",
              ) { tab ->
                when (tab) {
                  MainTab.HOME ->
                    HomeScreen(
                      weatherState = uiState.weatherState,
                      settings = settings,
                      isFavorite = favoriteIds.contains(settings.selectedLocation.id),
                      isRefreshing = uiState.isRefreshing,
                      isLocatingGps = uiState.isLocatingGps,
                      majorHubs = uiState.majorHubs,
                      mapSnapshots = uiState.mapState.snapshots,
                      regionalInsights = uiState.regionalInsights,
                      isInsightsLoading = uiState.mapState.isLoading,
                      insightsError = uiState.mapState.errorMessage,
                      insightsLastUpdatedMillis = uiState.mapState.lastUpdatedMillis,
                      strings = strings,
                      onOpenSearch = { vm.openSearchSheet() },
                      onRequestGps = requestGps,
                      onRefresh = { vm.refreshWeather() },
                      onRetryInsights = { vm.loadMapWeather(forceRefresh = true) },
                      onSelectMajorCity = vm::selectWilaya,
                      onOpenMapRegion = vm::openMapWithRegion,
                      onToggleFavorite = { vm.toggleFavorite(settings.selectedLocation) },
                      onShareCard = { bundle ->
                        WeatherShareCardHelper.shareWeatherCard(
                          context = context,
                          location = settings.selectedLocation,
                          bundle = bundle,
                          tempUnit = settings.temperatureUnit,
                          windUnit = settings.windUnit,
                          isArabic = isArabic,
                          strings = strings,
                        )
                      },
                      onOpenForecast = { vm.selectTab(MainTab.FORECAST) },
                    )

                  MainTab.MAP ->
                    AlgeriaMapScreen(
                      mapState = uiState.mapState,
                      allWilayas = uiState.allWilayas,
                      favoriteIds = favoriteIds,
                      settings = settings,
                      strings = strings,
                      onSelectRegion = vm::setMapRegionFilter,
                      onSelectWilaya = vm::selectMapWilaya,
                      onOpenWeatherForWilaya = vm::selectWilaya,
                      onBrowseCommunesForWilaya = { code -> vm.openSearchSheet(initialWilayaCode = code) },
                      onToggleWilayaFavorite = vm::addWilayaFavorite,
                      onRefreshMap = { vm.loadMapWeather(forceRefresh = true) },
                    )

                  MainTab.FORECAST ->
                    ForecastScreen(
                      weatherState = uiState.weatherState,
                      settings = settings,
                      forecastDaysMode = uiState.forecastDaysMode,
                      strings = strings,
                      onSelectDaysMode = vm::setForecastDaysMode,
                      onRetry = vm::refreshWeather,
                    )

                  MainTab.FAVORITES ->
                    FavoritesScreen(
                      favorites = favorites,
                      summaries = uiState.favoriteSummaries,
                      popularWilayas = uiState.popularWilayas,
                      allWilayas = uiState.allWilayas,
                      mapSnapshots = uiState.mapState.snapshots,
                      settings = settings,
                      strings = strings,
                      onSelectLocation = { vm.selectLocation(it, navigateHome = true) },
                      onRemoveFavorite = vm::removeFavorite,
                      onQuickAddWilaya = vm::addWilayaFavorite,
                      onOpenSearch = { vm.openSearchSheet() },
                    )

                  MainTab.SETTINGS ->
                    SettingsScreen(
                      settings = settings,
                      cacheCount = cacheCount,
                      strings = strings,
                      onSetLanguage = vm::setLanguage,
                      onSetThemeMode = vm::setThemeMode,
                      onSetTempUnit = vm::setTemperatureUnit,
                      onSetWindUnit = vm::setWindUnit,
                      onSetNotificationsEnabled = vm::setNotificationsEnabled,
                      onSetRainAlertsEnabled = vm::setRainAlertsEnabled,
                      onSetSevereAlertsEnabled = vm::setSevereAlertsEnabled,
                      onSendLiveAlertNow = triggerNotification,
                      onClearCache = vm::clearOfflineCache,
                    )
                }
              }
            }
          }
        }

        // Complete 69 Wilayas / 1,541 Communes Search & Browser Modal
        if (uiState.searchState.isVisible) {
          LocationSearchSheet(
            state = uiState.searchState,
            majorHubs = uiState.majorHubs,
            totalCommunes = uiState.totalCommunes,
            favoriteIds = favoriteIds,
            strings = strings,
            onQueryChange = vm::updateSearchQuery,
            onSelectRegionFilter = vm::setSearchRegionFilter,
            onToggleExpandWilaya = vm::toggleExpandWilaya,
            onSelectWilaya = vm::selectWilaya,
            onSelectCommune = vm::selectCommune,
            onSelectGeocoding = vm::selectGeocodingResult,
            onToggleWilayaFavorite = vm::addWilayaFavorite,
            onRequestGps = requestGps,
            onDismiss = vm::closeSearchSheet,
          )
        }

        // Branded Splash Overlay with official METEO DZ BY CARLOS logo
        AnimatedVisibility(
          visible = uiState.splashVisible,
          exit = fadeOut(),
        ) {
          val scale by
            animateFloatAsState(
              targetValue = if (uiState.splashVisible) 1f else 0.9f,
              animationSpec = spring(stiffness = Spring.StiffnessLow),
              label = "splash_scale",
            )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color(0xFF03112B), Color(0xFF06255C), Color(0xFF04398E))
                  )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.scale(scale),
            ) {
              CarlosBrandLogo(size = 204.dp, showGlowRing = false)
              Spacer(Modifier.height(22.dp))
              Text(
                "METEO DZ",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                "BY CARLOS",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF38BDF8),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                "69 Wilayas · 1,541 Communes",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFB7D3F8),
              )
            }
          }
        }
      }
    }
  }
}
