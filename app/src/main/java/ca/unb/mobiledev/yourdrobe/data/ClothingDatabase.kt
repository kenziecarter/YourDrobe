package ca.unb.mobiledev.yourdrobe.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ca.unb.mobiledev.yourdrobe.data.dao.*
import ca.unb.mobiledev.yourdrobe.data.entity.*

@Database(
    entities = [ClothingEntity::class, OutfitEntity::class, OutfitClothingCrossRef::class],
    version = 2,
    exportSchema = false
)
abstract class ClothingDatabase : RoomDatabase() {

    abstract fun clothingDao(): ClothingDao

    abstract fun outfitDao(): OutfitDao

    companion object {
        @Volatile
        private var INSTANCE: ClothingDatabase? = null

        fun getDatabase(context: Context): ClothingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClothingDatabase::class.java,
                    "yourdrobe_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
