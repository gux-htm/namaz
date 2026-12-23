package com.example.data

import com.example.data.remote.AladhanApiService
import com.example.data.remote.AladhanDayDto
import com.example.model.PrayerDay
import com.example.model.PrayerTimings
import com.squareup.moshi.Moshi
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

sealed class CalendarResult {
    data class Success(val days: List<PrayerDay>) : CalendarResult()
    data object Empty : CalendarResult()
    data class Error(val errorKind: CalendarErrorKind) : CalendarResult()
}

sealed class CalendarErrorKind {
    data object Timeout : CalendarErrorKind()
    data object Network : CalendarErrorKind()
    data class Http(val code: Int) : CalendarErrorKind()
    data object Parse : CalendarErrorKind()
}

/**
 * Repository responsible for fetching the fixed January 2027 Multan prayer
 * calendar once and normalizing API strings safely without mutating values.
 */
class PrayerRepository(
    private val apiService: AladhanApiService = defaultApiService(),
) {

    suspend fun fetchJanuary2027Multan(): CalendarResult = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getJanuary2027MultanCalendar()
            if (!response.isSuccessful) {
                return@withContext CalendarResult.Error(CalendarErrorKind.Http(response.code()))
            }

            val body = response.body()
                ?: return@withContext CalendarResult.Error(CalendarErrorKind.Parse)

            if (body.code != null && body.code != 200) {
                return@withContext CalendarResult.Error(CalendarErrorKind.Http(body.code))
            }

            val rawDays = body.data ?: return@withContext CalendarResult.Empty
            if (rawDays.isEmpty()) {
                return@withContext CalendarResult.Empty
            }

            val parsedDays = rawDays
                .mapNotNull(::mapDayDtoSafely)
                .sortedBy { it.dayInt }

            if (parsedDays.isEmpty()) {
                CalendarResult.Error(CalendarErrorKind.Parse)
            } else {
                CalendarResult.Success(parsedDays)
            }
        } catch (_: SocketTimeoutException) {
            CalendarResult.Error(CalendarErrorKind.Timeout)
        } catch (_: IOException) {
            CalendarResult.Error(CalendarErrorKind.Network)
        } catch (_: Exception) {
            CalendarResult.Error(CalendarErrorKind.Parse)
        }
    }

    internal fun mapDayDtoSafely(dto: AladhanDayDto): PrayerDay? {
        val rawTimings = dto.timings ?: return null
        val fajr = normalizeTimeString(rawTimings.fajr) ?: return null
        val dhuhr = normalizeTimeString(rawTimings.dhuhr) ?: return null
        val asr = normalizeTimeString(rawTimings.asr) ?: return null
        val maghrib = normalizeTimeString(rawTimings.maghrib) ?: return null
        val isha = normalizeTimeString(rawTimings.isha) ?: return null

        val greg = dto.date?.gregorian ?: return null
        val dayInt = greg.day?.trim()?.toIntOrNull()
            ?: greg.date?.split("-")?.firstOrNull()?.toIntOrNull()
            ?: return null

        if (dayInt !in 1..31) return null

        val dayNumber = String.format(Locale.US, "%02d", dayInt)
        val monthName = greg.month?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "January"
        val year = greg.year?.trim()?.takeIf { it.isNotEmpty() } ?: "2027"
        val formattedDate = "$dayNumber $monthName $year"

        return PrayerDay(
            dayNumber = dayNumber,
            dayInt = dayInt,
            gregorianDate = formattedDate,
            timings = PrayerTimings(
                fajr = fajr,
                dhuhr = dhuhr,
                asr = asr,
                maghrib = maghrib,
                isha = isha,
            ),
        )
    }

    companion object {
        private val TIME_PATTERN = Regex("""\b(\d{1,2}):(\d{2})\b""")

        /**
         * Safely extracts a canonical 24-hour HH:mm time string while stripping
         * trailing timezone or calculation annotations such as "(PKT)".
         */
        fun normalizeTimeString(raw: String?): String? {
            val value = raw?.trim().orEmpty()
            if (value.isEmpty()) return null
            val match = TIME_PATTERN.find(value) ?: return null
            val hour = match.groupValues[1].toIntOrNull() ?: return null
            val minute = match.groupValues[2].toIntOrNull() ?: return null
            if (hour !in 0..23 || minute !in 0..59) return null
            return String.format(Locale.US, "%02d:%02d", hour, minute)
        }

        private fun defaultApiService(): AladhanApiService {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder().build()

            return Retrofit.Builder()
                .baseUrl(AladhanApiService.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AladhanApiService::class.java)
        }
    }
}
