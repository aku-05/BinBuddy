package com.example.binbuddy.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.binbuddy.R
import com.example.binbuddy.databinding.ActivityAboutBinding
import com.example.binbuddy.databinding.ItemTeamMemberBinding
import com.example.binbuddy.viewmodel.AboutViewModel

// Owner: Akyikat – About screen: what the app does + group members (required, 5%)
class AboutActivity : AppCompatActivity() {
    lateinit var binding: ActivityAboutBinding
    private lateinit var viewModel: AboutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[AboutViewModel::class.java]
        viewModel.team.observe(this) { team ->
            binding.teamContainer.removeAllViews()
            for (member in team) {
                val row = ItemTeamMemberBinding.inflate(layoutInflater, binding.teamContainer, false)
                row.textViewMemberName.text = member.name
                row.textViewMemberDetails.text = "${member.studentNumber} · ${member.section}"
                binding.teamContainer.addView(row.root)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BottomNav.setup(this, binding.bottomNav.root, R.id.nav_about)
    }

    fun onButtonInfo(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }
}
