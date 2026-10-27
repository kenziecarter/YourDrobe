package ca.unb.mobiledev.yourdrobe.data.weather
import ca.unb.mobiledev.yourdrobe.model.Weather
import ca.unb.mobiledev.yourdrobe.model.WeatherCondition
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherRepository {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService =
        retrofit.create(WeatherApiService::class.java)

    suspend fun getWeather(
        latitude: Double,
        longitude: Double
    ): Weather {

        val response = apiService.getWeather(latitude, longitude)

        return Weather(
            currentTemperature = response.current.temperature,
            minTemperature = response.daily.minTemperature[0],
            maxTemperature = response.daily.maxTemperature[0],
            precipitationProbability =
                response.daily.precipitationProbability[0],
            condition = getWeatherCondition(response.current.weatherCode),
            maxWindSpeed = response.daily.maxWindSpeed[0]
        )
    }

    private fun getWeatherCondition(code: Int): WeatherCondition {
        return when (code) {
            0 -> WeatherCondition.CLEAR
            1, 2 -> WeatherCondition.PARTLY_CLOUDY
            3, 45, 48 -> WeatherCondition.CLOUDY
            in 51..67, in 80..82 -> WeatherCondition.RAINY
            in 71..77, in 85..86 -> WeatherCondition.SNOWY
            in 95..99 -> WeatherCondition.THUNDERSTORM
            else -> WeatherCondition.UNKNOWN
        }
    }
}