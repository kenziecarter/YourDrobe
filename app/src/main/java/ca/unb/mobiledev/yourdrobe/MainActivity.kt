package ca.unb.mobiledev.yourdrobe

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import ca.unb.mobiledev.yourdrobe.ui.wardrobe.WardrobeActivity
import ca.unb.mobiledev.yourdrobe.ui.outfits.OutfitsActivity
import ca.unb.mobiledev.yourdrobe.ui.creator.CreatorActivity
import ca.unb.mobiledev.yourdrobe.ui.settings.SettingsActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val wardrobeButton = findViewById<Button>(R.id.wardrobeButton)
        val outfitsButton = findViewById<Button>(R.id.outfitsButton)
        val creatorButton = findViewById<Button>(R.id.creatorButton)
        val settingsButton = findViewById<Button>(R.id.settingsButton)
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

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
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
}