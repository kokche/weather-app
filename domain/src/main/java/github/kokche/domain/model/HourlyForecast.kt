package github.kokche.domain.model

import kotlinx.datetime.TimeZone
import kotlin.time.Instant


data class HourlyForecast(
    val time: Instant,
    val temperature: Double,
    val description: String,
    val icon: String,
    val timeZone: TimeZone
)