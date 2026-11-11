package ca.unb.mobiledev.yourdrobe.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "outfit_clothing_cross_ref",
    primaryKeys = ["outfitId", "clothingId"],
    foreignKeys = [
        ForeignKey(
            entity = OutfitEntity::class,
            parentColumns = ["id"],
            childColumns = ["outfitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClothingEntity::class,
            parentColumns = ["id"],
            childColumns = ["clothingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["clothingId"])]
)
data class OutfitClothingCrossRef(
    val outfitId: String,
    val clothingId: String
)
