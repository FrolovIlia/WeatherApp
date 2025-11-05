package com.pixelrabbit.weather.presentation.ui.components

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import com.pixelrabbit.weather.data.model.WeatherResponse
import java.text.SimpleDateFormat
import java.util.*

object WeatherItemViews {

    fun createCurrentWeatherView(context: Context, weatherData: WeatherResponse): LinearLayout {
        val current = weatherData.current
        val location = weatherData.location

        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
            elevation = 4f

            // Location
            addView(TextView(context).apply {
                text = "${location.name}, ${location.country}"
                textSize = 20f
                setTextColor(ContextCompat.getColor(context, android.R.color.black))
                gravity = Gravity.CENTER
                setPadding(16, 32, 16, 16)
            })

            // Temperature
            addView(TextView(context).apply {
                text = "${current.tempC.toInt()}°C"
                textSize = 48f
                setTextColor(ContextCompat.getColor(context, android.R.color.black))
                gravity = Gravity.CENTER
                setPadding(16, 16, 16, 16)
            })

            // Condition
            addView(TextView(context).apply {
                text = current.condition.text
                textSize = 18f
                setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                gravity = Gravity.CENTER
                setPadding(16, 0, 16, 16)
            })

            // Additional info
            val infoLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                weightSum = 3f
            }

            arrayOf(
                "Feels like: ${current.feelsLikeC.toInt()}°C",
                "Humidity: ${current.humidity}%",
                "Wind: ${current.windKph.toInt()} km/h"
            ).forEach { infoText ->
                infoLayout.addView(TextView(context).apply {
                    text = infoText
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    setPadding(8, 16, 8, 32)
                })
            }

            addView(infoLayout)
        }
    }

    fun formatTime(dateTime: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val date = inputFormat.parse(dateTime)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateTime.substring(11, 16)
        }
    }

    fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }
}