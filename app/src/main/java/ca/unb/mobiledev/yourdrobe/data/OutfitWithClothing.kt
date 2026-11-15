package ca.unb.mobiledev.yourdrobe.data

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import ca.unb.mobiledev.yourdrobe.data.entity.ClothingEntity
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitEntity
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitClothingCrossRef

data class OutfitWithClothing(
    @Embedded
    val outfit: OutfitEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = OutfitClothingCrossRef::class,
            parentColumn = "outfitId",
            entityColumn = "clothingId"
        )
    )
    val clothing: List<ClothingEntity>
)
