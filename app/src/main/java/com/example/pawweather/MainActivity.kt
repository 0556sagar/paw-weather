package com.example.pawweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsConfiguration
import com.example.pawweather.ui.PawWeatherScreen
import com.example.pawweather.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PawWeatherTheme {
                // Initialize view model
                val viewModel: WeatherViewModel = ViewModelProvider(this).get(WeatherViewModel::class.java)

                // Main screen
                PawWeatherScreen(viewModel = viewModel)
            }
        }
    }
}

/**
 * PawWeather Theme - Light/dark theme switching
 */
@Composable
fun PawWeatherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = when (darkTheme) {
            true -> MaterialScheme.dark(
                copy(
                    primary = Color(0xFF1E88E5),
                    secondary = Color(0xFF64B5F6),
                    surface = Color(0xFF1B2748),
                    background = Color(0xFF0B1026),
                )
            )
            false -> MaterialScheme.light(
                copy(
                    primary = Color(0xFF1E88E5),
                    secondary = Color(0xFF64B5F6),
                    surface = Color(0xFFF5F5F5),
                    background = Color(0xFFFFFFFF),
                )
            )
        },
        content = content
    )
}