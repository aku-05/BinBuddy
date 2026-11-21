package com.example.binbuddy.model

data class ScanOutput(
    val labels: ArrayList<String>,   // ML Kit labels, most confident first
    val imagePath: String
)
