package com.example.pawweather.ui.viewmodel

import com.example.pawweather.data.models.*
import com.example.pawweather.data.repository.WeatherRepository
import com.example.pawweather.data.models.WeatherState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

class WeatherViewModel(private val repository: WeatherRepository = WeatherRepository()) : ViewModel() {

    // Private state
    private val _state = MutableStateFlow<WeatherState>(WeatherState.Initial)
    val state: StateFlow<WeatherState> = _state.asStateFlow()

    // Current location
    private var currentCity = "Current Location"

    // Initialize with city
    init {
        viewModelScope.launch {
            loadInitialWeather()
        }
    }

    private fun loadInitialWeather() {
        _state.value = WeatherState.Loading
        // Try to get weather for a default location (will be updated)
        repository.getWeatherByCity(currentCity).collect { weatherState ->
            _state.value = weatherState.copy(
                current = weatherState.current.copy(time = currentCity)
            )
        }
    }

    fun searchCity(city: String) {
        viewModelScope.launch {
            _state.value = WeatherState.Loading
            repository.getWeatherByCity(city).collect { weatherState ->
                _state.value = weatherState.copy(
                    current = weatherState.current.copy(time = city)
                )
            }
        }
    }

    fun setCurrentLocation(city: String) {
        currentCity = city
        loadInitialWeather()
    }

    // Convenience function to refresh weather
    fun refreshWeather() {
        viewModelScope.launch {
            _state.value = WeatherState.Loading
            repository.getWeatherByCity(currentCity).collect { weatherState ->
                _state.value = weatherState.copy(
                    current = weatherState.current.copy(time = currentCity)
                )
            }
        }
    }
}