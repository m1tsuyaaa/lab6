package com.example.unscramble.data

import android.util.Log
import java.io.Closeable
import java.util.Timer
import java.util.TimerTask
import kotlin.math.abs
import kotlin.math.sin

/**
 * Эмуляция callback-API геолокации (аналог LocationCallback из play-services-location).
 * Источник не знает о Flow и Compose: он просто вызывает callback раз в 2 секунды.
 */
class LocationDataSource {

    fun start(sourceName: String, onLocation: (Location) -> Unit): Closeable {
        val timer = Timer("location-$sourceName", true)
        timer.scheduleAtFixedRate(
            object : TimerTask() {
                private var tick = 0L

                override fun run() {
                    tick++
                    val latitude = 55.751244 + sin(tick / 5.0) * 0.002 + tick * 0.00001
                    val longitude = 37.618423 + abs(sin(tick / 7.0)) * 0.002
                    val location = Location(latitude, longitude, tick)
                    Log.d(
                        TAG,
                        "Location callback triggered source=$sourceName tick=$tick " +
                            "lat=${"%.5f".format(latitude)} lng=${"%.5f".format(longitude)}"
                    )
                    onLocation(location)
                }
            },
            0L,
            INTERVAL_MS
        )
        Log.d(TAG, "Location source=$sourceName started")
        return Closeable {
            timer.cancel()
            Log.d(TAG, "Location source=$sourceName stopped")
        }
    }

    companion object {
        private const val TAG = "LocationSource"
        private const val INTERVAL_MS = 2_000L
    }
}
