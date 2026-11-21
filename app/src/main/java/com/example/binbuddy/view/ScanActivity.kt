package com.example.binbuddy.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.binbuddy.R
import com.example.binbuddy.databinding.ActivityScanBinding
import com.example.binbuddy.viewmodel.ScanViewModel

// Owner: Pedro – camera preview, take photo or pick from gallery
class ScanActivity : AppCompatActivity() {
    lateinit var binding: ActivityScanBinding
    private lateinit var viewModel: ScanViewModel
    private var imageCapture: ImageCapture? = null
    private var useFrontCamera = false

    // asks the user for camera permission
    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startCamera()
            } else {
                binding.textViewHint.text = getString(R.string.scan_no_permission)
            }
        }

    // opens the photo picker (gallery)
    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) viewModel.analyzeUri(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityScanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // white status bar icons on the dark background
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        viewModel = ViewModelProvider(this)[ScanViewModel::class.java]

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.buttonCapture.isEnabled = !loading
            binding.buttonGallery.isEnabled = !loading
        }

        viewModel.message.observe(this) { text ->
            if (text.isNotEmpty()) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
                viewModel.messageShown()
            }
        }

        viewModel.scanOutput.observe(this) { output ->
            if (output != null) {
                val intent = Intent(this, ResultActivity::class.java)
                intent.putStringArrayListExtra(Extras.LABELS, output.labels)
                intent.putExtra(Extras.IMAGE_PATH, output.imagePath)
                startActivity(intent)
                viewModel.resultHandled()
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    // CameraX: show the live preview and get ready to take a photo
    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(binding.previewView.surfaceProvider)
            imageCapture = ImageCapture.Builder().build()
            val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                           else CameraSelector.DEFAULT_BACK_CAMERA
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, selector, preview, imageCapture)
            } catch (e: Exception) {
                println("Camera failed: ${e.message}")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    fun onButtonCapture(view: View) {
        val capture = imageCapture ?: return
        capture.takePicture(ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val photo = image.toBitmap()
                    val rotation = image.imageInfo.rotationDegrees
                    image.close()
                    viewModel.analyzeBitmap(photo, rotation)
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(this@ScanActivity, R.string.scan_error, Toast.LENGTH_SHORT).show()
                }
            })
    }

    fun onButtonGallery(view: View) {
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun onButtonFlip(view: View) {
        useFrontCamera = !useFrontCamera
        startCamera()
    }

    fun onButtonClose(view: View) {
        finish()
    }
}
