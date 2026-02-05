package github.kokche.data.repository

import github.kokche.data.remote.api.OpenWeatherApiService
import github.kokche.data.repository.mappers.toWeather
import github.kokche.data.repository.mappers.toWeatherForecast
import github.kokche.domain.model.Weather
import github.kokche.domain.model.WeatherForecast
import github.kokche.domain.repository.WeatherRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val apiService: OpenWeatherApiService,
) : WeatherRepository {

    override suspend fun getCurrentWeather(cityName: String): Result<Weather> {
        return runCatching {
            apiService.getCurrentWeather(cityName = cityName).toWeather()
        }
    }

    override suspend fun getCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
    ): Result<Weather> {
        return runCatching {
            apiService.getCurrentWeatherByCoordinates(latitude = latitude, longitude = longitude)
                .toWeather()
        }
    }

    override suspend fun getForecast(cityName: String): Result<WeatherForecast> {
        return runCatching {
            apiService.getForecast(cityName = cityName).toWeatherForecast()
        }
    }

    override suspend fun getForecastByCoordinates(
        latitude: Double,
        longitude: Double,
    ): Result<WeatherForecast> {
        return runCatching {
            apiService.getForecastByCoordinates(latitude = latitude, longitude = longitude)
                .toWeatherForecast()
        }
    }
}