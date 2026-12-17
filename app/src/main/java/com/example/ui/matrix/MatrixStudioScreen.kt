package com.example.ui.matrix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MorphAddedColor
import com.example.ui.theme.MorphRemovedColor
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MatrixStudioScreen(modifier: Modifier = Modifier) {
    var selectedMode by rememberSaveable { mutableIntStateOf(0) }
    val modes = listOf("Konvolüsyon", "Histogram", "Morfoloji")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Matris & Piksel Atölyesi",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Matematik gözünün önünde canlansın: Her piksele dokun, adım adım hesabı izle!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                modes.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedMode == idx,
                        onClick = { selectedMode = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                        modifier = Modifier.testTag("matrix_mode_$idx")
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                when (selectedMode) {
                    0 -> ConvolutionStepSimulator()
                    1 -> HistogramTableSimulator()
                    else -> MorphologyGridSimulator()
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

private data class KernelPreset(
    val nameTr: String,
    val explanationTr: String,
    val divisor: Float,
    val weights: List<Int>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConvolutionStepSimulator() {
    val imagePresets = remember {
        listOf(
            "Dikey Kenar" to listOf(
                20, 20, 20, 220, 220,
                20, 20, 20, 220, 220,
                20, 20, 20, 220, 220,
                20, 20, 20, 220, 220,
                20, 20, 20, 220, 220
            ),
            "Parlak Nokta" to listOf(
                30, 30, 30, 30, 30,
                30, 40, 40, 40, 30,
                30, 40, 240, 40, 30,
                30, 40, 40, 40, 30,
                30, 30, 30, 30, 30
            ),
            "Çapraz Geçiş" to listOf(
                20, 40, 80, 160, 220,
                20, 40, 80, 160, 220,
                40, 80, 140, 200, 240,
                80, 140, 200, 240, 250,
                140, 200, 240, 250, 255
            )
        )
    }

    val kernelPresets = remember {
        listOf(
            KernelPreset(
                "Ortalama (1/9)",
                "9 komşunun ortalamasını alarak keskin farkları yumuşatır.",
                9f,
                listOf(1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            KernelPreset(
                "Sobel Dikey",
                "Sol ve sağ sütun farkını ölçerek dikey kenarlarda yüksek yanıt verir.",
                1f,
                listOf(-1, 0, 1, -2, 0, 2, -1, 0, 1)
            ),
            KernelPreset(
                "Laplasyen",
                "Merkez ile 4 ana komşusu arasındaki farkı çıkarır; düz alanlarda 0 verir.",
                1f,
                listOf(0, -1, 0, -1, 4, -1, 0, -1, 0)
            ),
            KernelPreset(
                "Keskinleştir",
                "Orijinal merkeze (5×) çevre farkını ekleyerek kontrastı artırır.",
                1f,
                listOf(0, -1, 0, -1, 5, -1, 0, -1, 0)
            )
        )
    }

    var selectedImgIdx by rememberSaveable { mutableIntStateOf(0) }
    var selectedKernelIdx by rememberSaveable { mutableIntStateOf(1) }
    var activeStep by rememberSaveable { mutableIntStateOf(4) } // 0..8 inner 3x3 centers of 5x5 grid
    var isPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1100)
            activeStep = (activeStep + 1) % 9
        }
    }

    val grid = imagePresets[selectedImgIdx].second
    val kernel = kernelPresets[selectedKernelIdx]
    val centerRow = 1 + (activeStep / 3)
    val centerCol = 1 + (activeStep % 3)

    // Compute full 3x3 valid output
    val outputValues = remember(grid, kernel) {
        List(9) { step ->
            val r = 1 + step / 3
            val c = 1 + step % 3
            var sum = 0f
            for (dy in -1..1) {
                for (dx in -1..1) {
                    val p = grid[(r + dy) * 5 + (c + dx)]
                    val w = kernel.weights[(dy + 1) * 3 + (dx + 1)]
                    sum += p * w
                }
            }
            (sum / kernel.divisor).roundToInt()
        }
    }

    // Build detailed equation for active center
    val terms = mutableListOf<String>()
    var rawSum = 0
    for (dy in -1..1) {
        for (dx in -1..1) {
            val p = grid[(centerRow + dy) * 5 + (centerCol + dx)]
            val w = kernel.weights[(dy + 1) * 3 + (dx + 1)]
            rawSum += p * w
            if (w != 0) terms.add("($w×$p)")
        }
    }
    val activeResult = (rawSum / kernel.divisor).roundToInt()
    val clampedResult = activeResult.coerceIn(0, 255)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Plain-Turkish explanation card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Konvolüsyon Nasıl Çalışır?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Mavi çerçeveli 3×3 pencereyi seçilen çekirdekle hücre hücre çarpıp toplarız; çıkan değer sağdaki hedef pikseli oluşturur. Aşağıdaki çıkış hücrelerine dokun veya 'Oynat'a bas!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        // Preset selectors
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Giriş Piksel Matrisi (5×5)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    imagePresets.forEachIndexed { idx, (name, _) ->
                        FilterChip(
                            selected = selectedImgIdx == idx,
                            onClick = { selectedImgIdx = idx },
                            label = { Text(name) }
                        )
                    }
                }
                Text("2. 3×3 Çekirdek (Kernel)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    kernelPresets.forEachIndexed { idx, kp ->
                        FilterChip(
                            selected = selectedKernelIdx == idx,
                            onClick = { selectedKernelIdx = idx },
                            label = { Text(kp.nameTr) }
                        )
                    }
                }
                Text(
                    text = kernel.explanationTr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Playback controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conv_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPlaying) "Duraklat" else "Oynat")
                    }
                    OutlinedButton(
                        onClick = {
                            isPlaying = false
                            activeStep = (activeStep + 1) % 9
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conv_next_step_button")
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sonraki Adım")
                    }
                }
            }
        }

        // Visual 5x5 Input + 3x3 Kernel + 3x3 Output
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Giriş Görüntüsü f(x,y) — Aktif Pencere Merkezi ($centerRow, $centerCol)",
                    style = MaterialTheme.typography.labelLarge
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 5) {
                                val v = grid[r * 5 + c]
                                val inWindow = kotlin.math.abs(r - centerRow) <= 1 && kotlin.math.abs(c - centerCol) <= 1
                                val isCenter = r == centerRow && c == centerCol
                                val textColor = if (v > 125) Color.Black else Color.White
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(v, v, v))
                                        .border(
                                            width = if (isCenter) 3.dp else if (inWindow) 2.dp else 1.dp,
                                            color = when {
                                                isCenter -> MaterialTheme.colorScheme.tertiary
                                                inWindow -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$v",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (inWindow) FontWeight.Bold else FontWeight.Normal,
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Kernel & Output side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Çekirdek w(s,t)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        for (r in 0 until 3) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until 3) {
                                    val w = kernel.weights[r * 3 + c]
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (w > 0) MaterialTheme.colorScheme.primaryContainer
                                        else if (w < 0) MaterialTheme.colorScheme.errorContainer
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$w",
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Çıkış g(x,y) (Dokun)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        for (r in 0 until 3) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until 3) {
                                    val idx = r * 3 + c
                                    val outVal = outputValues[idx]
                                    val clamped = outVal.coerceIn(0, 255)
                                    val isSelected = idx == activeStep
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(clamped, clamped, clamped))
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                isPlaying = false
                                                activeStep = idx
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$clamped",
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (clamped > 125) Color.Black else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live step-by-step arithmetic breakdown
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Canlı Hesaplama — g($centerRow, $centerCol):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = terms.joinToString(" + ") +
                                (if (kernel.divisor > 1f) "  ÷ ${kernel.divisor.toInt()}" else "") +
                                " = $activeResult" +
                                (if (activeResult != clampedResult) "  → [0..255] kırpma: $clampedResult" else ""),
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistogramTableSimulator() {
    val presets = remember {
        listOf(
            "Çok Karanlık" to listOf(
                0, 1, 1, 2,
                1, 1, 2, 2,
                0, 1, 2, 1,
                1, 0, 1, 2
            ),
            "Sıkışık Orta Ton" to listOf(
                3, 3, 4, 4,
                3, 4, 4, 3,
                4, 3, 4, 5,
                3, 4, 4, 3
            ),
            "Dengeli" to listOf(
                0, 1, 2, 3,
                4, 5, 6, 7,
                0, 2, 4, 6,
                1, 3, 5, 7
            )
        )
    }

    var pixels by remember { mutableStateOf(presets[0].second) }

    val counts = IntArray(8)
    pixels.forEach { counts[it.coerceIn(0, 7)]++ }
    val total = pixels.size.toDouble()
    val cdf = DoubleArray(8)
    var acc = 0.0
    for (k in 0..7) {
        acc += counts[k] / total
        cdf[k] = acc
    }
    val mapped = IntArray(8) { k -> (7.0 * cdf[k]).roundToInt().coerceIn(0, 7) }
    val equalizedPixels = pixels.map { mapped[it] }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "3-Bit (0–7) Histogram Eşitleme Hesaplayıcısı",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Gonzalez & Woods Tablo 3.1'in canlı hâli! Soldaki 4×4 mini görüntüde herhangi bir kareye dokunarak parlaklığını (0..7) artır ve eşitleme tablosunun anında nasıl güncellendiğini gör.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { (name, data) ->
                        FilterChip(
                            selected = pixels == data,
                            onClick = { pixels = data },
                            label = { Text(name) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Giriş r (Dokun)", style = MaterialTheme.typography.labelMedium)
                        Mini3BitGrid(
                            data = pixels,
                            interactive = true,
                            onTap = { idx ->
                                val mutable = pixels.toMutableList()
                                mutable[idx] = (mutable[idx] + 1) % 8
                                pixels = mutable
                            }
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Eşitlenmiş Çıkış s", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Mini3BitGrid(data = equalizedPixels, interactive = false, onTap = {})
                    }
                }

                // Step-by-step Table
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TableCell("r_k", bold = true, modifier = Modifier.weight(1f))
                            TableCell("n_k", bold = true, modifier = Modifier.weight(1f))
                            TableCell("p(r_k)", bold = true, modifier = Modifier.weight(1.3f))
                            TableCell("CDF", bold = true, modifier = Modifier.weight(1.3f))
                            TableCell("7×CDF → s_k", bold = true, modifier = Modifier.weight(1.8f))
                        }
                        for (k in 0..7) {
                            if (counts[k] == 0) continue
                            Row(modifier = Modifier.fillMaxWidth()) {
                                TableCell("$k", modifier = Modifier.weight(1f))
                                TableCell("${counts[k]}", modifier = Modifier.weight(1f))
                                TableCell(String.format(Locale.US, "%.2f", counts[k] / total), modifier = Modifier.weight(1.3f))
                                TableCell(String.format(Locale.US, "%.2f", cdf[k]), modifier = Modifier.weight(1.3f))
                                TableCell(
                                    String.format(Locale.US, "%.2f → %d", 7.0 * cdf[k], mapped[k]),
                                    bold = true,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Mini3BitGrid(data: List<Int>, interactive: Boolean, onTap: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0 until 4) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 0 until 4) {
                    val idx = r * 4 + c
                    val level = data[idx].coerceIn(0, 7)
                    val gray = (level * 255) / 7
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (interactive) Modifier.minimumInteractiveComponentSize() else Modifier)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(gray, gray, gray))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .then(if (interactive) Modifier.clickable { onTap(idx) } else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$level",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (gray > 125) Color.Black else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        text = text,
        fontFamily = MonoFontFamily,
        fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

private enum class MiniMorphOp(val labelTr: String, val explanationTr: String) {
    ERODE("Aşındırma (⊖)", "3×3 artı (+) kalıbının tamamı beyazın içine sığmıyorsa piksel kırmızıyla işaretlenip silinir."),
    DILATE("Genişletme (⊕)", "3×3 artı (+) kalıbı herhangi bir beyaz piksele değiyorsa merkez yeşille işaretlenip beyaza eklenir."),
    OPEN("Açma (∘)", "Önce aşındırma sonra genişletme: Tek başına duran küçük gürültü piksellerini siler, büyük şekli korur."),
    CLOSE("Kapama (•)", "Önce genişletme sonra aşındırma: Şeklin içindeki 1 piksellik siyah delikleri yeşille doldurur."),
    BOUNDARY("Sınır (A−(A⊖B))", "Orijinal şekilden aşındırılmış içi çıkarılarak yalnızca nesnenin dış konturu bırakılır.")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MorphologyGridSimulator() {
    val defaultGrid = remember {
        listOf(
            0, 0, 0, 0, 0, 0, 1,
            0, 1, 1, 1, 1, 0, 0,
            0, 1, 1, 0, 1, 0, 0,
            0, 1, 1, 1, 1, 0, 0,
            0, 1, 1, 1, 1, 0, 0,
            0, 0, 0, 0, 0, 0, 0,
            1, 0, 0, 0, 0, 0, 0
        )
    }

    var grid by remember { mutableStateOf(defaultGrid) }
    var morphOp by remember { mutableStateOf(MiniMorphOp.OPEN) }

    fun erode7(src: List<Int>): List<Int> = List(49) { idx ->
        val r = idx / 7
        val c = idx % 7
        val neighbors = listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
        if (neighbors.all { (nr, nc) -> nr in 0..6 && nc in 0..6 && src[nr * 7 + nc] == 1 }) 1 else 0
    }

    fun dilate7(src: List<Int>): List<Int> = List(49) { idx ->
        val r = idx / 7
        val c = idx % 7
        val neighbors = listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
        if (neighbors.any { (nr, nc) -> nr in 0..6 && nc in 0..6 && src[nr * 7 + nc] == 1 }) 1 else 0
    }

    val result = remember(grid, morphOp) {
        when (morphOp) {
            MiniMorphOp.ERODE -> erode7(grid)
            MiniMorphOp.DILATE -> dilate7(grid)
            MiniMorphOp.OPEN -> dilate7(erode7(grid))
            MiniMorphOp.CLOSE -> erode7(dilate7(grid))
            MiniMorphOp.BOUNDARY -> {
                val er = erode7(grid)
                List(49) { i -> if (grid[i] == 1 && er[i] == 0) 1 else 0 }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "İkili Morfoloji Izgarası (Dokun & Çiz)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Karelere dokunarak kendi 0/1 şeklini çiz! Sağ üst ve sol alttaki tek piksellik gürültülerle şeklin içindeki deliğin Açma ve Kapama'da nasıl davrandığını izle.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniMorphOp.entries.forEach { op ->
                        FilterChip(
                            selected = morphOp == op,
                            onClick = { morphOp = op },
                            label = { Text(op.labelTr) }
                        )
                    }
                }
                Text(
                    text = morphOp.explanationTr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Color legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("■ Kalan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("■ Eklenen", style = MaterialTheme.typography.labelSmall, color = MorphAddedColor)
                    Text("■ Silinen", style = MaterialTheme.typography.labelSmall, color = MorphRemovedColor)
                }

                // 7x7 Interactive Grid
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until 7) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val idx = r * 7 + c
                                val orig = grid[idx] == 1
                                val res = result[idx] == 1
                                val bg = when {
                                    orig && res -> MaterialTheme.colorScheme.primary
                                    !orig && res -> MorphAddedColor
                                    orig && !res -> MorphRemovedColor.copy(alpha = 0.78f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                                val symbol = when {
                                    orig && res -> "1"
                                    !orig && res -> "+"
                                    orig && !res -> "−"
                                    else -> "0"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(bg)
                                        .clickable {
                                            val copy = grid.toMutableList()
                                            copy[idx] = if (copy[idx] == 1) 0 else 1
                                            grid = copy
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = symbol,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (orig || res) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { grid = defaultGrid },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Örnek Şekli Sıfırla")
                }
            }
        }
    }
}
