package github.kokche.weatherdetails.mappers

import javax.inject.Inject

class TemperatureMapper @Inject constructor() {
    operator fun invoke(tempInCelsius: Double?, isFahrenheit: Boolean): String {
        if (tempInCelsius == null) return "---"
        return if (isFahrenheit) {
            val fahrenheit = (tempInCelsius.toInt() * 9 / 5) + 32
            "${fahrenheit}°F"
        } else {
            "${tempInCelsius.toInt()}°C"
        }
    }
}