package com.plantpal.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ScanHistory Entity representing persisted diagnosis scans in SQLite via Room.
 */
@Entity(tableName = "scan_history")
data class ScanHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "image_path")
    val imagePath: String,

    @ColumnInfo(name = "class_key")
    val classKey: String,

    @ColumnInfo(name = "confidence")
    val confidence: Float,

    @ColumnInfo(name = "top3_json")
    val top3Json: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "humidity")
    val humidity: Double? = null,

    @ColumnInfo(name = "temperature")
    val temperature: Double? = null
) {
    val formattedDate: String
        get() = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(timestamp))

    val dateGroup: String
        get() = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))

    val confidencePercent: Int
        get() = (confidence * 100).toInt().coerceIn(0, 100)
}
