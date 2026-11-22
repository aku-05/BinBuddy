package com.example.binbuddy.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.binbuddy.R
import com.example.binbuddy.databinding.ActivityImpactBinding
import com.example.binbuddy.model.ImpactStats
import com.example.binbuddy.viewmodel.ImpactViewModel
import com.google.android.material.progressindicator.LinearProgressIndicator

class ImpactActivity : AppCompatActivity() {
    lateinit var binding: ActivityImpactBinding
    private lateinit var viewModel: ImpactViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityImpactBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[ImpactViewModel::class.java]
        viewModel.stats.observe(this) { stats -> showStats(stats) }
    }

    override fun onResume() {
        super.onResume()
        BottomNav.setup(this, binding.bottomNav.root, R.id.nav_impact)
    }

    private fun showStats(stats: ImpactStats) {
        binding.textViewTotal.text = stats.total.toString()

        showRow(
            binding.progressRecycling,
            binding.textViewRecyclingCount,
            stats.recycling,
            stats.total
        )
        showRow(binding.progressCompost, binding.textViewCompostCount, stats.compost, stats.total)
        showRow(binding.progressGarbage, binding.textViewGarbageCount, stats.garbage, stats.total)
        showRow(binding.progressSpecial, binding.textViewSpecialCount, stats.special, stats.total)

        binding.textViewWeekTotal.text = getString(R.string.impact_week_items, stats.weekTotal)
        val counts = listOf(
            binding.weekCount0, binding.weekCount1, binding.weekCount2, binding.weekCount3,
            binding.weekCount4, binding.weekCount5, binding.weekCount6
        )
        for (i in counts.indices) counts[i].text = stats.weekCounts[i].toString()

        val bars = listOf(
            binding.weekBar0, binding.weekBar1, binding.weekBar2, binding.weekBar3,
            binding.weekBar4, binding.weekBar5, binding.weekBar6
        )
        WeekBars.show(this, bars, stats.weekCounts, 90, R.drawable.bg_bar, R.drawable.bg_bar_today)
    }

    private fun showRow(
        bar: LinearProgressIndicator,
        label: TextView,
        count: Int,
        total: Int
    ) {
        label.text = count.toString()
        bar.max = if (total == 0) 1 else total
        bar.setProgressCompat(count, true)
    }

    fun onButtonInfo(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }
}
