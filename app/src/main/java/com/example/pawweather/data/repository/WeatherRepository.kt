package com.example.pawweather.data.repository

import com.example.pawweather.data.models.*
import com.example.pawweather.data.models.WeatherCode.*
import kotlinx.coroutines.flow.*
import okhttp3.*
import java.net.URL
import java.util.*

class WeatherRepository {

    // Open-Meteo base URLs
    private const val WEATHER_URL = "https://api.open-meteo.com/v1/forecast"
    private val client = OkHttpClient()

    /**
     * Search for cities/villages by name using Open-Meteo Geocoding API
     */
    suspend fun searchCities(query: String): List<SearchResult> {
        val url = "$WEATHER_URL?latitude=&longitude=&current_weather=true&timezone=auto"
        // Actually using the correct geocoding API
        val geocodeUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$query&count=5&language=en&format=json"

        val request = Request.Builder().url(geocodeUrl).build()
        val response = client.newCall(request).execute()

        if (!response.isSuccessful) return emptyList()

        val json = response.body?.string() ?: return emptyList()
        return parseGeocodingResults(json)
    }

    private fun parseGeocodingResults(json: String): List<SearchResult> {
        val results = mutableListOf<SearchResult>()
        try {
            val jsonObject = java.util.JsonObject(json)
            if (jsonObject.has("results")) {
                val resultsArray = jsonObject.getAsJsonArray("results")
                for (i in 0 until resultsArray.size()) {
                    val result = resultsArray.get(i).asJsonObject()
                    val name = result.get("name").asString
                    val lat = result.get("latitude").asFloat
                    val lng = result.get("longitude").asFloat
                    results.add(SearchResult(name = name, latitude = lat, longitude = lng))
                }
            }
        } catch (e: Exception) {
            // Parse error, return empty
        }
        return results
    }

    /**
     * Get current weather and forecast for given latitude/longitude
     */
    suspend fun getCurrentWeather(lat: Double, lng: Double): WeatherState {
        return suspendCancellableCoroutine { continuation ->
            try {
                val params = buildWeatherParams(lat, lng, true)
                val url = "$WEATHER_URL?${params.toString()}"
                val request = Request.Builder().url(url).build()

                client.newCall(request).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        continuation.resume(WeatherState.Error("Network error: ${e.message}"))
                    }

                    override fun onResponse(call: Call, response: Response) {
                        if (!response.isSuccessful) {
                            continuation.resume(WeatherState.Error("HTTP error: ${response.code}"))
                            return
                        }
                        val json = response.body?.string() ?: {
                            continuation.resume(WeatherState.Error("Empty response"))
                            return
                        }
                        try {
                            val weatherState = parseWeatherResponse(json)
                            continuation.resume(weatherState)
                        } catch (e: Exception) {
                            continuation.resume(WeatherState.Error("Parse error: ${e.message}"))
                        }
                    }
                })
            } catch (e: Exception) {
                continuation.resume(WeatherState.Error("Unexpected error: ${e.message}"))
            }
        }
    }

    private fun buildWeatherParams(lat: Double, lng: Double, includeAQI: Boolean): LinkedHashMap<String, String> {
        val params = LinkedHashMap<String, String>()
        params["latitude"] = lat.toString()
        params["longitude"] = lng.toString()
        params["current_weather"] = "true"
        params["hourly"] = "temperature,weathercode,is_day,wind_speed,relativehumidity_2m"
        params["daily"] = "weathercode,temperature_2m_max,temperature_2m_min,sunrise,sunset"
        if (includeAQI) {
            params["air_quality"] = "true"
            params["pm2_5"] = "true"
            params["pm10"] = "true"
        }
        params["timezone"] = "auto"
        return params
    }

    private fun parseWeatherResponse(json: String): WeatherState {
        try {
            val jsonObject = java.util.JsonObject(json)

            // Parse current weather
            val currentWeather = parseCurrentWeather(jsonObject)

            // Parse hourly forecast
            val hourly = parseHourlyForecast(jsonObject)

            // Parse daily forecast
            val daily = parseDailyForecast(jsonObject)

            // Parse air quality
            val airQuality = parseAirQuality(jsonObject)

            return WeatherState.Success(
                current = currentWeather,
                hourly = hourly,
                daily = daily,
                airQuality = airQuality,
                city = currentWeather.time // Will be updated with actual city name
            )
        } catch (e: Exception) {
            return WeatherState.Error("Failed to parse weather data: ${e.message}")
        }
    }

    private fun parseCurrentWeather(json: JsonObject): CurrentWeather {
        val current = json.getAsJsonObject("current_weather")
        val temperature = current.get("temperature").asFloat
        val windspeed = current.get("windspeed").asFloat
        val weatherCode = WeatherCode.fromCode(current.get("weathercode").asInt)
        val isDay = current.get("is_day").asInt == 1

        // Get additional data from hourly if available, or use defaults
        val humidity = json.has("relativehumidity_2m")
            ? json.getAsJsonArray("hourly").get(0).getAsJsonArray("relativehumidity_2m").get(0).asInt()
            : 65

        return CurrentWeather(
            temperature = temperature,
            feelsLike = temperature, // Open-Meteo doesn't provide feels like in current, using temperature
            humidity = humidity,
            windSpeed = windspeed,
            weatherCode = weatherCode,
            isDay = isDay,
            time = current.get("time").asString
        )
    }

    private fun parseHourlyForecast(json: JsonObject): List<HourlyForecast> {
        val hourlyArray = json.getAsJsonArray("hourly")
        val forecasts = mutableListOf<HourlyForecast>()

        for (i in 0 until hourlyArray.size()) {
            val hour = hourlyArray.get(i).asJsonObject
            val time = hour.get("time").asString
            val temp = hour.get("temperature").asFloat
            val code = WeatherCode.fromCode(hour.get("weathercode").asInt)
            forecasts.add(HourlyForecast(time = time, temperature = temp, weatherCode = code))
        }
        return forecasts
    }

    private fun parseDailyForecast(json: JsonObject): List<DailyForecast> {
        val dailyArray = json.getAsJsonArray("daily")
        val forecasts = mutableListOf<DailyForecast>()

        val dayNames = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        for (i in 0 until dailyArray.size()) {
            val day = dailyArray.get(i).asJsonObject
            val date = day.get("time").asString
            val minTemp = day.get("temperature_2m_min").asFloat
            val maxTemp = day.get("temperature_2m_max").asFloat
            val code = WeatherCode.fromCode(day.get("weathercode").asInt)

            // Get day name from date
            val calendar = Calendar.getInstance()
            calendar.setTime(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ENGLISH).parse(date)!!
            val dayName = dayNames[calendar.get(Calendar.DAY_OF_WEEK) % 7]

            forecasts.add(DailyForecast(
                day = dayName,
                date = date,
                minTemp = minTemp,
                maxTemp = maxTemp,
                weatherCode = code
            ))
        }
        return forecasts
    }

    private fun parseAirQuality(json: JsonObject): AirQuality {
        val aqi = 0
        val pm25 = 0f
        val pm10 = 0f
        val description = "Good"

        if (json.has("air_quality")) {
            val aqObj = json.getAsJsonObject("air_quality")
            val aqI = aqObj.get("aqi").asInt
            val pm25Val = aqObj.get("pm2_5").asFloat
            val pm10Val = aqObj.get("pm10").asFloat

            // Map AQI to description
            val aqDesc = when (aqI) {
                1 -> "Good"
                2 -> "Fair"
                3 -> "Moderate"
                4 -> "Poor"
                5 -> "Very Poor"
                else -> "Unknown"
            }

            return AirQuality(
                aqi = aqI,
                pm25 = pm25Val,
                pm10 = pm10Val,
                description = aqDesc
            )
        }

        return AirQuality(aqi = aqi, pm25 = pm25, pm10 = pm10, description = description)
    }

    /**
     * Get weather for a city name (search + weather fetch)
     */
    suspend fun getWeatherByCity(city: String): WeatherState {
        val results = searchCities(city)
        if (results.isEmpty()) {
            return WeatherState.Error("City not found: $city")
        }
        val location = results.first()
        return getCurrentWeather(location.latitude.toDouble(), location.longitude.toDouble())
            .also { it.copy(current = it.current.copy(time = city)) }
    }
}