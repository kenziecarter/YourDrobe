package ca.unb.mobiledev.yourdrobe.data.weather

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,weather_code",
        @Query("daily") daily: String =
            "temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max",
        @Query("timezone") timezone: String = "America/Moncton",
        @Query("forecast_days") forecastDays: Int = 1
    ): WeatherResponse
}