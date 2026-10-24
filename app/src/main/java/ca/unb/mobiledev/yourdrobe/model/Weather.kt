package ca.unb.mobiledev.yourdrobe.model

data class Weather (
    val currentTemperature: Double,
    val minTemperature: Double,
    val maxTemperature: Double,
    val precipitationProbability: Int,
    val condition: WeatherCondition,
    val maxWindSpeed: Double,
)

enum class WeatherCondition {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    RAINY,
    SNOWY,
    THUNDERSTORM,
    UNKNOWN
}