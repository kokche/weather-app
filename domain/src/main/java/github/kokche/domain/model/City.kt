package github.kokche.domain.model

data class City(
    val id: Int,
    val cityName: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
)