package com.pixelrabbit.weather.di

import com.pixelrabbit.weather.data.repository.WeatherRepository
import com.pixelrabbit.weather.domain.repository.IWeatherRepository
import com.pixelrabbit.weather.presentation.viewmodel.WeatherViewModel

object AppModule {
    val weatherRepository: IWeatherRepository by lazy {
        WeatherRepository()
    }

    val weatherViewModel: WeatherViewModel by lazy {
        WeatherViewModel(weatherRepository)
    }
}