package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.Outfit
import java.util.UUID

class OutfitRecommendationEngine {

    private val matcher = ClothingMatcher()

    fun generateOutfits(
        wardrobe: List<ClothingItem>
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

                    val outfitScore = (
                            topBottomScore +
                                    topShoeScore +
                                    bottomShoeScore
                            ) / 3

                    val outfit = Outfit(
                        id = UUID.randomUUID().toString(),
                        name = "${top.name} + ${bottom.name} + ${shoe.name}",
                        items = listOf(top, bottom, shoe)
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
}