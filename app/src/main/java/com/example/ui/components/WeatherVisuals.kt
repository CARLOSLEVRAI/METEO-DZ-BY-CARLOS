package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.WeatherAtmosphere
import com.example.data.model.WmoWeatherHelper
import com.example.ui.theme.CarlosMagenta
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalMeteoColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Displays the user's original CARLOS4QUALITY logo completely intact without distortion.
 */
@Composable
fun CarlosBrandLogo(
  size: Dp,
  modifier: Modifier = Modifier,
  showGlowRing: Boolean = true,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .then(
          if (showGlowRing) {
            Modifier.border(
              BorderStroke(
                2.dp,
                Brush.sweepGradient(listOf(ElectricCyan, CarlosMagenta, Color(0xFF2B9BFF), ElectricCyan)),
              ),
              CircleShape,
            )
          } else {
            Modifier
          }
        )
  ) {
    Image(
      painter = painterResource(id = R.drawable.carlos_logo),
      contentDescription = "CARLOS4QUALITY Official Logo",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().clip(CircleShape),
    )
  }
}

/**
 * Modern glassmorphism card respecting both dark and light mode tokens.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 24.dp,
  strong: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val extra = LocalMeteoColors.current
  val shape = RoundedCornerShape(cornerRadius)
  Surface(
    modifier = modifier,
    shape = shape,
    color = if (strong) extra.glassCardStrong else extra.glassCard,
    border = BorderStroke(1.dp, extra.glassBorder),
    shadowElevation = 0.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

/**
 * Full-bleed animated weather-reactive background changing gracefully with live condition & theme.
 */
@Composable
fun WeatherAtmosphereBackground(
  atmosphere: WeatherAtmosphere,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "atmosphere")
  val drift by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
      label = "drift",
    )
  val rainProgress by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
      label = "rain",
    )
  val pulse by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
      label = "pulse",
    )

  val gradientColors =
    if (isDarkTheme) {
      when (atmosphere) {
        WeatherAtmosphere.CLEAR_DAY ->
          listOf(Color(0xFF071B42), Color(0xFF0D2F6E), Color(0xFF091A3C), Color(0xFF050B1C))
        WeatherAtmosphere.CLEAR_NIGHT ->
          listOf(Color(0xFF030612), Color(0xFF08122B), Color(0xFF0F1B3D), Color(0xFF060A18))
        WeatherAtmosphere.HOT_SAHARA ->
          listOf(Color(0xFF28130B), Color(0xFF422111), Color(0xFF1A1B38), Color(0xFF070C1E))
        WeatherAtmosphere.PARTLY_CLOUDY_DAY ->
          listOf(Color(0xFF0B1C3A), Color(0xFF16325C), Color(0xFF0E1D38), Color(0xFF060C1C))
        WeatherAtmosphere.CLOUDY_NIGHT, WeatherAtmosphere.OVERCAST ->
          listOf(Color(0xFF0A1121), Color(0xFF18253D), Color(0xFF0F182B), Color(0xFF060B17))
        WeatherAtmosphere.FOG ->
          listOf(Color(0xFF131D2E), Color(0xFF24334A), Color(0xFF152136), Color(0xFF09101E))
        WeatherAtmosphere.RAIN ->
          listOf(Color(0xFF071122), Color(0xFF0E2342), Color(0xFF0B1830), Color(0xFF050914))
        WeatherAtmosphere.THUNDERSTORM ->
          listOf(Color(0xFF080A1C), Color(0xFF1B143D), Color(0xFF0D1430), Color(0xFF040712))
        WeatherAtmosphere.SNOW ->
          listOf(Color(0xFF0E1C36), Color(0xFF1E375D), Color(0xFF132444), Color(0xFF081020))
      }
    } else {
      when (atmosphere) {
        WeatherAtmosphere.CLEAR_DAY ->
          listOf(Color(0xFFCDE7FF), Color(0xFFE7F2FF), Color(0xFFF3F8FF))
        WeatherAtmosphere.HOT_SAHARA ->
          listOf(Color(0xFFFFE5CC), Color(0xFFF4ECDF), Color(0xFFEBF3FC))
        WeatherAtmosphere.CLEAR_NIGHT, WeatherAtmosphere.CLOUDY_NIGHT ->
          listOf(Color(0xFFD5E1F7), Color(0xFFE6EEF9), Color(0xFFF2F6FC))
        WeatherAtmosphere.RAIN, WeatherAtmosphere.THUNDERSTORM ->
          listOf(Color(0xFFCBD8EA), Color(0xFFDFEAFA), Color(0xFFEDF3FC))
        else -> listOf(Color(0xFFD7E5F6), Color(0xFFEAF2FC), Color(0xFFF5F8FD))
      }
    }

  Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(gradientColors))) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Subtle CARLOS brand ambient glow halos
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                when (atmosphere) {
                  WeatherAtmosphere.HOT_SAHARA -> Color(0x55FF8F3F)
                  WeatherAtmosphere.THUNDERSTORM -> Color(0x45D946EF)
                  WeatherAtmosphere.CLEAR_DAY -> Color(0x452998FF)
                  else -> Color(0x382998FF)
                },
                Color.Transparent,
              ),
            center = Offset(w * (0.82f - pulse * 0.05f), h * 0.14f),
            radius = w * 0.65f,
          ),
        radius = w * 0.65f,
        center = Offset(w * (0.82f - pulse * 0.05f), h * 0.14f),
      )

      if (isDarkTheme) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x28D946EF), Color.Transparent),
              center = Offset(w * 0.12f, h * 0.58f),
              radius = w * 0.55f,
            ),
          radius = w * 0.55f,
          center = Offset(w * 0.12f, h * 0.58f),
        )
      }

      when (atmosphere) {
        WeatherAtmosphere.CLEAR_NIGHT, WeatherAtmosphere.CLOUDY_NIGHT -> {
          val starCount = if (atmosphere == WeatherAtmosphere.CLEAR_NIGHT) 42 else 18
          for (i in 0 until starCount) {
            val sx = ((i * 73 % 100) / 100f) * w
            val sy = ((i * 37 % 55) / 100f) * h
            val twinkle = 0.25f + 0.65f * ((sin((pulse * 6.28f + i).toDouble()) + 1.0) / 2.0).toFloat()
            val alpha = if (isDarkTheme) twinkle else twinkle * 0.25f
            drawCircle(
              color = Color.White.copy(alpha = alpha),
              radius = (if (i % 5 == 0) 2.6f else 1.5f) * density,
              center = Offset(sx, sy),
            )
          }
        }
        WeatherAtmosphere.RAIN, WeatherAtmosphere.THUNDERSTORM -> {
          val drops = 38
          val dropColor =
            if (isDarkTheme) Color(0xFF7DD3FC).copy(alpha = 0.24f)
            else Color(0xFF2563EB).copy(alpha = 0.22f)
          for (i in 0 until drops) {
            val seedX = (i * 29 % 100) / 100f
            val speedOffset = (i % 7) * 0.14f
            val t = (rainProgress + speedOffset) % 1f
            val x = seedX * w - t * 38f * density
            val y = t * h
            drawLine(
              color = dropColor,
              start = Offset(x, y),
              end = Offset(x - 10f * density, y + 28f * density),
              strokeWidth = 1.6f * density,
              cap = StrokeCap.Round,
            )
          }
          if (atmosphere == WeatherAtmosphere.THUNDERSTORM && pulse > 0.94f && isDarkTheme) {
            drawRect(Color(0x18B5D8FF))
          }
        }
        WeatherAtmosphere.SNOW -> {
          val flakes = 32
          for (i in 0 until flakes) {
            val t = (drift * 2f + (i % 11) * 0.09f) % 1f
            val fx = (((i * 43 % 100) / 100f) * w + sin(t * 6.28f + i).toFloat() * 18f * density)
            val fy = t * h
            drawCircle(
              color = Color.White.copy(alpha = if (isDarkTheme) 0.45f else 0.7f),
              radius = (1.8f + (i % 3) * 1.1f) * density,
              center = Offset(fx, fy),
            )
          }
        }
        WeatherAtmosphere.PARTLY_CLOUDY_DAY, WeatherAtmosphere.OVERCAST, WeatherAtmosphere.FOG -> {
          val cloudAlpha = if (isDarkTheme) 0.07f else 0.35f
          for (i in 0 until 4) {
            val cx = ((drift + i * 0.28f) % 1.3f - 0.15f) * w
            val cy = h * (0.11f + i * 0.09f)
            drawRoundRect(
              color = Color.White.copy(alpha = cloudAlpha),
              topLeft = Offset(cx, cy),
              size = Size(w * 0.46f, 44f * density),
              cornerRadius = CornerRadius(22f * density, 22f * density),
            )
          }
        }
        WeatherAtmosphere.CLEAR_DAY, WeatherAtmosphere.HOT_SAHARA -> {
          val rayColor =
            if (atmosphere == WeatherAtmosphere.HOT_SAHARA) Color(0x28FBBF24) else Color(0x2238BDF8)
          drawCircle(
            brush =
              Brush.radialGradient(
                listOf(rayColor, Color.Transparent),
                center = Offset(w * 0.86f, h * 0.08f),
                radius = w * (0.45f + pulse * 0.06f),
              ),
            radius = w * (0.45f + pulse * 0.06f),
            center = Offset(w * 0.86f, h * 0.08f),
          )
        }
      }
    }
  }
}

/**
 * Custom animated Canvas weather icon matching WMO weather codes.
 */
@Composable
fun AnimatedWeatherIcon(
  weatherCode: Int,
  isDay: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
) {
  val transition = rememberInfiniteTransition(label = "weather_icon")
  val spin by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
      label = "spin",
    )
  val bob by
    transition.animateFloat(
      initialValue = -2.5f,
      targetValue = 2.5f,
      animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
      label = "bob",
    )
  val dropT by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
      label = "drop",
    )

  Canvas(modifier = modifier.size(size)) {
    val s = this.size.minDimension
    val cx = s / 2f
    val cy = s / 2f

    when {
      weatherCode == 0 || weatherCode == 1 -> {
        if (isDay) drawSun(cx, cy, s * 0.24f, spin) else drawMoonAndStars(cx, cy, s * 0.25f, bob)
      }
      weatherCode == 2 -> {
        if (isDay) {
          drawSun(cx + s * 0.14f, cy - s * 0.12f, s * 0.16f, spin)
        } else {
          drawMoonAndStars(cx + s * 0.16f, cy - s * 0.14f, s * 0.16f, 0f)
        }
        drawCloud(cx - s * 0.04f, cy + s * 0.08f + bob * (s / 84f), s * 0.62f, Color(0xFFF2F6FF))
      }
      weatherCode == 3 -> {
        drawCloud(cx + s * 0.06f, cy - s * 0.05f, s * 0.56f, Color(0xFFBACAE4))
        drawCloud(cx - s * 0.04f, cy + s * 0.08f + bob * (s / 90f), s * 0.64f, Color(0xFFE7EFFA))
      }
      weatherCode == 45 || weatherCode == 48 -> {
        drawCloud(cx, cy - s * 0.04f, s * 0.58f, Color(0xFFD5E1F2))
        val fogColor = Color(0xFFB7C9E2).copy(alpha = 0.85f)
        for (i in 0..2) {
          val offsetX = if (i % 2 == 0) bob else -bob
          val y = cy + s * (0.20f + i * 0.09f)
          drawLine(
            color = fogColor,
            start = Offset(cx - s * 0.28f + offsetX, y),
            end = Offset(cx + s * 0.28f + offsetX, y),
            strokeWidth = s * 0.05f,
            cap = StrokeCap.Round,
          )
        }
      }
      WmoWeatherHelper.isStormCode(weatherCode) -> {
        drawCloud(cx, cy - s * 0.08f + bob * 0.6f, s * 0.66f, Color(0xFF8EA4C7))
        // Lightning bolt
        val bolt =
          Path().apply {
            moveTo(cx + s * 0.04f, cy + s * 0.08f)
            lineTo(cx - s * 0.09f, cy + s * 0.26f)
            lineTo(cx + s * 0.01f, cy + s * 0.26f)
            lineTo(cx - s * 0.05f, cy + s * 0.43f)
            lineTo(cx + s * 0.12f, cy + s * 0.21f)
            lineTo(cx + s * 0.02f, cy + s * 0.21f)
            close()
          }
        drawPath(bolt, color = if (dropT > 0.35f) Color(0xFFFDE047) else Color(0xFFF59E0B))
        drawRainDrops(cx - s * 0.14f, cy + s * 0.16f, s, dropT, count = 2)
      }
      WmoWeatherHelper.isRainCode(weatherCode) -> {
        drawCloud(cx, cy - s * 0.08f + bob * 0.6f, s * 0.65f, Color(0xFFCFE0F7))
        drawRainDrops(cx, cy + s * 0.16f, s, dropT, count = 3)
      }
      else -> {
        // Snow
        drawCloud(cx, cy - s * 0.08f + bob * 0.6f, s * 0.64f, Color(0xFFE5EEFA))
        for (i in -1..1) {
          val t = (dropT + (i + 1) * 0.31f) % 1f
          drawCircle(
            color = Color.White.copy(alpha = 1f - t * 0.5f),
            radius = s * 0.042f,
            center = Offset(cx + i * s * 0.16f, cy + s * 0.14f + t * s * 0.24f),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawSun(cx: Float, cy: Float, r: Float, spin: Float) {
  rotate(degrees = spin, pivot = Offset(cx, cy)) {
    val rayColor = Color(0xFFFBBF24)
    for (i in 0 until 8) {
      val angle = Math.toRadians(i * 45.0)
      val x1 = cx + cos(angle).toFloat() * r * 1.28f
      val y1 = cy + sin(angle).toFloat() * r * 1.28f
      val x2 = cx + cos(angle).toFloat() * r * 1.62f
      val y2 = cy + sin(angle).toFloat() * r * 1.62f
      drawLine(
        color = rayColor,
        start = Offset(x1, y1),
        end = Offset(x2, y2),
        strokeWidth = r * 0.22f,
        cap = StrokeCap.Round,
      )
    }
  }
  drawCircle(
    brush =
      Brush.radialGradient(
        listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)),
        center = Offset(cx - r * 0.25f, cy - r * 0.25f),
        radius = r * 1.35f,
      ),
    radius = r,
    center = Offset(cx, cy),
  )
}

private fun DrawScope.drawMoonAndStars(cx: Float, cy: Float, r: Float, bob: Float) {
  drawCircle(
    brush =
      Brush.radialGradient(
        listOf(Color(0xFFE0F2FE), Color(0xFF93C5FD)),
        center = Offset(cx - r * 0.2f, cy - r * 0.2f),
        radius = r * 1.3f,
      ),
    radius = r,
    center = Offset(cx, cy),
  )
  drawCircle(
    color = Color(0xFF0A142D),
    radius = r * 0.85f,
    center = Offset(cx + r * 0.45f, cy - r * 0.35f),
  )
  drawCircle(
    color = Color(0xFF7DD3FC).copy(alpha = 0.9f),
    radius = r * 0.16f,
    center = Offset(cx + r * 0.9f, cy - r * 0.65f + bob * 0.5f),
  )
  drawCircle(
    color = Color(0xFFE040FB).copy(alpha = 0.75f),
    radius = r * 0.11f,
    center = Offset(cx + r * 0.6f, cy + r * 0.45f - bob * 0.4f),
  )
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, width: Float, color: Color) {
  val rBase = width * 0.22f
  drawRoundRect(
    color = color,
    topLeft = Offset(cx - width * 0.48f, cy - rBase * 0.55f),
    size = Size(width * 0.96f, rBase * 1.5f),
    cornerRadius = CornerRadius(rBase * 0.75f, rBase * 0.75f),
  )
  drawCircle(color = color, radius = rBase * 1.15f, center = Offset(cx - width * 0.12f, cy - rBase * 0.55f))
  drawCircle(color = color, radius = rBase * 0.92f, center = Offset(cx + width * 0.18f, cy - rBase * 0.32f))
}

private fun DrawScope.drawRainDrops(
  cx: Float,
  startY: Float,
  s: Float,
  dropT: Float,
  count: Int,
) {
  val spacing = s * 0.16f
  val startOffset = -((count - 1) * spacing) / 2f
  for (i in 0 until count) {
    val t = (dropT + i * 0.31f) % 1f
    val x = cx + startOffset + i * spacing
    val y = startY + t * s * 0.24f
    drawLine(
      color = Color(0xFF38BDF8).copy(alpha = 1f - t * 0.65f),
      start = Offset(x, y),
      end = Offset(x - s * 0.04f, y + s * 0.11f),
      strokeWidth = s * 0.045f,
      cap = StrokeCap.Round,
    )
  }
}
