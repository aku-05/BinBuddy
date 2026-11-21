package com.example.binbuddy.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.binbuddy.model.ScanOutput
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

// Owner: Pedro – runs ML Kit Image Labeling on the photo
class ScanViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading = MutableLiveData<Boolean>(false)
    var message = MutableLiveData<String>("")
    var scanOutput = MutableLiveData<ScanOutput?>(null)

    // ML Kit labeler (bundled model = works offline)
    private val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    // photo taken with the camera
    fun analyzeBitmap(photo: Bitmap, rotation: Int) {
        isLoading.value = true
        viewModelScope.launch {
            // 1. shrink + rotate the photo on a background thread (CPU work)
            val ready = withContext(Dispatchers.Default) { prepareBitmap(photo, rotation) }
            // 2. save it to the phone so History can show it later (file work)
            val path = withContext(Dispatchers.IO) { savePhoto(ready) }
            // 3. run ML Kit and wait for the answer
            try {
                val image = InputImage.fromBitmap(ready, 0)
                val labels = labeler.process(image).await()
                val names = ArrayList<String>()
                for (label in labels) {
                    println("ML Kit label: ${label.text} (${label.confidence})")
                    names.add(label.text)
                }
                scanOutput.value = ScanOutput(names, path)
            } catch (e: Exception) {
                e.printStackTrace()
                message.value = "Could not read this photo. Please try again."
            }
            isLoading.value = false
        }
    }

    // photo picked from the gallery
    fun analyzeUri(uri: Uri) {
        isLoading.value = true
        viewModelScope.launch {
            val photo = withContext(Dispatchers.IO) { loadBitmap(uri) }
            if (photo != null) {
                analyzeBitmap(photo, 0)
            } else {
                message.value = "Could not open this image."
                isLoading.value = false
            }
        }
    }

    // called by the Activity after it opened the Result screen,
    // so rotating the phone does not open it a second time
    fun resultHandled() {
        scanOutput.value = null
    }

    fun messageShown() {
        message.value = ""
    }

    private fun prepareBitmap(photo: Bitmap, rotation: Int): Bitmap {
        val maxSide = 1024
        val scale = min(1f, maxSide.toFloat() / max(photo.width, photo.height))
        val matrix = Matrix()
        matrix.postScale(scale, scale)
        matrix.postRotate(rotation.toFloat())
        return Bitmap.createBitmap(photo, 0, 0, photo.width, photo.height, matrix, true)
    }

    private fun loadBitmap(uri: Uri): Bitmap? {
        return try {
            val resolver = getApplication<Application>().contentResolver
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun savePhoto(photo: Bitmap): String {
        val folder = getApplication<Application>().filesDir
        val file = File(folder, "scan_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        photo.compress(Bitmap.CompressFormat.JPEG, 85, out)
        out.flush()
        out.close()
        return file.absolutePath
    }

    override fun onCleared() {
        labeler.close()
        super.onCleared()
    }
}
