package github.kokche.data.repository.mappers

import github.kokche.data.remote.model.CurrentWeatherResponse
import github.kokche.data.remote.model.ForecastItemResponse
import github.kokche.data.remote.model.WeatherForecastResponse
import github.kokche.domain.model.Weather
import github.kokche.domain.model.WeatherForecast
import github.kokche.domain.model.WeatherForecastItem
import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.UtcOffset
import kotlin.time.Instant

fun CurrentWeatherResponse.toWeather(): Weather {
    return Weather(
        cityName = name,
        temperature = mainWeather.temp,
        feelsLike = mainWeather.feelsLike,
        humidity = mainWeather.humidity,
        windSpeed = wind.speed,
        mainDescription = weather.firstOrNull()?.main ?: "",
        description = weather.firstOrNull()?.description ?: "",
        icon = weather.firstOrNull()?.icon ?: "",
        pressure = mainWeather.pressure,
        visibility = visibility,
        cloudiness = clouds.all,
        sunrise = Instant.fromEpochSeconds(sysInfo.sunrise),
        sunset = Instant.fromEpochSeconds(sysInfo.sunset),
        country = sysInfo.country,
        dt = Instant.fromEpochSeconds(dt),
        latitude = coord.lat,
        longitude = coord.lon,
        timeZone = FixedOffsetTimeZone(UtcOffset(seconds = timezone))
    )
}

fun WeatherForecastResponse.toWeatherForecast(): WeatherForecast {
    return WeatherForecast(
        items = list.map { it.toWeatherForecastItem() },
        city = city.name,
        country = city.country,
        sunrise = Instant.fromEpochSeconds(city.sunrise),
        sunset = Instant.fromEpochSeconds(city.sunset),
        timeZone = FixedOffsetTimeZone(UtcOffset(seconds = city.timezone))
    )
}

fun ForecastItemResponse.toWeatherForecastItem(): WeatherForecastItem {
    return WeatherForecastItem(
        temp = mainWeather.temp,
        tempMin = mainWeather.tempMin,
        tempMax = mainWeather.tempMax,
        mainDescription = weather.firstOrNull()?.main ?: "",
        description = weather.firstOrNull()?.description ?: "",
        icon = weather.firstOrNull()?.icon ?: "",
        timeOfForecast =Instant.fromEpochSeconds(dt),
        humidity = mainWeather.humidity,
        windSpeed = wind.speed,
        visibility = visibility,
        pressure = mainWeather.pressure,
        cloudiness = clouds.all
    )
}
