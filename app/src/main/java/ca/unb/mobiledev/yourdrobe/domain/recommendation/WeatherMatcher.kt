package ca.unb.mobiledev.yourdrobe.domain.recommendation

import ca.unb.mobiledev.yourdrobe.model.ClothingItem
import ca.unb.mobiledev.yourdrobe.model.WarmthLevel
import kotlin.math.abs

class WeatherMatcher {

    fun getTargetWarmth(temperature: Double): WarmthLevel {
        return when {
            temperature < 0 -> WarmthLevel.VERY_WARM
            temperature < 10 -> WarmthLevel.WARM
            temperature < 18 -> WarmthLevel.MEDIUM
            temperature < 25 -> WarmthLevel.LIGHT
            else -> WarmthLevel.VERY_LIGHT
        }
    }

    fun getWeatherScore(
        item: ClothingItem,
        temperature: Double
    ): Int {

        val targetWarmth = getTargetWarmth(temperature)

        val warmthDifference = abs(
            item.warmth.ordinal - targetWarmth.ordinal
        )

        return when (warmthDifference) {
            0 -> 100
            1 -> 75
            2 -> 50
            3 -> 25
            else -> 0
        }
    }

    fun getOutfitWeatherScore(
        items: List<ClothingItem>,
        temperature: Double
    ): Int {

        if (items.isEmpty()) return 0

        return items.map {
            getWeatherScore(it, temperature)
        }.average().toInt()
    }
}