package github.kokche.home.home

import github.kokche.uicomponents.components.forecast.FullForecastItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Instant

data class HomeUiState(
    val title: String = "Today",
    val city: String = "",
    val temperature: String = "--",
    val description: String = "",
    val icon: String = "",
    val humidity: String = "--",
    val windSpeed: String = "--",
    val feelsLike: String = "--",
    val forecast: ImmutableList<FullForecastItemModel> = persistentListOf(),
    val isFahrenheit: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val navEvent: HomeNavEvent? = null,
)

sealed class HomeNavEvent {
    data class NavigateToDetails(val time: Instant?, val city: String) : HomeNavEvent()
}
