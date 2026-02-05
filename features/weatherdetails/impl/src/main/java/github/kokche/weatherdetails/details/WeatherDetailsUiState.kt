package github.kokche.weatherdetails.details

import github.kokche.uicomponents.components.forecast.FullForecastItemModel
import github.kokche.uicomponents.components.forecast.ShortForecastItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Instant

data class WeatherDetailsUiState(
    val title: String = "",
    val city: String = "",
    val temperature: String = "",
    val description: String = "",
    val icon: String = "",
    val humidity: String = "",
    val wind: String = "",
    val feelsLike: String = "",
    val visibility: String = "",
    val pressure: String = "",
    val cloudiness: String = "",
    val sunrise: String = "",
    val sunset: String = "",
    val hourlyData: ImmutableList<ShortForecastItemModel> = persistentListOf(),
    val dailyForecast: ImmutableList<FullForecastItemModel> = persistentListOf(),
    val isFahrenheit: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
)