package ca.unb.mobiledev.yourdrobe.ui.outfits.outfitcreator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ca.unb.mobiledev.yourdrobe.R

class OutfitCreatorActivity : AppCompatActivity() {

    private val selectedClothingIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfit_creator)

        val receivedIds = intent.getStringArrayListExtra("selected_clothing_ids")

        if (receivedIds != null) {
            selectedClothingIds.addAll(receivedIds)
        }

    }
}