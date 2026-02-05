package github.kokche.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

data class DailyForecast(
    val date: LocalDate,
    val description: String,
    val maxTemp: Double,
    val minTemp: Double,
    val icon: String,
    val humidity: Int,
    val windSpeed: Double,
    val visibility: Int,
    val pressure: Int,
    val cloudiness: Int,
    val sunrise: Instant,
    val sunset: Instant,
    val timeZone: TimeZone,
)
