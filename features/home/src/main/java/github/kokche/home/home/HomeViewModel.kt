package github.kokche.home.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import github.kokche.domain.model.DailyForecast
import github.kokche.domain.model.Weather
import github.kokche.domain.repository.WeatherRepository
import github.kokche.domain.usecase.weeklyforecast.GetWeeklyWeatherForecastUseCase
import github.kokche.home.mappers.HomeUiStateMapper
import github.kokche.weatherdetails.mappers.DailyForecastToFullForecastItemModelMapper
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Instant

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val getWeeklyWeatherForecastUseCase: GetWeeklyWeatherForecastUseCase,
    private val dailyForecastToForecastItemMapper: DailyForecastToFullForecastItemModelMapper,
    private val homeUiStateMapper: HomeUiStateMapper,
) : ViewModel() {

    private val isLoadingFlow = MutableStateFlow(false)
    private val errorFlow = MutableStateFlow<String?>(null)
    private val isFahrenheitFlow = MutableStateFlow(false)
    private val currentWeatherFlow = MutableStateFlow<Weather?>(null)
    private val dailyForecastItemsFlow = MutableStateFlow<List<DailyForecast>>(emptyList())
    private val forecastUiFlow = combine(isFahrenheitFlow, dailyForecastItemsFlow) { isFahrenheit, forecast ->
        forecast.map { item -> dailyForecastToForecastItemMapper(item, isFahrenheit) }.toPersistentList()
    }
    private val eventFlow = MutableStateFlow<HomeNavEvent?>(null)

    val uiState: StateFlow<HomeUiState> = github.kokche.commonutils.util.combine(
        isLoadingFlow,
        isFahrenheitFlow,
        errorFlow,
        currentWeatherFlow.filterNotNull(),
        forecastUiFlow,
        eventFlow,
    ) { isLoading, isFahrenheit, error, weatherData, forecast, event ->
        homeUiStateMapper(weatherData, isFahrenheit, forecast, isLoading, error, event)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())


    fun onToggleTemperatureUnitClick() {
        isFahrenheitFlow.value = !isFahrenheitFlow.value
    }

    fun updateLocation(
        latitude: Double,
        longitude: Double,
    ) {
        viewModelScope.launch {
            isLoadingFlow.value = true
            runCatching {
                val currentWeather = async {
                    weatherRepository.getCurrentWeatherByCoordinates(latitude, longitude)
                        .onFailure { errorFlow.value = it.message ?: "An unknown error occurred" }
                        .getOrNull()
                }
                val dailyForecastItems = async {
                    getWeeklyWeatherForecastUseCase(latitude, longitude)
                        .onFailure { errorFlow.value = it.message ?: "An unknown error occurred" }
                        .getOrDefault(emptyMap()).keys.toList()
                }
                currentWeatherFlow.value = currentWeather.await()
                dailyForecastItemsFlow.value = dailyForecastItems.await()
            }.onFailure {
                errorFlow.value = it.message ?: "An unknown error occurred"
            }
            isLoadingFlow.value = false
        }
    }

    fun onWeatherClick(isoTimestamp: String?) {
        eventFlow.value = HomeNavEvent.NavigateToDetails(isoTimestamp?.let { Instant.parse(it) }, uiState.value.city)
    }

    fun onEventConsumed() {
        eventFlow.value = null
    }

    fun onErrorHandled() {
        errorFlow.value = null
    }

}
