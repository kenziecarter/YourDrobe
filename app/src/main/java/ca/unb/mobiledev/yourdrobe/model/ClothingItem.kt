package ca.unb.mobiledev.yourdrobe.model

class ClothingItem (
    val id: String,
    val name: String,
    val category: ClothingCategory,
    val type: ClothingType,
    val colors: List<String>,
    val pattern: ClothingPattern,
    val warmth: WarmthLevel,
    val imageUri: String,
    val isAvailable: Boolean = true
)

enum class ClothingCategory {
    TOP,
    BOTTOM,
    DRESS,
    OUTERWEAR,
    SHOES,
    ACCESSORY
}

enum class ClothingType {
    T_SHIRT,
    LONG_SLEEVE,
    SWEATER,
    HOODIE,
    BLOUSE,
    JEANS,
    SHORTS,
    LEGGINGS,
    SKIRT,
    TROUSERS,
    CASUAL_DRESS,
    FORMAL_DRESS,
    LIGHT_JACKET,
    WINTER_COAT,
    RAIN_JACKET,
    SNEAKERS,
    BOOTS,
    SANDALS,
    DRESS_SHOES,
    HAT,
    SCARF,
    GLOVES,
    BAG
}

enum class ClothingPattern {
    SOLID,
    STRIPED,
    FLORAL,
    PLAID,
    POLKA_DOT,
    GRAPHIC,
    OTHER,
}

enum class WarmthLevel {
    VERY_LIGHT,
    LIGHT,
    MEDIUM,
    WARM,
    VERY_WARM
}
