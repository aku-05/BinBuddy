package com.example.binbuddy.view

import android.content.Intent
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
import com.example.binbuddy.databinding.ActivityMainBinding
import com.example.binbuddy.model.ImpactStats
import com.example.binbuddy.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        viewModel.stats.observe(this) { stats -> showStats(stats) }
    }

    override fun onResume() {
        super.onResume()
        BottomNav.setup(this, binding.bottomNav.root, R.id.nav_home)
    }

    private fun showStats(stats: ImpactStats) {
        binding.textViewWeekCount.text = stats.weekTotal.toString()
        val bars = listOf(
            binding.weekBar0, binding.weekBar1, binding.weekBar2, binding.weekBar3,
            binding.weekBar4, binding.weekBar5, binding.weekBar6
        )
        WeekBars.show(
            this,
            bars,
            stats.weekCounts,
            44,
            R.drawable.bg_bar_home,
            R.drawable.bg_bar_home_today
        )

        val latest = stats.latest
        if (latest == null) {
            binding.cardLatest.visibility = View.GONE
            binding.textViewNoScans.visibility = View.VISIBLE
        } else {
            binding.cardLatest.visibility = View.VISIBLE
            binding.textViewNoScans.visibility = View.GONE
            binding.textViewLatestName.text = latest.itemName
            val time = SimpleDateFormat(
                "MMM d, h:mm a",
                Locale.getDefault()
            ).format(Date(latest.timestamp))
            binding.textViewLatestDetails.text = "${latest.category} - $time"

            val photo = PhotoLoader.load(latest.imagePath, 4)
            if (photo != null) {
                binding.imageViewLatestPhoto.setImageBitmap(photo)
                binding.imageViewLatestPhoto.visibility = View.VISIBLE
                binding.imageViewLatestIcon.visibility = View.GONE
            } else {
                binding.imageViewLatestPhoto.visibility = View.GONE
                binding.imageViewLatestIcon.visibility = View.VISIBLE
                binding.imageViewLatestIcon.imageTintList =
                    ColorStateList.valueOf(
                        ContextCompat.getColor(
                            this,
                            BinStyle.mainColor(latest.category)
                        )
                    )
                binding.imageViewLatestIcon.backgroundTintList =
                    ColorStateList.valueOf(
                        ContextCompat.getColor(
                            this,
                            BinStyle.lightColor(latest.category)
                        )
                    )
            }
        }
    }

    fun onButtonScan(view: View) {
        startActivity(Intent(this, ScanActivity::class.java))
    }

    fun onButtonHistory(view: View) {
        binding.bottomNav.root.selectedItemId = R.id.nav_history
    }

    fun onButtonGuide(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }

    fun onButtonInfo(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }
}
