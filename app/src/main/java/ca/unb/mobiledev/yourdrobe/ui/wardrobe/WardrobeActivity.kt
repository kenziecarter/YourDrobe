package ca.unb.mobiledev.yourdrobe.ui.wardrobe

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.R
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory

class WardrobeActivity : AppCompatActivity() {

    private lateinit var wardrobeItemsContainer: LinearLayout
    private lateinit var emptyWardrobeMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wardrobe)

        wardrobeItemsContainer = findViewById(R.id.wardrobeItemsContainer)
        emptyWardrobeMessage = findViewById(R.id.emptyWardrobeMessage)

        loadClothingItems()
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
                    val itemsByCategory = clothingItems.groupBy { it.category }
                    for (category in ClothingCategory.entries) { //Creating a page for each category.
                        val itemsInCategory = itemsByCategory[category] ?: emptyList()

                        //Creating a category dropdown for each category
                        val sectionContent = LinearLayout(this@WardrobeActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            visibility = View.GONE //Start with dropdown closed
                        }
                        //Creating heading for category
                        val categoryText = TextView(this@WardrobeActivity).apply {
                            text =  "▸ ${category.displayName} (${itemsInCategory.size})"
                            textSize = 22f
                            setPadding(0, 32, 0, 8)
                        }

                        //Event handler for clicking dropdown
                        categoryText.setOnClickListener {
                            if (sectionContent.visibility == View.GONE) {
                                sectionContent.visibility = View.VISIBLE
                                categoryText.text = "▾ ${category.displayName} (${itemsInCategory.size})"
                            }
                            else {
                                sectionContent.visibility = View.GONE
                                "▸ ${category.displayName} (${itemsInCategory.size})"
                            }
                        }
                        //No items in category
                        if (itemsInCategory.isEmpty()) {
                            val emptyText = TextView(this@WardrobeActivity).apply {
                                text = "No items yet"
                                textSize = 14f
                                setTextColor(android.graphics.Color.GRAY)
                                setPadding(0, 4, 0, 16)
                            }
                            sectionContent.addView(emptyText)

                        }
                        else {
                           //Adding each item to its category
                            for (item in itemsInCategory) {
                                sectionContent.addView(createItemView(item))
                            }
                        }
                        //Adding the heading text for each category and the content of that category underneath
                        wardrobeItemsContainer.addView(categoryText)
                        wardrobeItemsContainer.addView(sectionContent)
                    }
                }
            } catch (e: Exception) {
                emptyWardrobeMessage.text =
                    "Could not load your wardrobe: ${e.localizedMessage ?: "Unknown error"}"
                emptyWardrobeMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun createItemView(item: ClothingItem) : View {
        // Create a container for each clothing item.
        val itemLayout = LinearLayout(this@WardrobeActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 12, 0, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // Create the image view.
        val screenWidth = resources.displayMetrics.widthPixels -
                (resources.displayMetrics.density * 32).toInt()

        val clothingImage = ImageView(this@WardrobeActivity).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                screenWidth
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.name
        }



        // Load the saved photo from its file path.
        val imageFile = File(item.imageUri)

        if (imageFile.exists()) {
            clothingImage.setImageURI(Uri.fromFile(imageFile))
        } else {
            clothingImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        // Create the clothing name underneath the photo.
        val itemText = TextView(this@WardrobeActivity).apply {
            text = item.name
            textSize = 18f
            setPadding(0, 8, 0, 0)
        }

        itemLayout.addView(clothingImage)
        itemLayout.addView(itemText)

        return itemLayout;
    }
}