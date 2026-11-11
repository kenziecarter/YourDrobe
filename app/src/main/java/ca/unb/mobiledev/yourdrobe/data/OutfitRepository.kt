package ca.unb.mobiledev.yourdrobe.data

import ca.unb.mobiledev.yourdrobe.data.dao.OutfitDao
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitClothingCrossRef
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitEntity
import ca.unb.mobiledev.yourdrobe.model.Outfit

//import ca.unb.mobiledev.yourdrobe.model.Outfit

class OutfitRepository(
    private val outfitDao: OutfitDao
) {
    suspend fun insert(outfit: Outfit) {
        val crossRefs = outfit.items.map { item ->
            OutfitClothingCrossRef(
                outfitId = outfit.id,
                clothingId = item.id
            )
        }

        outfitDao.saveOutfit(
            outfit.toEntity(),
            crossRefs
        )
    }

    suspend fun getAll(): List<Outfit> {
        return outfitDao.getAll().map {
            it.toOutfit()
        }
    }

    suspend fun delete(outfit: Outfit) {
        outfitDao.deleteOutfit(outfit.toEntity())
    }

}