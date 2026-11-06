package ca.unb.mobiledev.yourdrobe.data.entity

import androidx.room.Entity

@Entity(
    tableName = "outfit_clothing_cross_ref",
    primaryKeys = ["outfitId", "clothingId"]
)
data class OutfitClothingCrossRef(
    val outfitId: String,
    val clothingId: String
)
