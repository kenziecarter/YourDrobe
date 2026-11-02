package ca.unb.mobiledev.yourdrobe.ui.creator

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import ca.unb.mobiledev.yourdrobe.R
import ca.unb.mobiledev.yourdrobe.data.ClothingRecognizer
import ca.unb.mobiledev.yourdrobe.data.ClothingRepositoryProvider
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.ClothingPattern
import ca.unb.mobiledev.yourdrobe.model.ClothingType
import ca.unb.mobiledev.yourdrobe.model.RecognizedClothing
import ca.unb.mobiledev.yourdrobe.model.WarmthLevel
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CreatorActivity : AppCompatActivity() {

    private var currentPhotoFile: File? = null
    private var recognizedClothing: RecognizedClothing? = null

    private lateinit var clothingImagePreview: ImageView
    private lateinit var nameInput: EditText
    private lateinit var coloursInput: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var typeSpinner: Spinner
    private lateinit var patternSpinner: Spinner
    private lateinit var warmthSpinner: Spinner
    private lateinit var availableCheckbox: CheckBox
    private lateinit var takePhotoButton: Button
    private lateinit var saveButton: Button

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            val photoFile = currentPhotoFile

            if (!success || photoFile == null || !photoFile.exists()) {
                Toast.makeText(
                    this,
                    "Photo was not captured. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
                return@registerForActivityResult
            }

            val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)

            if (bitmap == null) {
                Toast.makeText(
                    this,
                    "Could not load the photo.",
                    Toast.LENGTH_SHORT
                ).show()
                return@registerForActivityResult
            }

            clothingImagePreview.setImageBitmap(bitmap)
            clothingImagePreview.visibility = ImageView.VISIBLE

            recognizeClothing(bitmap);
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creator)

        clothingImagePreview = findViewById(R.id.clothingImagePreview)
        nameInput = findViewById(R.id.nameInput)
        coloursInput = findViewById(R.id.coloursInput)
        categorySpinner = findViewById(R.id.categorySpinner)
        typeSpinner = findViewById(R.id.typeSpinner)
        patternSpinner = findViewById(R.id.patternSpinner)
        warmthSpinner = findViewById(R.id.warmthSpinner)
        availableCheckbox = findViewById(R.id.availableCheckbox)
        takePhotoButton = findViewById(R.id.takePhotoButton)
        saveButton = findViewById(R.id.saveButton)

        setupSpinner(
            categorySpinner,
            ClothingCategory.values().map { it.name }
        )
        setupSpinner(
            typeSpinner,
            ClothingType.values().map { it.name }
        )
        setupSpinner(
            patternSpinner,
            ClothingPattern.values().map { it.name }
        )
        setupSpinner(
            warmthSpinner,
            WarmthLevel.values().map { it.name }
        )

        takePhotoButton.setOnClickListener {
            takePhoto()
        }

        saveButton.setOnClickListener {
            saveClothing()
        }
    }

    private fun setupSpinner(
        spinner: Spinner,
        options: List<String>
    ) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            options
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun takePhoto() {
        try {
            val imageDirectory = File(filesDir, "clothing_images")

            if (!imageDirectory.exists() && !imageDirectory.mkdirs()) {
                throw IllegalStateException("Could not create photo directory")
            }

            currentPhotoFile = File(
                imageDirectory,
                "${UUID.randomUUID()}.jpg"
            )

            val photoUri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                currentPhotoFile!!
            )

            cameraLauncher.launch(photoUri)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not open the camera: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun recognizeClothing(
        bitmap: android.graphics.Bitmap
    ) {
        takePhotoButton.isEnabled = false
        saveButton.isEnabled = false

        Toast.makeText(
            this,
            "Identifying clothing...",
            Toast.LENGTH_SHORT
        ).show()

        lifecycleScope.launch {
            try {
                val result = ClothingRecognizer().recognize(bitmap)

                recognizedClothing = result
                fillForm(result)

                Toast.makeText(
                    this@CreatorActivity,
                    "Clothing identified! Review the details before saving.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Throwable) {
                // Print the full error to Logcat so we can see exactly what went wrong
                android.util.Log.e("ClaudeTest", "Recognition failed", e)

                Toast.makeText(
                    this@CreatorActivity,
                    "Could not identify clothing: " +
                            (e.localizedMessage ?: "Unknown error") +
                            ". You can enter the details manually.",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                takePhotoButton.isEnabled = true
                saveButton.isEnabled = true
            }
        }
    }

    private fun fillForm(item: RecognizedClothing) {
        nameInput.setText(item.name)
        coloursInput.setText(item.colours.joinToString(", "))

        categorySpinner.setSelection(item.category.ordinal)
        typeSpinner.setSelection(item.type.ordinal)
        patternSpinner.setSelection(item.pattern.ordinal)
        warmthSpinner.setSelection(item.warmth.ordinal)
    }

    private fun saveClothing() {
        val name = nameInput.text.toString().trim()
        val photoFile = currentPhotoFile

        if (name.isBlank()) {
            nameInput.error = "Enter a clothing name"
            return
        }

        if (photoFile == null || !photoFile.exists()) {
            Toast.makeText(
                this,
                "Please take a photo before saving.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val colours = coloursInput.text.toString()
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }

        val item = ClothingItem(
            id = UUID.randomUUID().toString(),
            name = name,
            category = ClothingCategory.valueOf(
                categorySpinner.selectedItem.toString()
            ),
            type = ClothingType.valueOf(
                typeSpinner.selectedItem.toString()
            ),
            colours = colours,
            pattern = ClothingPattern.valueOf(
                patternSpinner.selectedItem.toString()
            ),
            warmth = WarmthLevel.valueOf(
                warmthSpinner.selectedItem.toString()
            ),
            imageUri = photoFile.absolutePath,
            isAvailable = availableCheckbox.isChecked
        )

        saveButton.isEnabled = false

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ClothingRepositoryProvider
                        .getRepository(applicationContext)
                        .insert(item)
                }

                Toast.makeText(
                    this@CreatorActivity,
                    "Clothing saved to your wardrobe!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@CreatorActivity,
                    "Could not save clothing: " +
                            (e.localizedMessage ?: "Unknown error"),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                saveButton.isEnabled = true
            }
        }
    }
}
