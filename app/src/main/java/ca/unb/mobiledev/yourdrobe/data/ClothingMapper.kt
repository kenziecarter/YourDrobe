package ca.unb.mobiledev.yourdrobe.data

import ca.unb.mobiledev.yourdrobe.data.entity.ClothingEntity
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.ClothingPattern
import ca.unb.mobiledev.yourdrobe.model.ClothingType
import ca.unb.mobiledev.yourdrobe.model.WarmthLevel
import org.json.JSONArray

fun ClothingItem.toEntity(): ClothingEntity {
    return ClothingEntity(
        id = id,
        name = name,
        category = category.name,
        type = type.name,
        colours = JSONArray(colours).toString(),
        pattern = pattern.name,
        warmth = warmth.name,
        imageUri = imageUri,
        isAvailable = isAvailable
    )
}

fun ClothingEntity.toClothingItem(): ClothingItem {
    val colourArray = JSONArray(colours)
    val colourList = mutableListOf<String>()

    for (i in 0 until colourArray.length()) {
        colourList.add(colourArray.getString(i))
    }

    return ClothingItem(
        id = id,
        name = name,
        category = ClothingCategory.valueOf(category),
        type = ClothingType.valueOf(type),
        colours = colourList,
        pattern = ClothingPattern.valueOf(pattern),
        warmth = WarmthLevel.valueOf(warmth),
        imageUri = imageUri,
        isAvailable = isAvailable
    )
}
