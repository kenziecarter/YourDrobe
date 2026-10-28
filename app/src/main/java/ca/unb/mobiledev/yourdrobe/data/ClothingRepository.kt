package ca.unb.mobiledev.yourdrobe.data

import ca.unb.mobiledev.yourdrobe.data.dao.ClothingDao
import ca.unb.mobiledev.yourdrobe.model.ClothingItem

class ClothingRepository(
    private val clothingDao: ClothingDao
) {

    suspend fun insert(item: ClothingItem) {
        clothingDao.insert(item.toEntity())
    }

    suspend fun getAll(): List<ClothingItem> {
        return clothingDao.getAll().map { it.toClothingItem() }
    }

    suspend fun delete(item: ClothingItem) {
        clothingDao.delete(item.toEntity())
    }
}
