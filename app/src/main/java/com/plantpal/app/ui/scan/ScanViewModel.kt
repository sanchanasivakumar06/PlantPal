package com.plantpal.app.ui.scan

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.plantpal.app.PlantPalApp
import com.plantpal.app.data.model.PlantDetails
import com.plantpal.app.data.model.Prediction
import com.plantpal.app.data.model.ScanHistory
import com.plantpal.app.ml.ImageQualityChecker
import com.plantpal.app.util.ImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ScanViewModel: Executes inference, checks image quality, stores state survive rotation,
 * checks contagion alerts, and saves to SQLite via Room.
 */
class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PlantPalApp
    private val classifier = app.classifier
    private val plantRepo = app.plantRepository
    private val notificationHelper = app.notificationHelper
    private val weatherRepo = app.weatherRepository

    sealed class ScanState {
        object Idle : ScanState()
        object Analyzing : ScanState()
        data class QualityWarning(val message: String) : ScanState()
        data class Success(
            val imagePath: String,
            val topPredictions: List<Prediction>,
            val details: PlantDetails?,
            val isLowConfidence: Boolean,
            val highHumidityWarning: Boolean,
            val contagionWarning: Boolean
        ) : ScanState()
        data class Error(val message: String) : ScanState()
    }

    private val _scanState = MutableLiveData<ScanState>(ScanState.Idle)
    val scanState: LiveData<ScanState> = _scanState

    fun processImage(bitmap: Bitmap, latitude: Double = 28.6139, longitude: Double = 77.2090) {
        _scanState.value = ScanState.Analyzing

        viewModelScope.launch {
            // 1. Image Quality Validation (Blur and Brightness)
            val qualityResult = withContext(Dispatchers.Default) {
                ImageQualityChecker.checkQuality(bitmap)
            }

            if (!qualityResult.isAcceptable) {
                _scanState.value = ScanState.QualityWarning(
                    qualityResult.message ?: "Image quality inadequate for reliable diagnosis."
                )
                return@launch
            }

            // 2. Persist Captured Image to local storage
            val imagePath = ImageStorage.saveBitmap(app, bitmap)

            // 3. Run TFLite Inference
            val predictions = withContext(Dispatchers.Default) {
                classifier.classify(bitmap)
            }

            if (predictions.isEmpty()) {
                _scanState.value = ScanState.Error("No diagnosis could be generated.")
                return@launch
            }

            val topPrediction = predictions.first()
            val isLowConfidence = topPrediction.confidence < 0.60f

            // 4. Fetch botanical information from SQLite via Room
            val details = plantRepo.getPlantDetails(topPrediction.classKey)

            // 5. Query microclimate for humidity risk
            val weatherResult = weatherRepo.getMicroclimate(latitude, longitude)
            val weather = weatherResult.getOrNull()
            val currentHumidity = weather?.current?.relativeHumidity ?: 50.0
            val currentTemp = weather?.current?.temperature ?: 24.0

            val isDisease = topPrediction.type == "Disease"
            val highHumidityRisk = (currentHumidity >= 80.0) && isDisease
            val isContagious = (details?.contagious == true) && (topPrediction.confidence >= 0.75f)

            // 6. Trigger high-priority contagion notification if condition met
            if (isContagious) {
                notificationHelper.showContagionAlert(topPrediction.displayName, topPrediction.crop)
            }

            // 7. Auto-save scan to SQLite history
            val top3Json = Gson().toJson(predictions)
            val scanRecord = ScanHistory(
                imagePath = imagePath,
                classKey = topPrediction.classKey,
                confidence = topPrediction.confidence,
                top3Json = top3Json,
                humidity = currentHumidity,
                temperature = currentTemp
            )
            plantRepo.saveScan(scanRecord)

            _scanState.value = ScanState.Success(
                imagePath = imagePath,
                topPredictions = predictions,
                details = details,
                isLowConfidence = isLowConfidence,
                highHumidityWarning = highHumidityRisk,
                contagionWarning = isContagious
            )
        }
    }

    fun resetState() {
        _scanState.value = ScanState.Idle
    }
}
