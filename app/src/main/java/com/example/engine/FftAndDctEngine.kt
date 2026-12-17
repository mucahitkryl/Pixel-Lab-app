package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.FrequencyFilterType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin 2D Cooley-Tukey Radix-2 FFT & 8x8 Block 2D DCT engine
 * faithful to Gonzalez & Woods Chapters 4 & 8.
 */
object FftAndDctEngine {

    private const val FFT_SIZE = 128

    private val jpegBaseQuantMatrix = intArrayOf(
        16, 11, 10, 16, 24, 40, 51, 61,
        12, 12, 14, 19, 26, 58, 60, 55,
        14, 13, 16, 24, 40, 57, 69, 56,
        14, 17, 22, 29, 51, 87, 80, 62,
        18, 22, 37, 56, 68, 109, 103, 77,
        24, 35, 55, 64, 81, 104, 113, 92,
        49, 64, 78, 87, 103, 121, 120, 101,
        72, 92, 95, 98, 112, 100, 103, 99
    )

    private val dctCosTable: Array<DoubleArray> = Array(8) { u ->
        DoubleArray(8) { x ->
            cos((2.0 * x + 1.0) * u * PI / 16.0)
        }
    }

    private fun alpha(u: Int): Double = if (u == 0) 1.0 / sqrt(2.0) else 1.0

    fun computeFftSpectrum(source: Bitmap): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, FFT_SIZE, FFT_SIZE, true)
        val pixels = IntArray(FFT_SIZE * FFT_SIZE)
        scaled.getPixels(pixels, 0, FFT_SIZE, 0, 0, FFT_SIZE, FFT_SIZE)

        val real = DoubleArray(FFT_SIZE * FFT_SIZE)
        val imag = DoubleArray(FFT_SIZE * FFT_SIZE)

        // Center spectrum by multiplying f(x,y) by (-1)^(x+y) (G&W Eq. 4-52)
        for (y in 0 until FFT_SIZE) {
            for (x in 0 until FFT_SIZE) {
                val p = pixels[y * FFT_SIZE + x]
                val lum = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p)
                val sign = if ((x + y) % 2 == 0) 1.0 else -1.0
                real[y * FFT_SIZE + x] = lum * sign
            }
        }

        fft2D(real, imag, FFT_SIZE, inverse = false)

        val logMag = DoubleArray(FFT_SIZE * FFT_SIZE)
        var maxVal = 1e-6
        for (i in logMag.indices) {
            val mag = ln(1.0 + hypot(real[i], imag[i]))
            logMag[i] = mag
            if (mag > maxVal) maxVal = mag
        }

        val outPixels = IntArray(FFT_SIZE * FFT_SIZE)
        for (i in outPixels.indices) {
            val norm = ((logMag[i] / maxVal) * 255.0).roundToInt().coerceIn(0, 255)
            // Subtle optical cyan-white spectrum tint for clear frequency visualization
            val r = (norm * 0.88).roundToInt().coerceIn(0, 255)
            val g = norm
            val b = (norm * 1.08).roundToInt().coerceIn(0, 255)
            outPixels[i] = Color.rgb(r, g, b)
        }

        val spectrumSmall = Bitmap.createBitmap(FFT_SIZE, FFT_SIZE, Bitmap.Config.ARGB_8888)
        spectrumSmall.setPixels(outPixels, 0, FFT_SIZE, 0, 0, FFT_SIZE, FFT_SIZE)
        return Bitmap.createScaledBitmap(spectrumSmall, source.width, source.height, false)
    }

    fun applyFrequencyDomainFilter(
        source: Bitmap,
        filterType: FrequencyFilterType,
        cutoffD0: Float,
        butterworthOrder: Int,
        highPass: Boolean
    ): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, FFT_SIZE, FFT_SIZE, true)
        val pixels = IntArray(FFT_SIZE * FFT_SIZE)
        scaled.getPixels(pixels, 0, FFT_SIZE, 0, 0, FFT_SIZE, FFT_SIZE)

        val real = DoubleArray(FFT_SIZE * FFT_SIZE)
        val imag = DoubleArray(FFT_SIZE * FFT_SIZE)

        for (y in 0 until FFT_SIZE) {
            for (x in 0 until FFT_SIZE) {
                val p = pixels[y * FFT_SIZE + x]
                val lum = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p)
                val sign = if ((x + y) % 2 == 0) 1.0 else -1.0
                real[y * FFT_SIZE + x] = lum * sign
            }
        }

        fft2D(real, imag, FFT_SIZE, inverse = false)

        val center = FFT_SIZE / 2.0
        val d0 = cutoffD0.toDouble().coerceAtLeast(1.0)
        val n = butterworthOrder.coerceIn(1, 8)

        for (v in 0 until FFT_SIZE) {
            for (u in 0 until FFT_SIZE) {
                val dist = hypot(u - center, v - center)
                val hLow = when (filterType) {
                    FrequencyFilterType.IDEAL -> if (dist <= d0) 1.0 else 0.0
                    FrequencyFilterType.BUTTERWORTH -> 1.0 / (1.0 + (dist / d0).pow(2 * n))
                    FrequencyFilterType.GAUSSIAN -> exp(-(dist * dist) / (2.0 * d0 * d0))
                }
                val h = if (highPass) 1.0 - hLow else hLow
                val idx = v * FFT_SIZE + u
                real[idx] *= h
                imag[idx] *= h
            }
        }

        fft2D(real, imag, FFT_SIZE, inverse = true)

        val outPixels = IntArray(FFT_SIZE * FFT_SIZE)
        for (y in 0 until FFT_SIZE) {
            for (x in 0 until FFT_SIZE) {
                val idx = y * FFT_SIZE + x
                val sign = if ((x + y) % 2 == 0) 1.0 else -1.0
                val raw = real[idx] * sign
                val displayVal = if (highPass) {
                    (raw * 1.8 + 128.0).roundToInt().coerceIn(0, 255)
                } else {
                    raw.roundToInt().coerceIn(0, 255)
                }
                outPixels[idx] = Color.rgb(displayVal, displayVal, displayVal)
            }
        }

        val filteredSmall = Bitmap.createBitmap(FFT_SIZE, FFT_SIZE, Bitmap.Config.ARGB_8888)
        filteredSmall.setPixels(outPixels, 0, FFT_SIZE, 0, 0, FFT_SIZE, FFT_SIZE)
        return Bitmap.createScaledBitmap(filteredSmall, source.width, source.height, true)
    }

    data class DctResult(val bitmap: Bitmap, val zeroedPercent: Double)

    fun applyBlockDctCompression(source: Bitmap, quality: Int): DctResult {
        val w = source.width
        val h = source.height
        val srcPixels = IntArray(w * h)
        source.getPixels(srcPixels, 0, w, 0, 0, w, h)

        val gray = DoubleArray(w * h) { i ->
            val p = srcPixels[i]
            0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p) - 128.0
        }

        val q = quality.coerceIn(5, 95)
        val scale = if (q < 50) 5000.0 / q else 200.0 - 2.0 * q
        val quantTable = DoubleArray(64) { i ->
            ((jpegBaseQuantMatrix[i] * scale + 50.0) / 100.0).coerceAtLeast(1.0)
        }

        val outPixels = IntArray(w * h)
        var totalCoeffs = 0
        var zeroCoeffs = 0

        val block = DoubleArray(64)
        val dct = DoubleArray(64)

        var by = 0
        while (by < h) {
            var bx = 0
            while (bx < w) {
                for (y in 0 until 8) {
                    val sy = (by + y).coerceAtMost(h - 1)
                    for (x in 0 until 8) {
                        val sx = (bx + x).coerceAtMost(w - 1)
                        block[y * 8 + x] = gray[sy * w + sx]
                    }
                }

                // Forward 2D DCT + Quantization
                for (v in 0 until 8) {
                    val av = alpha(v)
                    for (u in 0 until 8) {
                        var sum = 0.0
                        for (y in 0 until 8) {
                            val cy = dctCosTable[v][y]
                            for (x in 0 until 8) {
                                sum += block[y * 8 + x] * dctCosTable[u][x] * cy
                            }
                        }
                        val coeff = 0.25 * alpha(u) * av * sum
                        val qStep = quantTable[v * 8 + u]
                        val quantized = (coeff / qStep).roundToInt()
                        totalCoeffs++
                        if (quantized == 0) zeroCoeffs++
                        dct[v * 8 + u] = quantized * qStep
                    }
                }

                // Inverse 2D DCT
                for (y in 0 until 8) {
                    val sy = by + y
                    if (sy >= h) continue
                    for (x in 0 until 8) {
                        val sx = bx + x
                        if (sx >= w) continue
                        var sum = 0.0
                        for (v in 0 until 8) {
                            val av = alpha(v) * dctCosTable[v][y]
                            for (u in 0 until 8) {
                                sum += alpha(u) * av * dct[v * 8 + u] * dctCosTable[u][x]
                            }
                        }
                        val reconstructed = (0.25 * sum + 128.0).roundToInt().coerceIn(0, 255)
                        outPixels[sy * w + sx] = Color.rgb(reconstructed, reconstructed, reconstructed)
                    }
                }
                bx += 8
            }
            by += 8
        }

        val outBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        outBitmap.setPixels(outPixels, 0, w, 0, 0, w, h)
        val zeroPct = if (totalCoeffs > 0) (zeroCoeffs * 100.0 / totalCoeffs) else 0.0
        return DctResult(outBitmap, zeroPct)
    }

    private fun fft2D(real: DoubleArray, imag: DoubleArray, n: Int, inverse: Boolean) {
        val rowR = DoubleArray(n)
        val rowI = DoubleArray(n)

        // Transform rows
        for (y in 0 until n) {
            val offset = y * n
            for (x in 0 until n) {
                rowR[x] = real[offset + x]
                rowI[x] = imag[offset + x]
            }
            fft1D(rowR, rowI, inverse)
            for (x in 0 until n) {
                real[offset + x] = rowR[x]
                imag[offset + x] = rowI[x]
            }
        }

        // Transform columns
        for (x in 0 until n) {
            for (y in 0 until n) {
                rowR[y] = real[y * n + x]
                rowI[y] = imag[y * n + x]
            }
            fft1D(rowR, rowI, inverse)
            for (y in 0 until n) {
                real[y * n + x] = rowR[y]
                imag[y * n + x] = rowI[y]
            }
        }
    }

    private fun fft1D(real: DoubleArray, imag: DoubleArray, inverse: Boolean) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }

        var len = 2
        while (len <= n) {
            val angle = (2.0 * PI / len) * if (inverse) 1.0 else -1.0
            val wLenR = cos(angle)
            val wLenI = sin(angle)
            var i = 0
            while (i < n) {
                var wR = 1.0
                var wI = 0.0
                val half = len shr 1
                for (k in 0 until half) {
                    val uR = real[i + k]
                    val uI = imag[i + k]
                    val vR = real[i + k + half] * wR - imag[i + k + half] * wI
                    val vI = real[i + k + half] * wI + imag[i + k + half] * wR

                    real[i + k] = uR + vR
                    imag[i + k] = uI + vI
                    real[i + k + half] = uR - vR
                    imag[i + k + half] = uI - vI

                    val nextWR = wR * wLenR - wI * wLenI
                    val nextWI = wR * wLenI + wI * wLenR
                    wR = nextWR
                    wI = nextWI
                }
                i += len
            }
            len = len shl 1
        }

        if (inverse) {
            val invN = 1.0 / n
            for (i in 0 until n) {
                real[i] *= invN
                imag[i] *= invN
            }
        }
    }
}
