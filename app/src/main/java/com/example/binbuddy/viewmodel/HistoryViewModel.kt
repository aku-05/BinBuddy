package com.example.binbuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.binbuddy.model.ScanDatabase
import com.example.binbuddy.model.ScanItem
import com.example.binbuddy.model.ScanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val ALL = "All"
    }

    private val repository: ScanRepository
    private val allScans: LiveData<List<ScanItem>>
    val totalCount: LiveData<Int>

    // the list the screen shows (after search + filter)
    val shownScans = MediatorLiveData<List<ScanItem>>()

    private var category = ALL
    private var searchText = ""

    init {
        val dao = ScanDatabase.getDatabase(application).scanDao()
        repository = ScanRepository(dao)
        allScans = repository.allScans
        totalCount = allScans.map { it.size }
        // whenever the database changes, filter again
        shownScans.addSource(allScans) { applyFilter() }
    }

    fun setCategory(newCategory: String) {
        category = newCategory
        applyFilter()
    }

    fun setSearch(text: String) {
        searchText = text.trim()
        applyFilter()
    }

    fun delete(scan: ScanItem) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(scan)
        // delete the photo too
        if (scan.imagePath != null) {
            File(scan.imagePath).delete()
        }
    }

    private fun applyFilter() {
        val list = allScans.value ?: listOf()
        shownScans.value = list.filter { scan ->
            val categoryOk = category == ALL || scan.category == category
            val searchOk =
                searchText.isEmpty() || scan.itemName.contains(searchText, ignoreCase = true)
            categoryOk && searchOk
        }
    }
}
