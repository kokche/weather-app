package github.kokche.data.repository

import github.kokche.data.local.CityDataSource
import github.kokche.data.local.room.dao.CityDao
import github.kokche.data.local.room.entity.CityEntity
import github.kokche.data.repository.mappers.toCity
import github.kokche.data.repository.mappers.toCityEntity
import github.kokche.domain.model.City
import github.kokche.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CityRepositoryImpl @Inject constructor(
    private val cityDao: CityDao,
) : CityRepository {

    override suspend fun addCity(
        cityName: String,
        latitude: Double,
        longitude: Double,
    ): Result<Unit> = runCatching {
        val city = CityEntity(
            cityName = cityName,
            latitude = latitude,
            longitude = longitude
        )
        cityDao.insertCity(city)
    }


    override fun getCities(): Flow<List<City>> = cityDao.getCities().map { it.map { it.toCity() } }

    override suspend fun getCity(cityName: String): Result<City?> = runCatching {
        cityDao.getCityByName(cityName)?.toCity()
    }

    override suspend fun deleteCity(city: City): Result<Unit> = runCatching {
        cityDao.deleteCity(city.toCityEntity())
    }

    override suspend fun deleteAllCities(): Result<Unit> = runCatching {
        cityDao.deleteAllCities()
    }

    override fun getSuggestedCities(query: String): List<String> {
        return CityDataSource.cities.filter { it.startsWith(query, ignoreCase = true) && it != query }
    }
}