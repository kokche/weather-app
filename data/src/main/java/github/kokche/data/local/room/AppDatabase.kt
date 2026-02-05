package github.kokche.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import github.kokche.data.local.room.dao.CityDao
import github.kokche.data.local.room.entity.CityEntity

@Database(
    entities = [CityEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
}