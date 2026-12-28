package com.example.ui.strings

import com.example.data.model.AlertType
import com.example.data.model.AlgeriaRegion
import com.example.data.model.AppLanguage
import com.example.data.model.TemperatureUnit
import com.example.data.model.WindUnit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class AppStrings(
  val isArabic: Boolean,
  val appTitle: String,
  val appSubtitle: String,
  val navHome: String,
  val navMap: String,
  val navForecast: String,
  val navFavorites: String,
  val navSettings: String,
  val loadingWeather: String,
  val offlineBanner: String,
  val noInternetTitle: String,
  val noInternetBody: String,
  val retry: String,
  val feelsLike: String,
  val highShort: String,
  val lowShort: String,
  val humidity: String,
  val wind: String,
  val gusts: String,
  val clouds: String,
  val pressure: String,
  val visibility: String,
  val uvIndex: String,
  val rainProb: String,
  val precipitation: String,
  val sunrise: String,
  val sunset: String,
  val lastUpdated: String,
  val hourlyTitle: String,
  val dailyTitle: String,
  val forecast7Days: String,
  val forecast16Days: String,
  val temperatureChart: String,
  val rainChart: String,
  val windChart: String,
  val airQualityTitle: String,
  val aqi: String,
  val pm25: String,
  val pm10: String,
  val co: String,
  val no2: String,
  val o3: String,
  val aqiUnavailable: String,
  val alertsTitle: String,
  val searchTitle: String,
  val searchPlaceholder: String,
  val allWilayas: String,
  val newWilayasBadge: String,
  val communesCountLabel: String,
  val gpsDetect: String,
  val gpsDetecting: String,
  val gpsFailed: String,
  val gpsDenied: String,
  val addFavorite: String,
  val removeFavorite: String,
  val savedFavorites: String,
  val favoritesEmptyTitle: String,
  val favoritesEmptyBody: String,
  val quickAddTitle: String,
  val mapTitle: String,
  val mapSubtitle: String,
  val mapLoading: String,
  val mapFilterAll: String,
  val mapFilterNorth: String,
  val mapFilterHighlands: String,
  val mapFilterSouth: String,
  val mapFilterNew: String,
  val viewWeather: String,
  val viewCommunes: String,
  val settingsTitle: String,
  val languageLabel: String,
  val themeLabel: String,
  val themeDark: String,
  val themeLight: String,
  val themeSystem: String,
  val unitsLabel: String,
  val tempUnitLabel: String,
  val windUnitLabel: String,
  val notificationsLabel: String,
  val enableNotifications: String,
  val rainAlerts: String,
  val severeAlerts: String,
  val sendLiveAlertNow: String,
  val notifSent: String,
  val notifPermissionNeeded: String,
  val cacheLabel: String,
  val cachedLocations: String,
  val clearCache: String,
  val cacheCleared: String,
  val aboutLabel: String,
  val aboutDesc: String,
  val coverageStat: String,
  val attributionText: String,
  val shareWeather: String,
  val refresh: String,
  val now: String,
  val today: String,
  val tomorrow: String,
  val openMeteoCredit: String,
  val wilayasWord: String,
  val communesWord: String,
  val expandForCommunes: String,
  val globalSearchResults: String,
  val close: String,
  val noMatches: String,
  val versionLabel: String,
  val newBadgeShort: String,
  val algeriaWeatherCenter: String,
  val majorCitiesTitle: String,
  val mapFilterSahara: String,
  val regionalInsightsTitle: String,
  val regionalInsightsSubtitle: String,
  val regionalInsightsLoading: String,
  val regionalInsightsUnavailable: String,
  val regionCoastalLabel: String,
  val regionHighlandsSubtitle: String,
  val regionSouthSubtitle: String,
  val regionSaharaSubtitle: String,
  val avgTempLabel: String,
  val avgWindLabel: String,
  val warmestLabel: String,
  val coolestLabel: String,
  val rainyStationsLabel: String,
  val stormStationsLabel: String,
  val allStationsDry: String,
  val viewOnMap: String,
  val unavailable: String,
  val locationsWord: String,
  val aqExplanationTitle: String,
  val pm25Desc: String,
  val pm10Desc: String,
  val no2Desc: String,
  val o3Desc: String,
  val coDesc: String,
  val aqiPartialNote: String,
  val mapErrorTitle: String,
  val mapErrorBody: String,
  val mapTapHint: String,
  val stationsLabel: String,
  val browseByRegion: String,
) {
  fun regionName(region: AlgeriaRegion): String =
    when (region) {
      AlgeriaRegion.ALL -> mapFilterAll
      AlgeriaRegion.NORTH -> mapFilterNorth
      AlgeriaRegion.HIGHLANDS -> mapFilterHighlands
      AlgeriaRegion.SOUTH -> mapFilterSouth
      AlgeriaRegion.SAHARA -> mapFilterSahara
      AlgeriaRegion.NEW_WILAYAS -> mapFilterNew
    }

  fun regionSubtitle(region: AlgeriaRegion): String =
    when (region) {
      AlgeriaRegion.NORTH -> regionCoastalLabel
      AlgeriaRegion.HIGHLANDS -> regionHighlandsSubtitle
      AlgeriaRegion.SOUTH -> regionSouthSubtitle
      AlgeriaRegion.SAHARA -> regionSaharaSubtitle
      else -> ""
    }
  fun weatherDescription(code: Int): String =
    if (isArabic) {
      when (code) {
        0 -> "سماء صافية"
        1 -> "صحو غالباً"
        2 -> "غائم جزئياً"
        3 -> "غائم كلياً"
        45, 48 -> "ضباب"
        51 -> "رذاذ خفيف"
        53 -> "رذاذ معتدل"
        55 -> "رذاذ كثيف"
        56, 57 -> "رذاذ متجمد"
        61 -> "أمطار خفيفة"
        63 -> "أمطار معتدلة"
        65 -> "أمطار غزيرة"
        66, 67 -> "أمطار متجمدة"
        71 -> "ثلوج خفيفة"
        73 -> "ثلوج معتدلة"
        75 -> "ثلوج كثيفة"
        77 -> "حبيبات ثلجية"
        80 -> "زخات مطر خفيفة"
        81 -> "زخات مطر معتدلة"
        82 -> "زخات مطر غزيرة"
        85, 86 -> "زخات ثلجية"
        95 -> "عاصفة رعدية"
        96, 99 -> "عاصفة رعدية مع برد"
        else -> "طقس متقلب"
      }
    } else {
      when (code) {
        0 -> "Clear Sky"
        1 -> "Mainly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51 -> "Light Drizzle"
        53 -> "Moderate Drizzle"
        55 -> "Dense Drizzle"
        56, 57 -> "Freezing Drizzle"
        61 -> "Light Rain"
        63 -> "Moderate Rain"
        65 -> "Heavy Rain"
        66, 67 -> "Freezing Rain"
        71 -> "Light Snow"
        73 -> "Moderate Snow"
        75 -> "Heavy Snow"
        77 -> "Snow Grains"
        80 -> "Light Showers"
        81 -> "Moderate Showers"
        82 -> "Heavy Showers"
        85, 86 -> "Snow Showers"
        95 -> "Thunderstorm"
        96, 99 -> "Storm with Hail"
        else -> "Variable Sky"
      }
    }

  fun aqiLevel(aqi: Int): String =
    if (isArabic) {
      when {
        aqi <= 20 -> "ممتاز"
        aqi <= 40 -> "جيد"
        aqi <= 60 -> "متوسط"
        aqi <= 80 -> "ضعيف"
        aqi <= 100 -> "سيئ"
        else -> "خطر جداً"
      }
    } else {
      when {
        aqi <= 20 -> "Good"
        aqi <= 40 -> "Fair"
        aqi <= 60 -> "Moderate"
        aqi <= 80 -> "Poor"
        aqi <= 100 -> "Very Poor"
        else -> "Hazardous"
      }
    }

  fun aqiAdvice(aqi: Int): String =
    if (isArabic) {
      when {
        aqi <= 40 -> "الهواء نقي ومناسب لجميع الأنشطة الخارجية."
        aqi <= 60 -> "جودة الهواء مقبولة، قد يتأثر الأشخاص الأكثر حساسية."
        aqi <= 80 -> "يُنصح بتقليل المجهود البدني الطويل في الهواء الطلق."
        else -> "يُفضل البقاء في الداخل وتجنب الأنشطة الخارجية المجهدة."
      }
    } else {
      when {
        aqi <= 40 -> "Air quality is ideal for outdoor activities."
        aqi <= 60 -> "Acceptable air quality; sensitive groups should pace activity."
        aqi <= 80 -> "Consider reducing prolonged heavy outdoor exertion."
        else -> "Limit outdoor exposure and avoid strenuous exercise outside."
      }
    }

  fun uvLabel(uv: Double): String =
    if (isArabic) {
      when {
        uv < 3 -> "منخفض"
        uv < 6 -> "متوسط"
        uv < 8 -> "مرتفع"
        uv < 11 -> "مرتفع جداً"
        else -> "قصوى"
      }
    } else {
      when {
        uv < 3 -> "Low"
        uv < 6 -> "Moderate"
        uv < 8 -> "High"
        uv < 11 -> "Very High"
        else -> "Extreme"
      }
    }

  fun alertTitle(type: AlertType): String =
    if (isArabic) {
      when (type) {
        AlertType.THUNDERSTORM -> "تنبيه عاصفة رعدية"
        AlertType.HEAVY_RAIN -> "أمطار غزيرة متوقعة"
        AlertType.EXTREME_HEAT -> "موجة حر شديدة"
        AlertType.HIGH_WIND -> "رياح قوية نشطة"
        AlertType.HIGH_UV -> "أشعة فوق بنفسجية مرتفعة"
        AlertType.POOR_AIR_QUALITY -> "انخفاض جودة الهواء"
        AlertType.FROST -> "تنبيه برودة وصقيع"
        AlertType.RAIN_LIKELY -> "احتمال تساقط الأمطار"
      }
    } else {
      when (type) {
        AlertType.THUNDERSTORM -> "Thunderstorm Warning"
        AlertType.HEAVY_RAIN -> "Heavy Rain Advisory"
        AlertType.EXTREME_HEAT -> "Extreme Heat Alert"
        AlertType.HIGH_WIND -> "Strong Wind Advisory"
        AlertType.HIGH_UV -> "High UV Warning"
        AlertType.POOR_AIR_QUALITY -> "Poor Air Quality"
        AlertType.FROST -> "Cold & Frost Notice"
        AlertType.RAIN_LIKELY -> "Rain Likely Soon"
      }
    }

  fun alertDescription(type: AlertType, value: Double, tempUnit: TemperatureUnit, windUnit: WindUnit): String =
    if (isArabic) {
      when (type) {
        AlertType.THUNDERSTORM -> "عواصف رعدية مرصودة أو متوقعة خلال الساعات القادمة. يُرجى توخي الحذر."
        AlertType.HEAVY_RAIN -> "كمية الأمطار المتوقعة اليوم حوالي ${String.format(Locale.US, "%.1f", value)} ملم."
        AlertType.EXTREME_HEAT -> "درجة الحرارة العظمى قد تصل إلى ${Formatters.formatTemp(value, tempUnit)}."
        AlertType.HIGH_WIND -> "هبات رياح قد تبلغ ${Formatters.formatWind(value, windUnit, true)}."
        AlertType.HIGH_UV -> "مؤشر الأشعة فوق البنفسجية يصل إلى ${value.roundToInt()} — استخدم الحماية."
        AlertType.POOR_AIR_QUALITY -> "مؤشر جودة الهواء الأوروبي بلغ ${value.roundToInt()}."
        AlertType.FROST -> "انخفاض الحرارة إلى ${Formatters.formatTemp(value, tempUnit)}."
        AlertType.RAIN_LIKELY -> "احتمال هطول الأمطار يصل إلى ${value.roundToInt()}% خلال الساعات القادمة."
      }
    } else {
      when (type) {
        AlertType.THUNDERSTORM -> "Thunderstorm activity detected or forecast over the next hours. Stay cautious."
        AlertType.HEAVY_RAIN -> "Expected rainfall today is around ${String.format(Locale.US, "%.1f", value)} mm."
        AlertType.EXTREME_HEAT -> "Maximum temperature may reach ${Formatters.formatTemp(value, tempUnit)}."
        AlertType.HIGH_WIND -> "Wind gusts may reach ${Formatters.formatWind(value, windUnit, false)}."
        AlertType.HIGH_UV -> "UV index reaches ${value.roundToInt()} — sun protection recommended."
        AlertType.POOR_AIR_QUALITY -> "European AQI reading reached ${value.roundToInt()}."
        AlertType.FROST -> "Temperatures dipping to ${Formatters.formatTemp(value, tempUnit)}."
        AlertType.RAIN_LIKELY -> "Rain probability peaks at ${value.roundToInt()}% in the next 12 hours."
      }
    }

  fun windDirection(deg: Int): String {
    val idx = (((deg % 360) + 360) % 360 + 22.5).toInt() / 45 % 8
    val labels =
      if (isArabic) listOf("شمال", "ش.شرق", "شرق", "ج.شرق", "جنوب", "ج.غرب", "غرب", "ش.غرب")
      else listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    return labels[idx]
  }
}

fun stringsFor(language: AppLanguage): AppStrings =
  if (language == AppLanguage.AR) ArabicStrings else EnglishStrings

val EnglishStrings =
  AppStrings(
    isArabic = false,
    appTitle = "METEO DZ",
    appSubtitle = "BY CARLOS",
    navHome = "Home",
    navMap = "Map",
    navForecast = "Forecast",
    navFavorites = "Favorites",
    navSettings = "Settings",
    loadingWeather = "Fetching live weather data…",
    offlineBanner = "Offline view · Showing cached forecast",
    noInternetTitle = "Unable to load weather",
    noInternetBody = "Please check your internet connection and tap retry to fetch live Open-Meteo data.",
    retry = "Retry",
    feelsLike = "Feels like",
    highShort = "H",
    lowShort = "L",
    humidity = "Humidity",
    wind = "Wind",
    gusts = "Gusts",
    clouds = "Clouds",
    pressure = "Pressure",
    visibility = "Visibility",
    uvIndex = "UV Index",
    rainProb = "Rain Chance",
    precipitation = "Precipitation",
    sunrise = "Sunrise",
    sunset = "Sunset",
    lastUpdated = "Updated",
    hourlyTitle = "Next 24 Hours",
    dailyTitle = "Daily Forecast",
    forecast7Days = "7 Days",
    forecast16Days = "16 Days",
    temperatureChart = "Temperature Trend",
    rainChart = "Rain Probability",
    windChart = "Wind Forecast",
    airQualityTitle = "Air Quality",
    aqi = "AQI",
    pm25 = "PM2.5",
    pm10 = "PM10",
    co = "CO",
    no2 = "NO₂",
    o3 = "O₃",
    aqiUnavailable = "Air quality readings are currently unavailable for this coordinate.",
    alertsTitle = "Active Weather Notices",
    searchTitle = "Algeria Locations",
    searchPlaceholder = "Search 69 wilayas or 1,541 communes…",
    allWilayas = "All 69 Wilayas",
    newWilayasBadge = "New 59–69",
    communesCountLabel = "communes",
    gpsDetect = "Use GPS",
    gpsDetecting = "Locating…",
    gpsFailed = "Could not retrieve GPS fix. Try again outdoors.",
    gpsDenied = "Location permission denied. Search manually instead.",
    addFavorite = "Save",
    removeFavorite = "Saved",
    savedFavorites = "Saved Locations",
    favoritesEmptyTitle = "No favorite cities yet",
    favoritesEmptyBody = "Save Algerian wilayas or communes for instant switching and live overview.",
    quickAddTitle = "Popular Algerian Wilayas",
    mapTitle = "Algeria Weather Map",
    mapSubtitle = "Live temperatures across 69 wilayas",
    mapLoading = "Loading live station readings…",
    mapFilterAll = "All 69",
    mapFilterNorth = "North",
    mapFilterHighlands = "Highlands",
    mapFilterSouth = "South",
    mapFilterNew = "New 59–69",
    viewWeather = "Open Weather",
    viewCommunes = "Communes",
    settingsTitle = "Settings",
    languageLabel = "Language",
    themeLabel = "Appearance",
    themeDark = "Dark",
    themeLight = "Light",
    themeSystem = "System",
    unitsLabel = "Units",
    tempUnitLabel = "Temperature",
    windUnitLabel = "Wind Speed",
    notificationsLabel = "Notifications & Alerts",
    enableNotifications = "Weather Notifications",
    rainAlerts = "Rain Alerts",
    severeAlerts = "Severe Weather Alerts",
    sendLiveAlertNow = "Send Current Weather Alert",
    notifSent = "Live weather notification posted.",
    notifPermissionNeeded = "Notification permission is required.",
    cacheLabel = "Offline Data",
    cachedLocations = "Cached locations",
    clearCache = "Clear Cache",
    cacheCleared = "Offline weather cache cleared.",
    aboutLabel = "About",
    aboutDesc =
      "Premium live weather application for Algeria with real-time forecasts, air quality, and full administrative coverage of all 69 wilayas and 1,541 communes (Law 26-06).",
    coverageStat = "69 Wilayas · 1,541 Communes",
    attributionText = "Weather, Air Quality & Geocoding data provided by Open-Meteo.com (CC BY 4.0).",
    shareWeather = "Share Card",
    refresh = "Refresh",
    now = "Now",
    today = "Today",
    tomorrow = "Tomorrow",
    openMeteoCredit = "Data by Open-Meteo",
    wilayasWord = "wilayas",
    communesWord = "communes",
    expandForCommunes = "Browse communes",
    globalSearchResults = "Open-Meteo Geocoding Results",
    close = "Close",
    noMatches = "No matching wilaya or commune found.",
    versionLabel = "Version 1.0 · Official CARLOS4QUALITY Edition",
    newBadgeShort = "NEW",
    algeriaWeatherCenter = "Algeria Weather Center",
    majorCitiesTitle = "Major Algerian Cities",
    mapFilterSahara = "Sahara",
    regionalInsightsTitle = "Daily Regional Weather Insights",
    regionalInsightsSubtitle = "Live summaries computed from real Open-Meteo readings across 69 wilayas",
    regionalInsightsLoading = "Loading live regional readings across Algeria…",
    regionalInsightsUnavailable = "Regional summary unavailable offline. Tap retry to load live stations.",
    regionCoastalLabel = "Coastal & Tell Atlas",
    regionHighlandsSubtitle = "High Plateaus & Aurès",
    regionSouthSubtitle = "Northern Sahara & Oases",
    regionSaharaSubtitle = "Deep Sahara & Hoggar",
    avgTempLabel = "Avg",
    avgWindLabel = "Avg Wind",
    warmestLabel = "Warmest",
    coolestLabel = "Coolest",
    rainyStationsLabel = "with rain",
    stormStationsLabel = "storm",
    allStationsDry = "No rain reported right now",
    viewOnMap = "View on map",
    unavailable = "Unavailable",
    locationsWord = "saved locations",
    aqExplanationTitle = "Pollutant Guide",
    pm25Desc = "Fine inhalable particles",
    pm10Desc = "Coarse dust & particles",
    no2Desc = "Traffic & urban gas",
    o3Desc = "Ground-level ozone",
    coDesc = "Carbon monoxide",
    aqiPartialNote = "Overall AQI index unavailable; showing available pollutant readings.",
    mapErrorTitle = "Live map data unavailable",
    mapErrorBody = "Could not reach Open-Meteo for the 69 wilaya stations. Check your connection and retry.",
    mapTapHint = "Pinch to zoom · Tap any wilaya marker for details",
    stationsLabel = "stations",
    browseByRegion = "Browse by Region",
  )

val ArabicStrings =
  AppStrings(
    isArabic = true,
    appTitle = "METEO DZ",
    appSubtitle = "BY CARLOS",
    navHome = "الرئيسية",
    navMap = "الخريطة",
    navForecast = "التوقعات",
    navFavorites = "المفضلة",
    navSettings = "الإعدادات",
    loadingWeather = "جاري جلب بيانات الطقس المباشرة…",
    offlineBanner = "وضع دون اتصال · عرض آخر بيانات محفوظة",
    noInternetTitle = "تعذر تحميل بيانات الطقس",
    noInternetBody = "يرجى التحقق من اتصال الإنترنت وإعادة المحاولة لجلب بيانات Open-Meteo المباشرة.",
    retry = "إعادة المحاولة",
    feelsLike = "الإحساس الحراري",
    highShort = "ع",
    lowShort = "ص",
    humidity = "الرطوبة",
    wind = "الرياح",
    gusts = "الهبات",
    clouds = "الغيوم",
    pressure = "الضغط",
    visibility = "الرؤية",
    uvIndex = "الأشعة فوق البنفسجية",
    rainProb = "احتمال المطر",
    precipitation = "التساقطات",
    sunrise = "الشروق",
    sunset = "الغروب",
    lastUpdated = "آخر تحديث",
    hourlyTitle = "الـ 24 ساعة القادمة",
    dailyTitle = "التوقعات اليومية",
    forecast7Days = "7 أيام",
    forecast16Days = "16 يوماً",
    temperatureChart = "منحنى درجات الحرارة",
    rainChart = "احتمالية الأمطار",
    windChart = "توقعات الرياح",
    airQualityTitle = "جودة الهواء",
    aqi = "المؤشر",
    pm25 = "PM2.5",
    pm10 = "PM10",
    co = "CO",
    no2 = "NO₂",
    o3 = "O₃",
    aqiUnavailable = "بيانات جودة الهواء غير متوفرة حالياً لهذا الموقع.",
    alertsTitle = "تنبيهات الطقس النشطة",
    searchTitle = "ولايات وبلديات الجزائر",
    searchPlaceholder = "ابحث في 69 ولاية أو 1,541 بلدية…",
    allWilayas = "كل الولايات (69)",
    newWilayasBadge = "الجديدة 59–69",
    communesCountLabel = "بلدية",
    gpsDetect = "تحديد موقعي",
    gpsDetecting = "جاري التحديد…",
    gpsFailed = "تعذر الحصول على إحداثيات GPS. حاول مجدداً.",
    gpsDenied = "تم رفض إذن الموقع. يمكنك البحث يدوياً.",
    addFavorite = "حفظ",
    removeFavorite = "محفوظة",
    savedFavorites = "المدن المفضلة",
    favoritesEmptyTitle = "لا توجد مدن مفضلة بعد",
    favoritesEmptyBody = "احفظ ولاياتك أو بلدياتك المفضلة للتنقل السريع ومتابعة طقسها مباشرة.",
    quickAddTitle = "أشهر ولايات الجزائر",
    mapTitle = "خريطة طقس الجزائر",
    mapSubtitle = "درجات الحرارة المباشرة عبر 69 ولاية",
    mapLoading = "جاري تحميل درجات الحرارة المباشرة…",
    mapFilterAll = "الكل 69",
    mapFilterNorth = "الشمال",
    mapFilterHighlands = "الهضاب",
    mapFilterSouth = "الجنوب",
    mapFilterNew = "الجديدة 59–69",
    viewWeather = "عرض الطقس",
    viewCommunes = "البلديات",
    settingsTitle = "الإعدادات",
    languageLabel = "اللغة",
    themeLabel = "المظهر",
    themeDark = "داكن",
    themeLight = "فاتح",
    themeSystem = "النظام",
    unitsLabel = "الوحدات",
    tempUnitLabel = "درجة الحرارة",
    windUnitLabel = "سرعة الرياح",
    notificationsLabel = "الإشعارات والتنبيهات",
    enableNotifications = "إشعارات الطقس",
    rainAlerts = "تنبيهات الأمطار",
    severeAlerts = "تنبيهات الطقس القاسي",
    sendLiveAlertNow = "إرسال تنبيه الطقس الحالي",
    notifSent = "تم إرسال إشعار الطقس المباشر.",
    notifPermissionNeeded = "يرجى منح إذن الإشعارات أولاً.",
    cacheLabel = "البيانات دون اتصال",
    cachedLocations = "المواقع المحفوظة مؤقتاً",
    clearCache = "مسح الذاكرة المؤقتة",
    cacheCleared = "تم مسح ذاكرة الطقس المؤقتة.",
    aboutLabel = "حول التطبيق",
    aboutDesc =
      "تطبيق طقس احترافي مباشر للجزائر يضم التوقعات الحية وجودة الهواء والتقسيم الإداري الكامل لـ 69 ولاية و 1,541 بلدية (القانون 26-06).",
    coverageStat = "69 ولاية · 1,541 بلدية",
    attributionText = "بيانات الطقس وجودة الهواء والبحث الجغرافي مقدمة من Open-Meteo.com (CC BY 4.0).",
    shareWeather = "مشاركة البطاقة",
    refresh = "تحديث",
    now = "الآن",
    today = "اليوم",
    tomorrow = "غداً",
    openMeteoCredit = "البيانات من Open-Meteo",
    wilayasWord = "ولاية",
    communesWord = "بلدية",
    expandForCommunes = "عرض البلديات",
    globalSearchResults = "نتائج Open-Meteo الجغرافية",
    close = "إغلاق",
    noMatches = "لا توجد ولاية أو بلدية مطابقة للبحث.",
    versionLabel = "الإصدار 1.0 · النسخة الرسمية CARLOS4QUALITY",
    newBadgeShort = "جديدة",
    algeriaWeatherCenter = "مركز طقس الجزائر",
    majorCitiesTitle = "المدن الجزائرية الكبرى",
    mapFilterSahara = "الصحراء",
    regionalInsightsTitle = "ملخص الطقس الإقليمي اليومي",
    regionalInsightsSubtitle = "ملخصات مباشرة محسوبة من قراءات Open-Meteo الحقيقية عبر 69 ولاية",
    regionalInsightsLoading = "جاري تحميل القراءات المباشرة لمناطق الجزائر…",
    regionalInsightsUnavailable = "الملخص الإقليمي غير متاح دون اتصال. أعد المحاولة لجلب المحطات المباشرة.",
    regionCoastalLabel = "الساحل وأطلس التل",
    regionHighlandsSubtitle = "الهضاب العليا والأوراس",
    regionSouthSubtitle = "شمال الصحراء والواحات",
    regionSaharaSubtitle = "الصحراء الكبرى والهقار",
    avgTempLabel = "المتوسط",
    avgWindLabel = "متوسط الرياح",
    warmestLabel = "الأعلى حرارة",
    coolestLabel = "الأقل حرارة",
    rainyStationsLabel = "تشهد أمطاراً",
    stormStationsLabel = "عواصف",
    allStationsDry = "لا توجد أمطار مسجلة حالياً",
    viewOnMap = "عرض على الخريطة",
    unavailable = "غير متوفر",
    locationsWord = "مواقع محفوظة",
    aqExplanationTitle = "دليل الملوثات",
    pm25Desc = "جسيمات دقيقة قابلة للاستنشاق",
    pm10Desc = "غبار وجسيمات خشنة",
    no2Desc = "غازات مرورية وحضرية",
    o3Desc = "الأوزون السطحي",
    coDesc = "أول أكسيد الكربون",
    aqiPartialNote = "المؤشر العام غير متوفر؛ يتم عرض القياسات المتاحة فقط.",
    mapErrorTitle = "بيانات الخريطة المباشرة غير متاحة",
    mapErrorBody = "تعذر الاتصال بـ Open-Meteo لجلب محطات 69 ولاية. تحقق من الإنترنت وأعد المحاولة.",
    mapTapHint = "قرّب بالإصبعين · اضغط على أي ولاية للتفاصيل",
    stationsLabel = "محطة",
    browseByRegion = "تصفح حسب المنطقة",
  )

object Formatters {
  fun convertTemp(celsius: Double, unit: TemperatureUnit): Double =
    if (unit == TemperatureUnit.FAHRENHEIT) celsius * 9.0 / 5.0 + 32.0 else celsius

  fun formatTemp(celsius: Double, unit: TemperatureUnit): String =
    "${convertTemp(celsius, unit).roundToInt()}°"

  fun formatTempWithUnit(celsius: Double, unit: TemperatureUnit): String =
    if (unit == TemperatureUnit.FAHRENHEIT) "${convertTemp(celsius, unit).roundToInt()}°F"
    else "${celsius.roundToInt()}°C"

  fun formatWind(kmh: Double, unit: WindUnit, isArabic: Boolean): String {
    return when (unit) {
      WindUnit.KMH -> {
        val label = if (isArabic) "كم/س" else "km/h"
        "${kmh.roundToInt()} $label"
      }
      WindUnit.MS -> {
        val ms = kmh / 3.6
        val label = if (isArabic) "م/ث" else "m/s"
        String.format(Locale.US, "%.1f %s", ms, label)
      }
      WindUnit.MPH -> {
        val mph = kmh * 0.621371
        val label = if (isArabic) "ميل/س" else "mph"
        "${mph.roundToInt()} $label"
      }
    }
  }

  fun formatVisibility(meters: Double?, isArabic: Boolean): String {
    if (meters == null) return "—"
    val km = meters / 1000.0
    val unit = if (isArabic) "كم" else "km"
    return if (km >= 10) "${km.roundToInt()} $unit" else String.format(Locale.US, "%.1f %s", km, unit)
  }

  fun formatTime(isoDateTime: String?): String {
    if (isoDateTime.isNullOrBlank()) return "—"
    return isoDateTime.substringAfter('T', isoDateTime).take(5)
  }

  fun formatUpdatedTime(millis: Long, isArabic: Boolean): String {
    val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
    val sdf = SimpleDateFormat("HH:mm", locale)
    return sdf.format(Date(millis))
  }

  fun formatDayName(dateIso: String, index: Int, strings: AppStrings): String {
    if (index == 0) return strings.today
    if (index == 1) return strings.tomorrow
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateIso) ?: return dateIso
        val locale = if (strings.isArabic) Locale.forLanguageTag("ar") else Locale.US
        SimpleDateFormat("EEE", locale).format(date)
      }
      .getOrDefault(dateIso)
  }

  fun formatDayShortDate(dateIso: String, isArabic: Boolean): String {
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateIso) ?: return dateIso
        val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
        SimpleDateFormat("d MMM", locale).format(date)
      }
      .getOrDefault(dateIso)
  }
}
