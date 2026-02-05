package github.kokche.domain.repository

import github.kokche.domain.model.Weather
import github.kokche.domain.model.WeatherForecast

interface WeatherRepository {
    suspend fun getCurrentWeather(cityName: String): Result<Weather>
    suspend fun getCurrentWeatherByCoordinates(latitude: Double, longitude: Double): Result<Weather>
    suspend fun getForecast(cityName: String): Result<WeatherForecast>
    suspend fun getForecastByCoordinates(latitude: Double, longitude: Double): Result<WeatherForecast>
}