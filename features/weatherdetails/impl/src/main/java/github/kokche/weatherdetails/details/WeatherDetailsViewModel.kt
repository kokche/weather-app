package github.kokche.weatherdetails.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import github.kokche.commonutils.util.getRelativeDateFromNow
import github.kokche.domain.model.DailyForecast
import github.kokche.domain.model.HourlyForecast
import github.kokche.domain.model.Weather
import github.kokche.domain.repository.WeatherRepository
import github.kokche.domain.usecase.weeklyforecast.GetWeeklyWeatherForecastUseCase
import github.kokche.navigation.Routes
import github.kokche.navigation.navType.InstantNavType
import github.kokche.weatherdetails.mappers.DailyForecastToFullForecastItemModelMapper
import github.kokche.weatherdetails.mappers.HourlyForecastToShortForecastItemMapper
import github.kokche.weatherdetails.mappers.WeatherDetailsStateMapper
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.time.Instant

@HiltViewModel
class WeatherDetailsViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val savedStateHandle: SavedStateHandle,
    private val getWeeklyWeatherForecastUseCase: GetWeeklyWeatherForecastUseCase,
    private val dailyForecastToFullForecastItemModelMapper: DailyForecastToFullForecastItemModelMapper,
    private val hourlyForecastToShortForecastItemMapper: HourlyForecastToShortForecastItemMapper,
    private val mapWeatherDetailsState: WeatherDetailsStateMapper,
) : ViewModel() {

    private val args = savedStateHandle.toRoute<Routes.Details>(typeMap = mapOf(InstantNavType))
    private val isLoadingFlow = MutableStateFlow(false)
    private val errorFlow = MutableStateFlow<String?>(null)
    private val isFahrenheitFlow = MutableStateFlow(false)
    private val currentWeatherFlow = MutableStateFlow<Weather?>(null)
    private val weaklyForecastItemsFlow = MutableStateFlow<Map<DailyForecast, List<HourlyForecast>>>(emptyMap())
    private val dailyForecastFlow = combine(isFahrenheitFlow, weaklyForecastItemsFlow) { isFahrenheit, forecast ->
        forecast.map { item -> dailyForecastToFullForecastItemModelMapper(item.key, isFahrenheit) }.toPersistentList()
    }
    private val selectedDateFlow = MutableStateFlow(args.date)
    private val hourlyForecastFlow = combine(
        isFahrenheitFlow,
        weaklyForecastItemsFlow,
        selectedDateFlow,
        currentWeatherFlow.filterNotNull()
    ) { isFahrenheit, forecast, selectedDate, currentWeather ->
        val values = forecast.entries.firstOrNull { entry ->
            entry.key.date == selectedDate?.toLocalDateTime(currentWeather.timeZone)?.date
        }?.value ?: forecast.entries.firstOrNull()?.value ?: emptyList()
        values.map { hourlyForecastToShortForecastItemMapper(it, isFahrenheit) }.toPersistentList()
    }

    private val titleFlow = combine(currentWeatherFlow.filterNotNull(), selectedDateFlow) { currentWeather, date ->
        date?.toLocalDateTime(currentWeather.timeZone)?.date?.getRelativeDateFromNow() ?: "Today"
    }

    val uiState: StateFlow<WeatherDetailsUiState> = github.kokche.commonutils.util.combine(
        isFahrenheitFlow,
        isLoadingFlow,
        errorFlow,
        currentWeatherFlow.filterNotNull(),
        titleFlow,
        weaklyForecastItemsFlow,
        dailyForecastFlow,
        hourlyForecastFlow,
        selectedDateFlow,
    ) { isFahrenheit, isLoading, error, currentWeather, title, weaklyForecastItems, dailyForecast, hourlyForecast, selectedDate ->
        mapWeatherDetailsState(
            selectedDate = selectedDate,
            weaklyForecastItems = weaklyForecastItems,
            currentWeather = currentWeather,
            isFahrenheit = isFahrenheit,
            isLoading = isLoading,
            error = error,
            title = title,
            dailyForecast = dailyForecast,
            hourlyForecast = hourlyForecast
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), WeatherDetailsUiState())

    init {
        loadWeather(args.city)
    }

    private fun loadWeather(city: String) {
        viewModelScope.launch {
            isLoadingFlow.value = true
            val weaklyForecastItems = async { fetchWeeklyForecast(city) }
            val currentWeather = async { fetchCurrentWeather(city) }
            weaklyForecastItemsFlow.value = weaklyForecastItems.await()
            currentWeatherFlow.value = currentWeather.await()
            isLoadingFlow.value = false
        }
    }

    private suspend fun fetchWeeklyForecast(city: String): Map<DailyForecast, List<HourlyForecast>> {
        return getWeeklyWeatherForecastUseCase(city).onFailure {
            errorFlow.value = it.message
        }.getOrDefault(emptyMap())
    }

    private suspend fun fetchCurrentWeather(city: String): Weather? {
        return weatherRepository.getCurrentWeather(city).onFailure {
            errorFlow.value = it.message
        }.getOrNull()
    }

    fun toggleTemperatureUnit() {
        isFahrenheitFlow.value = !isFahrenheitFlow.value
    }

    fun onDayClick(isoTimestamp: String) {
        selectedDateFlow.value = Instant.parse(isoTimestamp)
    }

    fun onErrorHandled() {
        errorFlow.value = null
    }
}