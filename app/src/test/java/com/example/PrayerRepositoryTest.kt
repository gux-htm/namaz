package com.example

import com.example.data.PrayerRepository
import com.example.data.remote.AladhanDateDto
import com.example.data.remote.AladhanDayDto
import com.example.data.remote.AladhanGregorianDto
import com.example.data.remote.AladhanMonthDto
import com.example.data.remote.AladhanTimingsDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PrayerRepositoryTest {

    private val repository = PrayerRepository()

    @Test
    fun normalizeTimeString_stripsTimezoneAnnotationsWithoutMutatingTime() {
        assertEquals("05:38", PrayerRepository.normalizeTimeString("05:38 (PKT)"))
        assertEquals("05:38", PrayerRepository.normalizeTimeString("5:38 (PKT)"))
        assertEquals("12:14", PrayerRepository.normalizeTimeString("12:14"))
        assertEquals("19:01", PrayerRepository.normalizeTimeString("  19:01 (UTC+5) "))
    }

    @Test
    fun normalizeTimeString_rejectsInvalidOrEmptyValues() {
        assertNull(PrayerRepository.normalizeTimeString(null))
        assertNull(PrayerRepository.normalizeTimeString(""))
        assertNull(PrayerRepository.normalizeTimeString("25:00 (PKT)"))
        assertNull(PrayerRepository.normalizeTimeString("12:60"))
        assertNull(PrayerRepository.normalizeTimeString("invalid"))
    }

    @Test
    fun mapDayDtoSafely_mapsCompleteAladhanEntry() {
        val dto = AladhanDayDto(
            timings = AladhanTimingsDto(
                fajr = "05:38 (PKT)",
                dhuhr = "12:14 (PKT)",
                asr = "15:23 (PKT)",
                maghrib = "17:39 (PKT)",
                isha = "19:01 (PKT)",
            ),
            date = AladhanDateDto(
                gregorian = AladhanGregorianDto(
                    date = "01-01-2027",
                    day = "01",
                    month = AladhanMonthDto(number = 1, name = "January"),
                    year = "2027",
                ),
            ),
        )

        val mapped = repository.mapDayDtoSafely(dto)
        assertNotNull(mapped)
        assertEquals("01", mapped?.dayNumber)
        assertEquals(1, mapped?.dayInt)
        assertEquals("01 January 2027", mapped?.gregorianDate)
        assertEquals("05:38", mapped?.timings?.fajr)
        assertEquals("12:14", mapped?.timings?.dhuhr)
        assertEquals("15:23", mapped?.timings?.asr)
        assertEquals("17:39", mapped?.timings?.maghrib)
        assertEquals("19:01", mapped?.timings?.isha)
    }

    @Test
    fun mapDayDtoSafely_returnsNullWhenPrayerMissing() {
        val incomplete = AladhanDayDto(
            timings = AladhanTimingsDto(
                fajr = "05:38 (PKT)",
                dhuhr = null,
                asr = "15:23 (PKT)",
                maghrib = "17:39 (PKT)",
                isha = "19:01 (PKT)",
            ),
            date = AladhanDateDto(
                gregorian = AladhanGregorianDto(
                    date = "01-01-2027",
                    day = "01",
                    month = AladhanMonthDto(number = 1, name = "January"),
                    year = "2027",
                ),
            ),
        )

        assertNull(repository.mapDayDtoSafely(incomplete))
    }
}
