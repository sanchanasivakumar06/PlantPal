package com.plantpal.app.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.plantpal.app.data.model.PlantDetails

/**
 * PlantDatabaseHelper: Raw SQLiteOpenHelper implementation.
 * Provided specifically for 24X504 Mobile App Lab faculty requirement comparison:
 * Shows traditional raw SQLite schema creation, cursor querying, and ContentValues operations
 * alongside modern Android Jetpack Room architecture.
 */
class PlantDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "plantpal_raw_sqlite.db"
        const val DATABASE_VERSION = 1

        // Table: plant_details
        const val TABLE_PLANT_DETAILS = "plant_details"
        const val COL_ID = "id"
        const val COL_CLASS_KEY = "class_key"
        const val COL_CROP = "crop"
        const val COL_NAME = "name"
        const val COL_TYPE = "type"
        const val COL_CONTAGIOUS = "contagious"
        const val COL_SEVERITY = "severity"
        const val COL_DESCRIPTION = "description"
        const val COL_SYMPTOMS = "symptoms"
        const val COL_CAUSES = "causes"
        const val COL_PRECAUTIONS = "precautions"
        const val COL_TREATMENT_ORGANIC = "treatment_organic"
        const val COL_TREATMENT_CHEMICAL = "treatment_chemical"

        // Table: scan_history
        const val TABLE_SCAN_HISTORY = "scan_history"
        const val COL_IMAGE_PATH = "image_path"
        const val COL_CONFIDENCE = "confidence"
        const val COL_TOP3_JSON = "top3_json"
        const val COL_TIMESTAMP = "timestamp"
        const val COL_HUMIDITY = "humidity"
        const val COL_TEMPERATURE = "temperature"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createPlantDetailsTable = """
            CREATE TABLE $TABLE_PLANT_DETAILS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CLASS_KEY TEXT NOT NULL UNIQUE,
                $COL_CROP TEXT NOT NULL,
                $COL_NAME TEXT NOT NULL,
                $COL_TYPE TEXT NOT NULL,
                $COL_CONTAGIOUS INTEGER NOT NULL,
                $COL_SEVERITY TEXT NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_SYMPTOMS TEXT NOT NULL,
                $COL_CAUSES TEXT NOT NULL,
                $COL_PRECAUTIONS TEXT NOT NULL,
                $COL_TREATMENT_ORGANIC TEXT NOT NULL,
                $COL_TREATMENT_CHEMICAL TEXT NOT NULL
            );
        """.trimIndent()

        val createScanHistoryTable = """
            CREATE TABLE $TABLE_SCAN_HISTORY (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_IMAGE_PATH TEXT NOT NULL,
                $COL_CLASS_KEY TEXT NOT NULL,
                $COL_CONFIDENCE REAL NOT NULL,
                $COL_TOP3_JSON TEXT NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL,
                $COL_HUMIDITY REAL,
                $COL_TEMPERATURE REAL
            );
        """.trimIndent()

        db.execSQL(createPlantDetailsTable)
        db.execSQL(createScanHistoryTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PLANT_DETAILS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SCAN_HISTORY")
        onCreate(db)
    }

    fun insertPlantDetail(detail: PlantDetails): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_CLASS_KEY, detail.classKey)
            put(COL_CROP, detail.crop)
            put(COL_NAME, detail.name)
            put(COL_TYPE, detail.type)
            put(COL_CONTAGIOUS, if (detail.contagious) 1 else 0)
            put(COL_SEVERITY, detail.severity)
            put(COL_DESCRIPTION, detail.description)
            put(COL_SYMPTOMS, detail.symptoms)
            put(COL_CAUSES, detail.causes)
            put(COL_PRECAUTIONS, detail.precautions)
            put(COL_TREATMENT_ORGANIC, detail.treatmentOrganic)
            put(COL_TREATMENT_CHEMICAL, detail.treatmentChemical)
        }
        return db.insertWithOnConflict(TABLE_PLANT_DETAILS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getPlantDetail(classKey: String): PlantDetails? {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_PLANT_DETAILS,
            null,
            "$COL_CLASS_KEY = ?",
            arrayOf(classKey),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val detail = PlantDetails(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                classKey = cursor.getString(cursor.getColumnIndexOrThrow(COL_CLASS_KEY)),
                crop = cursor.getString(cursor.getColumnIndexOrThrow(COL_CROP)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                contagious = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CONTAGIOUS)) == 1,
                severity = cursor.getString(cursor.getColumnIndexOrThrow(COL_SEVERITY)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                symptoms = cursor.getString(cursor.getColumnIndexOrThrow(COL_SYMPTOMS)),
                causes = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAUSES)),
                precautions = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRECAUTIONS)),
                treatmentOrganic = cursor.getString(cursor.getColumnIndexOrThrow(COL_TREATMENT_ORGANIC)),
                treatmentChemical = cursor.getString(cursor.getColumnIndexOrThrow(COL_TREATMENT_CHEMICAL))
            )
            cursor.close()
            detail
        } else {
            cursor.close()
            null
        }
    }
}
