package com.plantpal.app.data.db

import android.content.Context
import android.util.Log
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.plantpal.app.data.model.PlantDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader

/**
 * Room database callback that seeds the SQLite knowledge base from assets/knowledge_base.json on first launch.
 */
class SeedCallback(
    private val context: Context,
    private val scope: CoroutineScope
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        Log.d(TAG, "PlantDatabase onCreate: Triggering initial knowledge base seeding")
        scope.launch(Dispatchers.IO) {
            seedDatabase(context)
        }
    }

    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        scope.launch(Dispatchers.IO) {
            val database = PlantDatabase.getInstance(context)
            if (database.plantDetailsDao().getCount() == 0) {
                Log.d(TAG, "PlantDatabase empty onOpen: Re-seeding knowledge base")
                seedDatabase(context)
            }
        }
    }

    companion object {
        private const val TAG = "SeedCallback"

        suspend fun seedDatabase(context: Context) {
            try {
                val inputStream = context.assets.open("knowledge_base.json")
                val reader = InputStreamReader(inputStream)
                val listType = object : TypeToken<List<PlantDetails>>() {}.type
                val detailsList: List<PlantDetails> = Gson().fromJson(reader, listType)
                reader.close()

                val database = PlantDatabase.getInstance(context)
                database.plantDetailsDao().insertAll(detailsList)
                Log.i(TAG, "Successfully seeded ${detailsList.size} botanical records into Room SQLite database")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to seed knowledge base from assets", e)
            }
        }
    }
}
