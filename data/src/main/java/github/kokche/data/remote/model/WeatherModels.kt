package github.kokche.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Main Weather Response
@Serializable
data class WeatherForecastResponse(
    @SerialName("list")
    val list: List<ForecastItemResponse>,
    @SerialName("city")
    val city: CityResponse,
)

@Serializable
data class CityResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("coord")
    val coord: CoordResponse,
    @SerialName("country")
    val country: String,
    @SerialName("population")
    val population: Int,
    @SerialName("timezone")
    val timezone: Int,
    @SerialName("sunrise")
    val sunrise: Long,
    @SerialName("sunset")
    val sunset: Long,
)

@Serializable
data class CoordResponse(
    @SerialName("lat")
    val lat: Double,
    @SerialName("lon")
    val lon: Double,
)

@Serializable
data class ForecastItemResponse(
    @SerialName("dt")
    val dt: Long,
    @SerialName("main")
    val mainWeather: MainWeatherResponse,
    @SerialName("weather")
    val weather: List<WeatherResponse>,
    @SerialName("clouds")
    val clouds: CloudsResponse,
    @SerialName("wind")
    val wind: WindResponse,
    @SerialName("visibility")
    val visibility: Int,
    @SerialName("pop")
    val pop: Double,
    @SerialName("rain")
    val rain: RainResponse?,
    @SerialName("sys")
    val sysInfo: SysInfoResponse,
    @SerialName("dt_txt")
    val dateText: String,
)

@Serializable
data class MainWeatherResponse(
    @SerialName("temp")
    val temp: Double,
    @SerialName("feels_like")
    val feelsLike: Double,
    @SerialName("temp_min")
    val tempMin: Double,
    @SerialName("temp_max")
    val tempMax: Double,
    @SerialName("pressure")
    val pressure: Int,
    @SerialName("humidity")
    val humidity: Int,
)

@Serializable
data class WeatherResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("main")
    val main: String,
    @SerialName("description")
    val description: String,
    @SerialName("icon")
    val icon: String,
)

@Serializable
data class CloudsResponse(
    @SerialName("all")
    val all: Int,
)

@Serializable
data class WindResponse(
    @SerialName("speed")
    val speed: Double,
    @SerialName("deg")
    val deg: Int,
    @SerialName("gust")
    val gust: Double?,
)

@Serializable
data class RainResponse(
    @SerialName("3h")
    val threeHour: Double?,
)

@Serializable
data class SysInfoResponse(
    @SerialName("pod")
    val pod: String,
)

// Current Weather Response (for single city)
@Serializable
data class CurrentWeatherResponse(
    @SerialName("coord")
    val coord: CoordResponse,
    @SerialName("weather")
    val weather: List<WeatherResponse>,
    @SerialName("main")
    val mainWeather: MainWeatherResponse,
    @SerialName("visibility")
    val visibility: Int,
    @SerialName("wind")
    val wind: WindResponse,
    @SerialName("clouds")
    val clouds: CloudsResponse,
    @SerialName("dt")
    val dt: Long,
    @SerialName("sys")
    val sysInfo: CurrentSysInfo,
    @SerialName("timezone")
    val timezone: Int,
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("cod")
    val cod: Int,
)

@Serializable
data class CurrentSysInfo(
    @SerialName("type")
    val type: Int,
    @SerialName("id")
    val id: Int,
    @SerialName("country")
    val country: String,
    @SerialName("sunrise")
    val sunrise: Long,
    @SerialName("sunset")
    val sunset: Long,
)