package github.kokche.domain.usecase.weeklyforecast

import github.kokche.domain.model.DailyForecast
import github.kokche.domain.model.HourlyForecast
import github.kokche.domain.model.WeatherForecast
import github.kokche.domain.repository.WeatherRepository
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

internal class GetWeeklyWeatherForecastUseCaseImpl @Inject constructor(
    private val weatherRepository: WeatherRepository,
) : GetWeeklyWeatherForecastUseCase {
    override suspend operator fun invoke(cityName: String): Result<Map<DailyForecast, List<HourlyForecast>>> {
        return weatherRepository.getForecast(cityName).map { forecastData ->
            groupForecastByDate(forecastData)
        }
    }

    override suspend fun invoke(
        latitude: Double,
        longitude: Double,
    ): Result<Map<DailyForecast, List<HourlyForecast>>> {
        return weatherRepository.getForecastByCoordinates(latitude, longitude).map { forecastData ->
            groupForecastByDate(forecastData)
        }
    }

    private fun groupForecastByDate(forecastData: WeatherForecast): Map<DailyForecast, List<HourlyForecast>> =
        forecastData.items.groupBy {
            it.timeOfForecast.toLocalDateTime(forecastData.timeZone).date
        }.mapNotNull { (date, forecasts) ->
            val first = forecasts.firstOrNull() ?: return@mapNotNull null
            val minTemp = forecasts.minOf { it.tempMin }
            val maxTemp = forecasts.maxOf { it.tempMax }
            DailyForecast(
                date = date,
                description = first.mainDescription,
                minTemp = minTemp,
                maxTemp = maxTemp,
                icon = first.icon,
                humidity = first.humidity,
                windSpeed = first.windSpeed,
                visibility = first.visibility,
                pressure = first.pressure,
                cloudiness = first.cloudiness,
                sunrise = forecastData.sunrise,
                sunset = forecastData.sunset,
                timeZone = forecastData.timeZone
            ) to forecasts.map { item ->
                HourlyForecast(
                    time = item.timeOfForecast,
                    temperature = item.temp,
                    description = item.mainDescription,
                    icon = item.icon,
                    timeZone = forecastData.timeZone
                )
            }
        }.take(5).toMap()
}