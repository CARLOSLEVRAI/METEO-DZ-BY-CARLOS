# METEO DZ BY CARLOS

A modern native Android weather application built with **Kotlin**, **Jetpack Compose**, and **Material 3** — branded with the official **CARLOS4QUALITY** logo and featuring complete coverage of Algeria's updated administrative division.

## Download APK

Prebuilt debug APKs are automatically built by GitHub Actions on every push:
- Open the **Releases** section of this repository (or **Actions → Build Android APK → Artifacts**) and download `app-debug.apk`.
- Enable *Install from unknown sources* on your Android device if prompted.

## Features

- **Full Algeria Coverage (Law 26-06)** — All **69 official wilayas** (including the 11 new wilayas numbered **59–69**) and **1,541 communes** with verified coordinates and bilingual Arabic / English-French names.
- **Live Weather Data** — Powered by [Open-Meteo](https://open-meteo.com/) with no API key required:
  - Current temperature, feels-like, daily high/low, humidity, cloud cover, pressure, visibility, UV index, wind speed/direction/gusts, rain probability, and sunrise/sunset gauge.
  - **24-hour** hourly timeline and **7-day / 16-day** daily forecasts with temperature, rain probability, and wind charts.
  - **Air Quality** readings: AQI, PM2.5, PM10, CO, NO₂, and O₃ with health guidance.
- **Interactive Algeria Weather Map** — Real geographic outline with zoom/pan, region filters (All 69, North, Highlands, South, New 59–69), live temperature-coded wilaya markers, and quick commune browsing.
- **Full Bilingual Support** — Instant switching between **English (LTR)** and **Arabic (RTL)** with remembered preferences.
- **Favorites & GPS Detection** — Automatic GPS location matched to the nearest Algerian commune, plus saved favorites with live weather previews.
- **Offline Caching & Alerts** — Recent forecasts cached locally with Room for offline viewing, plus weather, rain, and severe condition notifications and shareable branded weather card images.
- **Dynamic Design** — Weather-reactive animated backgrounds, custom animated weather icons, glassmorphism cards, and Dark / Light / System themes.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Architecture:** MVVM with Repository Pattern
- **Networking:** Retrofit, OkHttp, Moshi
- **Local Storage:** Room (favorites & offline weather cache), DataStore Preferences (settings)
- **Location:** Google Play Services FusedLocationProviderClient
- **CI/CD:** GitHub Actions (`.github/workflows/build-apk.yml`)

## Build Locally

1. Clone the repository and open it in **Android Studio**.
2. Make sure JDK 21 and the Android SDK are configured.
3. Wait for Gradle sync, then run on a device/emulator or select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## API & Data Attribution

- Weather, Air Quality, and Geocoding data provided by **[Open-Meteo.com](https://open-meteo.com/)** (CC BY 4.0).
- Administrative structure reflects Algeria's official **69 wilayas & 1,541 communes**.

---

**METEO DZ BY CARLOS** · Official **CARLOS4QUALITY** Edition
