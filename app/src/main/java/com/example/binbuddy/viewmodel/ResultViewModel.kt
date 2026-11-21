package com.example.binbuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.binbuddy.model.BinRules
import com.example.binbuddy.model.ScanDatabase
import com.example.binbuddy.model.ScanItem
import com.example.binbuddy.model.ScanRepository
import com.example.binbuddy.model.SortResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Owner: Kamolchanok – turns labels into a bin and saves the scan automatically
class ResultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScanRepository
    var result = MutableLiveData<SortResult?>(null)
    var saved = MutableLiveData<Boolean>(false)

    init {
        val dao = ScanDatabase.getDatabase(application).scanDao()
        repository = ScanRepository(dao)
    }

    fun load(labels: List<String>, imagePath: String?) {
        // the ViewModel survives rotation: don't classify (or save) twice
        if (result.value != null) return

        viewModelScope.launch {
            val sort = withContext(Dispatchers.Default) { BinRules.classify(labels) }
            result.value = sort

            val scan = ScanItem(
                itemName = sort.itemName,
                material = sort.material,
                category = sort.category,
                tip = sort.steps.first().title,
                imagePath = imagePath
            )
            withContext(Dispatchers.IO) { repository.insert(scan) }
            saved.value = true
        }
    }
}
