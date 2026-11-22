package com.example.binbuddy.model

data class GuideItem(
    val color: String,        // "blue", "green", "yellow", "black" or "red"
    val title: String,
    val description: String
)

object BinGuideData {
    val items = listOf(
        GuideItem(
            "blue", "Blue - Recyclables",
            "Common in Canada & the U.S.: paper, cardboard, glass, cans and some plastics."
        ),
        GuideItem(
            "green", "Green - Organics & compost",
            "An eco-friendly cue; often food or yard waste. Can also mean garbage or recycling locally."
        ),
        GuideItem(
            "yellow", "Yellow - Plastics & packaging",
            "Often plastics, mixed recyclables or specific packaging, depending on the local system."
        ),
        GuideItem(
            "black", "Black or grey - General garbage",
            "Commonly used for non-recyclable waste."
        ),
        GuideItem(
            "red", "Red - Special handling",
            "May mean hazardous or medical waste, or general trash. Check local standards."
        )
    )
}
