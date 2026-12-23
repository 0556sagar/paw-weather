package com.example.pawweather.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberClickable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.*
import com.example.pawweather.data.models.WeatherCode
import com.example.pawweather.ui.components.*
import com.example.pawweather.ui.viewmodel.WeatherViewModel
import com.example.pawweather.data.models.WeatherState

@Composable
fun PawWeatherScreen(
    viewModel: WeatherViewModel = WeatherViewModel(),
    modifier: Modifier = Modifier
) {
    val state = viewModel.state.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Current weather data
    val currentWeather = state.value.current
    val hourlyForecast = state.value.hourly
    val dailyForecast = state.value.daily
    val airQuality = state.value.airQuality
    val cityName = state.value.current.time

    // Weather background parameters
    val weatherCode = currentWeather.weatherCode
    val isDay = currentWeather.isDay

    // Main scaffold
    Scaffold(
        modifier = modifier
            .padding(horizontal = 16.dp)
    ) {
        // Top bar with city and location
        TopBar(
            cityName = cityName,
            onSearchClicked = {
                // Open search modal - placeholder
            },
            onGpsClicked = {
                // Get current GPS location
            }
        )

        // Weather background
        WeatherBackground(
            weatherCode = weatherCode,
            isDay = isDay
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.SpacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero section with temperature
                HeroSection(
                    temperature = currentWeather.temperature,
                    condition = currentWeather.weatherCode.description,
                    feelsLike = currentWeather.feelsLike,
                    humidity = currentWeather.humidity,
                    windSpeed = currentWeather.windSpeed,
                    aqi = airQuality.aqi,
                    onDogTap = {
                        // Trigger dog tap animation
                    }
                )

                // Dog companion
                DogCompanion(
                    weatherCode = weatherCode,
                    isDay = isDay,
                    onTap = {
                        coroutineScope.launch {
                            // Handle dog tap
                        }
                    }
                )

                // Forecast section
                ForecastSection(
                    hourlyForecast = hourlyForecast,
                    dailyForecast = dailyForecast
                )

                // Metrics grid
                MetricsGrid(
                    windSpeed = currentWeather.windSpeed,
                    humidity = currentWeather.humidity,
                    feelsLike = currentWeather.feelsLike,
                    aqi = airQuality.aqi
                )
            }
        }
    }
}

/**
 * Top Bar - City name with location pin and search button
 */
@Composable
fun TopBar(
    cityName: String,
    onSearchClicked: () -> Unit,
    onGpsClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // City name
        Text(
            text = cityName,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        // Location pin icon
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Current location",
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )

        // Search/city-switcher pill button
        Button(
            onClick = onSearchClicked,
            modifier = Modifier
                .padding(start = 8.dp)
                .background(
                    Color.White.copy(alpha = 0.24f),
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(horizontal = 12.dp)
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(20.dp))
        ) {
            @Composable {
                Text(
                    text = "Search",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

/**
 * Hero Section - Large temperature display with condition
 */
@Composable
fun HeroSection(
    temperature: Float,
    condition: String,
    feelsLike: Float,
    humidity: Int,
    windSpeed: Float,
    aqi: Int,
    onDogTap: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Temperature display
        Text(
            text = "${temperature.roundToInt()}°",
            fontSize = 72.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black
        )

        // Condition label
        Text(
            text = condition,
            fontSize = 20.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF666666)
        )

        // High/Low temps row
        Row(
            modifier = Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High temp
            LiquidGlassCard(modifier = Modifier.width(140.dp)) {
                Text(
                    text = "H: ${currentWeather.maxTemp?.roundToInt() ?: 25}°",
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }

            // Low temp
            LiquidGlassCard(modifier = Modifier.width(140.dp).padding(start = 16.dp)) {
                Text(
                    text = "L: ${currentWeather.minTemp?.roundToInt() ?: 18}°",
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }

        // AQI pill badge
        AqiBadge(aqi = aqi, modifier = Modifier.padding(top = 8.dp))

        // Feel like and humidity row
        Row(
            modifier = Modifier.padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Feels like ${feelsLike.roundToInt()}°",
                    fontSize = 13.sp,
                    color = Color(0xFF666666)
                )
            }

            Spacer(Modifier.weight(1f))

            LiquidGlassCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Humidity: ${humidity}%",
                    fontSize = 13.sp,
                    color = Color(0xFF666666)
                )
            }
        }

        // Refresh button at bottom of hero
        LiquidGlassButton(
            onClick = onDogTap,
            text = "Refresh"
        )
    }
}

/**
 * Forecast Section - Horizontal hourly + Vertical daily
 */
@Composable
fun ForecastSection(
    hourlyForecast: List<HourlyForecast>,
    dailyForecast: List<DailyForecast>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.SpacedBy(16.dp)
    ) {
        // Hourly forecast header
        Text(
            text = "Hourly Forecast",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        // Hourly forecast cards
        if (hourlyForecast.isNotEmpty()) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                HorizontalScrollingForecast(hourlyForecast = hourlyForecast)
            }
        }

        // Daily forecast header
        Text(
            text = "7-Day Forecast",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        // 7-day forecast cards
        if (dailyForecast.isNotEmpty()) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                VerticalScrollingForecast(dailyForecast = dailyForecast)
            }
        }
    }
}

/**
 * Horizontal scrolling forecast for hourly
 */
@Composable
fun HorizontalScrollingForecast(hourlyForecast: List<HourlyForecast>) {
    Row(
        modifier = Modifier.height(80.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        userScrollEnabled = true
    ) {
        hourlyForecast.forEach { forecast ->
            LiquidGlassCard(modifier = Modifier.width(60.dp).height(50.dp)) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Time
                    Text(
                        text = forecast.time.substring(11, 16), // HH:MM
                        fontSize = 10.sp,
                        color = Color(0xFF666666)
                    )

                    // Weather icon
                    WeatherIcon(weatherCode = forecast.weatherCode, size = 24.dp)

                    // Temperature
                    Text(
                        text = "${forecast.temperature.roundToInt()}°",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

/**
 * Vertical scrolling forecast for daily
 */
@Composable
fun VerticalScrollingForecast(dailyForecast: List<DailyForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        dailyForecast.forEach { daily ->
            ForecastCard(dailyForecast = daily)
        }
    }
}

/**
 * Individual daily forecast card
 */
@Composable
fun ForecastCard(dailyForecast: DailyForecast) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Day name
            Text(
                text = dailyForecast.day,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Black
            )

            // Weather icon
            WeatherIcon(weatherCode = dailyForecast.weatherCode, size = 20.dp)

            // Temp range
            Text(
                text = "${dailyForecast.minTemp?.roundToInt()}-${dailyForecast.maxTemp?.roundToInt()}°",
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )

            // Gradient temp range bar
            @Composable {
                val tempRange = dailyForecast.maxTemp - dailyForecast.minTemp
                val progress = if (tempRange > 0) {
                    (dailyForecast.temperature?.let { it - dailyForecast.minTemp } / tempRange)?.coerceIn(0f, 1f) ?: 0f
                } else 0f

                val barWidth = 60f
                val filledWidth = barWidth * progress

                Box(
                    modifier = Modifier
                        .width(barWidth)
                        .height(6.dp)
                        .background(
                            IntHsv(
                                color = Color(0xFFE3F2FD),
                                hsva = mutableListOf(
                                    HSV(0f, 0f, 1f, 1f), // light blue
                                    HSV(210f, 0.5f, 0.7f, 1f) // deeper blue
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .width(filledWidth)
                            .height(6.dp)
                            .background(Color(0xFF1E88E5))
                }
            }
        }
    }
}

/**
 * Weather icon using Material icons
 */
@Composable
fun WeatherIcon(weatherCode: WeatherCode, size: dp) {
    val icon = when (weatherCode) {
        WeatherCode.CLEAR_DAY -> Icons.Rounded.DaySun
        WeatherCode.CLEAR_NIGHT -> Icons.Rounded.NightMode
        WeatherCode.PARTLY_CLOUDY_DAY -> Icons.Rounded.Cloud
        WeatherCode.PARTLY_CLOUDY_NIGHT -> Icons.Rounded.Cloud
        WeatherCode.CLOUDY -> Icons.Rounded.Cloud
        WeatherCode.FOG -> Icons.Rounded.Cloud
        WeatherCode.DRIZZLE -> Icons.Rounded.CloudQueue
        WeatherCode.LIGHT_RAIN -> Icons.Rounded.CloudQueue
        WeatherCode.MODERATE_RAIN -> Icons.Rounded.CloudQueue
        WeatherCode.HEAVY_RAIN -> Icons.Rounded.CloudQueue
        WeatherCode.LIGHT_SNOW -> Icons.Rounded.Snow
        WeatherCode.MODERATE_SNOW -> Icons.Rounded.Snow
        WeatherCode.HEAVY_SNOW -> Icons.Rounded.Snow
        WeatherCode.SLEET_STORM -> Icons.Rounded.Thunderstorm
        WeatherCode.THUNDERSTORM_RAIN -> Icons.Rounded.Thunderstorm
        WeatherCode.THUNDERSTORM_SNOW -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.DaySun
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.Black,
        contentDescription = null,
        modifier = Modifier.size(size)
    )
}

/**
 * Metrics Grid - 2x2 tiles for wind, humidity, feels like, AQI
 */
@Composable
fun MetricsGrid(
    windSpeed: Float,
    humidity: Int,
    feelsLike: Float,
    aqi: Int
) {
    // AQI special handling - its own card
    Text(
        text = "Air Quality",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.padding(8.dp)
    )

    // AQI badge
    AqiBadge(aqi = aqi, modifier = Modifier.padding(4.dp))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        metricsTile(
            icon = "wind",
            label = "Wind",
            value = "${windSpeed.roundToInt()} km/h",
            onClick = {}
        )

        metricsTile(
            icon = "humidity",
            label = "Humidity",
            value = "$humidity%",
            onClick = {}
        )

        metricsTile(
            icon = "temperature-low",
            label = "Feels Like",
            value = "${feelsLike.roundToInt()}°",
            onClick = {}
        )

        metricsTile(
            icon = "aqi",
            label = "AQI",
            value = "${aqi}",
            onClick = {}
        )
    }
}

/**
 * Metrics tile composable
 */
@Composable
fun metricsTile(
    icon: String,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    LiquidGlassCard(modifier = Modifier.weight(1f)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon placeholder
            Icon(
                imageVector = Icons.Default.WbSunny,
                tint = Color.Black,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = label,
                fontSize = 11.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center
            )

            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}