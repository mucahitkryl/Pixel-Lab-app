package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HistInputColor
import com.example.ui.theme.HistOutputColor
import com.example.ui.theme.ThresholdMarkerColor
import kotlin.math.max

@Composable
fun HistogramOverlayChart(
    inputHist: IntArray,
    outputHist: IntArray,
    thresholdMarker: Int?,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Canlı Histogram (0–255)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = HistInputColor, label = "Giriş")
                LegendDot(color = HistOutputColor, label = "Çıkış")
                if (thresholdMarker != null) {
                    LegendDot(color = ThresholdMarkerColor, label = "T=$thresholdMarker")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Subtle reference grid
            for (i in 1..3) {
                val y = h * (i / 4f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            for (xFrac in listOf(0.25f, 0.5f, 0.75f)) {
                drawLine(gridColor, Offset(w * xFrac, 0f), Offset(w * xFrac, h), strokeWidth = 1f)
            }

            // Compute robust peak (ignore extreme 0/255 binary spikes slightly if other bins exist)
            fun robustMax(arr: IntArray): Float {
                var innerMax = 0
                for (i in 1 until 255) {
                    if (arr[i] > innerMax) innerMax = arr[i]
                }
                val edgeMax = max(arr[0], arr[255])
                return if (innerMax > 0) max(innerMax, edgeMax / 2).toFloat() else max(edgeMax, 1).toFloat()
            }

            val maxIn = robustMax(inputHist)
            val maxOut = robustMax(outputHist)

            fun drawHistCurve(hist: IntArray, peak: Float, strokeColor: Color, fillAlpha: Float) {
                val fillPath = Path().apply { moveTo(0f, h) }
                val strokePath = Path()
                for (bin in 0 until 256) {
                    val x = (bin / 255f) * w
                    val normY = (hist[bin] / peak).coerceIn(0f, 1f)
                    val y = h - normY * (h - 6f)
                    if (bin == 0) {
                        strokePath.moveTo(x, y)
                    } else {
                        strokePath.lineTo(x, y)
                    }
                    fillPath.lineTo(x, y)
                }
                fillPath.lineTo(w, h)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(strokeColor.copy(alpha = fillAlpha), strokeColor.copy(alpha = 0.02f))
                    )
                )
                drawPath(
                    path = strokePath,
                    color = strokeColor,
                    style = Stroke(width = 2.2f)
                )
            }

            drawHistCurve(inputHist, maxIn, HistInputColor, 0.25f)
            drawHistCurve(outputHist, maxOut, HistOutputColor, 0.34f)

            if (thresholdMarker != null) {
                val tx = (thresholdMarker.coerceIn(0, 255) / 255f) * w
                drawLine(
                    color = ThresholdMarkerColor,
                    start = Offset(tx, 0f),
                    end = Offset(tx, h),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0 (Siyah)", style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text("128", style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text("255 (Beyaz)", style = MaterialTheme.typography.labelSmall, color = labelColor)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(8.dp),
            shape = CircleShape,
            color = color
        ) {}
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
