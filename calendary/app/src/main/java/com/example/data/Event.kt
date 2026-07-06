package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String, // Format: YYYY-MM-DD
    val startTime: String, // Format: HH:MM
    val endTime: String, // Format: HH:MM
    val colorHex: String // e.g. "#FF5252"
)
