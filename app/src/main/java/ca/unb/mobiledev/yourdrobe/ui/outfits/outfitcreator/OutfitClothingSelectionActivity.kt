
package ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.R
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

    // YourDrobe colour palette
    private val primaryColor by lazy { getColor(R.color.primary) }
    private val accentColor by lazy { getColor(R.color.accent) }
    private val backgroundColor by lazy { getColor(R.color.background) }
    private val surfaceColor by lazy { getColor(R.color.surface) }
    private val textPrimaryColor by lazy { getColor(R.color.text_primary) }
    private val textSecondaryColor by lazy { getColor(R.color.text_secondary) }
    private val dividerColor by lazy { getColor(R.color.divider) }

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

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        wardrobeItemsContainer =
            findViewById(R.id.wardrobeItemsContainer)

        emptyWardrobeMessage =
            findViewById(R.id.emptyWardrobeMessage)

        // Style and lower the existing screen heading.
        styleScreenHeading()

        // Give the clothing list a little more space below the heading.
        wardrobeItemsContainer.setPadding(
            wardrobeItemsContainer.paddingLeft,
            wardrobeItemsContainer.paddingTop + dp(8),
            wardrobeItemsContainer.paddingRight,
            wardrobeItemsContainer.paddingBottom
        )

        val restoredIds = if (savedInstanceState != null) {
            savedInstanceState.getStringArrayList(
                "selected_clothing_ids"
            )
        } else {
            intent.getStringArrayListExtra(
                "selected_clothing_ids"
            )
        }

        selectedClothingIds.clear()
        selectedClothingIds.addAll(restoredIds ?: emptyList())

        val doneButton = findViewById<Button>(R.id.doneButton)

        styleDoneButton(doneButton)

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

    private fun styleScreenHeading() {
        val contentRoot =
            findViewById<ViewGroup>(android.R.id.content)

        val screenRoot = contentRoot.getChildAt(0) ?: return

        val heading = findFirstHeadingText(
            screenRoot,
            wardrobeItemsContainer,
            emptyWardrobeMessage
        ) ?: return

        heading.setTextColor(primaryColor)
        heading.typeface = Typeface.DEFAULT_BOLD

        val params = heading.layoutParams

        if (params is ViewGroup.MarginLayoutParams) {
            params.topMargin += dp(16)
            heading.layoutParams = params
        }
    }

    private fun findFirstHeadingText(
        view: View,
        excludedContainer: View,
        excludedMessage: View
    ): TextView? {

        if (view === excludedContainer || view === excludedMessage) {
            return null
        }

        if (view is TextView && view !is Button) {
            return view
        }

        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                val result = findFirstHeadingText(
                    view.getChildAt(index),
                    excludedContainer,
                    excludedMessage
                )

                if (result != null) {
                    return result
                }
            }
        }

        return null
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
        doneButton.text =
            "Done (${selectedClothingIds.size} selected)"
    }

    private fun styleDoneButton(button: Button) {
        button.backgroundTintList =
            android.content.res.ColorStateList.valueOf(primaryColor)

        button.setTextColor(Color.WHITE)
        button.textSize = 16f
        button.typeface = Typeface.DEFAULT_BOLD
        button.isAllCaps = false

        button.setPadding(
            dp(24),
            dp(12),
            dp(24),
            dp(12)
        )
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

                    emptyWardrobeMessage.setTextColor(
                        textSecondaryColor
                    )

                    emptyWardrobeMessage.textSize = 16f
                    emptyWardrobeMessage.visibility = View.VISIBLE

                } else {
                    emptyWardrobeMessage.visibility = View.GONE
                    displayClothingByCategory(clothingItems)
                }

            } catch (e: Exception) {
                emptyWardrobeMessage.text =
                    "Could not load your wardrobe: ${e.localizedMessage}"

                emptyWardrobeMessage.setTextColor(
                    textSecondaryColor
                )

                emptyWardrobeMessage.visibility = View.VISIBLE
            }
        }
    }

    private fun displayClothingByCategory(
        clothingItems: List<ClothingItem>
    ) {
        val itemsByCategory = clothingItems.groupBy {
            it.category
        }

        for (category in ClothingCategory.entries) {

            val itemsInCategory =
                itemsByCategory[category] ?: emptyList()

            val sectionContent = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE

                setPadding(
                    dp(8),
                    dp(8),
                    dp(8),
                    dp(8)
                )

                background = createRoundedBackground(
                    surfaceColor,
                    dp(14),
                    dividerColor,
                    dp(1)
                )
            }

            val categoryText = TextView(this).apply {
                text =
                    "▸ ${category.displayName} (${itemsInCategory.size})"

                textSize = 18f
                setTextColor(primaryColor)
                typeface = Typeface.DEFAULT_BOLD

                setPadding(
                    dp(16),
                    dp(16),
                    dp(16),
                    dp(16)
                )

                background = createRoundedBackground(
                    surfaceColor,
                    dp(14),
                    dividerColor,
                    dp(1)
                )
            }

            categoryText.layoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(10)
                    bottomMargin = dp(4)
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
                    setTextColor(textSecondaryColor)

                    setPadding(
                        dp(12),
                        dp(8),
                        dp(12),
                        dp(12)
                    )
                }

                sectionContent.addView(emptyText)

            } else {
                for (item in itemsInCategory) {
                    sectionContent.addView(
                        createItemView(item)
                    )
                }
            }

            sectionContent.layoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(8)
                }

            wardrobeItemsContainer.addView(categoryText)
            wardrobeItemsContainer.addView(sectionContent)
        }
    }

    private fun createItemView(item: ClothingItem): View {

        val itemLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
            )

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }

            background = createRoundedBackground(
                surfaceColor,
                dp(16),
                dividerColor,
                dp(1)
            )

            elevation = dp(2).toFloat()
        }

        val screenWidth =
            resources.displayMetrics.widthPixels -
                    (resources.displayMetrics.density * 32).toInt()

        val clothingImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                screenWidth
            )

            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.name

            background = createRoundedBackground(
                accentColor,
                dp(12)
            )

            clipToOutline = true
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
            textSize = 17f
            setTextColor(primaryColor)
            typeface = Typeface.DEFAULT_BOLD

            setPadding(
                dp(4),
                dp(12),
                dp(4),
                dp(4)
            )
        }

        val selectionIndicator = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD

            setPadding(
                dp(4),
                dp(6),
                dp(4),
                dp(4)
            )
        }

        fun updateSelectionAppearance() {
            val isSelected =
                selectedClothingIds.contains(item.id)

            selectionIndicator.text = if (isSelected) {
                "✓ Selected"
            } else {
                "○ Tap to select"
            }

            selectionIndicator.setTextColor(
                if (isSelected) {
                    primaryColor
                } else {
                    textSecondaryColor
                }
            )

            itemLayout.background = if (isSelected) {
                createRoundedBackground(
                    Color.parseColor("#F5EDF8"),
                    dp(16),
                    primaryColor,
                    dp(2)
                )
            } else {
                createRoundedBackground(
                    surfaceColor,
                    dp(16),
                    dividerColor,
                    dp(1)
                )
            }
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

    private fun createRoundedBackground(
        fillColor: Int,
        cornerRadius: Int,
        strokeColor: Int? = null,
        strokeWidth: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            this.cornerRadius = cornerRadius.toFloat()

            if (strokeColor != null && strokeWidth > 0) {
                setStroke(strokeWidth, strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
