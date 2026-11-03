package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OutfitRecommendationEngineTest {
    private val recommendation = OutfitRecommendationEngine()

    private fun createTop(
        colour: String,
        pattern: ClothingPattern = ClothingPattern.SOLID
    ): ClothingItem {
        return ClothingItem(
            id = "test-id",
            name = "Test Clothing",
            category = ClothingCategory.TOP,
            type = ClothingType.T_SHIRT,
            colours = listOf(colour),
            pattern = pattern,
            warmth = WarmthLevel.MEDIUM,
            imageUri = "",
            isAvailable = true
        )
    }

    private fun createBottom(
        colour: String,
        pattern: ClothingPattern = ClothingPattern.SOLID
    ): ClothingItem {
        return ClothingItem(
            id = "test-id",
            name = "Test Clothing",
            category = ClothingCategory.BOTTOM,
            type = ClothingType.TROUSERS,
            colours = listOf(colour),
            pattern = pattern,
            warmth = WarmthLevel.MEDIUM,
            imageUri = "",
            isAvailable = true
        )
    }

    private fun createShoes(
        colour: String,
        pattern: ClothingPattern = ClothingPattern.SOLID
    ): ClothingItem {
        return ClothingItem(
            id = "test-id",
            name = "Test Clothing",
            category = ClothingCategory.SHOES,
            type = ClothingType.SNEAKERS,
            colours = listOf(colour),
            pattern = pattern,
            warmth = WarmthLevel.MEDIUM,
            imageUri = "",
            isAvailable = true
        )
    }

    val top1 = createTop("NAVY")
    val top2 = createTop("PINK")
    val top3 = createTop("Orange")

    val bot1 = createBottom("BEIGE")
    val bot2 = createBottom("NAVY")
    val bot3 = createBottom("BLUE")

    val shoe1 = createShoes("WHITE")
    val shoe2 = createShoes("RED")

    val wardrobe = listOf(
        top1, top2, top3,
        bot1, bot2, bot3,
        shoe1, shoe2
    )

    @Test
    fun generatesOutfits() {
        val outfits = recommendation.generateOutfits(wardrobe)

        assertTrue(outfits.isNotEmpty())
        assertTrue(outfits.size <= 10)
    }

    @Test
    fun recommendationsAreSorted() {
        val outfits = recommendation.generateOutfits(wardrobe)

        for (i in 0 until outfits.size - 1) {
            assertTrue(outfits[i].score >= outfits[i + 1].score)
        }
    }

    @Test
    fun skipsIncompatiblePairs() {
        val top = createTop("PURPLE", ClothingPattern.FLORAL)
        val bottom = createBottom("ORANGE", ClothingPattern.PLAID)
        val shoes = createShoes("WHITE")

        val wardrobe = listOf(top, bottom, shoes)

        val outfits = recommendation.generateOutfits(wardrobe)

        assertTrue(outfits.isEmpty())
    }
}