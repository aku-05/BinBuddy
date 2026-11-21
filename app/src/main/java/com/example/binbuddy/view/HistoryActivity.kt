package com.example.binbuddy.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.binbuddy.R
import com.example.binbuddy.databinding.ActivityHistoryBinding
import com.example.binbuddy.model.BinCategory
import com.example.binbuddy.model.ScanItem
import com.example.binbuddy.viewmodel.HistoryViewModel

// Owner: Javier – Scan history screen
class HistoryActivity : AppCompatActivity() {
    lateinit var binding: ActivityHistoryBinding
    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = HistoryAdapter { scan -> confirmDelete(scan) }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]

        viewModel.shownScans.observe(this) { list ->
            adapter.setScans(list)
            binding.textViewEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.totalCount.observe(this) { count ->
            binding.textViewSubtitle.text = getString(R.string.history_subtitle, count)
        }

        // search box
        binding.editTextSearch.doAfterTextChanged { text ->
            viewModel.setSearch(text.toString())
        }

        // filter chips
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val category = when (checkedIds.firstOrNull()) {
                R.id.chipRecycling -> BinCategory.RECYCLING
                R.id.chipCompost -> BinCategory.COMPOST
                R.id.chipGarbage -> BinCategory.GARBAGE
                R.id.chipSpecial -> BinCategory.SPECIAL
                else -> HistoryViewModel.ALL
            }
            viewModel.setCategory(category)
        }
    }

    override fun onResume() {
        super.onResume()
        BottomNav.setup(this, binding.bottomNav.root, R.id.nav_history)
    }

    private fun confirmDelete(scan: ScanItem) {
        AlertDialog.Builder(this)
            .setTitle(R.string.history_delete_title)
            .setMessage(getString(R.string.history_delete_message, scan.itemName))
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete(scan) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    fun onButtonInfo(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }
}
