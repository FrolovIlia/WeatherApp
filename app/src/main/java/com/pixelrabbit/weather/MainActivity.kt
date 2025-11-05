package com.pixelrabbit.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixelrabbit.weather.data.model.WeatherResponse
import com.pixelrabbit.weather.di.AppModule
import com.pixelrabbit.weather.presentation.state.WeatherState
import com.pixelrabbit.weather.presentation.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by lazy {
        AppModule.weatherViewModel
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                WeatherScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val weatherState by viewModel.weatherState.collectAsState()

    when (val state = weatherState) {
        is WeatherState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is WeatherState.Success -> {
            WeatherContent(weatherData = state.weatherData)
        }
        is WeatherState.Error -> {
            ErrorScreen(
                message = state.message,
                onRetry = { viewModel.loadWeatherData() }
            )
        }
    }
}

@Composable
fun WeatherContent(weatherData: WeatherResponse) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Current Weather
        CurrentWeatherSection(weatherData)
        Spacer(modifier = Modifier.height(24.dp))

        // Hourly Forecast
        HourlyForecastSection(weatherData.forecast.forecastDays.first().hours)
        Spacer(modifier = Modifier.height(24.dp))

        // 3-Day Forecast
        ThreeDayForecastSection(weatherData.forecast.forecastDays)
    }
}

@Composable
fun CurrentWeatherSection(weatherData: WeatherResponse) {
    val current = weatherData.current
    val location = weatherData.location

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Location
            Text(
                text = "${location.name}, ${location.country}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Temperature
            Text(
                text = "${current.tempC.toInt()}°C",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Weather Condition
            Text(
                text = current.condition.text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Additional Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherInfoItem(
                    title = "Feels like",
                    value = "${current.feelsLikeC.toInt()}°C"
                )
                WeatherInfoItem(
                    title = "Humidity",
                    value = "${current.humidity}%"
                )
                WeatherInfoItem(
                    title = "Wind",
                    value = "${current.windKph.toInt()} km/h"
                )
            }
        }
    }
}

@Composable
fun WeatherInfoItem(title: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun HourlyForecastSection(hours: List<WeatherResponse.Hour>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Hourly Forecast",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                hours.take(12).forEach { hour ->
                    HourlyForecastItem(hour = hour)
                }
            }
        }
    }
}

@Composable
fun HourlyForecastItem(hour: WeatherResponse.Hour) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(60.dp)
    ) {
        Text(
            text = formatTime(hour.time),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Weather icon (using text as emoji)
        Text(
            text = getWeatherEmoji(hour.condition.text),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${hour.tempC.toInt()}°",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ThreeDayForecastSection(forecastDays: List<WeatherResponse.ForecastDay>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "3-Day Forecast",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            forecastDays.forEachIndexed { index, day ->
                DailyForecastItem(day = day)
                if (index < forecastDays.size - 1) {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyForecastItem(day: WeatherResponse.ForecastDay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date
        Text(
            text = formatDate(day.date),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Weather icon
        Text(
            text = getWeatherEmoji(day.day.condition.text),
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Weather condition
        Text(
            text = day.day.condition.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.5f),
            maxLines = 1
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Temperature range
        Text(
            text = "${day.day.minTempC.toInt()}° / ${day.day.maxTempC.toInt()}°",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Unable to load weather data",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = "Try Again",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

// Utility functions
private fun formatTime(dateTime: String): String {
    return try {
        dateTime.substring(11, 16)
    } catch (e: Exception) {
        dateTime
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

private fun getWeatherEmoji(condition: String): String {
    return when {
        condition.contains("sunny", ignoreCase = true) -> "☀️"
        condition.contains("clear", ignoreCase = true) -> "☀️"
        condition.contains("cloud", ignoreCase = true) -> "☁️"
        condition.contains("overcast", ignoreCase = true) -> "☁️"
        condition.contains("rain", ignoreCase = true) -> "🌧️"
        condition.contains("drizzle", ignoreCase = true) -> "🌦️"
        condition.contains("snow", ignoreCase = true) -> "❄️"
        condition.contains("storm", ignoreCase = true) -> "⛈️"
        condition.contains("thunder", ignoreCase = true) -> "⛈️"
        condition.contains("fog", ignoreCase = true) -> "🌫️"
        condition.contains("mist", ignoreCase = true) -> "🌫️"
        condition.contains("wind", ignoreCase = true) -> "💨"
        else -> "🌈"
    }
}