package github.kokche.domain.model

import kotlinx.datetime.TimeZone
import kotlin.time.Instant

data class WeatherForecast(
    val items: List<WeatherForecastItem>,
    val city: String,
    val country: String,
    val sunrise: Instant,
    val sunset: Instant,
    val timeZone: TimeZone,
)

data class WeatherForecastItem(
    val temp: Double,
    val tempMin: Double,
    val tempMax: Double,
    val mainDescription: String,
    val description: String,
    val icon: String,
    val timeOfForecast: Instant,
    val humidity: Int,
    val windSpeed: Double,
    val visibility: Int,
    val pressure: Int,
    val cloudiness: Int,
)
