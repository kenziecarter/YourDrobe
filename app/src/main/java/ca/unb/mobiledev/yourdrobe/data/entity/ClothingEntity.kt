package ca.unb.mobiledev.yourdrobe.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clothing_items")
data class ClothingEntity(
    @PrimaryKey
    val id: String,

    val name: String,
    val category: String,
    val type: String,
    val colours: String,
    val pattern: String,
    val warmth: String,
    val imageUri: String,
    val isAvailable: Boolean = true
)
