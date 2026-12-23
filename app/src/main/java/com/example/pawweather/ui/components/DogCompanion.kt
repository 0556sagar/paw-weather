package com.example.pawweather.ui.components

import androidx.animation.core.*
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberClickable
import androidx.compose.material3.icons.*
import androidx.compose.material3.icons.contentDescription
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.invdp
import kotlin.math.*

/**
 * Dog Companion - Animated dog drawn on Canvas
 */
@Composable
fun DogCompanion(
    weatherCode: WeatherCode,
    isDay: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dogState by remember { mutableStateOf(DogState.Idle) }
    var jumpProgress by remember { Animatable(0f) }
    var tailProgress by remember { Animatable(0f) }
    var earProgress by remember { Animatable(0f) }

    // Tap interaction
    Box(
        modifier = modifier
            .size(120.dp)
            .clickable(remember { mutableStateOf(false) }) {
                dogState = DogState.Happy
                jumpProgress = Animatable(1f, tween(500))
                tailProgress = Animatable(1f, tween(300))
                // Cycle through dialogues
            }
    ) {
        // Dog container with speech bubble
        Column(
            modifier = Modifier
                .offset { offsetOfDog(weatherCode, isDay) }
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Speech bubble with reactive dialogue
            val dialogue by animateTextTransition(
                animation = rememberInfiniteTransition().duration(8000.milliseconds)
            ) {
                when (dogState) {
                    DogState.Idle -> getIdleDialogue(weatherCode, isDay)
                    DogState.Happy -> getHappyDialogue(weatherCode, isDay)
                    DogState.Cold -> getColdDialogue(weatherCode, isDay)
                    DogState.Rain -> getRainDialogue(weatherCode, isDay)
                    DogState.Night -> getNightDialogue(weatherCode, isDay)
                }
            }

            LiquidGlassSpeechBubble(
                text = dialogue,
                modifier = Modifier.size(wrapContentWidth, 40.dp)
            ) {
                // Empty - text is in the bubble
            }

            // Dog drawn on Canvas
            Canvas(
                modifier = Modifier
                    .size(100.dp, 120.dp)
                    .background(
                        Color.Transparent,
                        rememberBrushPolicy { true }
                    )
            ) {
                drawDogBody(dogState, jumpProgress)
                drawDogHead(dogState, jumpProgress)
                drawDogEars(dogState, earProgress)
                drawDogTail(tailProgress, weatherCode, isDay)
                drawDogAccessories(weatherCode, isDay)
            }
        }
    }
}

private data class DogState(
    val value: Int,
    object Idle : DogState(0),
    object Happy : DogState(1),
    object Cold : DogState(2),
    object Rain : DogState(3),
    object Night : DogState(4)
)

private fun getIdleDialogue(weatherCode: WeatherCode, isDay: Boolean): String {
    return when (weatherCode) {
        WeatherCode.CLEAR_DAY, WeatherCode.CLEAR_NIGHT -> if (isDay) {
            "Sunny skies! Perfect time for a walk in the park! 🐾"
        } else {
            "Quiet night... let's sleep softly. 🌙"
        }
        WeatherCode.CLOUDY, WeatherCode.FOG -> "A bit cloudy today... careful out there! 🌤️"
        WeatherCode.DRIZZLE, WeatherCode.LIGHT_RAIN -> "Whoa, it's raining! Don't forget your umbrella, hooman! ☔"
        WeatherCode.LIGHT_SNOW, WeatherCode.MODERATE_SNOW -> "Brrr, it's chilly out here! Let's stay cozy inside. 🧣"
        WeatherCode.SLEET_STORM, WeatherCode.THUNDERSTORM_RAIN -> "Air quality is a bit dusty today—take it easy outdoors! 😷"
        else -> "Hello there! 🐾"
    }
}

private fun getHappyDialogue(weatherCode: WeatherCode, isDay: Boolean): String {
    return when (weatherCode) {
        WeatherCode.CLEAR_DAY, WeatherCode.CLEAR_NIGHT -> if (isDay) {
            "Yay! Let's go play! 🎾"
        } else {
            "Night walk! So much fun! 🌙"
        }
        else -> "Great weather for adventure! 🐕"
    }
}

private fun getColdDialogue(weatherCode: WeatherCode, isDay: Boolean): String {
    return "Brrr! It's so cold! Let's cuddle inside! 🧣"
}

private fun getRainDialogue(weatherCode: WeatherCode, isDay: Boolean): String {
    return "Rain, rain! Don't forget your boots! 👢"
}

private fun getNightDialogue(weatherCode: WeatherCode, isDay: Boolean): String {
    return "Goodnight, hooman! 🌙"
}

private fun offsetOfDog(weatherCode: WeatherCode, isDay: Boolean): IntVector2 {
    // Base position - center bottom of screen area
    return IntVector2(0, 60)
}

/**
 * Draw dog body on Canvas
 */
private fun drawDogBody(dogState: DogState, jumpProgress: Animatable<Float>) {
    val paint = Paint()
    paint.color = Color("#FF6B49") // Cute dog fur color
    paint.style = Paint.Style.FILL
    paint.isAntiAlias = true

    // Body - main ellipse
    val bodyWidth = 60f
    val bodyHeight = 40f
    val bounce = if (dogState.value == DogState.Happy.value) 1f + jumpProgress.value * 0.5f else 1f

    Canvas(
        modifier = Modifier
    ) {
        // Body
        drawRoundRect(
            Rect(
                origin = Offset(20 * bounce, 30 * bounce),
                size = Size(bodyWidth * bounce, bodyHeight * bounce)
            ),
            corner = Radius(bodyHeight / 2f),
            paint = paint
        )

        // Head
        val headX = 5f * bounce
        val headY = 15f * bounce
        val headWidth = 35f * bounce
        val headHeight = 30f * bounce

        drawRoundRect(
            Rect(
                origin = Offset(headX, headY),
                size = Size(headWidth, headHeight)
            ),
            corner = Radius(headHeight / 2f),
            paint = paint
        )
    }
}

/**
 * Draw dog head details
 */
private fun drawDogHead(dogState: DogState, jumpProgress: Animatable<Float>) {
    // Eyes
    val eyeColor = if (dogState.value == DogState.Happy.value) Color.BLACK else Color("#888888")

    Canvas(modifier = Modifier.offset(Offset(12f, 12f))) {
        // Left eye
        drawCircle(
            center = Offset(0f, 0f),
            radius = 4f,
            paint = Paint().apply { color = eyeColor }
        )
        // Pupil
        drawCircle(
            center = Offset(0f, 0f),
            radius = 2f,
            paint = Paint().apply { color = Color.WHITE }
        )
    }

    Canvas(modifier = Modifier.offset(Offset(-12f, 12f))) {
        // Right eye
        drawCircle(
            center = Offset(0f, 0f),
            radius = 4f,
            paint = Paint().apply { color = eyeColor }
        )
        // Pupil
        drawCircle(
            center = Offset(0f, 0f),
            radius = 2f,
            paint = Paint().apply { color = Color.WHITE }
        )
    }
}

/**
 * Draw dog ears with subtle bounce
 */
private fun drawDogEars(dogState: DogState, earProgress: Animatable<Float>) {
    val earBounce = sin(earProgress.value * 3.14159) * 3f

    // Left ear
    Canvas(modifier = Modifier.offset(Offset(-8f, 5f))) {
        drawRoundRect(
            Rect(
                origin = Offset(0f, 0f),
                size = Size(15f + earBounce, 25f)
            ),
            corner = Radius(5f),
            paint = Paint().apply { color = Color("#FF6B49") }
        )
    }

    // Right ear
    Canvas(modifier = Modifier.offset(Offset(8f, 5f))) {
        drawRoundRect(
            Rect(
                origin = Offset(0f, 0f),
                size = Size(15f - earBounce, 25f)
            ),
            corner = Radius(5f),
            paint = Paint().apply { color = Color("#FF6B49") }
        )
    }
}

/**
 * Draw dog tail with wag animation
 */
private fun drawDogTail(tailProgress: Animatable<Float>, weatherCode: WeatherCode, isDay: Boolean) {
    val wagAngle = tailProgress.value * 90f // 0 to 90 degrees
    val paint = Paint().apply {
        color = Color("#FF6B49")
        strokeWidth = 6f
        style = Paint.Style.STROKE
        antiAlias = true
    }

    Canvas(modifier = Modifier.offset(Offset(55f, 25f))) {
        // Tail base
        drawCircle(
            center = Offset(0f, 0f),
            radius = 8f,
            paint = Paint().apply { color = Color("#FF6B49") }
        )
        // Tail wag line
        drawLine(
            start = Offset(0f, 0f),
            end = Offset(wagAngle.cos() * 30f, wagAngle.sin() * 30f),
            paint = paint
        )
    }
}

/**
 * Weather-adaptive accessories for the dog
 */
private fun drawDogAccessories(weatherCode: WeatherCode, isDay: Boolean) {
    when (weatherCode) {
        WeatherCode.CLEAR_DAY, WeatherCode.CLEAR_NIGHT -> {
            if (!isDay) {
                // Nightcap at night
                Canvas(modifier = Modifier.offset(Offset(-5f, -20f))) {
                    drawRoundRect(
                        Rect(origin = Offset(0f, 0f), size = Size(12f, 8f)),
                        corner = Radius(3f),
                        paint = Paint().apply { color = Color.WHITE }
                    )
                }
            }
        }
        WeatherCode.DRIZZLE, WeatherCode.LIGHT_RAIN, WeatherCode.MODERATE_RAIN, WeatherCode.HEAVY_RAIN -> {
            // Tiny umbrella
            Canvas(modifier = Modifier.offset(Offset(5f, -15f))) {
                drawRoundRect(
                    Rect(origin = Offset(0f, 0f), size = Size(15f, 10f)),
                    corner = Radius(3f),
                    paint = Paint().apply { color = Color.BLUE }
                )
                // Handle
                drawLine(
                    start = Offset(7f, 5f),
                    end = Offset(15f, 5f),
                    paint = Paint().apply { color = Color.BLUE; strokeWidth = 2f }
                )
            }
        }
        WeatherCode.LIGHT_SNOW, WeatherCode.MODERATE_SNOW, WeatherCode.HEAVY_SNOW -> {
            // Scarf
            Canvas(modifier = Modifier.offset(Offset(-15f, 25f))) {
                // Red scarf
                drawRoundRect(
                    Rect(origin = Offset(0f, 0f), size = Size(20f, 8f)),
                    corner = Radius(2f),
                    paint = Paint().apply { color = Color("#FF3366") }
                )
                // Knot details
                drawLine(
                    start = Offset(-5f, -2f),
                    end = Offset(5f, -2f),
                    paint = Paint().apply { color = Color.WHITE; strokeWidth = 2f }
                )
                drawLine(
                    start = Offset(-3f, 0f),
                    end = Offset(-3f, 4f),
                    paint = Paint().apply { color = Color.WHITE; strokeWidth = 2f }
                )
                drawLine(
                    start = Offset(3f, 0f),
                    end = Offset(3f, 4f),
                    paint = Paint().apply { color = Color.WHITE; strokeWidth = 2f }
                )
            }
        }
        WeatherCode.CLOUDY, WeatherCode.FOG -> {
            // Sunglasses during cloudy but not too dark
            if (isDay) {
                Canvas(modifier = Modifier.offset(Offset(-6f, 8f))) {
                    // Glasses frame - left
                    drawArc(
                        Rect(origin = Offset(-6f, 2f), size = Size(10f, 8f)),
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        paint = Paint().apply { color = Color.BLACK; strokeWidth = 2f }
                    )
                    drawArc(
                        Rect(origin = Offset(0f, 2f), size = Size(10f, 8f)),
                        startAngle = 45f,
                        sweepAngle = -90f,
                        useCenter = false,
                        paint = Paint().apply { color = Color.BLACK; strokeWidth = 2f }
                    )
                    // Glass lenses
                    drawCircle(center = Offset(-3f, 4f), radius = 3f, paint = Paint().apply { color = Color.LTGRAY })
                    drawCircle(center = Offset(3f, 4f), radius = 3f, paint = Paint().apply { color = Color.LTGRAY })
                }
                Canvas(modifier = Modifier.offset(Offset(6f, 8f))) {
                    drawArc(
                        Rect(origin = Offset(-4f, 2f), size = Size(10f, 8f)),
                        startAngle = 45f,
                        sweepAngle = -90f,
                        useCenter = false,
                        paint = Paint().apply { color = Color.BLACK; strokeWidth = 2f }
                    )
                    drawArc(
                        Rect(origin = Offset(0f, 2f), size = Size(10f, 8f)),
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        paint = Paint().apply { color = Color.BLACK; strokeWidth = 2f }
                    )
                    drawCircle(center = Offset(1f, 4f), radius = 3f, paint = Paint().apply { color = Color.LTGRAY })
                    drawCircle(center = Offset(-1f, 4f), radius = 3f, paint = Paint().apply { color = Color.LTGRAY })
                }
            }
        }
        else -> {}
    }
}

/**
 * Liquid Glass Speech Bubble
 */
@Composable
fun LiquidGlassSpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        spring = Spring.DampingRatioMediumBouncy
    )

    Box(
        modifier = modifier
            .background(
                Color.Transparent,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.12f)
                    )
                )
            )
            .padding(8.dp)
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(20.dp))
            .scale(scale)
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontSize = 11.sp,
            fontWeight = androidx.compose.ui.font.FontWeight.Normal,
            modifier = Modifier.padding(12.dp)
        )
    }
}