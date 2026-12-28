# METEO DZ BY CARLOS

An Algeria-first native Android weather application built with **Kotlin**, **Jetpack Compose**, and **Material 3**, covering all **69 official Algerian wilayas** and **1,541 communes** with live Open-Meteo forecasts, air quality, regional summaries, and full Arabic (RTL) / English (LTR) support.

- **Package Name:** `com.aistudio.meteodz.crlsqz`
- **Current Version:** `1.1` (`versionCode = 2`)
- **Developer:** CARLOS4QUALITY

## Key Features

- **Algeria Weather Center** — Searchable directory of all **69 official wilayas** (Law 26-06, including new wilayas **59–69**) and **1,541 communes**, organized across **North**, **Highlands**, **South**, and **Sahara** with quick-access major cities (Algiers, Oran, Constantine, Annaba, Béjaïa, Tlemcen, Sétif, Batna, Ghardaïa, Tamanrasset, Adrar, and more).
- **Daily Regional Weather Insights** — Live factual summaries for North/Coastal, Highlands, South, and Sahara regions computed directly from Open-Meteo station readings across the 69 wilayas.
- **Local Weather Experience** — Current temperature, feels-like, daily high/low, humidity, cloud cover, pressure, visibility, UV index, wind speed/direction/gusts, rain probability, sunrise/sunset arc, 24-hour timeline, and 7-day / 16-day forecasts with charts. Unavailable metrics are clearly labeled instead of fabricated.
- **Interactive Algeria Weather Map** — Accurate geographic outline with pinch-to-zoom/pan, region filters (**All 69, North, Highlands, South, Sahara, New 59–69**), live temperature-coded markers, decluttered temperature pills, and offline retry state.
- **Air Quality** — AQI, PM2.5, PM10, NO₂, O₃, and CO with localized pollutant explanations and graceful partial-data display.
- **Arabic & English** — Complete bilingual interface with automatic **RTL (Arabic)** / **LTR (English)** layouts and saved preferences.
- **Favorites, GPS, Notifications & Caching** — Save favorite locations for instant switching, GPS detection matched to the nearest Algerian commune, Room caching + shared 15-minute batch caching, weather/rain/severe alerts, and shareable weather cards.

## Automated Signed Release Builds (GitHub Actions)

Production release APKs are compiled and verified by `.github/workflows/android-release.yml` on pushes to `main`/`master`, version tags (`v*`), or manual dispatch.

**No keystores, passwords, or private keys are ever committed to this repository.**

### Required Repository Secrets

Configure all four secrets in **GitHub → Repository Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Description |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded private release `.jks` keystore (`base64 -w 0 release.jks`) |
| `ANDROID_KEYSTORE_PASSWORD` | Password for the keystore |
| `ANDROID_KEY_ALIAS` | Key alias inside the keystore |
| `ANDROID_KEY_PASSWORD` | Password for the private key |

If any secret is missing, the workflow **stops immediately** and prints setup instructions in the Actions summary instead of producing an unsigned or debug-signed APK.

To generate or encode your keystore safely outside this repository:
- **Windows (PowerShell):** `powershell -ExecutionPolicy Bypass -File .\scripts\prepare-signing-secrets.ps1`
- **macOS / Linux:** `bash ./scripts/prepare-signing-secrets.sh`

When all secrets are configured, the workflow:
1. Decodes and validates the keystore strictly in temporary runner storage (`$RUNNER_TEMP`), deleting it in an `always()` cleanup step.
2. Compiles `:app:assembleRelease` using the Gradle wrapper.
3. Verifies the APK signature with `apksigner` (rejecting any debug certificate), confirms `applicationId = com.aistudio.meteodz.crlsqz`, verifies `application-debuggable` is absent, and records SHA-256 fingerprints in the job summary.
4. Uploads `MeteoDZ-by-Carlos-release-signed-apk` as a downloadable artifact (and publishes a GitHub Release on `v*` tags).

## Build Locally

1. Open the project in **Android Studio** with **JDK 21** and the **Android SDK**.
2. Sync Gradle and build a debug preview or configure your local release signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) before running `./gradlew :app:assembleRelease`.

## Data Attribution

- Weather, Air Quality, and Geocoding data provided by **[Open-Meteo.com](https://open-meteo.com/)** (CC BY 4.0).
- Administrative divisions cover Algeria's official **69 wilayas & 1,541 communes**.
