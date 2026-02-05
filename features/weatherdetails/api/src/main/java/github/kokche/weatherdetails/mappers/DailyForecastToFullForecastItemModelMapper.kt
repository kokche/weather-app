package github.kokche.weatherdetails.mappers

import github.kokche.commonutils.util.getRelativeDateFromNow
import github.kokche.domain.model.DailyForecast
import github.kokche.uicomponents.components.forecast.FullForecastItemModel
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import javax.inject.Inject

class DailyForecastToFullForecastItemModelMapper @Inject constructor(
    private val temperatureMapper: TemperatureMapper,
) {
    operator fun invoke(day: DailyForecast, isFahrenheit: Boolean): FullForecastItemModel {
        return FullForecastItemModel(
            day = day.date.getRelativeDateFromNow(),
            description = day.description,
            icon = day.icon,
            minTemp = temperatureMapper(day.minTemp, isFahrenheit),
            maxTemp = temperatureMapper(day.maxTemp, isFahrenheit),
            id = day.date.atStartOfDayIn(day.timeZone).toString()
        )
    }
}