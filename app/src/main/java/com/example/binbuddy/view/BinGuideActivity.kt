package com.example.binbuddy.view

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.binbuddy.R
import com.example.binbuddy.databinding.ActivityBinGuideBinding
import com.example.binbuddy.databinding.ItemGuideBinding
import com.example.binbuddy.model.GuideItem
import com.example.binbuddy.viewmodel.BinGuideViewModel

// Owner: Kamolchanok – Bin color guide
class BinGuideActivity : AppCompatActivity() {
    lateinit var binding: ActivityBinGuideBinding
    private lateinit var viewModel: BinGuideViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBinGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[BinGuideViewModel::class.java]
        viewModel.items.observe(this) { items -> showItems(items) }
    }

    private fun showItems(items: List<GuideItem>) {
        binding.guideContainer.removeAllViews()
        for (item in items) {
            val row = ItemGuideBinding.inflate(layoutInflater, binding.guideContainer, false)
            val main = ContextCompat.getColor(this, mainColor(item.color))
            val light = ContextCompat.getColor(this, lightColor(item.color))
            row.textViewGuideTitle.text = item.title
            row.textViewGuideTitle.setTextColor(main)
            row.textViewGuideDescription.text = item.description
            row.imageViewGuideIcon.imageTintList = ColorStateList.valueOf(main)
            row.imageViewGuideIcon.backgroundTintList = ColorStateList.valueOf(light)
            binding.guideContainer.addView(row.root)
        }
    }

    private fun mainColor(color: String): Int {
        return when (color) {
            "blue" -> R.color.bin_recycling
            "green" -> R.color.bin_compost
            "yellow" -> R.color.guide_yellow
            "red" -> R.color.bin_special
            else -> R.color.bin_garbage
        }
    }

    private fun lightColor(color: String): Int {
        return when (color) {
            "blue" -> R.color.bin_recycling_bg
            "green" -> R.color.bin_compost_bg
            "yellow" -> R.color.guide_yellow_bg
            "red" -> R.color.bin_special_bg
            else -> R.color.bin_garbage_bg
        }
    }

    fun onButtonBack(view: View) {
        finish()
    }
}
