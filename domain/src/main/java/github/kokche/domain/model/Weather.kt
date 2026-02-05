package github.kokche.domain.model

import kotlinx.datetime.TimeZone
import kotlin.time.Instant

data class Weather(
    val cityName: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val mainDescription: String,
    val description: String,
    val icon: String,
    val pressure: Int,
    val visibility: Int,
    val cloudiness: Int,
    val sunrise: Instant,
    val sunset: Instant,
    val country: String,
    val dt: Instant,
    val timeZone: TimeZone,
    val latitude: Double,
    val longitude: Double,
)
