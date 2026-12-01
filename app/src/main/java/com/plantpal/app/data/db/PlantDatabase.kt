package com.plantpal.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.plantpal.app.data.model.PlantDetails
import com.plantpal.app.data.model.ScanHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * PlantDatabase: Central Room database class.
 *
 * NOTE FOR COLLEGE LAB SYLLABUS:
 * Room is Android Jetpack's official object-mapping abstraction layer directly over SQLite.
 * It provides compile-time SQLite query verification, LiveData/Flow observation, and manages
 * the underlying SQLiteOpenHelper connection pool.
 */
@Database(
    entities = [PlantDetails::class, ScanHistory::class],
    version = 1,
    exportSchema = false
)
abstract class PlantDatabase : RoomDatabase() {

    abstract fun plantDetailsDao(): PlantDetailsDao
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: PlantDatabase? = null

        private const val DATABASE_NAME = "plantpal_db"

        fun getInstance(context: Context): PlantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SeedCallback(context.applicationContext, CoroutineScope(Dispatchers.IO)))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
