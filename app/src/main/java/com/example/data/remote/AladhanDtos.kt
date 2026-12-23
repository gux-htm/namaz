package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AladhanCalendarResponse(
    @Json(name = "code") val code: Int? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "data") val data: List<AladhanDayDto>? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanDayDto(
    @Json(name = "timings") val timings: AladhanTimingsDto? = null,
    @Json(name = "date") val date: AladhanDateDto? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanTimingsDto(
    @Json(name = "Fajr") val fajr: String? = null,
    @Json(name = "Dhuhr") val dhuhr: String? = null,
    @Json(name = "Asr") val asr: String? = null,
    @Json(name = "Maghrib") val maghrib: String? = null,
    @Json(name = "Isha") val isha: String? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanDateDto(
    @Json(name = "gregorian") val gregorian: AladhanGregorianDto? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanGregorianDto(
    @Json(name = "date") val date: String? = null,
    @Json(name = "day") val day: String? = null,
    @Json(name = "month") val month: AladhanMonthDto? = null,
    @Json(name = "year") val year: String? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanMonthDto(
    @Json(name = "number") val number: Int? = null,
    @Json(name = "en") val name: String? = null,
)
