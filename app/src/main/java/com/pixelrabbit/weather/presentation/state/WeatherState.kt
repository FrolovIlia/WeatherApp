package com.pixelrabbit.weather.presentation.state

import com.pixelrabbit.weather.data.model.WeatherResponse

sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val weatherData: WeatherResponse) : WeatherState()
    data class Error(val message: String) : WeatherState()
}