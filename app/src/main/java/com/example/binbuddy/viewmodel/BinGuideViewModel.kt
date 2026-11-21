package com.example.binbuddy.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.binbuddy.model.BinGuideData
import com.example.binbuddy.model.GuideItem

// Owner: Kamolchanok – Bin color guide screen
class BinGuideViewModel : ViewModel() {
    var items = MutableLiveData<List<GuideItem>>(BinGuideData.items)
}
