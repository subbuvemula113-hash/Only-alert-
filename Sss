package com.onlyalert.safety

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat

object LocationHelper {
    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun getCurrentLocationLink(context: Context): String {
        if (!hasLocationPermission(context)) {
            return "Location permission not granted"
        }
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var bestLoc: Location? = null
            for (provider in providers) {
                try {
                    if (lm.isProviderEnabled(provider)) {
                        val loc = lm.getLastKnownLocation(provider)
                        if (loc != null) {
                            if (bestLoc == null || loc.accuracy < bestLoc.accuracy) {
                                bestLoc = loc
                            }
                        }
                    }
                } catch (_: SecurityException) {
                } catch (_: Exception) {
                }
            }
            if (bestLoc != null) {
                "https://maps.google.com/?q=${bestLoc.latitude},${bestLoc.longitude}"
            } else {
                "Location unavailable (Turn ON GPS)"
            }
        } catch (_: Exception) {
            "Location unavailable"
        }
    }
}
