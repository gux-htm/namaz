package com.example.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit contract for the Aladhan Calendar By City HTTPS API.
 * Strictly fixed to Multan, Pakistan — January 2027.
 */
interface AladhanApiService {

    @GET("v1/calendarByCity/2027/1")
    suspend fun getJanuary2027MultanCalendar(
        @Query("city") city: String = FIXED_CITY,
        @Query("country") country: String = FIXED_COUNTRY,
    ): Response<AladhanCalendarResponse>

    companion object {
        const val BASE_URL = "https://api.aladhan.com/"
        const val FIXED_CITY = "Multan"
        const val FIXED_COUNTRY = "Pakistan"
    }
}
