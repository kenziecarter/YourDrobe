package ca.unb.mobiledev.yourdrobe.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ca.unb.mobiledev.yourdrobe.data.entity.OutfitEntity

@Dao
interface OutfitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: OutfitEntity)

    @Query("SELECT * FROM outfits ORDER BY name ASC")
    suspend fun getAll(): List<OutfitEntity>

    @Delete
    suspend fun delete(item: OutfitEntity)
}