package com.pixelrabbit.weather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelrabbit.weather.domain.repository.IWeatherRepository
import com.pixelrabbit.weather.presentation.state.WeatherState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: IWeatherRepository
) : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    init {
        loadWeatherData()
    }

    fun loadWeatherData() {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            val result = repository.getWeatherForecast()
            result.onSuccess { weatherData ->
                _weatherState.value = WeatherState.Success(weatherData)
            }.onFailure { exception ->
                _weatherState.value = WeatherState.Error(exception.message ?: "Unknown error")
            }
        }
    }
}