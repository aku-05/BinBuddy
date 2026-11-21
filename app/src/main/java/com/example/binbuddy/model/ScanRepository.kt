package com.example.binbuddy.model

import androidx.lifecycle.LiveData

// Owner: Javier – the only class the ViewModels use to reach the database
class ScanRepository(private val dao: ScanDao) {

    val allScans: LiveData<List<ScanItem>> = dao.getAllScans()

    suspend fun insert(scan: ScanItem) {
        dao.insert(scan)
    }

    suspend fun delete(scan: ScanItem) {
        dao.delete(scan)
    }
}
