package com.pixelrabbit.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Загрузка погоды...",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is WeatherState.Success -> {
            WeatherContent(
                weatherData = state.weatherData,
                onRefresh = { viewModel.loadWeatherData() }
            )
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
fun WeatherContent(weatherData: WeatherResponse, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        LocationHeader(
            location = "${weatherData.location.name}, ${weatherData.location.country}",
            onRefresh = onRefresh
        )

        CurrentWeatherSection(weatherData)
        Spacer(modifier = Modifier.height(24.dp))

        HourlyForecastSection(weatherData.forecast.forecastDays.first().hours)
        Spacer(modifier = Modifier.height(24.dp))

        ThreeDayForecastSection(weatherData.forecast.forecastDays)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun LocationHeader(location: String, onRefresh: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Погода",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = location,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.medium)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Обновить",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CurrentWeatherSection(weatherData: WeatherResponse) {
    val current = weatherData.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${current.tempC.toInt()}°",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 72.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getWeatherEmoji(current.condition.text),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = translateCondition(current.condition.text),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WeatherDetailCard(
                    title = "Ощущается",
                    value = "${current.feelsLikeC.toInt()}°",
                    emoji = "🌡️"
                )
                WeatherDetailCard(
                    title = "Влажность",
                    value = "${current.humidity}%",
                    emoji = "💧"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WeatherDetailCard(
                    title = "Ветер",
                    value = "${current.windKph.toInt()} км/ч",
                    emoji = "💨"
                )
                WeatherDetailCard(
                    title = "Давление",
                    value = "1013 гПа",
                    emoji = "🌡️"
                )
            }
        }
    }
}

@Composable
fun WeatherDetailCard(title: String, value: String, emoji: String) {
    Card(
        modifier = Modifier
            .height(100.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HourlyForecastSection(hours: List<WeatherResponse.Hour>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Почасовой прогноз",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                hours.take(12).forEach { hour ->
                    HourlyForecastItem(hour = hour)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Температура в течение дня",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            TemperatureChart(hours.take(12))
        }
    }
}

@Composable
fun HourlyForecastItem(hour: WeatherResponse.Hour) {
    Card(
        modifier = Modifier.width(80.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatTime(hour.time),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = getWeatherEmoji(hour.condition.text),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${hour.tempC.toInt()}°",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = translateCondition(hour.condition.text),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun TemperatureChart(hours: List<WeatherResponse.Hour>) {
    val temperatures = hours.map { it.tempC.toInt() }
    val maxTemp = temperatures.maxOrNull() ?: 0
    val minTemp = temperatures.minOrNull() ?: 0

    Column {
        Text(
            text = "График температуры (°C)",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .horizontalScroll(rememberScrollState())
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small
                )
                .padding(vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                hours.forEachIndexed { index, hour ->
                    val temp = hour.tempC.toInt()
                    val height = (temp - minTemp + 5).coerceAtLeast(10) // Минимальная высота

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(35.dp)
                            .padding(horizontal = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(25.dp)
                                .height(height.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.small
                                )
                        )

                        Text(
                            text = "$temp°",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        if (index % 3 == 0) {
                            Text(
                                text = formatTime(hour.time),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "← прокрутите →",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ThreeDayForecastSection(forecastDays: List<WeatherResponse.ForecastDay>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Прогноз на 3 дня",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            forecastDays.forEachIndexed { index, day ->
                DailyForecastItem(day = day, isToday = index == 0)
                if (index < forecastDays.size - 1) {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyForecastItem(day: WeatherResponse.ForecastDay, isToday: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isToday) "Сегодня" else formatDate(day.date),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = translateCondition(day.day.condition.text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = getWeatherEmoji(day.day.condition.text),
                style = MaterialTheme.typography.titleLarge
            )

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${day.day.maxTempC.toInt()}°",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${day.day.minTempC.toInt()}°",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
                text = "😕",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Не удалось загрузить погоду",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Попробовать снова")
            }
        }
    }
}

private fun formatTime(dateTime: String): String {
    return try {
        dateTime.substring(11, 16)
    } catch (e: Exception) {
        dateTime
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale("ru"))
        val outputFormat = SimpleDateFormat("EEE, d MMM", Locale("ru"))
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date()).replaceFirstChar { it.uppercase() }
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

private fun translateCondition(condition: String): String {
    return when {
        condition.contains("sunny", ignoreCase = true) -> "Солнечно"
        condition.contains("clear", ignoreCase = true) -> "Ясно"
        condition.contains("partly cloudy", ignoreCase = true) -> "Переменная облачность"
        condition.contains("cloud", ignoreCase = true) -> "Облачно"
        condition.contains("overcast", ignoreCase = true) -> "Пасмурно"
        condition.contains("rain", ignoreCase = true) -> "Дождь"
        condition.contains("drizzle", ignoreCase = true) -> "Морось"
        condition.contains("snow", ignoreCase = true) -> "Снег"
        condition.contains("storm", ignoreCase = true) -> "Гроза"
        condition.contains("thunder", ignoreCase = true) -> "Гроза"
        condition.contains("fog", ignoreCase = true) -> "Туман"
        condition.contains("mist", ignoreCase = true) -> "Дымка"
        condition.contains("wind", ignoreCase = true) -> "Ветрено"
        else -> condition
    }
}