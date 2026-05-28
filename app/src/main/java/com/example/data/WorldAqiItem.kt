package com.example.data

import androidx.compose.ui.graphics.Color

data class WorldAqiItem(
    val cityName: String,
    val country: String,
    val continent: String,
    val aqi: Int,
    val pm25: Double,
    val pm10: Double,
    val dominantPollutant: String,
    val temperature: Int,
    val humidity: Int
) {
    val status: String
        get() = when {
            aqi <= 50 -> "Good"
            aqi <= 100 -> "Moderate"
            aqi <= 150 -> "Unhealthy for Sensitive Groups"
            aqi <= 200 -> "Unhealthy"
            aqi <= 300 -> "Very Unhealthy"
            else -> "Hazardous"
        }

    val healthRecommendation: String
        get() = when (status) {
            "Good" -> "Air quality is satisfactory, and air pollution poses little or no risk. Enjoy outdoor activities!"
            "Moderate" -> "Acceptable air quality. Extremely sensitive individuals should consider limit prolonged outdoor exertion."
            "Unhealthy for Sensitive Groups" -> "Members of sensitive groups (asthma, elderly) may experience health effects. Limit outdoor active duties."
            "Unhealthy" -> "Everyone may begin to experience health effects. Active children and adults should avoid prolonged outdoor exertion."
            "Very Unhealthy" -> "Health alert of increased risk: everyone may experience more serious health effects. Avoid outdoor activities."
            else -> "Health warning of emergency conditions! Entire population is more likely to be affected. Keep all windows closed."
        }

    val statusColor: Color
        get() = when (status) {
            "Good" -> Color(0xFF386A20) // Deep lush green
            "Moderate" -> Color(0xFFBC930A) // Clean contrast amber/yellow
            "Unhealthy for Sensitive Groups" -> Color(0xFFD84315) // Deep clay orange
            "Unhealthy" -> Color(0xFFC62828) // Distinct crimson red
            "Very Unhealthy" -> Color(0xFF6A1B9A) // Purple health alert
            else -> Color(0xFF4E0E2E) // Dark maroon/burgundy emergency
        }
}

object WorldAqiDataProvider {
    val worldCities = listOf(
        WorldAqiItem("Reykjavik", "Iceland", "Europe", 12, 2.4, 6.1, "O3", 9, 68),
        WorldAqiItem("Zurich", "Switzerland", "Europe", 28, 6.8, 11.2, "NO2", 18, 55),
        WorldAqiItem("New York", "United States", "North America", 45, 10.8, 18.5, "PM2.5", 22, 60),
        WorldAqiItem("Sydney", "Australia", "Oceania", 34, 8.1, 14.2, "O3", 21, 58),
        WorldAqiItem("Tokyo", "Japan", "Asia", 48, 11.5, 19.8, "PM2.5", 19, 62),
        WorldAqiItem("Singapore", "Singapore", "Asia", 56, 14.2, 26.5, "PM2.5", 30, 82),
        WorldAqiItem("Paris", "France", "Europe", 62, 16.5, 29.4, "NO2", 17, 70),
        WorldAqiItem("London", "United Kingdom", "Europe", 54, 13.9, 24.8, "NO2", 15, 74),
        WorldAqiItem("Berlin", "Germany", "Europe", 58, 15.1, 27.2, "PM10", 16, 60),
        WorldAqiItem("Los Angeles", "United States", "North America", 82, 27.1, 44.5, "O3", 24, 65),
        WorldAqiItem("Santiago", "Chile", "South America", 108, 38.4, 62.0, "PM2.5", 14, 50),
        WorldAqiItem("São Paulo", "Brazil", "South America", 88, 29.8, 51.3, "PM10", 20, 72),
        WorldAqiItem("Mexico City", "Mexico", "North America", 112, 40.2, 74.5, "O3", 21, 48),
        WorldAqiItem("Seoul", "South Korea", "Asia", 94, 32.5, 54.0, "PM2.5", 16, 52),
        WorldAqiItem("Johannesburg", "South Africa", "Africa", 78, 25.4, 48.0, "PM10", 15, 45),
        WorldAqiItem("Zhengzhou", "China", "Asia", 142, 52.8, 91.0, "PM2.5", 26, 58),
        WorldAqiItem("Jakarta", "Indonesia", "Asia", 156, 65.4, 104.5, "PM2.5", 31, 80),
        WorldAqiItem("Bangkok", "Thailand", "Asia", 125, 45.2, 82.1, "PM2.5", 33, 75),
        WorldAqiItem("Cairo", "Egypt", "Africa", 174, 85.0, 148.0, "PM10", 28, 42),
        WorldAqiItem("Beijing", "China", "Asia", 165, 78.5, 132.4, "PM2.5", 22, 50),
        WorldAqiItem("Mumbai", "India", "Asia", 148, 54.0, 96.2, "PM2.5", 30, 85),
        WorldAqiItem("New Delhi", "India", "Asia", 312, 262.5, 412.0, "PM2.5", 34, 40),
        WorldAqiItem("Ulaanbaatar", "Mongolia", "Asia", 245, 195.4, 308.2, "PM2.5", -2, 45),
        WorldAqiItem("Nairobi", "Kenya", "Africa", 64, 18.2, 32.4, "PM10", 23, 62),
        WorldAqiItem("Lima", "Peru", "South America", 118, 42.1, 78.5, "PM2.5", 18, 88)
    )
}
