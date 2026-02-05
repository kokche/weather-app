package github.kokche.domain.usecase.weeklyforecast

import github.kokche.domain.model.DailyForecast
import github.kokche.domain.model.HourlyForecast

interface GetWeeklyWeatherForecastUseCase {
    suspend operator fun invoke(cityName: String): Result<Map<DailyForecast, List<HourlyForecast>>>
    suspend operator fun invoke(latitude: Double, longitude: Double): Result<Map<DailyForecast, List<HourlyForecast>>>
}