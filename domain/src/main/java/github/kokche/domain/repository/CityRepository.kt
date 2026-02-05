package github.kokche.domain.repository

import github.kokche.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    suspend fun addCity(
        cityName: String,
        latitude: Double = 0.0,
        longitude: Double = 0.0,
    ): Result<Unit>

    fun getCities(): Flow<List<City>>

    suspend fun getCity(cityName: String): Result<City?>

    suspend fun deleteCity(city: City): Result<Unit>

    suspend fun deleteAllCities(): Result<Unit>

    fun getSuggestedCities(query: String): List<String>
}
