package github.kokche.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import github.kokche.data.local.room.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCity(city: CityEntity)

    @Query("SELECT * FROM cities WHERE cityName = :cityName LIMIT 1")
    suspend fun getCityByName(cityName: String): CityEntity?

    @Query("SELECT * FROM cities ")
    fun getCities(): Flow<List<CityEntity>>

    @Update
    suspend fun updateCity(city: CityEntity)

    @Delete
    suspend fun deleteCity(city: CityEntity)

    @Query("DELETE FROM cities ")
    suspend fun deleteAllCities()
}