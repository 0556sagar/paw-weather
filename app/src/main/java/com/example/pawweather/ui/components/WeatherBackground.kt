package com.example.pawweather.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Weather Background - Dynamic animated background based on weather conditions
 */
@Composable
fun WeatherBackground(
    weatherCode: WeatherCode,
    isDay: Boolean,
    content: @Composable (ColumnScope) -> Unit
) {
    val context = LocalContext.current
    val backgroundColor by animateColorAsState(
        targetColor = when {
            weatherCode == WeatherCode.CLEAR_DAY && isDay -> Color(0xFF1E88E5)
            weatherCode == WeatherCode.CLEAR_DAY && !isDay -> Color(0xFF0B1026)
            weatherCode == WeatherCode.CLEAR_NIGHT && !isDay -> Color(0xFF0B1026)
            weatherCode == WeatherCode.CLEAR_DAY || weatherCode == WeatherCode.CLEAR_NIGHT -> Color(0xFF1E88E5)
            weatherCode == WeatherCode.CLOUDY || weatherCode == WeatherCode.FOG || weatherCode == WeatherCode.DEPOSITING_RIME_FOG -> Color(0xFF607D8B)
            weatherCode == WeatherCode.DRIZZLE || weatherCode == WeatherCode.LIGHT_RAIN || weatherCode == WeatherCode.MODERATE_RAIN || weatherCode == WeatherCode.HEAVY_RAIN -> Color(0xFF263238)
            weatherCode == WeatherCode.LIGHT_SNOW || weatherCode == WeatherCode.MODERATE_SNOW || weatherCode == WeatherCode.HEAVY_SNOW -> Color(0xFFE3F2FD)
            weatherCode == WeatherCode.SLEET_STORM || weatherCode == WeatherCode.THUNDERSTORM_RAIN || weatherCode == WeatherCode.THUNDERSTORM_SNOW -> Color(0xFF37474F)
            else -> Color(0xFF1E88E5)
        },
        animation = rememberInfiniteTransition()
    )

    // Generate particles based on weather
    val (particles, particleAnimation) = rememberInfiniteTransition {
        animateArray(
            target = remember(weatherCode, isDay) {
                generateWeatherParticles(weatherCode, isDay)
            }
        )
    }

    // Sky gradient based on weather
    val (topColor, bottomColor) = when (weatherCode) {
        WeatherCode.CLEAR_DAY -> if (isDay) { Color(0xFF1E88E5), Color(0xFF64B5F6) }
                          else { Color(0xFF0B1026), Color(0xFF1B2748) }
        WeatherCode.CLEAR_NIGHT -> Color(0xFF0B1026 to Color(0xFF1B2748))
        WeatherCode.CLOUDY, WeatherCode.FOG, WeatherCode.DEPOSITING_RIME_FOG -> Color(0xFFB0BEC5) to Color(0xFF78909C)
        WeatherCode.DRIZZLE, WeatherCode.LIGHT_RAIN, WeatherCode.MODERATE_RAIN, WeatherCode.HEAVY_RAIN -> Color(0xFF37474F) to Color(0xFF263238)
        WeatherCode.LIGHT_SNOW, WeatherCode.MODERATE_SNOW, WeatherCode.HEAVY_SNOW -> Color(0xFFE3F2FD) to Color(0xFFBBDEFB)
        WeatherCode.SLEET_STORM, WeatherCode.THUNDERSTORM_RAIN, WeatherCode.THUNDERSTORM_SNOW -> Color(0xFF37474F) to Color(0xFF263238)
        else -> Color(0xFF1E88E5) to Color(0xFF64B5F6)
    }

    // Draw the background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.ColorGradient(
                    start = intArgb = 0xFF000000, // placeholder
                    colorStops = floatArrayOf(0f, 1f),
                    colors = intArrayOf(backgroundColor.value.toColor().composite, backgroundColor.value.toColor().composite)
                )
            ) {
            // Draw weather-specific animations
            drawWeatherAnimations(weatherCode, isDay, particles)
        }
    ) {
        content(ColumnScope)
    }
}

private fun generateWeatherParticles(weatherCode: WeatherCode, isDay: Boolean): Array<WeatherParticle> {
    return when (weatherCode) {
        WeatherCode.CLEAR_DAY && isDay -> arrayOf(
            WeatherParticle(Color(0xFFFFF3E0), 2f, 0.5f, 10f), // Sun particles
            WeatherParticle(Color(0xFFFFF3E0), 1.5f, 0.3f, 8f)
        )
        WeatherCode.CLEAR_NIGHT && !isDay -> arrayOf(
            WeatherParticle(Color(0xFFFFFFFF), 1f, 0.8f, 15f), // Stars
            WeatherParticle(Color(0xFFFFFFFF), 0.8f, 0.6f, 12f)
        )
        WeatherCode.CLOUDY, WeatherCode.FOG, WeatherCode.DEPOSITING_RIME_FOG -> arrayOf(
            WeatherParticle(Color(0xFFE0E0E0), 3f, 0.2f, 20f), // Drifting clouds
            WeatherParticle(Color(0xFFB0BEC5), 2.5f, 0.15f, 25f)
        )
        WeatherCode.DRIZZLE, WeatherCode.LIGHT_RAIN, WeatherCode.MODERATE_RAIN, WeatherCode.HEAVY_RAIN -> arrayOf(
            WeatherParticle(Color(0xFF4FC3F7), 1f, 0.3f, 12f), // Rain streaks
            WeatherParticle(Color(0xFF81D4FA), 0.8f, 0.4f, 10f)
        )
        WeatherCode.LIGHT_SNOW, WeatherCode.MODERATE_SNOW, WeatherCode.HEAVY_SNOW -> arrayOf(
            WeatherParticle(Color(0xFFFFFFFF), 2f, 0.5f, 18f), // Snowflakes
            WeatherParticle(Color(0xFFB3E5FC), 1.5f, 0.3f, 16f)
        )
        WeatherCode.SLEET_STORM, WeatherCode.THUNDERSTORM_RAIN, WeatherCode.THUNDERSTORM_SNOW -> arrayOf(
            WeatherParticle(Color(0xFFFF00FF), 1f, 0.2f, 8f), // Lightning particles
            WeatherParticle(Color(0xFFFF00FF), 0.8f, 0.3f, 6f)
        )
        else -> arrayOf(
            WeatherParticle(Color(0xFFFFF3E0), 2f, 0.5f, 10f)
        )
    }
}

private fun drawWeatherAnimations(
    weatherCode: WeatherCode,
    isDay: Boolean,
    particles: Array<WeatherParticle>
) {
    // Draw based on weather type
    particles.forEachIndexed { index, particle ->
        drawParticle(particle, weatherCode, isDay)
    }
}

private fun drawParticle(
    particle: WeatherParticle,
    weatherCode: WeatherCode,
    isDay: Boolean
) {
    val alpha = if (isDay && weatherCode == WeatherCode.CLEAR_DAY) 0.3f else 0.6f
    val color = particle.color.copy(alpha = alpha)

    val radius = particle.size
    val x = particle.x.value
    val y = particle.y.value

    // Draw circle/particle
    val paint = Paint()
    paint.color = color.toArgb()
    paint.isAntiAlias = true

    // Draw different shapes based on weather
    when (weatherCode) {
        WeatherCode.CLEAR_DAY, WeatherCode.CLEAR_NIGHT -> {
            // Sun or star - draw circle
            androidx.compose.ui.platform.ComposeView(context).drawCanvas {
                drawCircle(
                    center = Offset(x, y),
                    radius = radius,
                    paint = paint
                )
            }
        }
        WeatherCode.CLOUDY, WeatherCode.FOG -> {
            // Cloud - draw rounded rectangle
            androidx.compose.ui.platform.ComposeView(context).drawCanvas {
                drawRoundRect(
                    Rect(x - radius, y - radius, x + radius, y + radius),
                    radius = radius / 2,
                    paint = paint
                )
            }
        }
        WeatherCode.DRIZZLE, WeatherCode.LIGHT_RAIN -> {
            // Rain streak - draw line
            androidx.compose.ui.platform.ComposeView(context).drawCanvas {
                drawLine(
                    start = Offset(x - radius, y),
                    end = Offset(x + radius, y),
                    paint = paint.copy(strokeWidth = 2f)
                )
            }
        }
        WeatherCode.LIGHT_SNOW -> {
            // Snowflake - draw small cross
            androidx.compose.ui.platform.ComposeView(context).drawCanvas {
                drawLine(
                    start = Offset(x - radius, y - radius),
                    end = Offset(x + radius, y + radius),
                    paint = paint.copy(strokeWidth = 1f)
                )
                drawLine(
                    start = Offset(x - radius, y + radius),
                    end = Offset(x + radius, y - radius),
                    paint = paint.copy(strokeWidth = 1f)
                )
            }
        }
        WeatherCode.SLEET_STORM, WeatherCode.THUNDERSTORM_RAIN -> {
            // Lightning flash - draw wider line
            androidx.compose.ui.platform.ComposeView(context).drawCanvas {
                drawLine(
                    start = Offset(x - radius * 2, y),
                    end = Offset(x + radius * 2, y),
                    paint = paint.copy(strokeWidth = 4f)
                )
            }
        }
        else -> {
            drawCircle(
                center = Offset(x, y),
                radius = radius,
                paint = paint
            )
        }
    }
}

/**
 * Weather Particle data class for animation
 */
private data class WeatherParticle(
    val color: Color,
    val size: Float,
    val speed: Float,
    val lifetime: Float
) {
    val x = Animatable(size) // Will be animated
    val y = Animatable(size)
    val opacity = Animatable(1f)
}

/**
 * Animated sky gradient composable
 */
@Composable
fun AnimatedSkyGradient(
    topColor: Color,
    bottomColor: Color,
    progress: Float = 0f
) {
    val effectiveTopColor = animateColorAsState(
        targetColor = topColor,
        animation = rememberInfiniteTransition()
            .animateColor(
                targetColor = bottomColor,
                duration = 6000.milliseconds
            )
    )
    val effectiveBottomColor = bottomColor

    androidx.compose.ui.platform.ComposeView.currentView?.drawCanvas {
        drawRect(
            color = effectiveTopColor.value,
            top = 0f,
            bottom = androidx.compose.ui.platform.ComposeView.currentView?.height / 2f
                ?: 800f
        )
        drawRect(
            color = effectiveBottomColor,
            top = androidx.compose.ui.platform.ComposeView.currentView?.height / 2f
                ?: 800f,
            bottom = androidx.compose.ui.platform.ComposeView.currentView?.height
                ?: 800f
        )
    }
}