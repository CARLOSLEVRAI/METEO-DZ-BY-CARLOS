package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.UserSettings
import com.example.data.model.AlgeriaRegion
import com.example.data.model.AppLanguage
import com.example.data.model.Commune
import com.example.data.model.GeoPoint
import com.example.data.model.GeocodingResultDto
import com.example.data.model.RegionalInsight
import com.example.data.model.SelectedLocation
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherBundle
import com.example.data.model.Wilaya
import com.example.data.model.WilayaMapSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.FavoriteWeatherSummary
import com.example.data.repository.RegionalWeatherAnalyzer
import com.example.data.repository.WeatherFetchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
  HOME,
  MAP,
  FORECAST,
  FAVORITES,
  SETTINGS,
}

sealed interface WeatherUiState {
  data object Loading : WeatherUiState
  data class Success(val bundle: WeatherBundle) : WeatherUiState
  data class Error(val isOffline: Boolean, val message: String) : WeatherUiState
}

data class SearchSheetState(
  val isVisible: Boolean = false,
  val query: String = "",
  val regionFilter: AlgeriaRegion = AlgeriaRegion.ALL,
  val expandedWilayaCode: Int? = null,
  val filteredWilayas: List<Wilaya> = emptyList(),
  val matchedCommunes: List<Commune> = emptyList(),
  val geocodingResults: List<GeocodingResultDto> = emptyList(),
  val isGeocodingLoading: Boolean = false,
)

data class MapState(
  val isLoading: Boolean = false,
  val snapshots: List<WilayaMapSnapshot> = emptyList(),
  val errorMessage: String? = null,
  val selectedWilayaCode: Int? = null,
  val regionFilter: AlgeriaRegion = AlgeriaRegion.ALL,
  val border: List<GeoPoint> = emptyList(),
  val lastUpdatedMillis: Long? = null,
  val isFromCache: Boolean = false,
)

data class MeteoUiState(
  val splashVisible: Boolean = true,
  val activeTab: MainTab = MainTab.HOME,
  val weatherState: WeatherUiState = WeatherUiState.Loading,
  val isRefreshing: Boolean = false,
  val isLocatingGps: Boolean = false,
  val forecastDaysMode: Int = 7, // 7 or 16
  val allWilayas: List<Wilaya> = emptyList(),
  val majorHubs: List<Wilaya> = emptyList(),
  val popularWilayas: List<Wilaya> = emptyList(),
  val totalCommunes: Int = 0,
  val regionalInsights: List<RegionalInsight> = emptyList(),
  val favoriteSummaries: Map<String, FavoriteWeatherSummary> = emptyMap(),
  val mapState: MapState = MapState(),
  val searchState: SearchSheetState = SearchSheetState(),
  val statusMessage: String? = null,
)

class MeteoViewModel(private val container: AppContainer) : ViewModel() {
  private val locationRepo = container.algeriaLocationRepository
  private val weatherRepo = container.weatherRepository
  private val settingsStore = container.settingsDataStore
  private val gpsProvider = container.locationProvider

  val settings: StateFlow<UserSettings> =
    settingsStore.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserSettings(),
    )

  val favorites: StateFlow<List<SelectedLocation>> =
    weatherRepo.favoritesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = emptyList(),
    )

  val cacheCount: StateFlow<Int> =
    weatherRepo.cacheCountFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = 0,
    )

  private val _uiState = MutableStateFlow(MeteoUiState())
  val uiState: StateFlow<MeteoUiState> = _uiState.asStateFlow()

  private var geocodingJob: Job? = null
  private var weatherJob: Job? = null
  private var batchJob: Job? = null
  private var initialized = false

  init {
    viewModelScope.launch {
      locationRepo.ensureLoaded()
      val allW = locationRepo.wilayas
      _uiState.update {
        it.copy(
          allWilayas = allW,
          majorHubs = locationRepo.majorHubWilayas(),
          popularWilayas = locationRepo.popularWilayas(),
          totalCommunes = locationRepo.allCommunes.size,
          mapState = it.mapState.copy(border = locationRepo.algeriaBorder),
          searchState = it.searchState.copy(filteredWilayas = allW),
        )
      }
      // Load shared cached batch readings once so Major Cities, Insights, and Map all have real live data
      loadMapWeather(forceRefresh = false)
      // Observe initial settings value & load weather
      settings.collect { userSettings ->
        if (!initialized) {
          initialized = true
          loadWeatherFor(userSettings.selectedLocation, forceRefresh = false)
          delay(1200)
          _uiState.update { it.copy(splashVisible = false) }
        }
      }
    }

    viewModelScope.launch {
      favorites.collect { favList ->
        if (favList.isNotEmpty()) {
          refreshFavoriteSummaries(favList)
        } else {
          _uiState.update { it.copy(favoriteSummaries = emptyMap()) }
        }
      }
    }
  }

  private fun refreshFavoriteSummaries(favList: List<SelectedLocation>) {
    viewModelScope.launch {
      val snapsByCode = _uiState.value.mapState.snapshots.associateBy { it.wilaya.code }
      val prefilled = HashMap<String, FavoriteWeatherSummary>()
      val missing = ArrayList<SelectedLocation>()
      favList.forEach { loc ->
        val isCapital = loc.id == "w${loc.wilayaCode}_capital"
        val snap = if (isCapital) snapsByCode[loc.wilayaCode] else null
        if (snap != null) {
          prefilled[loc.id] =
            FavoriteWeatherSummary(
              temperatureC = snap.temperatureC,
              tempMaxC = null,
              tempMinC = null,
              weatherCode = snap.weatherCode,
              windSpeedKmh = snap.windSpeedKmh,
              humidityPercent = null,
              isDay = snap.isDay,
            )
        } else {
          missing.add(loc)
        }
      }
      if (prefilled.isNotEmpty()) {
        _uiState.update { it.copy(favoriteSummaries = it.favoriteSummaries + prefilled) }
      }
      if (missing.isNotEmpty()) {
        val fetched = weatherRepo.fetchFavoritesSummary(missing)
        _uiState.update { it.copy(favoriteSummaries = prefilled + fetched) }
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(activeTab = tab) }
    if (tab == MainTab.MAP && _uiState.value.mapState.snapshots.isEmpty()) {
      loadMapWeather(forceRefresh = false)
    }
  }

  fun openMapWithRegion(region: AlgeriaRegion) {
    _uiState.update {
      it.copy(
        activeTab = MainTab.MAP,
        mapState = it.mapState.copy(regionFilter = region),
      )
    }
    if (_uiState.value.mapState.snapshots.isEmpty()) {
      loadMapWeather(forceRefresh = false)
    }
  }

  fun selectLocation(location: SelectedLocation, navigateHome: Boolean = true) {
    viewModelScope.launch {
      settingsStore.setSelectedLocation(location)
      _uiState.update {
        it.copy(
          activeTab = if (navigateHome) MainTab.HOME else it.activeTab,
          searchState = it.searchState.copy(isVisible = false, query = "", expandedWilayaCode = null),
        )
      }
      loadWeatherFor(location, forceRefresh = false)
    }
  }

  fun refreshWeather() {
    loadWeatherFor(settings.value.selectedLocation, forceRefresh = true)
    loadMapWeather(forceRefresh = true)
  }

  fun loadWeatherFor(location: SelectedLocation, forceRefresh: Boolean) {
    weatherJob?.cancel()
    weatherJob =
      viewModelScope.launch {
        val current = _uiState.value.weatherState
        if (current !is WeatherUiState.Success || current.bundle.locationId != location.id) {
          val cached = weatherRepo.getCachedWeather(location)
          if (cached != null) {
            _uiState.update { it.copy(weatherState = WeatherUiState.Success(cached), isRefreshing = true) }
          } else {
            _uiState.update { it.copy(weatherState = WeatherUiState.Loading, isRefreshing = true) }
          }
        } else {
          _uiState.update { it.copy(isRefreshing = true) }
        }

        when (val result = weatherRepo.fetchWeather(location, forceRefresh)) {
          is WeatherFetchResult.Success -> {
            _uiState.update {
              it.copy(weatherState = WeatherUiState.Success(result.bundle), isRefreshing = false)
            }
          }
          is WeatherFetchResult.Error -> {
            _uiState.update {
              it.copy(
                weatherState = WeatherUiState.Error(result.isOffline, result.message),
                isRefreshing = false,
              )
            }
          }
        }
      }
  }

  fun loadMapWeather(forceRefresh: Boolean = false) {
    if (batchJob?.isActive == true && !forceRefresh) return
    batchJob?.cancel()
    batchJob =
      viewModelScope.launch {
        locationRepo.ensureLoaded()
        val wilayas = locationRepo.wilayas
        _uiState.update {
          it.copy(
            mapState =
              it.mapState.copy(
                isLoading = true,
                errorMessage = null,
                border = locationRepo.algeriaBorder,
              )
          )
        }
        weatherRepo
          .fetchBatchForWilayas(wilayas, forceRefresh = forceRefresh)
          .onSuccess { result ->
            val insights = RegionalWeatherAnalyzer.computeInsights(result.snapshots)
            _uiState.update {
              it.copy(
                regionalInsights = insights,
                mapState =
                  it.mapState.copy(
                    isLoading = false,
                    snapshots = result.snapshots,
                    errorMessage = null,
                    lastUpdatedMillis = result.fetchedAtMillis,
                    isFromCache = result.isFromCache,
                    selectedWilayaCode =
                      it.mapState.selectedWilayaCode
                        ?: settings.value.selectedLocation.wilayaCode.takeIf { c -> c in 1..69 }
                        ?: 16,
                  ),
              )
            }
            if (favorites.value.isNotEmpty()) {
              refreshFavoriteSummaries(favorites.value)
            }
          }
          .onFailure { err ->
            _uiState.update {
              it.copy(
                mapState =
                  it.mapState.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Failed to load map weather",
                  )
              )
            }
          }
      }
  }

  fun setMapRegionFilter(region: AlgeriaRegion) {
    _uiState.update { it.copy(mapState = it.mapState.copy(regionFilter = region)) }
  }

  fun selectMapWilaya(code: Int) {
    _uiState.update { it.copy(mapState = it.mapState.copy(selectedWilayaCode = code)) }
  }

  fun setForecastDaysMode(days: Int) {
    _uiState.update { it.copy(forecastDaysMode = days) }
  }

  fun detectGpsLocation(onErrorMessage: (String) -> Unit) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLocatingGps = true) }
      locationRepo.ensureLoaded()
      val coords = gpsProvider.getCurrentCoordinates()
      _uiState.update { it.copy(isLocatingGps = false) }
      if (coords != null) {
        val loc = locationRepo.findNearestLocation(coords.first, coords.second)
        selectLocation(loc, navigateHome = true)
      } else {
        onErrorMessage("gps_failed")
      }
    }
  }

  fun toggleFavorite(location: SelectedLocation) {
    viewModelScope.launch { weatherRepo.toggleFavorite(location) }
  }

  fun addWilayaFavorite(wilaya: Wilaya) {
    viewModelScope.launch { weatherRepo.toggleFavorite(locationRepo.toSelectedLocation(wilaya)) }
  }

  fun removeFavorite(id: String) {
    viewModelScope.launch { weatherRepo.removeFavorite(id) }
  }

  fun openSearchSheet(initialWilayaCode: Int? = null) {
    viewModelScope.launch {
      locationRepo.ensureLoaded()
      val wilayas = locationRepo.wilayas
      _uiState.update {
        it.copy(
          searchState =
            SearchSheetState(
              isVisible = true,
              query = "",
              regionFilter = AlgeriaRegion.ALL,
              expandedWilayaCode = initialWilayaCode,
              filteredWilayas = wilayas,
              matchedCommunes =
                if (initialWilayaCode != null) {
                  locationRepo.getWilayaByCode(initialWilayaCode)?.communes.orEmpty()
                } else emptyList(),
            )
        )
      }
    }
  }

  fun closeSearchSheet() {
    _uiState.update { it.copy(searchState = it.searchState.copy(isVisible = false)) }
  }

  fun updateSearchQuery(query: String) {
    val region = _uiState.value.searchState.regionFilter
    val filteredW = locationRepo.searchWilayas(query, regionFilter = region)
    val matchedC =
      if (query.trim().length >= 2) locationRepo.searchCommunes(query, limit = 40) else emptyList()
    _uiState.update {
      it.copy(
        searchState =
          it.searchState.copy(
            query = query,
            filteredWilayas = filteredW,
            matchedCommunes = matchedC,
            expandedWilayaCode = if (query.isNotBlank()) null else it.searchState.expandedWilayaCode,
          )
      )
    }

    geocodingJob?.cancel()
    if (query.trim().length >= 3) {
      geocodingJob =
        viewModelScope.launch {
          delay(450)
          _uiState.update { it.copy(searchState = it.searchState.copy(isGeocodingLoading = true)) }
          val results = weatherRepo.searchGeocoding(query, settings.value.language.code)
          _uiState.update {
            it.copy(
              searchState =
                it.searchState.copy(geocodingResults = results, isGeocodingLoading = false)
            )
          }
        }
    } else {
      _uiState.update {
        it.copy(searchState = it.searchState.copy(geocodingResults = emptyList(), isGeocodingLoading = false))
      }
    }
  }

  fun setSearchRegionFilter(region: AlgeriaRegion) {
    val query = _uiState.value.searchState.query
    _uiState.update {
      it.copy(
        searchState =
          it.searchState.copy(
            regionFilter = region,
            filteredWilayas = locationRepo.searchWilayas(query, regionFilter = region),
          )
      )
    }
  }

  fun toggleExpandWilaya(code: Int) {
    val current = _uiState.value.searchState.expandedWilayaCode
    val next = if (current == code) null else code
    _uiState.update { it.copy(searchState = it.searchState.copy(expandedWilayaCode = next)) }
  }

  fun selectWilaya(wilaya: Wilaya) {
    selectLocation(locationRepo.toSelectedLocation(wilaya), navigateHome = true)
  }

  fun selectCommune(commune: Commune) {
    selectLocation(locationRepo.toSelectedLocation(commune), navigateHome = true)
  }

  fun selectGeocodingResult(result: GeocodingResultDto) {
    val loc =
      SelectedLocation(
        id = "geo_${result.id}",
        nameAr = result.name,
        nameEn = result.name,
        wilayaCode = 0,
        wilayaNameAr = result.admin1 ?: "الجزائر",
        wilayaNameEn = result.admin1 ?: "Algeria",
        lat = result.latitude,
        lon = result.longitude,
        isGps = false,
      )
    selectLocation(loc, navigateHome = true)
  }

  fun setLanguage(lang: AppLanguage) {
    viewModelScope.launch { settingsStore.setLanguage(lang) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsStore.setThemeMode(mode) }
  }

  fun setTemperatureUnit(unit: TemperatureUnit) {
    viewModelScope.launch { settingsStore.setTemperatureUnit(unit) }
  }

  fun setWindUnit(unit: WindUnit) {
    viewModelScope.launch { settingsStore.setWindUnit(unit) }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setNotificationsEnabled(enabled) }
  }

  fun setRainAlertsEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setRainAlertsEnabled(enabled) }
  }

  fun setSevereAlertsEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setSevereAlertsEnabled(enabled) }
  }

  fun clearOfflineCache() {
    viewModelScope.launch {
      weatherRepo.clearCache()
      showMessage("cache_cleared")
    }
  }

  fun showMessage(msg: String) {
    _uiState.update { it.copy(statusMessage = msg) }
  }

  fun clearMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      MeteoViewModel(container) as T
  }
}
