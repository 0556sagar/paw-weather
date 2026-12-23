package com.example.pawweather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberClickable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px

/**
 * Liquid Glass Card - Translucent card with gradient specular highlight
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    elevation: Float = 8f,
    content: @Composable (Modifier) -> Unit
) {
    val brush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Column(
        modifier = modifier
            .background(
                Color.Transparent,
                brush
            )
            .padding(16.dp)
            .shadow(elevation = elevation, shape = RoundedCornerShape(24.dp))
    ) {
        content(Modifier.padding(8.dp))
    }
}

/**
 * Liquid Glass Button with spring-based press-scale bounce
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val bounceHeight by animateFloatAsState(
        targetValue = if (pressed) 4f else 0f,
        spring = Spring.DampingRatioMediumBouncy
    )

    Button(
        onClick = {
            pressed = true
            onClick()
            // Reset after animation
            pressed = false
        },
        modifier = modifier
            .background(
                Color.Transparent,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.06f)
                    )
                )
            )
            .padding(8.dp)
            .offset(y = bounceHeight)
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontWeight = androidx.compose.ui.font.FontWeight.Normal,
            modifier = Modifier.padding(12.dp)
        )
    }
}

/**
 * Liquid Glass Pill Button - Rounded button for actions
 */
@Composable
fun LiquidGlassPillButton(
    onClick: () -> Unit,
    icon: String,
    modifier: Modifier = Modifier,
) {
    var pressed by remember { mutableStateOf(false) }

    val bounceScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        spring = Spring.DampingRatioMediumBouncy
    )

    Box(
        modifier = modifier
            .clickable(onClick = {
                pressed = true
                onClick()
                pressed = false
            })
            .background(
                Color.Transparent,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .padding(8.dp)
            .size(48.dp)
            .border(1.dp, Brush.linearGradient(
                listOf(Color.White, Color.Transparent)
            ), RoundedCornerShape(24.dp))
            .scale(bounceScale)
    ) {
        // Icon placeholder - will be replaced with actual icon
        androidx.compose.material3.Icons.Default.Action.Menu
            .(painter = rememberImagePainter(data = fallback = androidx.compose.ui.graphics.Color.White))
            .contentDescription = null
    }
}

/**
 * Liquid Glass AQI Badge
 */
@Composable
fun AqiBadge(aqi: Int, modifier: Modifier = Modifier) {
    val (color, label) = when (aqi) {
        in 1..2 -> (Color(0xFF4CAF50), "Good")
        in 3..4 -> (Color(0xFFFFC107), "Moderate")
        in 5 -> (Color(0xFFFF5252), "Poor")
        else -> (Color(0xFF9E9E9E), "Unknown")
    }

    MaterialTheme { theme ->
        Chip(
            modifier = modifier
                .padding(4.dp)
                .background(
                    Color.White.copy(alpha = 0.20f),
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(1.dp, color, RoundedCornerShape(12.dp))
        ) {
            @Composable {
                Text(
                    text = label,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = androidx.compose.ui.font.FontWeight.Wormald
                )
            }
        }
    }
}