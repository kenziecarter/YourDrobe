
package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.ClothingColour
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.ClothingPattern

class ClothingMatcher {

    //NOTE: THESE SETS OF COLOURS ARE STILL VERY MINIMAL AND WE
    //NEED TO HAVE MORE COMPREHENSIVE LISTS BEFORE DEPLOYMENT
    //PLEASE KEEP IN MIND THESE ARE JUST FOR TESTING, SO IF YOU
    //SEE A COLOUR THAT SHOULD BE ADDED, PLEASE DO SO!
    private val neutralColours = setOf(
        ClothingColour.BLACK,
        ClothingColour.WHITE,
        ClothingColour.GREY,
        ClothingColour.BEIGE,
        ClothingColour.CREAM,
        ClothingColour.BROWN
    )

    private val mutedColours = setOf(
        ClothingColour.NAVY,
        ClothingColour.OLIVE,
        ClothingColour.BURGUNDY
    )

    private val colourFamilies = listOf(
        setOf(ClothingColour.NAVY, ClothingColour.BLUE),
        setOf(
            ClothingColour.RED,
            ClothingColour.BURGUNDY,
            ClothingColour.PINK
        ),
        setOf(ClothingColour.GREEN, ClothingColour.OLIVE),
        setOf(ClothingColour.YELLOW, ClothingColour.ORANGE)
    )

    // Convert a stored String into a ClothingColour enum
    private fun parseColour(colour: String): ClothingColour? {
        return ClothingColour.entries.find {
            it.name.equals(colour.trim(), ignoreCase = true)
        }
    }

    // Calculate compatibility based on primary colours
    fun getColourScore(
        item1: ClothingItem,
        item2: ClothingItem
    ): Int {

        val colour1 = item1.colours.firstOrNull()?.let {
            parseColour(it)
        }

        val colour2 = item2.colours.firstOrNull()?.let {
            parseColour(it)
        }

        if (colour1 == null || colour2 == null) {
            return 50
        }

        if (colour1 in neutralColours || colour2 in neutralColours) {
            return 100
        }

        if (colour1 == colour2) {
            return if (colour1 in mutedColours) 95 else 65
        }

        if (colourFamilies.any {
                colour1 in it && colour2 in it
            }) {
            return 85
        }

        if (colour1 in mutedColours && colour2 in mutedColours) {
            return 80
        }

        if (colour1 in mutedColours || colour2 in mutedColours) {
            return 75
        }

        return 30
    }

    fun getPatternScore(
        item1: ClothingItem,
        item2: ClothingItem
    ): Int {

        val pattern1 = item1.pattern
        val pattern2 = item2.pattern

        if (pattern1 == ClothingPattern.SOLID ||
            pattern2 == ClothingPattern.SOLID
        ) {
            return 100
        }

        if (pattern1 == pattern2) {
            return 65
        }

        return 35
    }

    fun getMatchScore(
        item1: ClothingItem,
        item2: ClothingItem
    ): Int {

        val colourScore = getColourScore(item1, item2)
        val patternScore = getPatternScore(item1, item2)

        return (
                colourScore * 0.85 +
                        patternScore * 0.15
                ).toInt()
    }
}
