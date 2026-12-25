package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

class LocationProvider(private val context: Context) {
  @SuppressLint("MissingPermission")
  suspend fun getCurrentCoordinates(): Pair<Double, Double>? {
    val fused =
      runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
    if (fused != null) {
      val fresh =
        withTimeoutOrNull(8_000L) {
          suspendCancellableCoroutine<Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fused
              .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
              .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
              .addOnFailureListener { if (cont.isActive) cont.resume(null) }
          }
        }
      if (fresh != null) return fresh.latitude to fresh.longitude

      val last =
        withTimeoutOrNull(3_000L) {
          suspendCancellableCoroutine<Location?> { cont ->
            fused.lastLocation
              .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
              .addOnFailureListener { if (cont.isActive) cont.resume(null) }
          }
        }
      if (last != null) return last.latitude to last.longitude
    }

    // Fallback to Android framework LocationManager last known fix
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers =
      listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    val best =
      providers
        .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }
    return best?.let { it.latitude to it.longitude }
  }
}
