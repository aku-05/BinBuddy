package com.example.binbuddy.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import com.example.binbuddy.R
import com.example.binbuddy.model.BinCategory
import com.example.binbuddy.model.ImpactCalculator
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.File

// Owner: Akyikat – small shared helpers used by several screens

// keys for passing data from Scan to Result
object Extras {
    const val LABELS = "extra_labels"
    const val IMAGE_PATH = "extra_image_path"
}

// bottom bar on Home, History, Impact and About
object BottomNav {
    fun setup(activity: Activity, nav: BottomNavigationView, current: Int) {
        nav.selectedItemId = current
        nav.setOnItemSelectedListener { item ->
            if (item.itemId != current) {
                val target = when (item.itemId) {
                    R.id.nav_home -> MainActivity::class.java
                    R.id.nav_history -> HistoryActivity::class.java
                    R.id.nav_impact -> ImpactActivity::class.java
                    else -> AboutActivity::class.java
                }
                val intent = Intent(activity, target)
                // reuse the screen if it is already open instead of making a new copy
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                activity.startActivity(intent)
            }
            true
        }
    }
}

// colors and text for each bin
object BinStyle {
    fun mainColor(category: String): Int {
        return when (category) {
            BinCategory.RECYCLING -> R.color.bin_recycling
            BinCategory.COMPOST -> R.color.bin_compost
            BinCategory.SPECIAL -> R.color.bin_special
            else -> R.color.bin_garbage
        }
    }

    fun lightColor(category: String): Int {
        return when (category) {
            BinCategory.RECYCLING -> R.color.bin_recycling_bg
            BinCategory.COMPOST -> R.color.bin_compost_bg
            BinCategory.SPECIAL -> R.color.bin_special_bg
            else -> R.color.bin_garbage_bg
        }
    }

    fun hint(category: String): Int {
        return when (category) {
            BinCategory.RECYCLING -> R.string.hint_recycling
            BinCategory.COMPOST -> R.string.hint_compost
            BinCategory.SPECIAL -> R.string.hint_special
            else -> R.string.hint_garbage
        }
    }
}

// loads a saved photo; sampleSize 4 = a quarter of the size (for small thumbnails)
object PhotoLoader {
    fun load(path: String?, sampleSize: Int): Bitmap? {
        if (path == null || !File(path).exists()) return null
        val options = BitmapFactory.Options()
        options.inSampleSize = sampleSize
        return BitmapFactory.decodeFile(path, options)
    }
}

// draws the little "this week" bar chart (Home + Impact)
object WeekBars {
    fun show(context: Context, bars: List<View>, counts: List<Int>, maxHeightDp: Int,
             normalBar: Int, todayBar: Int) {
        val biggest = counts.maxOrNull() ?: 0
        val density = context.resources.displayMetrics.density
        val today = ImpactCalculator.todayIndex()
        for (i in bars.indices) {
            val heightDp = if (counts[i] == 0 || biggest == 0) 4
                           else 10 + (counts[i] * (maxHeightDp - 10)) / biggest
            val params = bars[i].layoutParams
            params.height = (heightDp * density).toInt()
            bars[i].layoutParams = params
            bars[i].setBackgroundResource(if (i == today) todayBar else normalBar)
        }
    }
}
