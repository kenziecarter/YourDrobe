
package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class ClothingMatcherTest {

    private val matcher = ClothingMatcher()

    private fun createItem(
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

    @Test
    fun neutralColourMatchesOtherColour() {
        val shirt = createItem("NAVY")
        val pants = createItem("BEIGE")

        assertEquals(100, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun sameColourFamily() {
        val shirt = createItem("NAVY")
        val pants = createItem("BLUE")

        assertEquals(85, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun strongColoursHaveLowCompatibility() {
        val shirt = createItem("BLUE")
        val pants = createItem("ORANGE")

        assertEquals(30, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun unknownColour() {
        val shirt = createItem("UNKNOWN")
        val pants = createItem("BLACK")

        assertEquals(50, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun solidAndPatterned() {
        val shirt = createItem("NAVY", ClothingPattern.STRIPED)
        val pants = createItem("BEIGE", ClothingPattern.SOLID)

        assertEquals(100, matcher.getPatternScore(shirt, pants))
    }

    @Test
    fun overallCompatibility() {
        val shirt = createItem("NAVY")
        val pants = createItem("BEIGE")

        assertEquals(100, matcher.getMatchScore(shirt, pants))
    }

    // New tests for revised colour compatibility

    @Test
    fun twoMutedColours() {
        val shirt = createItem("OLIVE")
        val pants = createItem("BURGUNDY")

        assertEquals(80, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun mutedAndStrongColour() {
        val shirt = createItem("NAVY")
        val pants = createItem("PURPLE")

        assertEquals(75, matcher.getColourScore(shirt, pants))
    }

    @Test
    fun strongColoursHaveLowOverallScore() {
        val shirt = createItem("PURPLE")
        val pants = createItem("ORANGE")

        // Colour score = 30, pattern score = 100
        // Overall = (30 * 0.85 + 100 * 0.15).toInt() = 40
        assertEquals(40, matcher.getMatchScore(shirt, pants))
    }
}
