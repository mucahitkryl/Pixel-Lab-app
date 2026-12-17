package com.example.ui.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ColorChannelMode
import com.example.model.FrequencyFilterType
import com.example.model.LabOperation
import com.example.model.LabParameters
import com.example.model.PseudocolorMap
import com.example.model.RestorationFilterType
import com.example.model.StructuringShape
import com.example.ui.theme.MonoFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabParameterPanel(
    operation: LabOperation,
    params: LabParameters,
    onUpdate: ((LabParameters) -> LabParameters) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (operation) {
            LabOperation.GRAYSCALE,
            LabOperation.NEGATIVE,
            LabOperation.HISTOGRAM_EQ,
            LabOperation.LAPLACIAN_SHARPEN,
            LabOperation.SOBEL_EDGE,
            LabOperation.PREWITT_EDGE,
            LabOperation.FFT_SPECTRUM,
            LabOperation.OTSU_THRESHOLD -> {
                Text(
                    text = "Bu algoritma parametresiz (tam otomatik) çalışır; sonuç canlı histogram ve metrik kartında anında güncellenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LabOperation.QUANTIZATION -> {
                ParamSlider(
                    label = "Bit Derinliği (k)",
                    valueText = "${params.bitDepth} bit (${1 shl params.bitDepth} seviye)",
                    value = params.bitDepth.toFloat(),
                    range = 1f..7f,
                    steps = 5,
                    tag = "slider_bit_depth",
                    onValueChange = { v -> onUpdate { it.copy(bitDepth = v.roundToInt()) } }
                )
            }

            LabOperation.SUBSAMPLING -> {
                ParamSlider(
                    label = "Alt Örnekleme Faktörü",
                    valueText = "${params.subsampleFactor}×",
                    value = params.subsampleFactor.toFloat(),
                    range = 2f..20f,
                    steps = 17,
                    tag = "slider_subsample",
                    onValueChange = { v -> onUpdate { it.copy(subsampleFactor = v.roundToInt()) } }
                )
            }

            LabOperation.LOG_TRANSFORM -> {
                ParamSlider(
                    label = "Ölçek Katsayısı (c çarpanı)",
                    valueText = String.format(Locale.US, "×%.2f", params.logScale),
                    value = params.logScale,
                    range = 0.5f..1.6f,
                    tag = "slider_log_scale",
                    onValueChange = { v -> onUpdate { it.copy(logScale = v) } }
                )
            }

            LabOperation.GAMMA -> {
                ParamSlider(
                    label = "Gamma (γ)",
                    valueText = String.format(Locale.US, "%.2f", params.gamma),
                    value = params.gamma,
                    range = 0.2f..3.5f,
                    tag = "slider_gamma",
                    onValueChange = { v -> onUpdate { it.copy(gamma = v) } }
                )
            }

            LabOperation.CONTRAST_STRETCH -> {
                ParamSlider(
                    label = "Alt Sınır (r_min)",
                    valueText = "${params.stretchLow}",
                    value = params.stretchLow.toFloat(),
                    range = 0f..220f,
                    tag = "slider_stretch_low",
                    onValueChange = { v ->
                        val low = v.roundToInt()
                        onUpdate { it.copy(stretchLow = low, stretchHigh = maxOf(it.stretchHigh, low + 10)) }
                    }
                )
                ParamSlider(
                    label = "Üst Sınır (r_max)",
                    valueText = "${params.stretchHigh}",
                    value = params.stretchHigh.toFloat(),
                    range = 35f..255f,
                    tag = "slider_stretch_high",
                    onValueChange = { v ->
                        val high = v.roundToInt()
                        onUpdate { it.copy(stretchHigh = high, stretchLow = minOf(it.stretchLow, high - 10)) }
                    }
                )
            }

            LabOperation.BIT_PLANE -> {
                ParamSlider(
                    label = "Aktif Bit Düzlemi",
                    valueText = "Bit ${params.bitPlane} (${if (params.bitPlane == 7) "MSB" else if (params.bitPlane == 0) "LSB" else "2^${params.bitPlane}"})",
                    value = params.bitPlane.toFloat(),
                    range = 0f..7f,
                    steps = 6,
                    tag = "slider_bit_plane",
                    onValueChange = { v -> onUpdate { it.copy(bitPlane = v.roundToInt()) } }
                )
            }

            LabOperation.BOX_BLUR -> {
                KernelSizeChips(
                    selected = params.kernelSize,
                    options = listOf(3, 5, 7),
                    onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
                )
            }

            LabOperation.GAUSSIAN_BLUR -> {
                KernelSizeChips(
                    selected = params.kernelSize,
                    options = listOf(3, 5, 7),
                    onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
                )
                ParamSlider(
                    label = "Standart Sapma (σ)",
                    valueText = String.format(Locale.US, "%.2f", params.gaussianSigma),
                    value = params.gaussianSigma,
                    range = 0.4f..4.0f,
                    tag = "slider_gaussian_sigma",
                    onValueChange = { v -> onUpdate { it.copy(gaussianSigma = v) } }
                )
            }

            LabOperation.MEDIAN_FILTER -> {
                KernelSizeChips(
                    selected = params.kernelSize.coerceIn(3, 5),
                    options = listOf(3, 5),
                    onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
                )
            }

            LabOperation.UNSHARP_MASK -> {
                KernelSizeChips(
                    selected = params.kernelSize,
                    options = listOf(3, 5, 7),
                    onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
                )
                ParamSlider(
                    label = "Keskinleştirme Katsayısı (k)",
                    valueText = String.format(Locale.US, "%.2f", params.unsharpAmount),
                    value = params.unsharpAmount,
                    range = 0.2f..3.5f,
                    tag = "slider_unsharp_k",
                    onValueChange = { v -> onUpdate { it.copy(unsharpAmount = v) } }
                )
                ParamSlider(
                    label = "Bulanıklık σ",
                    valueText = String.format(Locale.US, "%.2f", params.gaussianSigma),
                    value = params.gaussianSigma,
                    range = 0.5f..3.5f,
                    tag = "slider_unsharp_sigma",
                    onValueChange = { v -> onUpdate { it.copy(gaussianSigma = v) } }
                )
            }

            LabOperation.CUSTOM_KERNEL -> {
                CustomKernelEditor(
                    kernel = params.customKernel,
                    onChange = { next -> onUpdate { it.copy(customKernel = next) } }
                )
            }

            LabOperation.FFT_LOWPASS, LabOperation.FFT_HIGHPASS -> {
                Text(
                    text = "Transfer Fonksiyonu H(u, v)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FrequencyFilterType.entries.forEach { ft ->
                        FilterChip(
                            selected = params.fftFilterType == ft,
                            onClick = { onUpdate { it.copy(fftFilterType = ft) } },
                            label = { Text(ft.labelTr) }
                        )
                    }
                }
                ParamSlider(
                    label = "Kesim Frekansı (D₀)",
                    valueText = "${params.fftCutoffD0.roundToInt()} px",
                    value = params.fftCutoffD0,
                    range = 4f..58f,
                    tag = "slider_fft_d0",
                    onValueChange = { v -> onUpdate { it.copy(fftCutoffD0 = v) } }
                )
                if (params.fftFilterType == FrequencyFilterType.BUTTERWORTH) {
                    ParamSlider(
                        label = "Butterworth Derecesi (n)",
                        valueText = "n = ${params.fftButterworthOrder}",
                        value = params.fftButterworthOrder.toFloat(),
                        range = 1f..6f,
                        steps = 4,
                        tag = "slider_fft_order",
                        onValueChange = { v -> onUpdate { it.copy(fftButterworthOrder = v.roundToInt()) } }
                    )
                }
            }

            LabOperation.SALT_PEPPER_RESTORE -> {
                ParamSlider(
                    label = "Dürtü Gürültüsü Yoğunluğu (p)",
                    valueText = "%${(params.noiseAmount * 100).roundToInt()}",
                    value = params.noiseAmount,
                    range = 0.02f..0.30f,
                    tag = "slider_sp_noise",
                    onValueChange = { v -> onUpdate { it.copy(noiseAmount = v) } }
                )
                RestorationFilterSelector(params, onUpdate)
            }

            LabOperation.GAUSSIAN_NOISE_RESTORE -> {
                ParamSlider(
                    label = "Gauss Gürültüsü σ",
                    valueText = "${params.gaussianNoiseSigma.roundToInt()}",
                    value = params.gaussianNoiseSigma,
                    range = 5f..60f,
                    tag = "slider_gauss_noise",
                    onValueChange = { v -> onUpdate { it.copy(gaussianNoiseSigma = v) } }
                )
                RestorationFilterSelector(params, onUpdate)
            }

            LabOperation.COLOR_CHANNEL -> {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorChannelMode.entries.forEach { mode ->
                        FilterChip(
                            selected = params.colorChannel == mode,
                            onClick = { onUpdate { it.copy(colorChannel = mode) } },
                            label = { Text(mode.labelTr) }
                        )
                    }
                }
            }

            LabOperation.PSEUDOCOLOR -> {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PseudocolorMap.entries.forEach { map ->
                        FilterChip(
                            selected = params.pseudocolorMap == map,
                            onClick = { onUpdate { it.copy(pseudocolorMap = map) } },
                            label = { Text(map.labelTr) }
                        )
                    }
                }
            }

            LabOperation.HSI_ADJUST -> {
                ParamSlider(
                    label = "Ton Kaydırma (ΔHue)",
                    valueText = "${params.hueShiftDegrees.roundToInt()}°",
                    value = params.hueShiftDegrees,
                    range = -180f..180f,
                    tag = "slider_hue_shift",
                    onValueChange = { v -> onUpdate { it.copy(hueShiftDegrees = v) } }
                )
                ParamSlider(
                    label = "Doygunluk Çarpanı (S)",
                    valueText = String.format(Locale.US, "×%.2f", params.saturationGain),
                    value = params.saturationGain,
                    range = 0f..2.2f,
                    tag = "slider_sat_gain",
                    onValueChange = { v -> onUpdate { it.copy(saturationGain = v) } }
                )
            }

            LabOperation.MORPH_ERODE,
            LabOperation.MORPH_DILATE,
            LabOperation.MORPH_OPEN,
            LabOperation.MORPH_CLOSE,
            LabOperation.MORPH_BOUNDARY -> {
                KernelSizeChips(
                    selected = params.kernelSize,
                    options = listOf(3, 5, 7),
                    title = "Yapısal Eleman Boyutu",
                    onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StructuringShape.entries.forEach { shape ->
                        FilterChip(
                            selected = params.morphShape == shape,
                            onClick = { onUpdate { it.copy(morphShape = shape) } },
                            label = { Text(shape.labelTr) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "İkili (Binary) Morfoloji Eşiklemesi",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = params.morphBinaryMode,
                        onCheckedChange = { checked -> onUpdate { it.copy(morphBinaryMode = checked) } }
                    )
                }
                if (params.morphBinaryMode) {
                    ParamSlider(
                        label = "Ön-Eşik Değeri (T)",
                        valueText = "${params.morphThreshold}",
                        value = params.morphThreshold.toFloat(),
                        range = 10f..245f,
                        tag = "slider_morph_thresh",
                        onValueChange = { v -> onUpdate { it.copy(morphThreshold = v.roundToInt()) } }
                    )
                }
            }

            LabOperation.GLOBAL_THRESHOLD -> {
                ParamSlider(
                    label = "Eşik Değeri (T)",
                    valueText = "${params.globalThreshold}",
                    value = params.globalThreshold.toFloat(),
                    range = 0f..255f,
                    tag = "slider_global_threshold",
                    onValueChange = { v -> onUpdate { it.copy(globalThreshold = v.roundToInt()) } }
                )
            }

            LabOperation.ADAPTIVE_THRESHOLD -> {
                ParamSlider(
                    label = "Komşuluk Penceresi (Block)",
                    valueText = "${params.adaptiveBlockSize}×${params.adaptiveBlockSize}",
                    value = params.adaptiveBlockSize.toFloat(),
                    range = 5f..25f,
                    steps = 9,
                    tag = "slider_adaptive_block",
                    onValueChange = { v ->
                        val odd = (v.roundToInt() / 2) * 2 + 1
                        onUpdate { it.copy(adaptiveBlockSize = odd) }
                    }
                )
                ParamSlider(
                    label = "Çıkarılan Sabit (C)",
                    valueText = "${params.adaptiveC}",
                    value = params.adaptiveC.toFloat(),
                    range = -15f..25f,
                    tag = "slider_adaptive_c",
                    onValueChange = { v -> onUpdate { it.copy(adaptiveC = v.roundToInt()) } }
                )
            }

            LabOperation.CANNY_EDGE -> {
                ParamSlider(
                    label = "Alt Eşik (T_low)",
                    valueText = "${params.cannyLow}",
                    value = params.cannyLow.toFloat(),
                    range = 10f..180f,
                    tag = "slider_canny_low",
                    onValueChange = { v ->
                        val low = v.roundToInt()
                        onUpdate { it.copy(cannyLow = low, cannyHigh = maxOf(it.cannyHigh, low + 15)) }
                    }
                )
                ParamSlider(
                    label = "Üst Eşik (T_high)",
                    valueText = "${params.cannyHigh}",
                    value = params.cannyHigh.toFloat(),
                    range = 30f..240f,
                    tag = "slider_canny_high",
                    onValueChange = { v ->
                        val high = v.roundToInt()
                        onUpdate { it.copy(cannyHigh = high, cannyLow = minOf(it.cannyLow, high - 15)) }
                    }
                )
                ParamSlider(
                    label = "Ön Gauss Yumuşatma σ",
                    valueText = String.format(Locale.US, "%.1f", params.gaussianSigma),
                    value = params.gaussianSigma,
                    range = 0.6f..2.5f,
                    tag = "slider_canny_sigma",
                    onValueChange = { v -> onUpdate { it.copy(gaussianSigma = v) } }
                )
            }

            LabOperation.DCT_COMPRESSION -> {
                ParamSlider(
                    label = "JPEG Niceleme Kalitesi (Q)",
                    valueText = "Q = ${params.dctQuality}",
                    value = params.dctQuality.toFloat(),
                    range = 5f..95f,
                    tag = "slider_dct_quality",
                    onValueChange = { v -> onUpdate { it.copy(dctQuality = v.roundToInt()) } }
                )
            }
        }
    }
}

@Composable
private fun ParamSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    tag: String,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = valueText,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KernelSizeChips(
    selected: Int,
    options: List<Int>,
    title: String = "Çekirdek (Kernel) Boyutu",
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { k ->
                FilterChip(
                    selected = selected == k,
                    onClick = { onSelect(k) },
                    label = { Text("${k}×${k}", fontFamily = MonoFontFamily) },
                    modifier = Modifier.testTag("kernel_size_$k")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RestorationFilterSelector(
    params: LabParameters,
    onUpdate: ((LabParameters) -> LabParameters) -> Unit
) {
    Text(
        text = "Onarım (Restorasyon) Filtresi",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RestorationFilterType.entries.forEach { rf ->
            FilterChip(
                selected = params.restorationFilter == rf,
                onClick = { onUpdate { it.copy(restorationFilter = rf) } },
                label = { Text(rf.labelTr) }
            )
        }
    }
    if (params.restorationFilter != RestorationFilterType.NONE) {
        KernelSizeChips(
            selected = params.kernelSize.coerceIn(3, 5),
            options = listOf(3, 5),
            onSelect = { k -> onUpdate { it.copy(kernelSize = k) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomKernelEditor(
    kernel: List<Float>,
    onChange: (List<Float>) -> Unit
) {
    val presets = listOf(
        "Keskin" to listOf(0f, -1f, 0f, -1f, 5f, -1f, 0f, -1f, 0f),
        "Kabartma" to listOf(-2f, -1f, 0f, -1f, 1f, 1f, 0f, 1f, 2f),
        "Laplasyen" to listOf(-1f, -1f, -1f, -1f, 8f, -1f, -1f, -1f, -1f),
        "Yumuşat" to listOf(1f, 2f, 1f, 2f, 4f, 2f, 1f, 2f, 1f)
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        presets.forEach { (name, values) ->
            FilterChip(
                selected = kernel == values,
                onClick = { onChange(values) },
                label = { Text(name) }
            )
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Hücrelere dokunarak ağırlıkları +1 / −1 değiştirin:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val v = kernel.getOrElse(idx) { 0f }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    val copy = kernel.toMutableList()
                                    copy[idx] = (v - 1f).coerceIn(-8f, 12f)
                                    onChange(copy)
                                }
                            ) {
                                Text("−", fontFamily = MonoFontFamily)
                            }
                            Text(
                                text = v.roundToInt().toString(),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            TextButton(
                                onClick = {
                                    val copy = kernel.toMutableList()
                                    copy[idx] = (v + 1f).coerceIn(-8f, 12f)
                                    onChange(copy)
                                }
                            ) {
                                Text("+", fontFamily = MonoFontFamily)
                            }
                        }
                    }
                }
            }
        }
    }
}
