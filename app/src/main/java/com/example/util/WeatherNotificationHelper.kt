package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object WeatherNotificationHelper {
  private const val CHANNEL_ID_WEATHER = "meteo_dz_weather_alerts"
  private const val NOTIF_ID_LIVE = 4101
  private const val NOTIF_ID_ALERT = 4102

  fun ensureChannel(context: Context, isArabic: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val name = if (isArabic) "تنبيهات الطقس" else "Weather Alerts"
      val desc =
        if (isArabic) "تنبيهات الأمطار والظروف الجوية القاسية من METEO DZ BY CARLOS"
        else "Rain and severe weather alerts from METEO DZ BY CARLOS"
      val channel =
        NotificationChannel(CHANNEL_ID_WEATHER, name, NotificationManager.IMPORTANCE_DEFAULT).apply {
          description = desc
        }
      val nm = context.getSystemService(NotificationManager::class.java)
      nm?.createNotificationChannel(channel)
    }
  }

  fun hasPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun postNotification(
    context: Context,
    title: String,
    body: String,
    isArabic: Boolean,
    isSevere: Boolean = false,
  ): Boolean {
    if (!hasPermission(context)) return false
    ensureChannel(context, isArabic)
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pi =
      PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val builder =
      NotificationCompat.Builder(context, CHANNEL_ID_WEATHER)
        .setSmallIcon(R.mipmap.ic_launcher_round)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(
          if (isSevere) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
        )
        .setContentIntent(pi)
        .setAutoCancel(true)
    return runCatching {
        NotificationManagerCompat.from(context)
          .notify(if (isSevere) NOTIF_ID_ALERT else NOTIF_ID_LIVE, builder.build())
        true
      }
      .getOrDefault(false)
  }
}
