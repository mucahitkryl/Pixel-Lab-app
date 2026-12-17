package com.example.ui.lab

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.DipImageProcessor
import com.example.model.CompareMode
import com.example.model.LabCategory
import com.example.model.LabMetrics
import com.example.model.LabOperation
import com.example.model.LabParameters
import com.example.model.SampleImageCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LabUiState(
    val selectedSampleId: String = SampleImageCatalog.items.first().id,
    val customPhotoLabel: String? = null,
    val selectedCategory: LabCategory = LabCategory.INTENSITY,
    val selectedOperation: LabOperation = LabOperation.HISTOGRAM_EQ,
    val params: LabParameters = LabParameters(),
    val compareMode: CompareMode = CompareMode.SPLIT,
    val originalBitmap: Bitmap? = null,
    val processedBitmap: Bitmap? = null,
    val metrics: LabMetrics? = null,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

class LabViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LabUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    private var processingJob: Job? = null

    init {
        loadSampleImage(SampleImageCatalog.items[1].id) // Start with Misty Valley for dramatic Histogram Eq!
    }

    fun loadSampleImage(sampleId: String) {
        val asset = SampleImageCatalog.items.firstOrNull { it.id == sampleId } ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedSampleId = sampleId,
                    customPhotoLabel = null,
                    isProcessing = true,
                    errorMessage = null
                )
            }
            val prepared = withContext(Dispatchers.IO) {
                val raw = BitmapFactory.decodeResource(getApplication<Application>().resources, asset.resId)
                DipImageProcessor.prepareWorkingBitmap(raw)
            }
            _uiState.update { it.copy(originalBitmap = prepared) }
            reprocessCurrent()
        }
    }

    fun loadUserImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            val prepared = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                    val maxDim = maxOf(opts.outWidth, opts.outHeight).coerceAtLeast(1)
                    var sampleSize = 1
                    while (maxDim / sampleSize > 1024) sampleSize *= 2

                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
                    raw?.let { DipImageProcessor.prepareWorkingBitmap(it) }
                }.getOrNull()
            }
            if (prepared != null) {
                _uiState.update {
                    it.copy(
                        selectedSampleId = "custom",
                        customPhotoLabel = "Kendi Fotoğrafım",
                        originalBitmap = prepared
                    )
                }
                reprocessCurrent()
            } else {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = "Seçilen fotoğraf okunamadı. Lütfen başka bir görsel deneyin."
                    )
                }
            }
        }
    }

    fun selectCategory(category: LabCategory) {
        val firstOp = LabOperation.entries.first { it.category == category }
        _uiState.update {
            it.copy(selectedCategory = category, selectedOperation = firstOp)
        }
        reprocessCurrent()
    }

    fun selectOperation(operation: LabOperation) {
        _uiState.update {
            it.copy(selectedCategory = operation.category, selectedOperation = operation)
        }
        reprocessCurrent()
    }

    fun launchPreset(operation: LabOperation, sampleId: String) {
        val shouldSwitchSample = _uiState.value.selectedSampleId != sampleId && _uiState.value.customPhotoLabel == null
        _uiState.update {
            it.copy(selectedCategory = operation.category, selectedOperation = operation)
        }
        if (shouldSwitchSample) {
            loadSampleImage(sampleId)
        } else {
            reprocessCurrent()
        }
    }

    fun updateParameters(transform: (LabParameters) -> LabParameters) {
        _uiState.update { it.copy(params = transform(it.params)) }
        reprocessCurrent()
    }

    fun resetParameters() {
        _uiState.update { it.copy(params = LabParameters()) }
        reprocessCurrent()
    }

    fun setCompareMode(mode: CompareMode) {
        _uiState.update { it.copy(compareMode = mode) }
    }

    private fun reprocessCurrent() {
        val state = _uiState.value
        val src = state.originalBitmap ?: return
        processingJob?.cancel()
        processingJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            val result = withContext(Dispatchers.Default) {
                DipImageProcessor.process(src, state.selectedOperation, state.params)
            }
            _uiState.update {
                it.copy(
                    processedBitmap = result.outputBitmap,
                    metrics = result.metrics,
                    isProcessing = false
                )
            }
        }
    }
}
