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
import com.example.binbuddy.databinding.ActivityResultBinding
import com.example.binbuddy.databinding.ItemStepBinding
import com.example.binbuddy.model.SortResult
import com.example.binbuddy.viewmodel.ResultViewModel

// Owner: Kamolchanok – shows which bin + the "Before you bin it" steps
class ResultActivity : AppCompatActivity() {
    lateinit var binding: ActivityResultBinding
    private lateinit var viewModel: ResultViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val labels = intent.getStringArrayListExtra(Extras.LABELS) ?: arrayListOf()
        val imagePath = intent.getStringExtra(Extras.IMAGE_PATH)

        val photo = PhotoLoader.load(imagePath, 2)
        if (photo != null) binding.imageViewPhoto.setImageBitmap(photo)

        viewModel = ViewModelProvider(this)[ResultViewModel::class.java]

        viewModel.result.observe(this) { result ->
            if (result != null) showResult(result)
        }
        viewModel.saved.observe(this) { saved ->
            binding.textViewSaved.visibility = if (saved) View.VISIBLE else View.INVISIBLE
        }

        viewModel.load(labels, imagePath)
    }

    private fun showResult(result: SortResult) {
        binding.textViewItemName.text = result.itemName
        binding.textViewMaterial.text = getString(R.string.result_material, result.material)

        // color the bin card
        val main = ContextCompat.getColor(this, BinStyle.mainColor(result.category))
        val light = ContextCompat.getColor(this, BinStyle.lightColor(result.category))
        binding.cardBin.setCardBackgroundColor(light)
        binding.imageViewBin.imageTintList = ColorStateList.valueOf(main)
        binding.textViewBinLabel.setTextColor(main)
        binding.textViewBinName.setTextColor(main)
        binding.textViewBinName.text = result.category
        binding.textViewBinHint.text = getString(BinStyle.hint(result.category))

        // one row per step
        binding.stepsContainer.removeAllViews()
        for (i in result.steps.indices) {
            val step = ItemStepBinding.inflate(layoutInflater, binding.stepsContainer, false)
            step.textViewNumber.text = (i + 1).toString()
            step.textViewStepTitle.text = result.steps[i].title
            step.textViewStepDetail.text = result.steps[i].detail
            binding.stepsContainer.addView(step.root)
        }
    }

    fun onButtonScanAgain(view: View) {
        finish()   // goes back to the camera
    }

    fun onButtonBack(view: View) {
        finish()
    }

    fun onButtonInfo(view: View) {
        startActivity(Intent(this, BinGuideActivity::class.java))
    }
}
