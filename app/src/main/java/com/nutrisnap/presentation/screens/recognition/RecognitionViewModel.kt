package com.nutrisnap.presentation.screens.recognition

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ml.FoodClassifier
import com.nutrisnap.data.ml.FoodPrediction
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class RecognitionUiState(
    val imageUri: Uri? = null,
    val isAnalyzing: Boolean = true,
    val predictions: List<FoodPrediction> = emptyList(),
    val matchedFoods: Map<String, FoodItem> = emptyMap(),
    val errorMessage: String? = null
)

@HiltViewModel
class RecognitionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val foodClassifier: FoodClassifier,
    private val foodRepository: FoodRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecognitionUiState())
    val uiState: StateFlow<RecognitionUiState> = _uiState.asStateFlow()

    init {
        val uriStr: String? = savedStateHandle["imageUri"]
        if (uriStr != null) {
            val uri = Uri.parse(uriStr)
            _uiState.value = _uiState.value.copy(imageUri = uri)
            analyzeImage(uri)
        } else {
            _uiState.value = _uiState.value.copy(isAnalyzing = false, errorMessage = "No image provided")
        }
    }

    fun analyzeImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAnalyzing = true, errorMessage = null)
            try {
                val bitmap = loadBitmapFromUri(uri)
                if (bitmap != null) {
                    val predictions = withContext(Dispatchers.Default) {
                        foodClassifier.classifyImage(bitmap)
                    }

                    // Retrieve verified nutrition records for matched IDs
                    val matchedMap = mutableMapOf<String, FoodItem>()
                    for (pred in predictions) {
                        if (pred.matchedFoodId != null) {
                            val item = foodRepository.getFoodById(pred.matchedFoodId).firstOrNull()
                            if (item != null) {
                                matchedMap[pred.matchedFoodId] = item
                            }
                        }
                    }

                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        predictions = predictions,
                        matchedFoods = matchedMap
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        errorMessage = "Unable to process image bitmap"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAnalyzing = false,
                    errorMessage = e.localizedMessage ?: "Recognition failed"
                )
            }
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
