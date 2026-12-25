package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.SelectedLocation
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherBundle
import com.example.data.model.WindUnit
import com.example.ui.strings.AppStrings
import com.example.ui.strings.Formatters
import java.io.File
import java.io.FileOutputStream

object WeatherShareCardHelper {
  fun shareWeatherCard(
    context: Context,
    location: SelectedLocation,
    bundle: WeatherBundle,
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    isArabic: Boolean,
    strings: AppStrings,
  ) {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Deep navy electric blue gradient inspired by CARLOS4QUALITY brand
    val bgPaint =
      Paint().apply {
        shader =
          LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            intArrayOf(
              Color.parseColor("#050A18"),
              Color.parseColor("#0D1B3E"),
              Color.parseColor("#132A60"),
              Color.parseColor("#090E23"),
            ),
            floatArrayOf(0f, 0.38f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Glow accents
    val glowBlue =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          android.graphics.RadialGradient(
            width * 0.8f,
            height * 0.18f,
            480f,
            Color.argb(90, 41, 152, 255),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawCircle(width * 0.8f, height * 0.18f, 480f, glowBlue)

    val glowMagenta =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          android.graphics.RadialGradient(
            width * 0.2f,
            height * 0.82f,
            420f,
            Color.argb(65, 217, 70, 239),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawCircle(width * 0.2f, height * 0.82f, 420f, glowMagenta)

    // Outer glass card frame
    val cardRect = RectF(64f, 64f, width - 64f, height - 64f)
    val cardBg =
      Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 15, 28, 58) }
    val cardBorder =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(95, 110, 185, 255)
      }
    canvas.drawRoundRect(cardRect, 56f, 56f, cardBg)
    canvas.drawRoundRect(cardRect, 56f, 56f, cardBorder)

    // Circular original CARLOS4QUALITY logo (intact, uncropped aspect)
    val logoSize = 148
    val logoLeft = 112f
    val logoTop = 116f
    val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.carlos_logo)
    if (rawLogo != null) {
      val scaled = Bitmap.createScaledBitmap(rawLogo, logoSize, logoSize, true)
      canvas.save()
      val clipPath =
        Path().apply {
          addCircle(
            logoLeft + logoSize / 2f,
            logoTop + logoSize / 2f,
            logoSize / 2f,
            Path.Direction.CW,
          )
        }
      canvas.clipPath(clipPath)
      canvas.drawBitmap(scaled, logoLeft, logoTop, null)
      canvas.restore()
      val ringPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 4f
          color = Color.parseColor("#38BDF8")
        }
      canvas.drawCircle(
        logoLeft + logoSize / 2f,
        logoTop + logoSize / 2f,
        logoSize / 2f + 2f,
        ringPaint,
      )
    }

    // Header brand text
    val brandTitlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val brandSubPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        textSize = 26f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        letterSpacing = 0.14f
      }
    canvas.drawText("METEO DZ", logoLeft + logoSize + 34f, logoTop + 68f, brandTitlePaint)
    canvas.drawText("BY CARLOS", logoLeft + logoSize + 34f, logoTop + 112f, brandSubPaint)

    // City & wilaya
    val cityPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 68f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    val wilayaPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A5C4F7")
        textSize = 34f
        textAlign = Paint.Align.CENTER
      }
    val cx = width / 2f
    canvas.drawText(location.displayName(isArabic), cx, 420f, cityPaint)
    canvas.drawText(location.displayWilaya(isArabic), cx, 476f, wilayaPaint)

    // Hero temperature
    val curr = bundle.current
    val tempStr = Formatters.formatTemp(curr.temperatureC, tempUnit)
    val tempPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 210f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(tempStr, cx, 710f, tempPaint)

    val condPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        textSize = 46f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(strings.weatherDescription(curr.weatherCode), cx, 785f, condPaint)

    val hlPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D6E4FF")
        textSize = 36f
        textAlign = Paint.Align.CENTER
      }
    val hlText =
      "H ${Formatters.formatTemp(curr.tempMaxC, tempUnit)}  ·  L ${Formatters.formatTemp(curr.tempMinC, tempUnit)}"
    canvas.drawText(hlText, cx, 848f, hlPaint)

    // Metrics strip
    val metricsY = 940f
    val metricBox = RectF(112f, metricsY, width - 112f, metricsY + 210f)
    val metricBg =
      Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 22, 42, 86) }
    canvas.drawRoundRect(metricBox, 36f, 36f, metricBg)
    canvas.drawRoundRect(metricBox, 36f, 36f, cardBorder)

    val labelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93B4E6")
        textSize = 26f
        textAlign = Paint.Align.CENTER
      }
    val valuePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 40f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }

    val col1 = 270f
    val col2 = width / 2f
    val col3 = width - 270f
    canvas.drawText(strings.humidity, col1, metricsY + 78f, labelPaint)
    canvas.drawText("${curr.humidityPercent}%", col1, metricsY + 140f, valuePaint)
    canvas.drawText(strings.wind, col2, metricsY + 78f, labelPaint)
    canvas.drawText(
      Formatters.formatWind(curr.windSpeedKmh, windUnit, isArabic),
      col2,
      metricsY + 140f,
      valuePaint,
    )
    val thirdLabel = if (bundle.airQuality?.primaryAqi != null) strings.aqi else strings.rainProb
    val thirdVal =
      bundle.airQuality?.primaryAqi?.toString() ?: "${curr.rainProbabilityPercent}%"
    canvas.drawText(thirdLabel, col3, metricsY + 78f, labelPaint)
    canvas.drawText(thirdVal, col3, metricsY + 140f, valuePaint)

    // Attribution footer
    val footPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8BAAD9")
        textSize = 26f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(
      "METEO DZ BY CARLOS · Data by Open-Meteo",
      cx,
      height - 110f,
      footPaint,
    )

    val outDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
    val outFile = File(outDir, "meteo_dz_card.png")
    FileOutputStream(outFile).use { stream ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
    }

    val uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val shareText =
      "${location.displayName(isArabic)} (${location.displayWilaya(isArabic)}): $tempStr, ${strings.weatherDescription(curr.weatherCode)} — METEO DZ BY CARLOS"
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, shareText)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, strings.shareWeather))
  }
}
