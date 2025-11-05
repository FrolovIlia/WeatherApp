package com.pixelrabbit.weather.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("location") val location: Location,
    @SerializedName("current") val current: CurrentWeather,
    @SerializedName("forecast") val forecast: Forecast
) {
    data class Location(
        @SerializedName("name") val name: String,
        @SerializedName("region") val region: String,
        @SerializedName("country") val country: String
    )

    data class CurrentWeather(
        @SerializedName("temp_c") val tempC: Double,
        @SerializedName("condition") val condition: Condition,
        @SerializedName("wind_kph") val windKph: Double,
        @SerializedName("humidity") val humidity: Int,
        @SerializedName("feelslike_c") val feelsLikeC: Double
    )

    data class Condition(
        @SerializedName("text") val text: String,
        @SerializedName("icon") val icon: String
    )

    data class Forecast(
        @SerializedName("forecastday") val forecastDays: List<ForecastDay>
    )

    data class ForecastDay(
        @SerializedName("date") val date: String,
        @SerializedName("day") val day: Day,
        @SerializedName("hour") val hours: List<Hour>
    )

    data class Day(
        @SerializedName("maxtemp_c") val maxTempC: Double,
        @SerializedName("mintemp_c") val minTempC: Double,
        @SerializedName("condition") val condition: Condition
    )

    data class Hour(
        @SerializedName("time") val time: String,
        @SerializedName("temp_c") val tempC: Double,
        @SerializedName("condition") val condition: Condition
    )
}