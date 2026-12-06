package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.Outfit
import java.util.UUID

class OutfitRecommendationEngine {

    private val matcher = ClothingMatcher()
    private val weatherMatcher = WeatherMatcher()

    fun generateOutfits(
        wardrobe: List<ClothingItem>,
        temperature: Double? = null
    ): List<ScoredOutfit> {

        val availableItems = wardrobe.filter {
            it.isAvailable
        }

        val tops = availableItems.filter {
            it.category == ClothingCategory.TOP
        }

        val bottoms = availableItems.filter {
            it.category == ClothingCategory.BOTTOM
        }

        val shoes = availableItems.filter {
            it.category == ClothingCategory.SHOES
        }

        val outerwear = availableItems.filter {
            it.category == ClothingCategory.OUTERWEAR
        }

        val recommendations = mutableListOf<ScoredOutfit>()
        val maxRecommendations = 10
        val minimumScore = 65

        for (top in tops) {
            for (bottom in bottoms) {

                val topBottomScore = matcher.getMatchScore(top, bottom)

                // Skip incompatible top-bottom pairs
                if (topBottomScore < minimumScore) {
                    continue
                }

                for (shoe in shoes) {

                    val topShoeScore = matcher.getMatchScore(top, shoe)
                    val bottomShoeScore = matcher.getMatchScore(bottom, shoe)

                    val outfitItems = mutableListOf(top, bottom, shoe)

                    val jacket = selectOuterwear(
                        outfitItems,
                        outerwear,
                        temperature
                    )

                    if (jacket != null) {
                        outfitItems.add(jacket)
                    }

                    val clothingScore = if (jacket != null) {

                        val topJacketScore = matcher.getMatchScore(top, jacket)
                        val bottomJacketScore = matcher.getMatchScore(bottom, jacket)
                        val shoeJacketScore = matcher.getMatchScore(shoe, jacket)

                        (
                                topBottomScore +
                                        topShoeScore +
                                        bottomShoeScore +
                                        topJacketScore +
                                        bottomJacketScore +
                                        shoeJacketScore
                                ) / 6

                    } else {

                        (
                                topBottomScore +
                                        topShoeScore +
                                        bottomShoeScore
                                ) / 3
                    }

                    val outfitScore = if (temperature != null) {

                        val weatherScore = weatherMatcher.getOutfitWeatherScore(
                            outfitItems,
                            temperature
                        )

                        (clothingScore * 0.7 + weatherScore * 0.3).toInt()

                    } else {
                        clothingScore
                    }

                    val outfit = Outfit(
                        id = UUID.randomUUID().toString(),
                        name = outfitItems.joinToString(" + ") { it.name },
                        items = outfitItems
                    )

                    val scoredOutfit = ScoredOutfit(
                        outfit = outfit,
                        score = outfitScore
                    )

                    recommendations.add(scoredOutfit)

                    recommendations.sortByDescending { it.score }

                    if (recommendations.size > maxRecommendations) {
                        recommendations.removeAt(recommendations.lastIndex)
                    }
                }
            }
        }

        return recommendations
    }

    private fun selectOuterwear(
        outfitItems: List<ClothingItem>,
        outerwear: List<ClothingItem>,
        temperature: Double?
    ): ClothingItem? {

        if (temperature == null || temperature >= 18) {
            return null
        }

        return outerwear.maxByOrNull { jacket ->

            val clothingScore = outfitItems.map { item ->
                matcher.getMatchScore(item, jacket)
            }.average()

            val weatherScore = weatherMatcher.getWeatherScore(
                jacket,
                temperature
            )

            clothingScore * 0.5 + weatherScore * 0.5
        }
    }

    fun hasRequiredClothing(wardrobe: List<ClothingItem>): Boolean {
        val availableItems = wardrobe.filter { it.isAvailable }

        return availableItems.any { it.category == ClothingCategory.TOP } &&
                availableItems.any { it.category == ClothingCategory.BOTTOM } &&
                availableItems.any { it.category == ClothingCategory.SHOES }
    }

}