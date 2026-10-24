package ca.unb.mobiledev.yourdrobe.model

class Outfit (
    val id: String,
    val name: String,
    val items: List<ClothingItem>,
    val isFavorite: Boolean = false
)