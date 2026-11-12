package ca.unb.mobiledev.yourdrobe.ui.outfits

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.R
import ca.unb.mobiledev.yourdrobe.data.ClothingDatabase
import ca.unb.mobiledev.yourdrobe.data.OutfitRepository
import ca.unb.mobiledev.yourdrobe.model.Outfit
import ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator.OutfitClothingSelectionActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OutfitsActivity : AppCompatActivity() {

    private lateinit var outfitsContainer: LinearLayout
    private lateinit var emptyOutfitsMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfits)

        outfitsContainer = findViewById(R.id.outfitsContainer)
        emptyOutfitsMessage = findViewById(R.id.emptyOutfitsMessage)

        val addOutfitButton = findViewById<Button>(R.id.addOutfitButton)

        addOutfitButton.setOnClickListener {
            startActivity(
                Intent(this, OutfitClothingSelectionActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        loadOutfits()
    }

    private fun loadOutfits() {
        lifecycleScope.launch {
            try {
                val outfits = withContext(Dispatchers.IO) {
                    val database = ClothingDatabase.getDatabase(applicationContext)
                    val repository = OutfitRepository(database.outfitDao())
                    repository.getAll()
                }

                outfitsContainer.removeAllViews()

                if (outfits.isEmpty()) {
                    emptyOutfitsMessage.visibility = View.VISIBLE
                } else {
                    emptyOutfitsMessage.visibility = View.GONE

                    for (outfit in outfits) {
                        outfitsContainer.addView(createOutfitView(outfit))
                    }
                }

            } catch (e: Exception) {
                emptyOutfitsMessage.text =
                    "Could not load outfits: ${e.localizedMessage}"
                emptyOutfitsMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun createOutfitView(outfit: Outfit): View {

        val outfitLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 16, 0, 24)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val outfitName = TextView(this).apply {
            text = outfit.name
            textSize = 20f
        }

        val itemCount = TextView(this).apply {
            text = "${outfit.items.size} clothing items"
            textSize = 16f
        }

        outfitLayout.addView(outfitName)
        outfitLayout.addView(itemCount)

        return outfitLayout
    }
}