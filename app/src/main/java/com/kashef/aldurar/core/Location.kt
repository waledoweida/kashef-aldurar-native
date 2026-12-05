package com.kashef.aldurar.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object LocationHelper {
    private const val FIX_TIMEOUT_MS = 8000L

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun lastKnown(context: Context): Location? {
        if (!hasPermission(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        var best: Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
            val fix = try {
                manager.getLastKnownLocation(provider)
            } catch (e: SecurityException) {
                null
            } ?: continue
            if (best == null || fix.time > best.time) best = fix
        }
        return best
    }

    fun requestCurrent(context: Context, onResult: (Location?) -> Unit) {
        if (!hasPermission(context)) {
            onResult(null)
            return
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            onResult(null)
            return
        }
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (provider == null) {
            onResult(lastKnown(context))
            return
        }
        var done = false
        val handler = Handler(Looper.getMainLooper())
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (done) return
                done = true
                try {
                    manager.removeUpdates(this)
                } catch (e: SecurityException) {
                    // ignore
                }
                onResult(location)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        try {
            manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
        } catch (e: SecurityException) {
            onResult(null)
            return
        }
        handler.postDelayed({
            if (!done) {
                done = true
                try {
                    manager.removeUpdates(listener)
                } catch (e: SecurityException) {
                    // ignore
                }
                onResult(lastKnown(context))
            }
        }, FIX_TIMEOUT_MS)
    }

    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * 6371.0 * asin(sqrt(a))
    }

    fun nearestCity(lat: Double, lng: Double): City =
        CITIES.minByOrNull { distanceKm(it.lat, it.lng, lat, lng) } ?: CITIES.first()

    fun nearestCityDistanceKm(lat: Double, lng: Double): Double {
        val city = nearestCity(lat, lng)
        return distanceKm(city.lat, city.lng, lat, lng)
    }

    /** Device time-zone offset in hours for the current instant. */
    fun timezoneOffsetHours(): Double =
        java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0

    fun gpsCity(lat: Double, lng: Double, place: String): City {
        val name = place.ifBlank { nearestCity(lat, lng).name }
        return City("gps", name, lat, lng, timezoneOffsetHours())
    }
}
