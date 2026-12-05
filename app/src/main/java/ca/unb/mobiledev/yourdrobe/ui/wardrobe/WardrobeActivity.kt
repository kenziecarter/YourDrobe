package ca.unb.mobiledev.yourdrobe.ui.wardrobe

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ca.unb.mobiledev.yourdrobe.R
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.ui.creator.CreatorActivity
import ca.unb.mobiledev.yourdrobe.utils.ImageUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class WardrobeActivity : AppCompatActivity() {

    private lateinit var wardrobeItemsContainer: LinearLayout
    private lateinit var emptyWardrobeMessage: TextView

    private val primaryColor by lazy {
        ContextCompat.getColor(this, R.color.primary)
    }

    private val textPrimaryColor by lazy {
        ContextCompat.getColor(this, R.color.text_primary)
    }

    private val textSecondaryColor by lazy {
        ContextCompat.getColor(this, R.color.text_secondary)
    }

    private val surfaceColor by lazy {
        ContextCompat.getColor(this, R.color.surface)
    }

    private val backgroundColor by lazy {
        ContextCompat.getColor(this, R.color.background)
    }

    private val accentColor by lazy {
        ContextCompat.getColor(this, R.color.accent)
    }

    private val dividerColor by lazy {
        ContextCompat.getColor(this, R.color.divider)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_wardrobe)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        wardrobeItemsContainer = findViewById(R.id.wardrobeItemsContainer)
        emptyWardrobeMessage = findViewById(R.id.emptyWardrobeMessage)
    }

    override fun onResume() {
        super.onResume()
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
                    emptyWardrobeMessage.text =
                        "Your wardrobe is empty."

                    emptyWardrobeMessage.visibility = View.VISIBLE
                    return@launch
                }

                emptyWardrobeMessage.visibility = View.GONE

                val itemsByCategory =
                    clothingItems.groupBy { it.category }

                for (category in ClothingCategory.entries) {

                    val itemsInCategory =
                        itemsByCategory[category] ?: emptyList()

                    addCategorySection(
                        category.displayName,
                        itemsInCategory
                    )
                }

            } catch (e: Exception) {
                emptyWardrobeMessage.text =
                    "Could not load your wardrobe: " +
                            (e.localizedMessage ?: "Unknown error")

                emptyWardrobeMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun addCategorySection(
        categoryName: String,
        items: List<ClothingItem>
    ) {

        val categoryContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val categoryCard = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(surfaceColor)
            strokeWidth = dp(1)
            strokeColor = dividerColor

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val categoryText = TextView(this).apply {
            text = "›  $categoryName  (${items.size})"
            textSize = 17f
            setTextColor(primaryColor)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        categoryCard.addView(categoryText)

        val sectionContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(dp(4), dp(12), dp(4), dp(8))
        }

        var contentCreated = false

        categoryCard.setOnClickListener {

            val isExpanded =
                sectionContent.visibility == View.VISIBLE

            if (isExpanded) {
                sectionContent.visibility = View.GONE
                categoryText.text =
                    "›  $categoryName  (${items.size})"

            } else {
                if (!contentCreated) {
                    populateCategoryContent(sectionContent, items)
                    contentCreated = true
                }

                sectionContent.visibility = View.VISIBLE
                categoryText.text =
                    "⌄  $categoryName  (${items.size})"
            }
        }

        categoryContainer.addView(categoryCard)
        categoryContainer.addView(sectionContent)

        wardrobeItemsContainer.addView(categoryContainer)
    }

    private fun populateCategoryContent(
        sectionContent: LinearLayout,
        items: List<ClothingItem>
    ) {

        if (items.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No items yet"
                textSize = 14f
                setTextColor(textSecondaryColor)
                setPadding(dp(12), dp(8), dp(12), dp(12))
            }

            sectionContent.addView(emptyText)
            return
        }

        var currentRow: LinearLayout? = null

        items.forEachIndexed { index, item ->

            if (index % 2 == 0) {
                currentRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.TOP

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = dp(12)
                    }
                }

                sectionContent.addView(currentRow)
            }

            currentRow?.addView(createItemView(item))
        }

        if (items.size % 2 != 0) {
            currentRow?.addView(
                View(this),
                LinearLayout.LayoutParams(0, 1, 1f).apply {
                    marginStart = dp(6)
                    marginEnd = dp(6)
                }
            )
        }
    }

    private fun createItemView(item: ClothingItem): View {

        val itemCard = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(2).toFloat()
            setCardBackgroundColor(surfaceColor)
            strokeWidth = dp(1)
            strokeColor = dividerColor

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(6)
                marginEnd = dp(6)
            }

            isClickable = false
            isFocusable = false
        }

        val itemLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val clothingImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(145)
            )

            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.name
            setBackgroundColor(backgroundColor)
            setImageResource(android.R.drawable.ic_menu_gallery)
        }

        val imageFile = File(item.imageUri)

        if (imageFile.exists()) {
            lifecycleScope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    ImageUtils.decodeClothingImage(
                        file = imageFile,
                        requiredWidth = resources.displayMetrics.widthPixels / 2,
                        requiredHeight = dp(145)
                    )
                }

                if (bitmap != null && !isDestroyed) {
                    clothingImage.setImageBitmap(bitmap)
                }
            }
        }

        val itemText = TextView(this).apply {
            text = item.name
            textSize = 14f
            setTextColor(textPrimaryColor)
            setTypeface(null, android.graphics.Typeface.BOLD)
            maxLines = 2

            setPadding(
                dp(10),
                dp(12),
                dp(10),
                dp(10)
            )

            minHeight = dp(50)
            gravity = Gravity.CENTER_VERTICAL
        }

        itemLayout.addView(clothingImage)
        itemLayout.addView(itemText)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            weightSum = 2f

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            setPadding(
                dp(6),
                dp(2),
                dp(6),
                dp(10)
            )
        }

        val editButton = MaterialButton(this).apply {
            text = "Edit"
            textSize = 12f
            isAllCaps = false
            maxLines = 1
            isSingleLine = true

            minWidth = 0
            minHeight = 0

            setPadding(dp(4), 0, dp(4), 0)

            setTextColor(android.graphics.Color.WHITE)
            backgroundTintList =
                ColorStateList.valueOf(primaryColor)

            cornerRadius = dp(9)
            insetTop = 0
            insetBottom = 0
            insetLeft = 0
            insetRight = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(40),
                1f
            ).apply {
                marginEnd = dp(4)
            }

            setOnClickListener {
                openItemForEditing(item)
            }
        }

        val deleteButton = MaterialButton(this).apply {
            text = "Delete"
            textSize = 11f
            isAllCaps = false
            maxLines = 1
            isSingleLine = true

            minWidth = 0
            minHeight = 0

            setPadding(dp(4), 0, dp(4), 0)

            setTextColor(textPrimaryColor)
            backgroundTintList =
                ColorStateList.valueOf(accentColor)

            cornerRadius = dp(9)
            insetTop = 0
            insetBottom = 0
            insetLeft = 0
            insetRight = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(40),
                1f
            ).apply {
                marginStart = dp(4)
            }

            setOnClickListener {
                confirmDelete(item)
            }
        }

        actionRow.addView(editButton)
        actionRow.addView(deleteButton)

        itemLayout.addView(actionRow)
        itemCard.addView(itemLayout)

        return itemCard
    }

    private fun openItemForEditing(item: ClothingItem) {
        val intent = Intent(
            this,
            CreatorActivity::class.java
        ).apply {
            putExtra("clothing_item_id", item.id)
        }

        startActivity(intent)
    }

    private fun confirmDelete(item: ClothingItem) {
        AlertDialog.Builder(this)
            .setTitle("Delete clothing item?")
            .setMessage(
                "Are you sure you want to remove \"${item.name}\" " +
                        "from your wardrobe? This cannot be undone."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                deleteClothingItem(item)
            }
            .show()
    }

    private fun deleteClothingItem(item: ClothingItem) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {

                    ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .delete(item)

                    val imageFile = File(item.imageUri)

                    if (imageFile.exists() && !imageFile.delete()) {
                        Log.w(
                            "WardrobeActivity",
                            "Could not delete image: ${item.imageUri}"
                        )
                    }
                }

                Toast.makeText(
                    this@WardrobeActivity,
                    "${item.name} removed from your wardrobe.",
                    Toast.LENGTH_SHORT
                ).show()

                loadClothingItems()

            } catch (e: Exception) {
                Toast.makeText(
                    this@WardrobeActivity,
                    "Could not delete item: " +
                            (e.localizedMessage ?: "Unknown error"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
