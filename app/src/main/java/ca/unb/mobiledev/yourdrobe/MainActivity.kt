package ca.unb.mobiledev.yourdrobe

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import ca.unb.mobiledev.yourdrobe.ui.wardrobe.WardrobeActivity
import ca.unb.mobiledev.yourdrobe.ui.outfits.OutfitsActivity
import ca.unb.mobiledev.yourdrobe.ui.creator.CreatorActivity
import ca.unb.mobiledev.yourdrobe.ui.settings.SettingsActivity
import android.util.Log
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherRepository
import kotlinx.coroutines.launch
import android.widget.TextView
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherLocation

class MainActivity : AppCompatActivity() {

    private val weatherRepository = WeatherRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val weatherText = findViewById<TextView>(R.id.weatherText)

        lifecycleScope.launch {
            try {
                val location = WeatherLocation(
                    name = "Fredericton",
                    latitude = 45.9636,
                    longitude = -66.6431
                )

                val weather = weatherRepository.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                weatherText.text = getString(
                    R.string.weather_display,
                    location.name,
                    weather.currentTemperature.toString(),
                    weather.condition.toString(),
                    weather.maxTemperature.toString(),
                    weather.minTemperature.toString(),
                    weather.precipitationProbability
                )

                Log.d("WeatherAPI", "Current temperature: ${weather.currentTemperature}")
                Log.d("WeatherAPI", "Minimum temperature: ${weather.minTemperature}")
                Log.d("WeatherAPI", "Maximum temperature: ${weather.maxTemperature}")
                Log.d("WeatherAPI", "Condition: ${weather.condition}")
                Log.d("WeatherAPI", "Precipitation probability: ${weather.precipitationProbability}%")
                Log.d("WeatherAPI", "Maximum wind speed: ${weather.maxWindSpeed} km/h")

            } catch (e: Exception) {
                Log.e("WeatherAPI", "Failed to retrieve weather", e)
                weatherText.setText(R.string.weather_unavailable)
            }
        }

        val wardrobeButton = findViewById<Button>(R.id.wardrobeButton)
        val outfitsButton = findViewById<Button>(R.id.outfitsButton)
        val creatorButton = findViewById<Button>(R.id.creatorButton)
        val settingsButton = findViewById<Button>(R.id.settingsButton)
        val viewOutfitButton = findViewById<Button>(R.id.viewOutfitButton)

        wardrobeButton.setOnClickListener {
            startActivity(Intent(this, WardrobeActivity::class.java))
        }

        outfitsButton.setOnClickListener {
            startActivity(Intent(this, OutfitsActivity::class.java))
        }

        creatorButton.setOnClickListener {
            startActivity(Intent(this, CreatorActivity::class.java))
        }

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        viewOutfitButton.setOnClickListener{
            startActivity(Intent(this, OutfitsActivity::class.java))
        } //this will likely have its own activity eventually, but this is good enough for now.

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }

}