package ca.unb.mobiledev.yourdrobe.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "outfits")
data class OutfitEntity (
    @PrimaryKey
    val id: String,

    val name: String,
    val isFavorite: Boolean = false,
)