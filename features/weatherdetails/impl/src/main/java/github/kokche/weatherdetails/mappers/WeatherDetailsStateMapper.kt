package github.kokche.weatherdetails.mappers

import github.kokche.commonutils.util.HH_MM_A_PATTERN
import github.kokche.commonutils.util.absoluteFormatDate
import github.kokche.domain.model.DailyForecast
import github.kokche.domain.model.HourlyForecast
import github.kokche.domain.model.Weather
import github.kokche.uicomponents.components.forecast.FullForecastItemModel
import github.kokche.uicomponents.components.forecast.ShortForecastItemModel
import github.kokche.weatherdetails.details.WeatherDetailsUiState
import kotlinx.collections.immutable.PersistentList
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.collections.firstOrNull
import kotlin.time.Instant

class WeatherDetailsStateMapper @Inject constructor(
    private val temperatureMapper: TemperatureMapper,
) {
    operator fun invoke(
        isFahrenheit: Boolean,
        selectedDate: Instant?,
        weaklyForecastItems: Map<DailyForecast, List<HourlyForecast>>,
        currentWeather: Weather,
        isLoading: Boolean,
        error: String?,
        title: String,
        dailyForecast: PersistentList<FullForecastItemModel>,
        hourlyForecast: PersistentList<ShortForecastItemModel>,
    ): WeatherDetailsUiState {
        val forecastForSelectedDay = selectedDate?.let { date ->
            weaklyForecastItems.entries.firstOrNull { entry -> entry.key.date == date.toLocalDateTime(currentWeather.timeZone).date }
        }?.key
        val mainDescription = weaklyForecastItems[forecastForSelectedDay]?.firstOrNull()
            ?.description ?: currentWeather.mainDescription
        val (temperature, feelsLike) = getTemperature(selectedDate, weaklyForecastItems, currentWeather)
        return WeatherDetailsUiState(
            isFahrenheit = isFahrenheit,
            isLoading = isLoading,
            error = error,
            title = title,
            city = currentWeather.cityName,
            description = mainDescription,
            icon = currentWeather.icon,
            humidity = "${forecastForSelectedDay?.humidity ?: currentWeather.humidity}%",
            wind = "${forecastForSelectedDay?.windSpeed ?: currentWeather.windSpeed.toInt()} m/s",
            visibility = "${(forecastForSelectedDay?.visibility ?: currentWeather.visibility) / 1000} km",
            pressure = "${forecastForSelectedDay?.pressure ?: currentWeather.pressure} hPa",
            cloudiness = "${forecastForSelectedDay?.cloudiness ?: currentWeather.cloudiness}%",
            sunrise = currentWeather.sunrise.absoluteFormatDate(HH_MM_A_PATTERN),
            sunset = currentWeather.sunset.absoluteFormatDate(HH_MM_A_PATTERN),
            temperature = temperatureMapper(temperature, isFahrenheit),
            feelsLike = temperatureMapper(feelsLike, isFahrenheit),
            dailyForecast = dailyForecast,
            hourlyData = hourlyForecast
        )
    }

    private fun getTemperature(
        selectedDate: Instant?,
        weaklyForecastItems: Map<DailyForecast, List<HourlyForecast>>,
        currentWeather: Weather,
    ): Pair<Double, Double> {
        val forecastForSelectedDay = selectedDate?.let { date ->
            weaklyForecastItems.entries.firstOrNull { entry -> entry.key.date == date.toLocalDateTime(currentWeather.timeZone).date }
        }
        val tempInCelsius =
            forecastForSelectedDay?.value?.first()?.temperature ?: currentWeather.temperature
        val feelsLikeInCelsius =
            forecastForSelectedDay?.value?.first()?.temperature ?: currentWeather.feelsLike
        return Pair(tempInCelsius, feelsLikeInCelsius)
    }


}
