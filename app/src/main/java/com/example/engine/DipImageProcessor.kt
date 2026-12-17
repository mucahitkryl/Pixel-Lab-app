package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.ColorChannelMode
import com.example.model.ImageStats
import com.example.model.LabMetrics
import com.example.model.LabOperation
import com.example.model.LabParameters
import com.example.model.PseudocolorMap
import com.example.model.RestorationFilterType
import com.example.model.StructuringShape
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

data class ProcessingResult(
    val outputBitmap: Bitmap,
    val metrics: LabMetrics
)

/**
 * Deterministic on-device Digital Image Processing engine implementing
 * Gonzalez & Woods (4th Ed.) and Introduction to Digital Image Processing algorithms.
 */
object DipImageProcessor {

    private const val MAX_WORKING_WIDTH = 360

    fun prepareWorkingBitmap(raw: Bitmap): Bitmap {
        if (raw.width <= MAX_WORKING_WIDTH) {
            return raw.copy(Bitmap.Config.ARGB_8888, false)
        }
        val ratio = MAX_WORKING_WIDTH.toFloat() / raw.width.toFloat()
        val targetH = (raw.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(raw, MAX_WORKING_WIDTH, targetH, true)
    }

    fun process(
        source: Bitmap,
        operation: LabOperation,
        params: LabParameters
    ): ProcessingResult {
        val w = source.width
        val h = source.height
        val srcPixels = IntArray(w * h)
        source.getPixels(srcPixels, 0, w, 0, 0, w, h)
        val inputGray = extractLuminance(srcPixels)
        val inputStats = computeStats(inputGray)

        var computedInfo = ""
        var thresholdMarker: Int? = null

        val outBitmap: Bitmap = when (operation) {
            LabOperation.GRAYSCALE -> {
                computedInfo = "Y = 0.299R + 0.587G + 0.114B"
                grayToBitmap(inputGray, w, h)
            }

            LabOperation.QUANTIZATION -> {
                val bits = params.bitDepth.coerceIn(1, 8)
                val levels = 1 shl bits
                val out = IntArray(inputGray.size) { i ->
                    val q = (inputGray[i] * levels / 256).coerceIn(0, levels - 1)
                    if (levels == 1) 0 else (q * 255 / (levels - 1))
                }
                computedInfo = "$bits-bit kuantalama · $levels yoğunluk seviyesi"
                grayToBitmap(out, w, h)
            }

            LabOperation.SUBSAMPLING -> {
                val factor = params.subsampleFactor.coerceIn(1, 24)
                val outPixels = IntArray(w * h)
                for (y in 0 until h) {
                    val sy = (y / factor) * factor
                    for (x in 0 until w) {
                        val sx = (x / factor) * factor
                        outPixels[y * w + x] = srcPixels[sy * w + sx]
                    }
                }
                computedInfo = "Etkin çözünürlük: ${(w / factor).coerceAtLeast(1)}×${(h / factor).coerceAtLeast(1)} px"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.NEGATIVE -> {
                val outPixels = IntArray(w * h) { i ->
                    val p = srcPixels[i]
                    Color.rgb(255 - Color.red(p), 255 - Color.green(p), 255 - Color.blue(p))
                }
                computedInfo = "s = (L - 1) - r = 255 - r"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.LOG_TRANSFORM -> {
                val c = (255.0 / ln(256.0)) * params.logScale.coerceIn(0.4f, 1.8f)
                val out = IntArray(inputGray.size) { i ->
                    (c * ln(1.0 + inputGray[i])).roundToInt().coerceIn(0, 255)
                }
                computedInfo = String.format(Locale.US, "c = %.1f · log(1 + r)", c)
                grayToBitmap(out, w, h)
            }

            LabOperation.GAMMA -> {
                val g = params.gamma.coerceIn(0.15f, 4.0f).toDouble()
                val lut = IntArray(256) { r ->
                    (255.0 * (r / 255.0).pow(g)).roundToInt().coerceIn(0, 255)
                }
                val outPixels = IntArray(w * h) { i ->
                    val p = srcPixels[i]
                    Color.rgb(lut[Color.red(p)], lut[Color.green(p)], lut[Color.blue(p)])
                }
                computedInfo = String.format(Locale.US, "γ = %.2f (%s)", g, if (g < 1.0) "karanlık açma" else "kontrast koyulaştırma")
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.CONTRAST_STRETCH -> {
                val rMin = min(params.stretchLow, params.stretchHigh - 1).coerceIn(0, 254)
                val rMax = max(params.stretchHigh, rMin + 1).coerceIn(1, 255)
                val span = (rMax - rMin).toDouble()
                val lut = IntArray(256) { r ->
                    (((r - rMin) / span) * 255.0).roundToInt().coerceIn(0, 255)
                }
                val outPixels = IntArray(w * h) { i ->
                    val p = srcPixels[i]
                    Color.rgb(lut[Color.red(p)], lut[Color.green(p)], lut[Color.blue(p)])
                }
                computedInfo = "Germe aralığı: [$rMin, $rMax] → [0, 255]"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.HISTOGRAM_EQ -> {
                val hist = inputStats.histogram
                val total = inputGray.size.toDouble()
                val cdf = DoubleArray(256)
                var accum = 0.0
                for (k in 0 until 256) {
                    accum += hist[k] / total
                    cdf[k] = accum
                }
                val lut = IntArray(256) { k -> (255.0 * cdf[k]).roundToInt().coerceIn(0, 255) }
                val out = IntArray(inputGray.size) { i -> lut[inputGray[i]] }
                computedInfo = "CDF dönüşümü ile global kontrast eşitleme"
                grayToBitmap(out, w, h)
            }

            LabOperation.BIT_PLANE -> {
                val plane = params.bitPlane.coerceIn(0, 7)
                val mask = 1 shl plane
                val out = IntArray(inputGray.size) { i ->
                    if ((inputGray[i] and mask) != 0) 255 else 0
                }
                computedInfo = "Bit Düzlemi #$plane (Ağırlık = ${mask}/255)"
                grayToBitmap(out, w, h)
            }

            LabOperation.BOX_BLUR -> {
                val k = params.kernelSize.coerceIn(3, 7)
                val kernel = FloatArray(k * k) { 1f / (k * k) }
                val outPixels = convolveRgb(srcPixels, w, h, kernel, k)
                computedInfo = "${k}×${k} eşit ağırlıklı kutu filtresi (1/${k * k})"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.GAUSSIAN_BLUR -> {
                val k = params.kernelSize.coerceIn(3, 7)
                val sigma = params.gaussianSigma.coerceIn(0.4f, 4.0f)
                val kernel = buildGaussianKernel(k, sigma)
                val outPixels = convolveRgb(srcPixels, w, h, kernel, k)
                computedInfo = String.format(Locale.US, "%dx%d Gauss çekirdeği · σ = %.2f", k, k, sigma)
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.MEDIAN_FILTER -> {
                val k = params.kernelSize.coerceIn(3, 5)
                val out = medianFilterGray(inputGray, w, h, k)
                computedInfo = "${k}×${k} sıra istatistiği (medyan) filtresi"
                grayToBitmap(out, w, h)
            }

            LabOperation.LAPLACIAN_SHARPEN -> {
                val kernel = floatArrayOf(
                    0f, -1f, 0f,
                    -1f, 5f, -1f,
                    0f, -1f, 0f
                )
                val outPixels = convolveRgb(srcPixels, w, h, kernel, 3)
                computedInfo = "g(x,y) = f(x,y) − ∇²f(x,y) (4-komşuluk)"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.UNSHARP_MASK -> {
                val k = params.kernelSize.coerceIn(3, 7)
                val sigma = params.gaussianSigma.coerceIn(0.5f, 3.5f)
                val amount = params.unsharpAmount.coerceIn(0.2f, 3.5f)
                val blurred = convolveRgb(srcPixels, w, h, buildGaussianKernel(k, sigma), k)
                val outPixels = IntArray(w * h) { i ->
                    val o = srcPixels[i]
                    val b = blurred[i]
                    val r = (Color.red(o) + amount * (Color.red(o) - Color.red(b))).roundToInt().coerceIn(0, 255)
                    val g = (Color.green(o) + amount * (Color.green(o) - Color.green(b))).roundToInt().coerceIn(0, 255)
                    val bl = (Color.blue(o) + amount * (Color.blue(o) - Color.blue(b))).roundToInt().coerceIn(0, 255)
                    Color.rgb(r, g, bl)
                }
                val modeName = if (amount > 1.0f) "Highboost (k > 1)" else "Unsharp Masking"
                computedInfo = String.format(Locale.US, "%s · k = %.2f, σ = %.1f", modeName, amount, sigma)
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.SOBEL_EDGE -> {
                val gxKernel = floatArrayOf(-1f, 0f, 1f, -2f, 0f, 2f, -1f, 0f, 1f)
                val gyKernel = floatArrayOf(-1f, -2f, -1f, 0f, 0f, 0f, 1f, 2f, 1f)
                val out = gradientMagnitude(inputGray, w, h, gxKernel, gyKernel)
                computedInfo = "M(x,y) = √(Gx² + Gy²) · 3×3 Sobel"
                grayToBitmap(out, w, h)
            }

            LabOperation.PREWITT_EDGE -> {
                val gxKernel = floatArrayOf(-1f, 0f, 1f, -1f, 0f, 1f, -1f, 0f, 1f)
                val gyKernel = floatArrayOf(-1f, -1f, -1f, 0f, 0f, 0f, 1f, 1f, 1f)
                val out = gradientMagnitude(inputGray, w, h, gxKernel, gyKernel)
                computedInfo = "M(x,y) = √(Gx² + Gy²) · 3×3 Prewitt"
                grayToBitmap(out, w, h)
            }

            LabOperation.CUSTOM_KERNEL -> {
                val rawKernel = if (params.customKernel.size == 9) {
                    params.customKernel.toFloatArray()
                } else {
                    floatArrayOf(0f, -1f, 0f, -1f, 5f, -1f, 0f, -1f, 0f)
                }
                val sum = rawKernel.sum()
                val normalized = if (abs(sum) > 1.001f) {
                    FloatArray(9) { rawKernel[it] / sum }
                } else {
                    rawKernel
                }
                val outPixels = convolveRgb(srcPixels, w, h, normalized, 3)
                computedInfo = String.format(Locale.US, "3×3 özel çekirdek · Katsayı toplamı = %.2f", sum)
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.FFT_SPECTRUM -> {
                computedInfo = "128×128 Merkezlenmiş 2B DFT · log(1 + |F(u,v)|)"
                FftAndDctEngine.computeFftSpectrum(source)
            }

            LabOperation.FFT_LOWPASS -> {
                computedInfo = String.format(
                    Locale.US,
                    "%s LPF · D₀ = %.0f%s",
                    params.fftFilterType.labelTr,
                    params.fftCutoffD0,
                    if (params.fftFilterType.name == "BUTTERWORTH") ", n = ${params.fftButterworthOrder}" else ""
                )
                FftAndDctEngine.applyFrequencyDomainFilter(
                    source = source,
                    filterType = params.fftFilterType,
                    cutoffD0 = params.fftCutoffD0,
                    butterworthOrder = params.fftButterworthOrder,
                    highPass = false
                )
            }

            LabOperation.FFT_HIGHPASS -> {
                computedInfo = String.format(
                    Locale.US,
                    "%s HPF · D₀ = %.0f%s",
                    params.fftFilterType.labelTr,
                    params.fftCutoffD0,
                    if (params.fftFilterType.name == "BUTTERWORTH") ", n = ${params.fftButterworthOrder}" else ""
                )
                FftAndDctEngine.applyFrequencyDomainFilter(
                    source = source,
                    filterType = params.fftFilterType,
                    cutoffD0 = params.fftCutoffD0,
                    butterworthOrder = params.fftButterworthOrder,
                    highPass = true
                )
            }

            LabOperation.SALT_PEPPER_RESTORE -> {
                val rng = Random(42)
                val prob = params.noiseAmount.coerceIn(0.01f, 0.35f)
                val noisy = IntArray(inputGray.size) { i ->
                    val r = rng.nextFloat()
                    when {
                        r < prob * 0.5f -> 0
                        r < prob -> 255
                        else -> inputGray[i]
                    }
                }
                val restored = applyRestoration(noisy, w, h, params.restorationFilter, params.kernelSize.coerceIn(3, 5))
                computedInfo = String.format(Locale.US, "Tuz-Biber: %%%.0f · Onarım: %s", prob * 100f, params.restorationFilter.labelTr)
                grayToBitmap(restored, w, h)
            }

            LabOperation.GAUSSIAN_NOISE_RESTORE -> {
                val rng = Random(77)
                val sigma = params.gaussianNoiseSigma.coerceIn(5f, 65f)
                val noisy = IntArray(inputGray.size) { i ->
                    // Box-Muller transform for deterministic Gaussian noise
                    val u1 = rng.nextDouble().coerceAtLeast(1e-7)
                    val u2 = rng.nextDouble()
                    val z = sqrt(-2.0 * ln(u1)) * kotlin.math.cos(2.0 * PI * u2)
                    (inputGray[i] + z * sigma).roundToInt().coerceIn(0, 255)
                }
                val restored = applyRestoration(noisy, w, h, params.restorationFilter, params.kernelSize.coerceIn(3, 5))
                computedInfo = String.format(Locale.US, "Gauss σ = %.0f · Onarım: %s", sigma, params.restorationFilter.labelTr)
                grayToBitmap(restored, w, h)
            }

            LabOperation.COLOR_CHANNEL -> {
                val outPixels = extractColorChannel(srcPixels, params.colorChannel)
                computedInfo = "Aktif Kanal: ${params.colorChannel.labelTr}"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.PSEUDOCOLOR -> {
                val outPixels = IntArray(inputGray.size) { i ->
                    mapPseudocolor(inputGray[i], params.pseudocolorMap)
                }
                computedInfo = "Yoğunluk → ${params.pseudocolorMap.labelTr} LUT"
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.HSI_ADJUST -> {
                val outPixels = adjustHsi(srcPixels, params.hueShiftDegrees, params.saturationGain)
                computedInfo = String.format(Locale.US, "ΔH = %+.0f° · Doygunluk ×%.2f", params.hueShiftDegrees, params.saturationGain)
                pixelsToBitmap(outPixels, w, h)
            }

            LabOperation.MORPH_ERODE,
            LabOperation.MORPH_DILATE,
            LabOperation.MORPH_OPEN,
            LabOperation.MORPH_CLOSE,
            LabOperation.MORPH_BOUNDARY -> {
                val k = params.kernelSize.coerceIn(3, 7)
                val se = buildStructuringElement(k, params.morphShape)
                val base = if (params.morphBinaryMode) {
                    val t = params.morphThreshold.coerceIn(0, 255)
                    thresholdMarker = t
                    IntArray(inputGray.size) { if (inputGray[it] >= t) 255 else 0 }
                } else {
                    inputGray
                }
                val result = when (operation) {
                    LabOperation.MORPH_ERODE -> morphErode(base, w, h, se, k)
                    LabOperation.MORPH_DILATE -> morphDilate(base, w, h, se, k)
                    LabOperation.MORPH_OPEN -> morphDilate(morphErode(base, w, h, se, k), w, h, se, k)
                    LabOperation.MORPH_CLOSE -> morphErode(morphDilate(base, w, h, se, k), w, h, se, k)
                    LabOperation.MORPH_BOUNDARY -> {
                        val eroded = morphErode(base, w, h, se, k)
                        IntArray(base.size) { i -> (base[i] - eroded[i]).coerceIn(0, 255) }
                    }
                    else -> base
                }
                val modeStr = if (params.morphBinaryMode) "İkili (T=${params.morphThreshold})" else "Gri Seviye"
                computedInfo = "${k}×${k} ${params.morphShape.labelTr} SE · $modeStr"
                grayToBitmap(result, w, h)
            }

            LabOperation.GLOBAL_THRESHOLD -> {
                val t = params.globalThreshold.coerceIn(0, 255)
                thresholdMarker = t
                val out = IntArray(inputGray.size) { if (inputGray[it] >= t) 255 else 0 }
                val fgRatio = out.count { it == 255 } * 100.0 / out.size
                computedInfo = String.format(Locale.US, "T = %d · Ön plan oranı: %%%.1f", t, fgRatio)
                grayToBitmap(out, w, h)
            }

            LabOperation.OTSU_THRESHOLD -> {
                val otsuT = computeOtsuThreshold(inputStats.histogram, inputGray.size)
                thresholdMarker = otsuT
                val out = IntArray(inputGray.size) { if (inputGray[it] >= otsuT) 255 else 0 }
                computedInfo = "Otsu Optimal Eşik T* = $otsuT (maks. σ²_B)"
                grayToBitmap(out, w, h)
            }

            LabOperation.ADAPTIVE_THRESHOLD -> {
                val blockSize = params.adaptiveBlockSize.coerceIn(5, 25)
                val cOffset = params.adaptiveC
                val out = adaptiveMeanThreshold(inputGray, w, h, blockSize, cOffset)
                computedInfo = "Yerel Pencere: ${blockSize}×${blockSize} · Sabit C = $cOffset"
                grayToBitmap(out, w, h)
            }

            LabOperation.CANNY_EDGE -> {
                val low = min(params.cannyLow, params.cannyHigh - 5).coerceIn(5, 240)
                val high = max(params.cannyHigh, low + 5).coerceIn(10, 250)
                val out = runCannyEdge(inputGray, w, h, params.gaussianSigma.coerceIn(0.6f, 2.5f), low, high)
                computedInfo = String.format(Locale.US, "Canny · T_low = %d, T_high = %d, σ = %.1f", low, high, params.gaussianSigma)
                grayToBitmap(out, w, h)
            }

            LabOperation.DCT_COMPRESSION -> {
                val dctRes = FftAndDctEngine.applyBlockDctCompression(source, params.dctQuality)
                computedInfo = String.format(Locale.US, "Kalite Q = %d · Sıfırlanan DCT katsayısı: %%%.1f", params.dctQuality, dctRes.zeroedPercent)
                dctRes.bitmap
            }
        }

        val outPixels = IntArray(outBitmap.width * outBitmap.height)
        outBitmap.getPixels(outPixels, 0, outBitmap.width, 0, 0, outBitmap.width, outBitmap.height)
        val outputGray = extractLuminance(outPixels)
        val outputStats = computeStats(outputGray)

        val mse = computeMse(inputGray, outputGray)
        val psnr = if (mse <= 1e-6) 99.9 else 10.0 * log10((255.0 * 255.0) / mse)

        return ProcessingResult(
            outputBitmap = outBitmap,
            metrics = LabMetrics(
                inputStats = inputStats,
                outputStats = outputStats,
                mse = mse,
                psnrDb = psnr,
                computedInfoTr = computedInfo,
                thresholdMarker = thresholdMarker
            )
        )
    }

    private fun extractLuminance(pixels: IntArray): IntArray = IntArray(pixels.size) { i ->
        val p = pixels[i]
        (0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p))
            .roundToInt()
            .coerceIn(0, 255)
    }

    fun computeStats(gray: IntArray): ImageStats {
        val hist = IntArray(256)
        var sum = 0.0
        var minV = 255
        var maxV = 0
        for (v in gray) {
            hist[v]++
            sum += v
            if (v < minV) minV = v
            if (v > maxV) maxV = v
        }
        val mean = if (gray.isEmpty()) 0.0 else sum / gray.size
        var varSum = 0.0
        for (v in gray) {
            val d = v - mean
            varSum += d * d
        }
        val std = if (gray.isEmpty()) 0.0 else sqrt(varSum / gray.size)
        return ImageStats(hist, mean, std, minV, maxV)
    }

    private fun computeMse(a: IntArray, b: IntArray): Double {
        val len = min(a.size, b.size)
        if (len == 0) return 0.0
        var err = 0.0
        for (i in 0 until len) {
            val d = (a[i] - b[i]).toDouble()
            err += d * d
        }
        return err / len
    }

    private fun grayToBitmap(gray: IntArray, w: Int, h: Int): Bitmap {
        val pixels = IntArray(w * h) { i ->
            val g = gray[i].coerceIn(0, 255)
            Color.rgb(g, g, g)
        }
        return pixelsToBitmap(pixels, w, h)
    }

    private fun pixelsToBitmap(pixels: IntArray, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp
    }

    fun buildGaussianKernel(size: Int, sigma: Float): FloatArray {
        val half = size / 2
        val kernel = FloatArray(size * size)
        var sum = 0f
        val twoSigmaSq = 2f * sigma * sigma
        for (y in -half..half) {
            for (x in -half..half) {
                val v = exp(-((x * x + y * y) / twoSigmaSq).toDouble()).toFloat()
                kernel[(y + half) * size + (x + half)] = v
                sum += v
            }
        }
        for (i in kernel.indices) kernel[i] /= sum
        return kernel
    }

    private fun convolveRgb(pixels: IntArray, w: Int, h: Int, kernel: FloatArray, kSize: Int): IntArray {
        val half = kSize / 2
        val out = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var rAcc = 0f
                var gAcc = 0f
                var bAcc = 0f
                for (ky in -half..half) {
                    val sy = (y + ky).coerceIn(0, h - 1)
                    val kRow = (ky + half) * kSize
                    val sRow = sy * w
                    for (kx in -half..half) {
                        val sx = (x + kx).coerceIn(0, w - 1)
                        val weight = kernel[kRow + (kx + half)]
                        val p = pixels[sRow + sx]
                        rAcc += Color.red(p) * weight
                        gAcc += Color.green(p) * weight
                        bAcc += Color.blue(p) * weight
                    }
                }
                out[y * w + x] = Color.rgb(
                    rAcc.roundToInt().coerceIn(0, 255),
                    gAcc.roundToInt().coerceIn(0, 255),
                    bAcc.roundToInt().coerceIn(0, 255)
                )
            }
        }
        return out
    }

    private fun convolveGrayFloat(gray: IntArray, w: Int, h: Int, kernel: FloatArray, kSize: Int): FloatArray {
        val half = kSize / 2
        val out = FloatArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var acc = 0f
                for (ky in -half..half) {
                    val sy = (y + ky).coerceIn(0, h - 1)
                    val kRow = (ky + half) * kSize
                    val sRow = sy * w
                    for (kx in -half..half) {
                        val sx = (x + kx).coerceIn(0, w - 1)
                        acc += gray[sRow + sx] * kernel[kRow + (kx + half)]
                    }
                }
                out[y * w + x] = acc
            }
        }
        return out
    }

    private fun gradientMagnitude(
        gray: IntArray,
        w: Int,
        h: Int,
        gxK: FloatArray,
        gyK: FloatArray
    ): IntArray {
        val gx = convolveGrayFloat(gray, w, h, gxK, 3)
        val gy = convolveGrayFloat(gray, w, h, gyK, 3)
        return IntArray(w * h) { i ->
            hypot(gx[i].toDouble(), gy[i].toDouble()).roundToInt().coerceIn(0, 255)
        }
    }

    private fun medianFilterGray(gray: IntArray, w: Int, h: Int, kSize: Int): IntArray {
        val half = kSize / 2
        val window = IntArray(kSize * kSize)
        val mid = window.size / 2
        val out = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var idx = 0
                for (ky in -half..half) {
                    val sy = (y + ky).coerceIn(0, h - 1)
                    val sRow = sy * w
                    for (kx in -half..half) {
                        val sx = (x + kx).coerceIn(0, w - 1)
                        window[idx++] = gray[sRow + sx]
                    }
                }
                window.sort()
                out[y * w + x] = window[mid]
            }
        }
        return out
    }

    private fun applyRestoration(
        noisy: IntArray,
        w: Int,
        h: Int,
        filterType: RestorationFilterType,
        kSize: Int
    ): IntArray {
        return when (filterType) {
            RestorationFilterType.NONE -> noisy
            RestorationFilterType.MEDIAN -> medianFilterGray(noisy, w, h, kSize)
            RestorationFilterType.ARITHMETIC_MEAN -> {
                val half = kSize / 2
                val denom = (kSize * kSize).toDouble()
                IntArray(w * h) { idx ->
                    val y = idx / w
                    val x = idx % w
                    var sum = 0
                    for (ky in -half..half) {
                        val sy = (y + ky).coerceIn(0, h - 1) * w
                        for (kx in -half..half) {
                            sum += noisy[sy + (x + kx).coerceIn(0, w - 1)]
                        }
                    }
                    (sum / denom).roundToInt().coerceIn(0, 255)
                }
            }
            RestorationFilterType.GEOMETRIC_MEAN -> {
                val half = kSize / 2
                val invArea = 1.0 / (kSize * kSize)
                IntArray(w * h) { idx ->
                    val y = idx / w
                    val x = idx % w
                    var logSum = 0.0
                    for (ky in -half..half) {
                        val sy = (y + ky).coerceIn(0, h - 1) * w
                        for (kx in -half..half) {
                            logSum += ln(noisy[sy + (x + kx).coerceIn(0, w - 1)].coerceAtLeast(1).toDouble())
                        }
                    }
                    exp(logSum * invArea).roundToInt().coerceIn(0, 255)
                }
            }
        }
    }

    private fun extractColorChannel(pixels: IntArray, mode: ColorChannelMode): IntArray {
        return IntArray(pixels.size) { i ->
            val p = pixels[i]
            val r = Color.red(p)
            val g = Color.green(p)
            val b = Color.blue(p)
            when (mode) {
                ColorChannelMode.RED -> Color.rgb(r, 0, 0)
                ColorChannelMode.GREEN -> Color.rgb(0, g, 0)
                ColorChannelMode.BLUE -> Color.rgb(0, 0, b)
                ColorChannelMode.HUE -> {
                    val hsi = rgbToHsi(r, g, b)
                    val hGray = ((hsi[0] / 360.0) * 255.0).roundToInt().coerceIn(0, 255)
                    Color.rgb(hGray, hGray, hGray)
                }
                ColorChannelMode.SATURATION -> {
                    val hsi = rgbToHsi(r, g, b)
                    val sGray = (hsi[1] * 255.0).roundToInt().coerceIn(0, 255)
                    Color.rgb(sGray, sGray, sGray)
                }
                ColorChannelMode.INTENSITY -> {
                    val iGray = ((r + g + b) / 3.0).roundToInt().coerceIn(0, 255)
                    Color.rgb(iGray, iGray, iGray)
                }
            }
        }
    }

    private fun rgbToHsi(rInt: Int, gInt: Int, bInt: Int): DoubleArray {
        val r = rInt / 255.0
        val g = gInt / 255.0
        val b = bInt / 255.0
        val intensity = (r + g + b) / 3.0
        val minVal = min(r, min(g, b))
        val saturation = if (r + g + b <= 1e-6) 0.0 else 1.0 - (3.0 / (r + g + b)) * minVal
        val num = 0.5 * ((r - g) + (r - b))
        val den = sqrt((r - g) * (r - g) + (r - b) * (g - b)) + 1e-8
        val theta = acos((num / den).coerceIn(-1.0, 1.0)) * (180.0 / PI)
        val hue = if (b <= g) theta else 360.0 - theta
        return doubleArrayOf(hue, saturation.coerceIn(0.0, 1.0), intensity.coerceIn(0.0, 1.0))
    }

    private fun adjustHsi(pixels: IntArray, hueShift: Float, satGain: Float): IntArray {
        val hsv = FloatArray(3)
        return IntArray(pixels.size) { i ->
            Color.colorToHSV(pixels[i], hsv)
            hsv[0] = ((hsv[0] + hueShift) % 360f + 360f) % 360f
            hsv[1] = (hsv[1] * satGain).coerceIn(0f, 1f)
            Color.HSVToColor(hsv)
        }
    }

    private fun mapPseudocolor(v: Int, map: PseudocolorMap): Int {
        val t = (v / 255.0).coerceIn(0.0, 1.0)
        return when (map) {
            PseudocolorMap.TURBO_JET -> {
                val r = (1.5 - abs(4.0 * t - 3.0)).coerceIn(0.0, 1.0)
                val g = (1.5 - abs(4.0 * t - 2.0)).coerceIn(0.0, 1.0)
                val b = (1.5 - abs(4.0 * t - 1.0)).coerceIn(0.0, 1.0)
                Color.rgb((r * 255).roundToInt(), (g * 255).roundToInt(), (b * 255).roundToInt())
            }
            PseudocolorMap.THERMAL -> {
                val r = (t * 2.2).pow(0.85).coerceIn(0.0, 1.0)
                val g = ((t - 0.35) * 1.65).coerceIn(0.0, 1.0)
                val b = (kotlin.math.sin(t * PI) * 0.75 + (t - 0.75).coerceAtLeast(0.0) * 3.5).coerceIn(0.0, 1.0)
                Color.rgb((r * 255).roundToInt(), (g * 255).roundToInt(), (b * 255).roundToInt())
            }
            PseudocolorMap.VIRIDIS -> {
                val r = (0.267 + t * (0.004 + t * 0.72)).coerceIn(0.0, 1.0)
                val g = (0.005 + t * 0.90).coerceIn(0.0, 1.0)
                val b = (0.329 + kotlin.math.sin(t * PI * 0.85) * 0.28 - t * 0.22).coerceIn(0.0, 1.0)
                Color.rgb((r * 255).roundToInt(), (g * 255).roundToInt(), (b * 255).roundToInt())
            }
        }
    }

    private fun buildStructuringElement(kSize: Int, shape: StructuringShape): BooleanArray {
        val half = kSize / 2
        val radius = half + 0.35
        return BooleanArray(kSize * kSize) { idx ->
            val y = idx / kSize - half
            val x = idx % kSize - half
            when (shape) {
                StructuringShape.RECT -> true
                StructuringShape.CROSS -> x == 0 || y == 0
                StructuringShape.ELLIPSE -> hypot(x.toDouble(), y.toDouble()) <= radius
            }
        }
    }

    private fun morphErode(src: IntArray, w: Int, h: Int, se: BooleanArray, kSize: Int): IntArray {
        val half = kSize / 2
        val out = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var minVal = 255
                for (ky in -half..half) {
                    val sy = (y + ky).coerceIn(0, h - 1) * w
                    val kRow = (ky + half) * kSize
                    for (kx in -half..half) {
                        if (!se[kRow + kx + half]) continue
                        val v = src[sy + (x + kx).coerceIn(0, w - 1)]
                        if (v < minVal) minVal = v
                    }
                }
                out[y * w + x] = minVal
            }
        }
        return out
    }

    private fun morphDilate(src: IntArray, w: Int, h: Int, se: BooleanArray, kSize: Int): IntArray {
        val half = kSize / 2
        val out = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var maxVal = 0
                for (ky in -half..half) {
                    val sy = (y + ky).coerceIn(0, h - 1) * w
                    val kRow = (ky + half) * kSize
                    for (kx in -half..half) {
                        if (!se[kRow + kx + half]) continue
                        val v = src[sy + (x + kx).coerceIn(0, w - 1)]
                        if (v > maxVal) maxVal = v
                    }
                }
                out[y * w + x] = maxVal
            }
        }
        return out
    }

    /**
     * Gonzalez & Woods Eq. (10-57): Maximize between-class variance σ²_B(k).
     */
    fun computeOtsuThreshold(histogram: IntArray, totalPixels: Int): Int {
        if (totalPixels <= 0) return 128
        var sumAll = 0.0
        for (t in 0 until 256) sumAll += t * histogram[t].toDouble()

        var sumB = 0.0
        var weightB = 0
        var maxBetweenVar = -1.0
        var optimalT = 128

        for (t in 0 until 256) {
            weightB += histogram[t]
            if (weightB == 0) continue
            val weightF = totalPixels - weightB
            if (weightF == 0) break

            sumB += t * histogram[t].toDouble()
            val meanB = sumB / weightB
            val meanF = (sumAll - sumB) / weightF
            val diff = meanB - meanF
            val betweenVar = weightB.toDouble() * weightF.toDouble() * diff * diff
            if (betweenVar > maxBetweenVar) {
                maxBetweenVar = betweenVar
                optimalT = t
            }
        }
        return optimalT
    }

    private fun adaptiveMeanThreshold(
        gray: IntArray,
        w: Int,
        h: Int,
        blockSize: Int,
        cOffset: Int
    ): IntArray {
        // Fast integral image (summed-area table) for O(1) local mean per pixel
        val integral = LongArray((w + 1) * (h + 1))
        for (y in 1..h) {
            var rowSum = 0L
            for (x in 1..w) {
                rowSum += gray[(y - 1) * w + (x - 1)]
                integral[y * (w + 1) + x] = integral[(y - 1) * (w + 1) + x] + rowSum
            }
        }

        val half = blockSize / 2
        val out = IntArray(w * h)
        for (y in 0 until h) {
            val y1 = (y - half).coerceAtLeast(0)
            val y2 = (y + half).coerceAtMost(h - 1)
            for (x in 0 until w) {
                val x1 = (x - half).coerceAtLeast(0)
                val x2 = (x + half).coerceAtMost(w - 1)
                val area = (y2 - y1 + 1) * (x2 - x1 + 1)
                val sum = integral[(y2 + 1) * (w + 1) + (x2 + 1)] -
                    integral[y1 * (w + 1) + (x2 + 1)] -
                    integral[(y2 + 1) * (w + 1) + x1] +
                    integral[y1 * (w + 1) + x1]
                val localMean = (sum / area).toInt()
                out[y * w + x] = if (gray[y * w + x] > localMean - cOffset) 255 else 0
            }
        }
        return out
    }

    /**
     * Full 4-stage Canny Edge Detector (Gonzalez & Woods §10.2.6):
     * 1. Gaussian Smoothing -> 2. Sobel Gradient Mag & Direction ->
     * 3. Non-Maximum Suppression -> 4. Double Threshold + Hysteresis.
     */
    private fun runCannyEdge(
        gray: IntArray,
        w: Int,
        h: Int,
        sigma: Float,
        lowT: Int,
        highT: Int
    ): IntArray {
        val smoothFloat = convolveGrayFloat(gray, w, h, buildGaussianKernel(5, sigma), 5)
        val smooth = IntArray(w * h) { smoothFloat[it].roundToInt().coerceIn(0, 255) }

        val gx = convolveGrayFloat(smooth, w, h, floatArrayOf(-1f, 0f, 1f, -2f, 0f, 2f, -1f, 0f, 1f), 3)
        val gy = convolveGrayFloat(smooth, w, h, floatArrayOf(-1f, -2f, -1f, 0f, 0f, 0f, 1f, 2f, 1f), 3)

        val mag = FloatArray(w * h)
        val dir = IntArray(w * h)
        for (i in 0 until w * h) {
            mag[i] = hypot(gx[i].toDouble(), gy[i].toDouble()).toFloat()
            var deg = Math.toDegrees(atan2(gy[i].toDouble(), gx[i].toDouble()))
            if (deg < 0) deg += 180.0
            dir[i] = when {
                deg < 22.5 || deg >= 157.5 -> 0
                deg < 67.5 -> 45
                deg < 112.5 -> 90
                else -> 135
            }
        }

        // Non-maximum suppression
        val nms = FloatArray(w * h)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val idx = y * w + x
                val m = mag[idx]
                val (n1, n2) = when (dir[idx]) {
                    0 -> mag[idx - 1] to mag[idx + 1]
                    45 -> mag[(y - 1) * w + x + 1] to mag[(y + 1) * w + x - 1]
                    90 -> mag[(y - 1) * w + x] to mag[(y + 1) * w + x]
                    else -> mag[(y - 1) * w + x - 1] to mag[(y + 1) * w + x + 1]
                }
                nms[idx] = if (m >= n1 && m >= n2) m else 0f
            }
        }

        // Double threshold classification (2 = strong, 1 = weak, 0 = none)
        val state = IntArray(w * h)
        val stack = ArrayDeque<Int>()
        for (i in nms.indices) {
            when {
                nms[i] >= highT -> {
                    state[i] = 2
                    stack.addLast(i)
                }
                nms[i] >= lowT -> state[i] = 1
                else -> state[i] = 0
            }
        }

        // Edge tracking by hysteresis (8-connected)
        while (stack.isNotEmpty()) {
            val cur = stack.removeLast()
            val cy = cur / w
            val cx = cur % w
            for (dy in -1..1) {
                val ny = cy + dy
                if (ny !in 0 until h) continue
                for (dx in -1..1) {
                    val nx = cx + dx
                    if (nx !in 0 until w) continue
                    val nIdx = ny * w + nx
                    if (state[nIdx] == 1) {
                        state[nIdx] = 2
                        stack.addLast(nIdx)
                    }
                }
            }
        }

        return IntArray(w * h) { if (state[it] == 2) 255 else 0 }
    }
}
