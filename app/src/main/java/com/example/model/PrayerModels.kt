package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Normalized 24-hour prayer timings (HH:mm) for a single day in PKT.
 */
@Immutable
data class PrayerTimings(
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
)

/**
 * Immutable domain model representing one day from the fixed
 * January 2027 Multan, Pakistan prayer calendar.
 */
@Immutable
data class PrayerDay(
    val dayNumber: String,
    val dayInt: Int,
    val gregorianDate: String,
    val timings: PrayerTimings,
)

/**
 * Canonical ordered list of the five obligatory daily prayers.
 */
enum class PrayerName(val displayName: String) {
    FAJR("Fajr"),
    DHUHR("Dhuhr"),
    ASR("Asr"),
    MAGHRIB("Maghrib"),
    ISHA("Isha"),
}

fun PrayerTimings.timeFor(prayer: PrayerName): String = when (prayer) {
    PrayerName.FAJR -> fajr
    PrayerName.DHUHR -> dhuhr
    PrayerName.ASR -> asr
    PrayerName.MAGHRIB -> maghrib
    PrayerName.ISHA -> isha
}
