package ca.unb.mobiledev.yourdrobe.data

import android.content.Context

object ClothingRepositoryProvider {

    @Volatile
    private var INSTANCE: ClothingRepository? = null

    fun getRepository(context: Context): ClothingRepository {
        return INSTANCE ?: synchronized(this) {
            val instance = ClothingRepository(
                ClothingDatabase.getDatabase(context).clothingDao()
            )

            INSTANCE = instance
            instance
        }
    }
}
