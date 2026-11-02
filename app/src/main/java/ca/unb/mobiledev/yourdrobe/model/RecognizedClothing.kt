package ca.unb.mobiledev.yourdrobe.model


//What Claude thins the clothing item is based on photo,
//the add item form will be prefilled with this and the user can edit it prior to saving
//a real clothing item
data class RecognizedClothing(
    val name: String,
    val category: ClothingCategory,
    val type: ClothingType,
    val colours: List<String>,
    val pattern: ClothingPattern,
    val warmth: WarmthLevel
)