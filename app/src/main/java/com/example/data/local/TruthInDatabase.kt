package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        DailyLogEntity::class,
        HealthProfileEntity::class,
        BlacklistedIngredientEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TruthInDatabase : RoomDatabase() {
    abstract fun truthInDao(): TruthInDao

    companion object {
        @Volatile
        private var INSTANCE: TruthInDatabase? = null

        fun getInstance(context: Context): TruthInDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TruthInDatabase::class.java,
                    "truthin_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
