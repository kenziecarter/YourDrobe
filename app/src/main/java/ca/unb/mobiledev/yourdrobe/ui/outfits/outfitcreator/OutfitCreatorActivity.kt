package ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ca.unb.mobiledev.yourdrobe.R
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import android.widget.Button
import android.widget.EditText
import ca.unb.mobiledev.yourdrobe.data.ClothingDatabase
import ca.unb.mobiledev.yourdrobe.data.OutfitRepository
import ca.unb.mobiledev.yourdrobe.model.Outfit
import java.util.UUID
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts

class OutfitCreatorActivity : AppCompatActivity() {

    private val selectedClothingIds = mutableSetOf<String>()
    private lateinit var selectedClothingContainer: LinearLayout
    private lateinit var outfitNameInput: EditText
    private lateinit var saveOutfitButton: Button
    private var editingOutfitId: String? = null
    private var editingOutfitIsFavorite = false

    private val clothingSelectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == RESULT_OK) {
            val updatedIds = result.data
                ?.getStringArrayListExtra("selected_clothing_ids")

            if (updatedIds != null) {
                selectedClothingIds.clear()
                selectedClothingIds.addAll(updatedIds)

                loadSelectedClothing()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putStringArrayList(
            "selected_clothing_ids",
            ArrayList(selectedClothingIds)
        )

        outState.putString(
            "outfit_name",
            outfitNameInput.text.toString()
        )

        outState.putBoolean(
            "outfit_is_favorite",
            editingOutfitIsFavorite
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfit_creator)

        selectedClothingContainer = findViewById(R.id.selectedClothingContainer)

        val receivedIds = intent.getStringArrayListExtra("selected_clothing_ids")

        outfitNameInput = findViewById(R.id.outfitNameInput)
        saveOutfitButton = findViewById(R.id.saveOutfitButton)

        saveOutfitButton.setOnClickListener {
            saveOutfit()
        }

        val addMoreClothingButton =
            findViewById<Button>(R.id.addMoreClothingButton)

        addMoreClothingButton.setOnClickListener {
            val intent = Intent(
                this,
                OutfitClothingSelectionActivity::class.java
            )

            intent.putStringArrayListExtra(
                "selected_clothing_ids",
                ArrayList(selectedClothingIds)
            )

            intent.putExtra("editing_selection", true)

            clothingSelectionLauncher.launch(intent)
        }

        editingOutfitId = intent.getStringExtra("outfit_id")

        if (savedInstanceState != null) {
            val savedIds = savedInstanceState
                .getStringArrayList("selected_clothing_ids")

            outfitNameInput.setText(
                savedInstanceState.getString("outfit_name", "")
            )

            editingOutfitIsFavorite = savedInstanceState.getBoolean(
                "outfit_is_favorite",
                false
            )

            selectedClothingIds.clear()
            selectedClothingIds.addAll(savedIds ?: emptyList())

            loadSelectedClothing()

        } else if (editingOutfitId != null) {
            loadExistingOutfit()

        } else {
            if (receivedIds != null) {
                selectedClothingIds.addAll(receivedIds)
            }

            loadSelectedClothing()
        }

    }

    private fun loadExistingOutfit() {
        lifecycleScope.launch {
            try {
                val outfit = withContext(Dispatchers.IO) {
                    val database = ClothingDatabase.getDatabase(applicationContext)
                    val repository = OutfitRepository(database.outfitDao())

                    repository.getAll().find { it.id == editingOutfitId }
                }

                if (outfit == null) {
                    Toast.makeText(
                        this@OutfitCreatorActivity,
                        "Outfit could not be found",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@launch
                }

                outfitNameInput.setText(outfit.name)
                editingOutfitIsFavorite = outfit.isFavorite

                selectedClothingIds.clear()
                selectedClothingIds.addAll(outfit.items.map { it.id })

                saveOutfitButton.text = "Save Changes"

                loadSelectedClothing()

            } catch (e: Exception) {
                Toast.makeText(
                    this@OutfitCreatorActivity,
                    "Could not load outfit: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun loadSelectedClothing() {
        lifecycleScope.launch {
            try {
                val clothingItems = withContext(Dispatchers.IO) {
                    ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .getAll()
                        .filter { it.id in selectedClothingIds }
                }

                selectedClothingContainer.removeAllViews()

                for (item in clothingItems) {
                    selectedClothingContainer.addView(
                        createClothingPreview(item)
                    )
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@OutfitCreatorActivity,
                    "Could not load selected clothing: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createClothingPreview(item: ClothingItem): View {

        val itemLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 12, 0, 20)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val clothingImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.density * 220).toInt()
            )

            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.name
        }

        val imageFile = File(item.imageUri)

        if (imageFile.exists()) {
            clothingImage.setImageURI(Uri.fromFile(imageFile))
        } else {
            clothingImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        val itemName = TextView(this).apply {
            text = item.name
            textSize = 18f
            setPadding(0, 8, 0, 8)
        }

        itemLayout.addView(clothingImage)
        itemLayout.addView(itemName)

        return itemLayout
    }

    private fun saveOutfit() {
        val name = outfitNameInput.text.toString().trim()

        if (name.isBlank()) {
            outfitNameInput.error = "Please enter an outfit name"
            return
        }

        if (selectedClothingIds.isEmpty()) {
            Toast.makeText(
                this,
                "Please select at least one clothing item",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        saveOutfitButton.isEnabled = false

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {

                    val clothingItems = ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .getAll()
                        .filter { it.id in selectedClothingIds }

                    if (clothingItems.size != selectedClothingIds.size) {
                        throw IllegalStateException(
                            "Some selected clothing items could not be found"
                        )
                    }

                    val outfit = Outfit(
                        id = editingOutfitId ?: UUID.randomUUID().toString(),
                        name = name,
                        items = clothingItems,
                        isFavorite = if (editingOutfitId != null) {
                            editingOutfitIsFavorite
                        } else {
                            false
                        }
                    )

                    val database = ClothingDatabase.getDatabase(applicationContext)
                    val repository = OutfitRepository(database.outfitDao())

                    repository.insert(outfit)
                }

                Toast.makeText(
                    this@OutfitCreatorActivity,
                    "Outfit saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@OutfitCreatorActivity,
                    "Could not save outfit: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                saveOutfitButton.isEnabled = true
            }
        }
    }
}