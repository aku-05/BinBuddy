package com.example.binbuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.binbuddy.model.ImpactCalculator
import com.example.binbuddy.model.ImpactStats
import com.example.binbuddy.model.ScanDatabase
import com.example.binbuddy.model.ScanRepository

// Owner: Akyikat – Impact (stats) screen
class ImpactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScanRepository
    val stats: LiveData<ImpactStats>

    init {
        val dao = ScanDatabase.getDatabase(application).scanDao()
        repository = ScanRepository(dao)
        stats = repository.allScans.map { scans -> ImpactCalculator.build(scans) }
    }
}
