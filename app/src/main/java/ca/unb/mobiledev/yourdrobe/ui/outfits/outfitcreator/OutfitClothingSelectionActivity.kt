package ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ca.unb.mobiledev.yourdrobe.R
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class OutfitClothingSelectionActivity : AppCompatActivity() {

    private lateinit var wardrobeItemsContainer: LinearLayout
    private lateinit var emptyWardrobeMessage: TextView
    private val selectedClothingIds = mutableSetOf<String>()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putStringArrayList(
            "selected_clothing_ids",
            ArrayList(selectedClothingIds)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_outfit_clothing_selection)

        wardrobeItemsContainer = findViewById(R.id.wardrobeItemsContainer)
        emptyWardrobeMessage = findViewById(R.id.emptyWardrobeMessage)

        val restoredIds = if (savedInstanceState != null) {
            savedInstanceState.getStringArrayList("selected_clothing_ids")
        } else {
            intent.getStringArrayListExtra("selected_clothing_ids")
        }

        selectedClothingIds.clear()
        selectedClothingIds.addAll(restoredIds ?: emptyList())

        val doneButton = findViewById<Button>(R.id.doneButton)

        doneButton.setOnClickListener {

            if (selectedClothingIds.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please select at least one clothing item.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val resultIntent = Intent().apply {
                putStringArrayListExtra(
                    "selected_clothing_ids",
                    ArrayList(selectedClothingIds)
                )
            }

            if (intent.getBooleanExtra("editing_selection", false)) {
                setResult(RESULT_OK, resultIntent)
                finish()
            } else {
                resultIntent.setClass(
                    this,
                    OutfitCreatorActivity::class.java
                )
                startActivity(resultIntent)
                finish()
            }
        }

        updateDoneButton()

        loadClothingItems()
    }

    private fun toggleSelection(item: ClothingItem) {
        if (selectedClothingIds.contains(item.id)) {
            selectedClothingIds.remove(item.id)
        } else {
            selectedClothingIds.add(item.id)
        }

        updateDoneButton()
    }

    private fun updateDoneButton() {
        val doneButton = findViewById<Button>(R.id.doneButton)
        doneButton.text = "Done (${selectedClothingIds.size} selected)"
    }

    private fun loadClothingItems() {
        lifecycleScope.launch {
            try {
                val clothingItems = withContext(Dispatchers.IO) {
                    ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .getAll()
                }

                wardrobeItemsContainer.removeAllViews()

                if (clothingItems.isEmpty()) {
                    emptyWardrobeMessage.text = "Your wardrobe is empty."
                    emptyWardrobeMessage.visibility = View.VISIBLE
                } else {
                    emptyWardrobeMessage.visibility = View.GONE

                    displayClothingByCategory(clothingItems)
                }

            } catch (e: Exception) {
                emptyWardrobeMessage.text =
                    "Could not load your wardrobe: ${e.localizedMessage}"
                emptyWardrobeMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun displayClothingByCategory(clothingItems: List<ClothingItem>) {

        val itemsByCategory = clothingItems.groupBy { it.category }

        for (category in ClothingCategory.entries) {

            val itemsInCategory = itemsByCategory[category] ?: emptyList()

            val sectionContent = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
            }

            val categoryText = TextView(this).apply {
                text = "▸ ${category.displayName} (${itemsInCategory.size})"
                textSize = 22f
                setPadding(0, 32, 0, 8)
            }

            categoryText.setOnClickListener {
                if (sectionContent.visibility == View.GONE) {
                    sectionContent.visibility = View.VISIBLE
                    categoryText.text =
                        "▾ ${category.displayName} (${itemsInCategory.size})"
                } else {
                    sectionContent.visibility = View.GONE
                    categoryText.text =
                        "▸ ${category.displayName} (${itemsInCategory.size})"
                }
            }

            if (itemsInCategory.isEmpty()) {
                val emptyText = TextView(this).apply {
                    text = "No items yet"
                    textSize = 14f
                    setPadding(0, 4, 0, 16)
                }

                sectionContent.addView(emptyText)

            } else {
                for (item in itemsInCategory) {
                    sectionContent.addView(createItemView(item))
                }
            }

            wardrobeItemsContainer.addView(categoryText)
            wardrobeItemsContainer.addView(sectionContent)
        }
    }

    private fun createItemView(item: ClothingItem): View {

        val itemLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 12, 0, 20)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val screenWidth = resources.displayMetrics.widthPixels -
                (resources.displayMetrics.density * 32).toInt()

        val clothingImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                screenWidth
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

        val itemText = TextView(this).apply {
            text = item.name
            textSize = 18f
            setPadding(0, 8, 0, 8)
        }

        val selectionIndicator = TextView(this).apply {
            textSize = 18f
            setPadding(0, 8, 0, 8)
        }

        fun updateSelectionAppearance() {
            val isSelected = selectedClothingIds.contains(item.id)

            selectionIndicator.text = if (isSelected) {
                "✓ Selected"
            } else {
                "○ Tap to select"
            }

            selectionIndicator.setTextColor(
                if (isSelected) {
                    android.graphics.Color.rgb(103, 58, 183)
                } else {
                    android.graphics.Color.GRAY
                }
            )
        }

        itemLayout.setOnClickListener {
            toggleSelection(item)
            updateSelectionAppearance()
        }

        itemLayout.addView(clothingImage)
        itemLayout.addView(itemText)
        itemLayout.addView(selectionIndicator)

        updateSelectionAppearance()

        return itemLayout
    }


}