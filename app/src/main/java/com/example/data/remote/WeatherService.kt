package com.example.data.remote

import com.example.data.CubaCatalog
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "current") val current: CurrentWeatherDto? = null,
    @Json(name = "daily") val daily: DailyWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double = 27.0,
    @Json(name = "cloud_cover") val cloudCover: Int = 20,
    @Json(name = "weather_code") val weatherCode: Int = 0
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    @Json(name = "shortwave_radiation_sum") val radiationSumMj: List<Double> = emptyList(),
    @Json(name = "cloud_cover_mean") val cloudCoverMean: List<Int> = emptyList()
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getSolarForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,cloud_cover,weather_code",
        @Query("daily") daily: String = "shortwave_radiation_sum,cloud_cover_mean",
        @Query("forecast_days") forecastDays: Int = 2,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

data class SolarWeatherInfo(
    val province: String,
    val temperatureC: Int,
    val cloudCoverPercent: Int,
    val estimatedPshToday: Double,
    val conditionLabel: String,
    val isLowSolarWarning: Boolean,
    val isFromCache: Boolean = false
) {
    fun serialize(): String = "$temperatureC|$cloudCoverPercent|$estimatedPshToday|$conditionLabel|$isLowSolarWarning"

    companion object {
        fun deserialize(province: String, raw: String): SolarWeatherInfo? {
            val parts = raw.split("|")
            if (parts.size < 5) return null
            return runCatching {
                SolarWeatherInfo(
                    province = province,
                    temperatureC = parts[0].toInt(),
                    cloudCoverPercent = parts[1].toInt(),
                    estimatedPshToday = parts[2].toDouble(),
                    conditionLabel = parts[3],
                    isLowSolarWarning = parts[4].toBoolean(),
                    isFromCache = true
                )
            }.getOrNull()
        }
    }
}

class WeatherRepository {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private val api: OpenMeteoApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoApi::class.java)

    suspend fun fetchForProvince(provinceName: String): Result<SolarWeatherInfo> = runCatching {
        val prov = CubaCatalog.provinceByName(provinceName)
        val response = api.getSolarForecast(prov.lat, prov.lon)
        val cur = response.current ?: CurrentWeatherDto()
        val mjToday = response.daily?.radiationSumMj?.firstOrNull() ?: (prov.avgPsh * 3.6)
        val pshToday = (mjToday / 3.6).coerceIn(1.2, 7.5)
        val clouds = cur.cloudCover.coerceIn(0, 100)
        val condition = when {
            cur.weatherCode in 51..99 -> "Posibles lluvias"
            clouds >= 70 -> "Muy nublado"
            clouds >= 35 -> "Parcialmente nublado"
            else -> "Soleado"
        }
        val lowSolar = pshToday < prov.avgPsh * 0.72 || clouds >= 75 || cur.weatherCode in 61..99
        SolarWeatherInfo(
            province = prov.name,
            temperatureC = cur.temperature2m.toInt(),
            cloudCoverPercent = clouds,
            estimatedPshToday = Math.round(pshToday * 10.0) / 10.0,
            conditionLabel = condition,
            isLowSolarWarning = lowSolar,
            isFromCache = false
        )
    }
}
