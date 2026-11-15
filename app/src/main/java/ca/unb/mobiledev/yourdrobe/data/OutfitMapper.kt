package ca.unb.mobiledev.yourdrobe.data

import ca.unb.mobiledev.yourdrobe.data.entity.OutfitEntity
import ca.unb.mobiledev.yourdrobe.model.Outfit

fun Outfit.toEntity(): OutfitEntity {
    return OutfitEntity(
        id = id,
        name = name,
        isFavorite = isFavorite
    )
}

fun OutfitWithClothing.toOutfit(): Outfit {
    return Outfit(
        id = outfit.id,
        name = outfit.name,
        items = clothing.map { it.toClothingItem() },
        isFavorite = outfit.isFavorite
    )
}