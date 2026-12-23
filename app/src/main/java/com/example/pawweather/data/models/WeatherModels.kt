package com.example.pawweather.data.models

// Weather code mapping from Open-Meteo
enum class WeatherCode(val description: String) {
    CLEAR_DAY(0, "Clear day"),
    CLEAR_NIGHT(1, "Clear night"),
    PARTLY_CLOUDY_DAY(2, "Partly cloudy day"),
    PARTLY_CLOUDY_NIGHT(3, "Partly cloudy night"),
    CLOUDY(4, "Cloudy"),
    FOG(5, "Fog"),
    DEPOSITING_RIME_FOG(6, "Depositing rime fog"),
    DRIZZLE(7, "Drizzle"),
    LIGHT_RAIN(8, "Light rain"),
    MODERATE_RAIN(9, "Moderate rain"),
    HEAVY_RAIN(10, "Heavy rain"),
    LIGHT_SLEET(11, "Light sleet"),
    HEAVY_SLEET(12, "Heavy sleet"),
    LIGHT_SNOW(13, "Light snow"),
    MODERATE_SNOW(14, "Moderate snow"),
    HEAVY_SNOW(15, "Heavy snow"),
    SLEET_STORM(16, "Sleet storm"),
    THUNDERSTORM_RAIN(17, "Thunderstorm rain"),
    THUNDERSTORM_SNOW(18, "Thunderstorm snow");

    val ordinal: Int = ordinal

    companion object {
        @JvmStatic
        fun fromCode(code: Int): WeatherCode = values().firstOrBy { it.ordinal == code } ?: CLEAR_DAY
    }
}

// Current weather data
data class CurrentWeather(
    val temperature: Float,
    val feelsLike: Float,
    val humidity: Int,
    val windSpeed: Float,
    val weatherCode: WeatherCode,
    val isDay: Boolean,
    val time: String = "",
    val aqi: Int = 0,
    val pm25: Float = 0f,
    val pm10: Float = 0f
)

// Hourly forecast
data class HourlyForecast(
    val time: String,
    val temperature: Float,
    val weatherCode: WeatherCode
)

// Daily forecast
data class DailyForecast(
    val day: String,
    val date: String,
    val minTemp: Float,
    val maxTemp: Float,
    val weatherCode: WeatherCode,
    val aqi: Int = 0,
    val pm25: Float = 0f,
    val pm10: Float = 0f
)

// Air quality data
data class AirQuality(
    val aqi: Int,
    val pm25: Float,
    val pm10: Float,
    val description: String
)

// City search result
data class SearchResult(
    val name: String,
    val latitude: Float,
    val longitude: Float
)

// UI state for the weather screen
sealed class WeatherState {
    object Initial : WeatherState()
    data class Loading : WeatherState()
    data class Success(
        val current: CurrentWeather,
        val hourly: List<HourlyForecast>,
        val daily: List<DailyForecast>,
        val airQuality: AirQuality,
        val city: String
    ) : WeatherState()
    data class Error(val message: String) : WeatherState()
}