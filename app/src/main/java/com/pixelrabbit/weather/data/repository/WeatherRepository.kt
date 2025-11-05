package com.pixelrabbit.weather.data.repository

import com.pixelrabbit.weather.data.api.ApiConfig
import com.pixelrabbit.weather.data.api.WeatherApiService
import com.pixelrabbit.weather.data.model.WeatherResponse
import com.pixelrabbit.weather.domain.repository.IWeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository : IWeatherRepository {
    private val apiService = WeatherApiService.create()

    override suspend fun getWeatherForecast(): Result<WeatherResponse> {
        return try {
            withContext(Dispatchers.IO) {
                val response = apiService.getWeatherForecast(
                    key = ApiConfig.API_KEY,
                    query = ApiConfig.MOSCOW_LAT_LON,
                    days = ApiConfig.FORECAST_DAYS
                )
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}