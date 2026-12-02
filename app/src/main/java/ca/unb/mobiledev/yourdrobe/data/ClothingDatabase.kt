
package ca.unb.mobiledev.yourdrobe.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ca.unb.mobiledev.yourdrobe.data.dao.*
import ca.unb.mobiledev.yourdrobe.data.entity.*

@Database(
    entities = [
        ClothingEntity::class,
        OutfitEntity::class,
        OutfitClothingCrossRef::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ClothingDatabase : RoomDatabase() {

    abstract fun clothingDao(): ClothingDao

    abstract fun outfitDao(): OutfitDao

    companion object {

        @Volatile
        private var INSTANCE: ClothingDatabase? = null

        // Migration from database version 1 to version 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // 1. Recreate clothing table using "colours"
                db.execSQL("""
                    CREATE TABLE clothing_items_new (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        type TEXT NOT NULL,
                        colours TEXT NOT NULL,
                        pattern TEXT NOT NULL,
                        warmth TEXT NOT NULL,
                        imageUri TEXT NOT NULL,
                        isAvailable INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                """)

                // Copy existing clothing records
                db.execSQL("""
                    INSERT INTO clothing_items_new (
                        id, name, category, type, colours,
                        pattern, warmth, imageUri, isAvailable
                    )
                    SELECT
                        id, name, category, type, colors,
                        pattern, warmth, imageUri, isAvailable
                    FROM clothing_items
                """)

                db.execSQL("DROP TABLE clothing_items")

                db.execSQL("""
                    ALTER TABLE clothing_items_new
                    RENAME TO clothing_items
                """)

                // 2. Create outfits table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS outfits (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        isFavorite INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                """)

                // 3. Create outfit-clothing relationship table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS outfit_clothing_cross_ref (
                        outfitId TEXT NOT NULL,
                        clothingId TEXT NOT NULL,
                        PRIMARY KEY(outfitId, clothingId),
                        FOREIGN KEY(outfitId)
                            REFERENCES outfits(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE,
                        FOREIGN KEY(clothingId)
                            REFERENCES clothing_items(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                """)

                // 4. Create required index
                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS
                    index_outfit_clothing_cross_ref_clothingId
                    ON outfit_clothing_cross_ref(clothingId)
                """)
            }
        }

        fun getDatabase(context: Context): ClothingDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClothingDatabase::class.java,
                    "yourdrobe_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
