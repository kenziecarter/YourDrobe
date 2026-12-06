package ca.unb.mobiledev.yourdrobe

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherLocation
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherRepository
import ca.unb.mobiledev.yourdrobe.ui.creator.CreatorActivity
import ca.unb.mobiledev.yourdrobe.ui.outfits.OutfitsActivity
import ca.unb.mobiledev.yourdrobe.ui.wardrobe.WardrobeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.resume
import android.view.View
import android.widget.LinearLayout
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.domain.recommendation.OutfitRecommendationEngine
import ca.unb.mobiledev.yourdrobe.model.Outfit
import android.view.Gravity
import android.widget.ImageView
import android.graphics.Typeface
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.utils.ImageUtils
import java.io.File
import ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator.OutfitCreatorActivity
import kotlinx.coroutines.Job
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherProvider

class MainActivity : AppCompatActivity() {

    private val weatherRepository = WeatherRepository()
    private lateinit var weatherText: TextView
    private val recommendationEngine = OutfitRecommendationEngine()

    private lateinit var recommendedOutfitContainer: LinearLayout
    private lateinit var outfitPlaceholder: TextView

    private var recommendedOutfit: Outfit? = null
    private var recommendationJob: Job? = null

    //Handles the answer from systems permission request
    private val locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            loadWeatherForCurrentLocation()
        } else {
            loadWeather(DEFAULT_LOCATION)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        recommendedOutfitContainer = findViewById(R.id.recommendedOutfitContainer)

        outfitPlaceholder = findViewById(R.id.outfitPlaceholder)

        weatherText = findViewById(R.id.weatherText)

        //Asking for permission on launch or straight to loading if already granted.
        if (hasLocationPermission()) {
            loadWeatherForCurrentLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        val wardrobeButton = findViewById<Button>(R.id.wardrobeButton)
        val outfitsButton = findViewById<Button>(R.id.outfitsButton)
        val creatorButton = findViewById<Button>(R.id.creatorButton)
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

        viewOutfitButton.setOnClickListener{
            startActivity(Intent(this, OutfitsActivity::class.java))
        } //this will likely have its own activity eventually, but this is good enough for now.

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }

    override fun onResume() {
        super.onResume()
        loadRecommendedOutfit()
    }

    private fun loadRecommendedOutfit() {
        recommendationJob?.cancel()

        recommendationJob = lifecycleScope.launch {
            try {
                outfitPlaceholder.text = "Finding outfit inspiration..."
                outfitPlaceholder.visibility = View.VISIBLE
                recommendedOutfitContainer.visibility = View.GONE

                val wardrobe = withContext(Dispatchers.IO) {
                    ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .getAll()
                }

                val temperature = WeatherProvider.currentTemperature

                val recommendations = withContext(Dispatchers.Default) {
                    recommendationEngine.generateOutfits(
                        wardrobe,
                        temperature
                    )
                }

                val outfit = recommendations.firstOrNull()?.outfit
                recommendedOutfit = outfit

                if (outfit == null) {
                    recommendedOutfitContainer.removeAllViews()

                    outfitPlaceholder.text =
                        if (!recommendationEngine.hasRequiredClothing(wardrobe)) {
                            "Add an available top, bottom, and pair of shoes to receive outfit recommendations."
                        } else {
                            "No matching outfits found. Try adding more clothing combinations."
                        }
                } else {
                    displayRecommendedOutfit(outfit)
                }

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                recommendedOutfit = null
                outfitPlaceholder.text = "Unable to load outfit inspiration."
                Log.e("MainActivity", "Could not load recommendation", e)
            }
        }
    }

    //True if user has granted location permission
    private fun hasLocationPermission(): Boolean = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    //Getting device coordinates and turning into city
    private fun loadWeatherForCurrentLocation() {
        lifecycleScope.launch {
            val location = getDeviceLocation()
            if (location == null) {
                Log.w("WeatherAPI", "No location available, using default")
                loadWeather(DEFAULT_LOCATION)
                return@launch
            }

            val name = getCityName(location.latitude, location.longitude) ?: "Your location"
            loadWeather(WeatherLocation(name, location.latitude, location.longitude))
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getDeviceLocation(): Location? {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        // Pick whichever location source is turned on and allowed (null if location is off)
        val provider = locationManager.getBestProvider(Criteria(), true) ?: return null

        return requestFreshLocation(locationManager, provider)
    }

    //
    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(
        locationManager: LocationManager,
        provider: String
    ): Location? {
        // Turns the callback-style API into one that just returns a value
        return suspendCancellableCoroutine { continuation ->
            // Stops the location request if the screen is closed before it finishes
            val cancellationSignal = CancellationSignal()
            continuation.invokeOnCancellation { cancellationSignal.cancel() }

            LocationManagerCompat.getCurrentLocation(
                locationManager,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(this)    // run the callback on the main thread
            ) { location ->
                continuation.resume(location)          // hand the result back
            }
        }
    }

    //Converts coordinates into a city name like "Fredericton"
    private suspend fun getCityName(latitude: Double, longitude: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(this@MainActivity)

                val addresses = geocoder.getFromLocation(latitude, longitude, 1)

                val firstAddress = addresses?.firstOrNull()
                firstAddress?.locality
            } catch (e: IOException) {
                null
            }
        }
    }

    //Original weather code but now gets passed in location parameter
    private fun loadWeather(location: WeatherLocation) {
        lifecycleScope.launch {
            try {
                val weather = weatherRepository.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                WeatherProvider.updateTemperature(
                    weather.currentTemperature.toDouble()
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

                Log.d("WeatherAPI", "Location: ${location.name} (${location.latitude}, ${location.longitude})")
                Log.d("WeatherAPI", "Current temperature: ${weather.currentTemperature}")
                Log.d("WeatherAPI", "Condition: ${weather.condition}")

                loadRecommendedOutfit()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WeatherAPI", "Failed to retrieve weather", e)
                weatherText.setText(R.string.weather_unavailable)
                WeatherProvider.updateTemperature(null)
                loadRecommendedOutfit()
            }
        }
    }

    //Used whenever the real location can't be obtained
    companion object {
        private val DEFAULT_LOCATION = WeatherLocation(
            name = "Fredericton",
            latitude = 45.9636,
            longitude = -66.6431
        )
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun createClothingPreview(item: ClothingItem): View {

        val clothingColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            }
        }

        val clothingImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(110)
            )

            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.name
            setBackgroundColor(getColor(R.color.background))
            setImageResource(android.R.drawable.ic_menu_gallery)
        }

        val clothingCategory = TextView(this).apply {
            text = item.category.displayName
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.text_secondary))
            setPadding(dp(2), dp(8), dp(2), dp(3))
        }

        val clothingName = TextView(this).apply {
            text = item.name
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.text_primary))
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
            minHeight = dp(36)
        }

        loadClothingImage(item, clothingImage)

        clothingColumn.addView(clothingImage)
        clothingColumn.addView(clothingCategory)
        clothingColumn.addView(clothingName)

        return clothingColumn
    }

    private fun loadClothingImage(
        item: ClothingItem,
        imageView: ImageView
    ) {
        val imageFile = File(item.imageUri)

        if (!imageFile.exists()) return

        lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                ImageUtils.decodeClothingImage(
                    file = imageFile,
                    requiredWidth = dp(110),
                    requiredHeight = dp(110)
                )
            }

            if (bitmap != null && !isDestroyed) {
                imageView.setImageBitmap(bitmap)
            }
        }
    }

    private fun displayRecommendedOutfit(outfit: Outfit) {

        recommendedOutfitContainer.removeAllViews()

        for (item in outfit.items) {
            recommendedOutfitContainer.addView(
                createClothingPreview(item)
            )
        }

        outfitPlaceholder.visibility = View.GONE
        recommendedOutfitContainer.visibility = View.VISIBLE
    }
}