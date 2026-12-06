package ca.unb.mobiledev.yourdrobe.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import ca.unb.mobiledev.yourdrobe.data.entity.ClothingEntity

@Dao
interface ClothingDao {

    @Upsert
    suspend fun insert(item: ClothingEntity)

    @Query("SELECT * FROM clothing_items ORDER BY name ASC")
    suspend fun getAll(): List<ClothingEntity>

    @Delete
    suspend fun delete(item: ClothingEntity)
}
