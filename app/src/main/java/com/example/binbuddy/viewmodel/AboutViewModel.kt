package com.example.binbuddy.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.binbuddy.model.AppInfo
import com.example.binbuddy.model.TeamMember

// Owner: Akyikat – About screen (what the app does + group members)
class AboutViewModel : ViewModel() {
    var team = MutableLiveData<List<TeamMember>>(AppInfo.team)
}
