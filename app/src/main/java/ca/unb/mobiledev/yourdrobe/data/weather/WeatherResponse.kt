package ca.unb.mobiledev.yourdrobe.data.weather

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val current: CurrentWeatherResponse,
    val daily: DailyWeatherResponse
)

data class CurrentWeatherResponse(
    @SerializedName("temperature_2m")
    val temperature: Double,

    @SerializedName("weather_code")
    val weatherCode: Int
)

data class DailyWeatherResponse(
    @SerializedName("temperature_2m_max")
    val maxTemperature: List<Double>,

    @SerializedName("temperature_2m_min")
    val minTemperature: List<Double>,

    @SerializedName("precipitation_probability_max")
    val precipitationProbability: List<Int>,

    @SerializedName("wind_speed_10m_max")
    val maxWindSpeed: List<Double>
)

data class WeatherLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double
)