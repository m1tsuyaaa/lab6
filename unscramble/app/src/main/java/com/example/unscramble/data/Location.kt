package com.example.unscramble.data

/** Координата, которую эмулирует источник геолокации. */
data class Location(
    val latitude: Double,
    val longitude: Double,
    val tick: Long
)
