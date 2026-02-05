package github.kokche.home.mappers

import github.kokche.domain.model.Weather
import github.kokche.home.home.HomeNavEvent
import github.kokche.home.home.HomeUiState
import github.kokche.uicomponents.components.forecast.FullForecastItemModel
import github.kokche.weatherdetails.mappers.TemperatureMapper
import kotlinx.collections.immutable.PersistentList
import javax.inject.Inject

class HomeUiStateMapper @Inject constructor(private val temperatureMapper: TemperatureMapper) {
    operator fun invoke(
        weatherData: Weather,
        isFahrenheit: Boolean,
        forecast: PersistentList<FullForecastItemModel>,
        isLoading: Boolean,
        error: String?,
        event: HomeNavEvent?,
    ): HomeUiState {
        return HomeUiState(
            city = weatherData.cityName,
            temperature = temperatureMapper(weatherData.temperature, isFahrenheit),
            description = weatherData.mainDescription,
            icon = weatherData.icon,
            humidity = weatherData.humidity.let { "${it}%" },
            windSpeed = weatherData.windSpeed.let { "$it m/s" },
            feelsLike = temperatureMapper(weatherData.feelsLike, isFahrenheit),
            forecast = forecast,
            isFahrenheit = isFahrenheit,
            isLoading = isLoading,
            error = error,
            navEvent = event
        )
    }
}
