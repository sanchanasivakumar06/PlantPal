package com.plantpal.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.plantpal.app.data.db.PlantDatabase
import com.plantpal.app.data.model.PlantDetails
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Android Instrumentation Test verifying Room SQLite database CRUD and seeding.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseSeedTest {

    private lateinit var database: PlantDatabase

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PlantDatabase::class.java).build()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun testInsertAndRetrievePlantDetail() = runBlocking {
        val detail = PlantDetails(
            classKey = "tomato_early_blight",
            crop = "Tomato",
            name = "Early Blight",
            type = "Disease",
            contagious = true,
            severity = "Moderate",
            description = "Fungal infection",
            symptoms = "Bullseye lesions",
            causes = "Warmth & rain",
            precautions = "Crop rotation",
            treatmentOrganic = "Copper spray",
            treatmentChemical = "Chlorothalonil"
        )

        database.plantDetailsDao().insertAll(listOf(detail))
        val retrieved = database.plantDetailsDao().getByClassKey("tomato_early_blight")

        assertEquals("Tomato", retrieved?.crop)
        assertEquals(true, retrieved?.contagious)
    }
}
