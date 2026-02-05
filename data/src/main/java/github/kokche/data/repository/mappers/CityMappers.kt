package github.kokche.data.repository.mappers

import github.kokche.data.local.room.entity.CityEntity
import github.kokche.domain.model.City


fun CityEntity.toCity(): City {
    return City(
        id = id,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude
    )
}

fun City.toCityEntity(): CityEntity {
    return CityEntity(
        id = id,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude
    )
}