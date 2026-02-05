package github.kokche.domain.usecase.addNewCity

import github.kokche.domain.repository.CityRepository
import github.kokche.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class AddNewCityUseCaseImpl @Inject constructor(
    private val cityRepository: CityRepository,
    private val weatherRepository: WeatherRepository,
) : AddNewCityUseCase {
    override suspend fun invoke(cityName: String): Result<Unit> = runCatching {
        if (cityName.isBlank()) throw IllegalArgumentException("City name can't be empty")
        val cities = cityRepository.getCities().firstOrNull().orEmpty()
        val cityExists = cities.any { it.cityName.equals(cityName.trim(), ignoreCase = true) }
        if (cityExists) throw IllegalStateException("City already added")
        weatherRepository.getCurrentWeather(cityName.trim()).mapCatching { weather ->
            cityRepository.addCity(
                cityName = weather.cityName,
                latitude = weather.latitude,
                longitude = weather.longitude
            )
        }.getOrThrow()
    }
}