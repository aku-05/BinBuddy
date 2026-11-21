package com.example.binbuddy.model

// Owner: Pedro – what the Scan screen hands to the Result screen
data class ScanOutput(
    val labels: ArrayList<String>,   // ML Kit labels, most confident first
    val imagePath: String
)
