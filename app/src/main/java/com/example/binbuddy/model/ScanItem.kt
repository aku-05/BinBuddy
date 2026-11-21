package com.example.binbuddy.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Owner: Javier – one saved scan (one row in the Room table)
@Entity(tableName = "scan_table")
data class ScanItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,
    val material: String,
    val category: String,      // one of the BinCategory values
    val tip: String,
    val imagePath: String?,    // photo saved in the app's private folder
    val timestamp: Long = System.currentTimeMillis()
)
