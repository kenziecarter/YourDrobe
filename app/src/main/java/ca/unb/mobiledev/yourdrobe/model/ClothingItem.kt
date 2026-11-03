package ca.unb.mobiledev.yourdrobe.model

class ClothingItem (
    val id: String,
    val name: String,
    val category: ClothingCategory,
    val type: ClothingType,
    val colours: List<String>,
    //val colours: List<ClothingColour>,
    val pattern: ClothingPattern,
    val warmth: WarmthLevel,
    val imageUri: String,
    val isAvailable: Boolean = true
)

enum class ClothingCategory(val displayName: String) {
    TOP("Tops"),
    BOTTOM("Bottoms"),
    DRESS("Dresses"),
    OUTERWEAR("Outerwear"),
    SHOES("Shoes"),
    ACCESSORY("Accessories")
}

enum class ClothingType {
    TANK_TOP,
    T_SHIRT,
    LONG_SLEEVE,
    SWEATER,
    HOODIE,
    BUTTON_UP_SHIRT,
    BLOUSE,
    CARDIGAN,
    SWEATPANTS,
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

enum class ClothingColour {
    BLACK,
    WHITE,
    GREY,
    NAVY,
    BLUE,
    RED,
    PINK,
    PURPLE,
    GREEN,
    YELLOW,
    ORANGE,
    BROWN,
    BEIGE,
    BURGUNDY,
    OLIVE,
    CREAM
}
