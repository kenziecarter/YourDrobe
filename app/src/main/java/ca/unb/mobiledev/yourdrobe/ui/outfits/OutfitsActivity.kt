package ca.unb.mobiledev.yourdrobe.ui.outfits

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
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
import ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator.OutfitCreatorActivity
import androidx.appcompat.app.AlertDialog
import android.net.Uri
import android.widget.ImageView
import android.widget.HorizontalScrollView
import java.io.File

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

        val editButton = Button(this).apply {
            text = "Edit"
        }

        editButton.setOnClickListener {
            val intent = Intent(
                this,
                OutfitCreatorActivity::class.java
            )

            intent.putExtra("outfit_id", outfit.id)

            startActivity(intent)
        }

        val deleteButton = Button(this).apply {
            text = "Delete"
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

        outfitLayout.addView(outfitName)
        outfitLayout.addView(itemCount)
        outfitLayout.addView(createOutfitImageRow(outfit))
        outfitLayout.addView(editButton)
        outfitLayout.addView(deleteButton)


        return outfitLayout
    }

    private fun createOutfitImageRow(outfit: Outfit): View {
        val scrollView = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val imageRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val imageSize = (resources.displayMetrics.density * 100).toInt()
        val imageMargin = (resources.displayMetrics.density * 8).toInt()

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

                loadOutfits()

            } catch (e: Exception) {
                Toast.makeText(
                    this@OutfitsActivity,
                    "Could not delete outfit: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}