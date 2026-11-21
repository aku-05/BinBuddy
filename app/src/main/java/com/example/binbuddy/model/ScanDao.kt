package com.example.binbuddy.model

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Owner: Javier – all the SQL for the scan history
@Dao
interface ScanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scan: ScanItem)

    @Delete
    suspend fun delete(scan: ScanItem)

    // newest first, so the first item is always the last thing scanned
    @Query("SELECT * FROM scan_table ORDER BY timestamp DESC")
    fun getAllScans(): LiveData<List<ScanItem>>
}
