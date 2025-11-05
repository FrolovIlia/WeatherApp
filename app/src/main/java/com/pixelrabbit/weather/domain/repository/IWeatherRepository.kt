package com.pixelrabbit.weather.domain.repository

import com.pixelrabbit.weather.data.model.WeatherResponse

interface IWeatherRepository {
    suspend fun getWeatherForecast(): Result<WeatherResponse>
}