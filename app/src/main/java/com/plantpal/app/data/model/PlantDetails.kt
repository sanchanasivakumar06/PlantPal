package com.plantpal.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * PlantDetails Entity representing botanical knowledge base entry in SQLite via Room.
 * Maps to syllabus topic: SQLite Database Storage & Data Modeling.
 */
@Entity(tableName = "plant_details")
data class PlantDetails(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "class_key")
    @SerializedName("class_key")
    val classKey: String,

    @ColumnInfo(name = "crop")
    @SerializedName("crop")
    val crop: String,

    @ColumnInfo(name = "name")
    @SerializedName("name")
    val name: String,

    @ColumnInfo(name = "type")
    @SerializedName("type")
    val type: String, // "Disease", "Pest", or "Healthy"

    @ColumnInfo(name = "contagious")
    @SerializedName("contagious")
    val contagious: Boolean,

    @ColumnInfo(name = "severity")
    @SerializedName("severity")
    val severity: String,

    @ColumnInfo(name = "description")
    @SerializedName("description")
    val description: String,

    @ColumnInfo(name = "symptoms")
    @SerializedName("symptoms")
    val symptoms: String,

    @ColumnInfo(name = "causes")
    @SerializedName("causes")
    val causes: String,

    @ColumnInfo(name = "precautions")
    @SerializedName("precautions")
    val precautions: String,

    @ColumnInfo(name = "treatment_organic")
    @SerializedName("treatment_organic")
    val treatmentOrganic: String,

    @ColumnInfo(name = "treatment_chemical")
    @SerializedName("treatment_chemical")
    val treatmentChemical: String
)
