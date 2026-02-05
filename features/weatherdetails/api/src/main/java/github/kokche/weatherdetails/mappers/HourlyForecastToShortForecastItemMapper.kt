package github.kokche.weatherdetails.mappers

import github.kokche.commonutils.util.HH_MM_A_PATTERN
import github.kokche.commonutils.util.absoluteFormatDate
import github.kokche.domain.model.HourlyForecast
import github.kokche.uicomponents.components.forecast.ShortForecastItemModel
import javax.inject.Inject

class HourlyForecastToShortForecastItemMapper @Inject constructor(
    private val temperatureMapper: TemperatureMapper,
) {
    operator fun invoke(hourlyForecast: HourlyForecast, isFahrenheit: Boolean): ShortForecastItemModel {
        return ShortForecastItemModel(
            date = hourlyForecast.time.absoluteFormatDate(HH_MM_A_PATTERN),
            icon = hourlyForecast.icon,
            temperature = temperatureMapper(hourlyForecast.temperature, isFahrenheit),
            id = hourlyForecast.time.toString()
        )
    }
}