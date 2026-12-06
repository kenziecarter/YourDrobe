package ca.unb.mobiledev.yourdrobe.data.weather

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object WeatherProvider {

    private val _temperature = MutableStateFlow<Double?>(null)

    val temperature = _temperature.asStateFlow()

    val currentTemperature: Double?
        get() = _temperature.value

    fun updateTemperature(temperature: Double?) {
        _temperature.value = temperature?.takeIf {
            it.isFinite()
        }
    }
}