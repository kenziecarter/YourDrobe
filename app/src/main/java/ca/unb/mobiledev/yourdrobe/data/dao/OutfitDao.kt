package ca.unb.mobiledev.yourdrobe.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ca.unb.mobiledev.yourdrobe.data.OutfitWithClothing
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitClothingCrossRef
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitEntity

@Dao
interface OutfitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: OutfitEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRefs(
        crossRefs: List<OutfitClothingCrossRef>
    )

    @Query("SELECT * FROM outfits ORDER BY name ASC")
    suspend fun getAllEntities(): List<OutfitEntity>

    @Transaction
    @Query("SELECT * FROM outfits ORDER BY name ASC")
    suspend fun getAll(): List<OutfitWithClothing>

    @Query("DELETE FROM outfit_clothing_cross_ref WHERE outfitId = :outfitId")
    suspend fun deleteCrossRefs(outfitId: String)

    @Delete
    suspend fun delete(item: OutfitEntity)

    @Transaction
    suspend fun saveOutfit(
        outfit: OutfitEntity,
        crossRefs: List<OutfitClothingCrossRef>
    ) {
        deleteCrossRefs(outfit.id)
        insert(outfit)
        insertCrossRefs(crossRefs)
    }

    @Transaction
    suspend fun deleteOutfit(outfit: OutfitEntity) {
        deleteCrossRefs(outfit.id)
        delete(outfit)
    }
}