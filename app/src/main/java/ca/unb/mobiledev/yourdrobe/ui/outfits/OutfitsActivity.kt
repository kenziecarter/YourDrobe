package ca.unb.mobiledev.yourdrobe.ui.outfits

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Typeface
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ca.unb.mobiledev.yourdrobe.R
import ca.unb.mobiledev.yourdrobe.data.ClothingDatabase
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.data.OutfitRepository
import ca.unb.mobiledev.yourdrobe.model.Outfit
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.domain.recommendation.OutfitRecommendationEngine
import ca.unb.mobiledev.yourdrobe.domain.recommendation.ScoredOutfit
import ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator.OutfitClothingSelectionActivity
import ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator.OutfitCreatorActivity
import ca.unb.mobiledev.yourdrobe.utils.ImageUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import ca.unb.mobiledev.yourdrobe.data.weather.WeatherProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job

class OutfitsActivity : AppCompatActivity() {

    private lateinit var savedOutfitsContainer: LinearLayout
    private lateinit var emptyOutfitsMessage: TextView

    private lateinit var recommendationsContainer: LinearLayout
    private lateinit var emptyRecommendationsMessage: TextView
    private lateinit var loadingMessage: TextView
    private lateinit var refreshButton: MaterialButton

    private var recommendationJob: Job? = null

    private val recommendationEngine = OutfitRecommendationEngine()

    private val primaryColor by lazy {
        ContextCompat.getColor(this, R.color.primary)
    }

    private val accentColor by lazy {
        ContextCompat.getColor(this, R.color.accent)
    }

    private val backgroundColor by lazy {
        ContextCompat.getColor(this, R.color.background)
    }

    private val surfaceColor by lazy {
        ContextCompat.getColor(this, R.color.surface)
    }

    private val textPrimaryColor by lazy {
        ContextCompat.getColor(this, R.color.text_primary)
    }

    private val textSecondaryColor by lazy {
        ContextCompat.getColor(this, R.color.text_secondary)
    }

    private val dividerColor by lazy {
        ContextCompat.getColor(this, R.color.divider)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_outfits)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        savedOutfitsContainer = findViewById(R.id.savedOutfitsContainer)
        emptyOutfitsMessage = findViewById(R.id.emptyOutfitsMessage)

        recommendationsContainer = findViewById(R.id.recommendationsContainer)
        emptyRecommendationsMessage = findViewById(R.id.emptyRecommendationsMessage)
        loadingMessage = findViewById(R.id.loadingMessage)
        refreshButton = findViewById(R.id.refreshButton)

        findViewById<MaterialButton>(R.id.addOutfitButton).setOnClickListener {
            startActivity(
                Intent(this, OutfitClothingSelectionActivity::class.java)
            )
        }

        refreshButton.setOnClickListener {
            loadRecommendations()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                WeatherProvider.temperature.collect {
                    loadRecommendations()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadSavedOutfits()
    }

    // SAVED OUTFITS

    private fun loadSavedOutfits() {
        lifecycleScope.launch {
            try {
                val outfits = withContext(Dispatchers.IO) {
                    val database = ClothingDatabase.getDatabase(applicationContext)
                    val repository = OutfitRepository(database.outfitDao())
                    repository.getAll()
                }

                savedOutfitsContainer.removeAllViews()

                if (outfits.isEmpty()) {
                    emptyOutfitsMessage.visibility = View.VISIBLE
                } else {
                    emptyOutfitsMessage.visibility = View.GONE

                    outfits.forEach { outfit ->
                        savedOutfitsContainer.addView(
                            createSavedOutfitCard(outfit)
                        )
                    }
                }

            } catch (e: Exception) {
                emptyOutfitsMessage.text =
                    "Could not load outfits: ${e.localizedMessage}"
                emptyOutfitsMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun createSavedOutfitCard(outfit: Outfit): View {

        val card = MaterialCardView(this).apply {
            radius = dp(18).toFloat()
            cardElevation = dp(2).toFloat()
            setCardBackgroundColor(surfaceColor)
            strokeWidth = dp(1)
            strokeColor = dividerColor

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(16)
            }
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val outfitName = TextView(this).apply {
            text = outfit.name
            textSize = 18f
            setTextColor(primaryColor)
            setTypeface(null, Typeface.BOLD)
        }

        val itemCount = TextView(this).apply {
            text = "${outfit.items.size} clothing items"
            textSize = 13f
            setTextColor(textSecondaryColor)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(4)
                bottomMargin = dp(12)
            }
        }

        content.addView(outfitName)
        content.addView(itemCount)
        content.addView(createSavedOutfitImageRow(outfit))

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(14)
            }
        }

        val editButton = MaterialButton(this).apply {
            text = "Edit"
            setTextColor(primaryColor)
            backgroundTintList =
                android.content.res.ColorStateList.valueOf(accentColor)
        }

        editButton.setOnClickListener {
            val intent = Intent(this, OutfitCreatorActivity::class.java)
            intent.putExtra("outfit_id", outfit.id)
            startActivity(intent)
        }

        val deleteButton = MaterialButton(this).apply {
            text = "Delete"
            setTextColor(primaryColor)
            backgroundTintList =
                android.content.res.ColorStateList.valueOf(backgroundColor)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(8)
            }
        }

        deleteButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Outfit")
                .setMessage("Are you sure you want to delete '${outfit.name}'?")
                .setPositiveButton("Delete") { _, _ ->
                    deleteOutfit(outfit)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        buttonRow.addView(editButton)
        buttonRow.addView(deleteButton)

        content.addView(buttonRow)
        card.addView(content)

        return card
    }

    private fun createSavedOutfitImageRow(outfit: Outfit): View {

        val scrollView = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val imageRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val imageSize = dp(100)
        val imageMargin = dp(8)

        for (item in outfit.items) {
            val imageView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    imageSize,
                    imageSize
                ).apply {
                    marginEnd = imageMargin
                }

                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = item.name
                setBackgroundColor(backgroundColor)
            }

            val imageFile = File(item.imageUri)

            if (imageFile.exists()) {
                imageView.setImageURI(Uri.fromFile(imageFile))
            } else {
                imageView.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }

            imageRow.addView(imageView)
        }

        scrollView.addView(imageRow)
        return scrollView
    }

    private fun deleteOutfit(outfit: Outfit) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val database = ClothingDatabase.getDatabase(applicationContext)
                    val repository = OutfitRepository(database.outfitDao())
                    repository.delete(outfit)
                }

                Toast.makeText(
                    this@OutfitsActivity,
                    "Outfit deleted",
                    Toast.LENGTH_SHORT
                ).show()

                loadSavedOutfits()

            } catch (e: Exception) {
                Toast.makeText(
                    this@OutfitsActivity,
                    "Could not delete outfit: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // OUTFIT RECOMMENDATIONS

    private fun loadRecommendations() {

        recommendationJob?.cancel()
        refreshButton.isEnabled = false
        refreshButton.text = "Refreshing..."

        loadingMessage.visibility = View.VISIBLE
        emptyRecommendationsMessage.visibility = View.GONE
        recommendationsContainer.visibility = View.GONE

        recommendationJob = lifecycleScope.launch {
            try {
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

                recommendationsContainer.removeAllViews()

                if (recommendations.isEmpty()) {
                    showEmptyRecommendationMessage(wardrobe)
                } else {
                    emptyRecommendationsMessage.visibility = View.GONE
                    recommendationsContainer.visibility = View.VISIBLE

                    recommendations.forEachIndexed { index, recommendation ->
                        recommendationsContainer.addView(
                            createRecommendationCard(
                                recommendation,
                                index + 1
                            )
                        )
                    }
                }

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyRecommendationsMessage.text =
                    "Unable to generate outfit recommendations. " +
                            (e.localizedMessage ?: "Please try again.")

                emptyRecommendationsMessage.visibility = View.VISIBLE
                recommendationsContainer.visibility = View.GONE

            } finally {
                loadingMessage.visibility = View.GONE
                refreshButton.isEnabled = true
                refreshButton.text = "Refresh Recommendations"
            }
        }
    }

    private fun showEmptyRecommendationMessage(
        wardrobe: List<ClothingItem>
    ) {
        emptyRecommendationsMessage.text =
            if (!recommendationEngine.hasRequiredClothing(wardrobe)) {
                "Add at least one available top, one bottom, " +
                        "and one pair of shoes to get started."
            } else {
                "No matching outfits found with your available clothing. " +
                        "Try adding more clothing combinations."
            }

        emptyRecommendationsMessage.visibility = View.VISIBLE
        recommendationsContainer.visibility = View.GONE
    }

    private fun createRecommendationCard(
        recommendation: ScoredOutfit,
        outfitNumber: Int
    ): View {

        val card = MaterialCardView(this).apply {
            radius = dp(18).toFloat()
            cardElevation = dp(2).toFloat()
            setCardBackgroundColor(surfaceColor)
            strokeWidth = dp(1)
            strokeColor = dividerColor

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
                bottomMargin = dp(16)
            }
        }

        val cardContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val headingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val outfitTitle = TextView(this).apply {
            text = "Outfit $outfitNumber"
            textSize = 18f
            setTextColor(primaryColor)
            setTypeface(null, Typeface.BOLD)

            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val scoreText = TextView(this).apply {
            text = "${recommendation.score}% match"
            textSize = 13f
            setTextColor(primaryColor)
            setTypeface(null, Typeface.BOLD)
            setBackgroundColor(accentColor)
            setPadding(dp(12), dp(7), dp(12), dp(7))
        }

        headingRow.addView(outfitTitle)
        headingRow.addView(scoreText)
        cardContent.addView(headingRow)

        val clothingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        }

        recommendation.outfit.items.forEach { item ->

            val clothingColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = dp(4)
                    marginEnd = dp(4)
                }
            }

            val clothingImage = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(110)
                )

                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(backgroundColor)
                contentDescription = item.name
                setImageResource(android.R.drawable.ic_menu_gallery)
            }

            loadClothingImage(item, clothingImage)

            val clothingLabel = TextView(this).apply {
                text = item.category.displayName
                textSize = 12f
                setTextColor(textSecondaryColor)
                setPadding(dp(2), dp(8), dp(2), dp(3))
            }

            val clothingName = TextView(this).apply {
                text = item.name
                textSize = 12f
                setTextColor(textPrimaryColor)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                maxLines = 2
                minHeight = dp(36)
            }

            clothingColumn.addView(clothingImage)
            clothingColumn.addView(clothingLabel)
            clothingColumn.addView(clothingName)

            clothingRow.addView(clothingColumn)
        }

        cardContent.addView(clothingRow)
        val saveButton = MaterialButton(this).apply {
            text = "Save Outfit"
            isAllCaps = false
            textSize = 14f

            setTextColor(android.graphics.Color.WHITE)

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(primaryColor)

            cornerRadius = dp(12)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
            }
        }

        saveButton.setOnClickListener {
            val intent = Intent(
                this,
                OutfitCreatorActivity::class.java
            )

            intent.putStringArrayListExtra(
                "selected_clothing_ids",
                ArrayList(recommendation.outfit.items.map { it.id })
            )

            startActivity(intent)
        }

        cardContent.addView(saveButton)
        card.addView(cardContent)

        return card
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

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
