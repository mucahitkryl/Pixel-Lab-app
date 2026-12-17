package com.example.engine

import com.example.model.ColorChannelMode
import com.example.model.FrequencyFilterType
import com.example.model.LabOperation
import com.example.model.LabParameters
import com.example.model.RestorationFilterType
import java.util.Locale

/**
 * Dynamically produces live mathematical equations and runnable Python 3 + OpenCV (cv2)
 * scripts synchronized with the user's current interactive Lab parameters.
 */
object PythonCodeGenerator {

    fun liveEquation(op: LabOperation, p: LabParameters): String = when (op) {
        LabOperation.GRAYSCALE -> "I(x,y) = 0.299·R + 0.587·G + 0.114·B"
        LabOperation.QUANTIZATION -> "q(x,y) = ⌊r / (256 / 2^${p.bitDepth})⌋ · (255 / ${(1 shl p.bitDepth) - 1})"
        LabOperation.SUBSAMPLING -> "g(x,y) = f(⌊x/${p.subsampleFactor}⌋·${p.subsampleFactor}, ⌊y/${p.subsampleFactor}⌋·${p.subsampleFactor})"
        LabOperation.NEGATIVE -> "s = (L − 1) − r = 255 − r"
        LabOperation.LOG_TRANSFORM -> String.format(Locale.US, "s = %.1f · ln(1 + r)", (255.0 / kotlin.math.ln(256.0)) * p.logScale)
        LabOperation.GAMMA -> String.format(Locale.US, "s = 255 · (r / 255)^%.2f", p.gamma)
        LabOperation.CONTRAST_STRETCH -> "s = 255 · (r − ${p.stretchLow}) / (${p.stretchHigh} − ${p.stretchLow})"
        LabOperation.HISTOGRAM_EQ -> "s_k = (L − 1) · Σ_{j=0}^{k} p_r(r_j)"
        LabOperation.BIT_PLANE -> "b_${p.bitPlane}(x,y) = (f(x,y) >> ${p.bitPlane}) & 1"
        LabOperation.BOX_BLUR -> "g(x,y) = (1 / ${p.kernelSize * p.kernelSize}) · Σ f(x+s, y+t)"
        LabOperation.GAUSSIAN_BLUR -> String.format(Locale.US, "G(s,t) = (1 / 2π·%.2f²) · exp(−(s²+t²) / 2·%.2f²)", p.gaussianSigma, p.gaussianSigma)
        LabOperation.MEDIAN_FILTER -> "g(x,y) = median { f(x+s, y+t) | (s,t) ∈ S_${p.kernelSize}×${p.kernelSize} }"
        LabOperation.LAPLACIAN_SHARPEN -> "g(x,y) = f(x,y) − [f(x+1,y)+f(x-1,y)+f(x,y+1)+f(x,y-1)−4f(x,y)]"
        LabOperation.UNSHARP_MASK -> String.format(Locale.US, "g(x,y) = f(x,y) + %.2f · [f(x,y) − f̄(x,y)]", p.unsharpAmount)
        LabOperation.SOBEL_EDGE -> "M(x,y) = √(G_x² + G_y²),  G_x = f * S_x, G_y = f * S_y"
        LabOperation.PREWITT_EDGE -> "M(x,y) = √((f * P_x)² + (f * P_y)²)"
        LabOperation.CUSTOM_KERNEL -> "g(x,y) = Σ_{s=-1}^{1} Σ_{t=-1}^{1} w(s,t) · f(x+s, y+t)"
        LabOperation.FFT_SPECTRUM -> "F(u,v) = Σ_x Σ_y f(x,y)·(-1)^(x+y)·e^(-j2π(ux/M + vy/N))"
        LabOperation.FFT_LOWPASS -> when (p.fftFilterType) {
            FrequencyFilterType.IDEAL -> "H(u,v) = 1 if D(u,v) ≤ ${p.fftCutoffD0.toInt()} else 0"
            FrequencyFilterType.BUTTERWORTH -> "H(u,v) = 1 / [1 + (D(u,v) / ${p.fftCutoffD0.toInt()})^(2·${p.fftButterworthOrder})]"
            FrequencyFilterType.GAUSSIAN -> "H(u,v) = exp(−D²(u,v) / (2 · ${p.fftCutoffD0.toInt()}²))"
        }
        LabOperation.FFT_HIGHPASS -> "H_HP(u,v) = 1 − H_LP(u,v),  D₀ = ${p.fftCutoffD0.toInt()}"
        LabOperation.SALT_PEPPER_RESTORE -> String.format(Locale.US, "g(x,y) = f(x,y) + η_impulse(p=%.2f) → f̂(x,y)", p.noiseAmount)
        LabOperation.GAUSSIAN_NOISE_RESTORE -> String.format(Locale.US, "g(x,y) = f(x,y) + η_N(0, %.0f²) → f̂(x,y)", p.gaussianNoiseSigma)
        LabOperation.COLOR_CHANNEL -> "RGB ↔ HSI: I = (R+G+B)/3, S = 1 − 3·min(R,G,B)/(R+G+B)"
        LabOperation.PSEUDOCOLOR -> "c(x,y) = LUT_${p.pseudocolorMap.name}(I(x,y))"
        LabOperation.HSI_ADJUST -> String.format(Locale.US, "H' = (H %+.0f°) mod 360°,  S' = clip(%.2f · S, 0, 1)", p.hueShiftDegrees, p.saturationGain)
        LabOperation.MORPH_ERODE -> "A ⊖ B = { z | (B)_z ⊆ A }   (${p.kernelSize}×${p.kernelSize} ${p.morphShape.labelTr})"
        LabOperation.MORPH_DILATE -> "A ⊕ B = { z | (B̂)_z ∩ A ≠ ∅ }   (${p.kernelSize}×${p.kernelSize} ${p.morphShape.labelTr})"
        LabOperation.MORPH_OPEN -> "A ∘ B = (A ⊖ B) ⊕ B   (${p.kernelSize}×${p.kernelSize} ${p.morphShape.labelTr})"
        LabOperation.MORPH_CLOSE -> "A • B = (A ⊕ B) ⊖ B   (${p.kernelSize}×${p.kernelSize} ${p.morphShape.labelTr})"
        LabOperation.MORPH_BOUNDARY -> "β(A) = A − (A ⊖ B)   (${p.kernelSize}×${p.kernelSize} ${p.morphShape.labelTr})"
        LabOperation.GLOBAL_THRESHOLD -> "g(x,y) = 255 if f(x,y) ≥ ${p.globalThreshold} else 0"
        LabOperation.OTSU_THRESHOLD -> "T* = argmax_k [ P₁(k)·(m₁(k) − m_G)² + P₂(k)·(m₂(k) − m_G)² ]"
        LabOperation.ADAPTIVE_THRESHOLD -> "T(x,y) = μ_${p.adaptiveBlockSize}×${p.adaptiveBlockSize}(x,y) − ${p.adaptiveC}"
        LabOperation.CANNY_EDGE -> "NMS(∇G_σ*f) → Çift Eşik [${p.cannyLow}, ${p.cannyHigh}] + Histerezis"
        LabOperation.DCT_COMPRESSION -> "C(u,v) = α(u)α(v) ΣΣ f(x,y)cos(...)  →  Q_kalite = ${p.dctQuality}"
    }

    fun generatePythonOpenCvCode(op: LabOperation, p: LabParameters): String = when (op) {
        LabOperation.GRAYSCALE -> """
            import cv2

            img = cv2.imread("giris.jpg")
            # ITU-R BT.601 parlaklık ağırlıkları: 0.299R + 0.587G + 0.114B
            gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
            cv2.imwrite("cikis_gri.png", gray)
        """.trimIndent()

        LabOperation.QUANTIZATION -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            bits = ${p.bitDepth}
            levels = 2 ** bits
            quantized = np.floor(gray / (256 / levels)) * (255 / (levels - 1))
            result = np.uint8(np.clip(quantized, 0, 255))
            cv2.imwrite("cikis_kuantalama.png", result)
        """.trimIndent()

        LabOperation.SUBSAMPLING -> """
            import cv2

            img = cv2.imread("giris.jpg")
            h, w = img.shape[:2]
            factor = ${p.subsampleFactor}
            small = cv2.resize(img, (max(1, w // factor), max(1, h // factor)), interpolation=cv2.INTER_NEAREST)
            sampled = cv2.resize(small, (w, h), interpolation=cv2.INTER_NEAREST)
            cv2.imwrite("cikis_ornekleme.png", sampled)
        """.trimIndent()

        LabOperation.NEGATIVE -> """
            import cv2

            img = cv2.imread("giris.jpg")
            # Gonzalez & Woods Eq. (3-3): s = L - 1 - r
            negative = 255 - img
            cv2.imwrite("cikis_negatif.png", negative)
        """.trimIndent()

        LabOperation.LOG_TRANSFORM -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            c = (255.0 / np.log(256.0)) * ${String.format(Locale.US, "%.2f", p.logScale)}
            log_img = c * np.log1p(gray.astype(np.float32))
            result = np.uint8(np.clip(log_img, 0, 255))
            cv2.imwrite("cikis_log.png", result)
        """.trimIndent()

        LabOperation.GAMMA -> """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg")
            gamma = ${String.format(Locale.US, "%.2f", p.gamma)}
            # Hızlı LUT (Look-Up Table) ile güç yasası dönüşümü
            lut = np.array([((i / 255.0) ** gamma) * 255 for i in range(256)], dtype=np.uint8)
            gamma_corrected = cv2.LUT(img, lut)
            cv2.imwrite("cikis_gamma.png", gamma_corrected)
        """.trimIndent()

        LabOperation.CONTRAST_STRETCH -> """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg").astype(np.float32)
            r_min, r_max = ${p.stretchLow}, ${p.stretchHigh}
            stretched = (img - r_min) * (255.0 / max(1, r_max - r_min))
            result = np.uint8(np.clip(stretched, 0, 255))
            cv2.imwrite("cikis_kontrast.png", result)
        """.trimIndent()

        LabOperation.HISTOGRAM_EQ -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            # Gonzalez & Woods §3.3.1: Kümülatif dağılım fonksiyonu ile eşitleme
            equalized = cv2.equalizeHist(gray)
            cv2.imwrite("cikis_hist_eq.png", equalized)
        """.trimIndent()

        LabOperation.BIT_PLANE -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            bit_index = ${p.bitPlane}  # 0 (LSB) .. 7 (MSB)
            plane = ((gray >> bit_index) & 1) * 255
            cv2.imwrite(f"bit_duzlemi_{bit_index}.png", plane.astype(np.uint8))
        """.trimIndent()

        LabOperation.BOX_BLUR -> """
            import cv2

            img = cv2.imread("giris.jpg")
            ksize = ${p.kernelSize}
            blurred = cv2.blur(img, (ksize, ksize))
            cv2.imwrite("cikis_box_blur.png", blurred)
        """.trimIndent()

        LabOperation.GAUSSIAN_BLUR -> """
            import cv2

            img = cv2.imread("giris.jpg")
            ksize = ${p.kernelSize}
            sigma = ${String.format(Locale.US, "%.2f", p.gaussianSigma)}
            gaussian = cv2.GaussianBlur(img, (ksize, ksize), sigmaX=sigma)
            cv2.imwrite("cikis_gauss.png", gaussian)
        """.trimIndent()

        LabOperation.MEDIAN_FILTER -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            ksize = ${p.kernelSize.coerceIn(3, 5)}
            # Dürtü (tuz-biber) gürültüsünü kenarları koruyarak temizler
            median = cv2.medianBlur(gray, ksize)
            cv2.imwrite("cikis_medyan.png", median)
        """.trimIndent()

        LabOperation.LAPLACIAN_SHARPEN -> """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg")
            # Gonzalez & Woods §3.6.2: f(x,y) - Laplasyen(f)
            kernel = np.array([[ 0, -1,  0],
                               [-1,  5, -1],
                               [ 0, -1,  0]], dtype=np.float32)
            sharpened = cv2.filter2D(img, -1, kernel)
            cv2.imwrite("cikis_laplasyen.png", sharpened)
        """.trimIndent()

        LabOperation.UNSHARP_MASK -> """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg").astype(np.float32)
            ksize = ${p.kernelSize}
            sigma = ${String.format(Locale.US, "%.2f", p.gaussianSigma)}
            k = ${String.format(Locale.US, "%.2f", p.unsharpAmount)}  # k > 1 ise Highboost
            blurred = cv2.GaussianBlur(img, (ksize, ksize), sigma)
            mask = img - blurred
            sharpened = np.uint8(np.clip(img + k * mask, 0, 255))
            cv2.imwrite("cikis_unsharp.png", sharpened)
        """.trimIndent()

        LabOperation.SOBEL_EDGE -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            gx = cv2.Sobel(gray, cv2.CV_64F, 1, 0, ksize=3)
            gy = cv2.Sobel(gray, cv2.CV_64F, 0, 1, ksize=3)
            magnitude = cv2.magnitude(gx, gy)
            sobel = np.uint8(np.clip(magnitude, 0, 255))
            cv2.imwrite("cikis_sobel.png", sobel)
        """.trimIndent()

        LabOperation.PREWITT_EDGE -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE).astype(np.float32)
            px = np.array([[-1, 0, 1], [-1, 0, 1], [-1, 0, 1]], dtype=np.float32)
            py = np.array([[-1, -1, -1], [0, 0, 0], [1, 1, 1]], dtype=np.float32)
            gx = cv2.filter2D(gray, -1, px)
            gy = cv2.filter2D(gray, -1, py)
            prewitt = np.uint8(np.clip(np.hypot(gx, gy), 0, 255))
            cv2.imwrite("cikis_prewitt.png", prewitt)
        """.trimIndent()

        LabOperation.CUSTOM_KERNEL -> {
            val k = p.customKernel
            val fmt = { i: Int -> String.format(Locale.US, "%.1f", k.getOrElse(i) { 0f }) }
            """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg")
            kernel = np.array([
                [${fmt(0)}, ${fmt(1)}, ${fmt(2)}],
                [${fmt(3)}, ${fmt(4)}, ${fmt(5)}],
                [${fmt(6)}, ${fmt(7)}, ${fmt(8)}]
            ], dtype=np.float32)
            s = kernel.sum()
            if abs(s) > 1.0:
                kernel = kernel / s
            filtered = cv2.filter2D(img, -1, kernel)
            cv2.imwrite("cikis_ozel_cekirdek.png", filtered)
            """.trimIndent()
        }

        LabOperation.FFT_SPECTRUM -> """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            # 2B Hızlı Fourier Dönüşümü ve DC bileşeni merkeze taşıma
            f = np.fft.fft2(gray)
            fshift = np.fft.fftshift(f)
            spectrum = np.log1p(np.abs(fshift))
            spectrum_norm = cv2.normalize(spectrum, None, 0, 255, cv2.NORM_MINMAX).astype(np.uint8)
            cv2.imwrite("cikis_fft_spektrum.png", spectrum_norm)
        """.trimIndent()

        LabOperation.FFT_LOWPASS, LabOperation.FFT_HIGHPASS -> {
            val isHp = op == LabOperation.FFT_HIGHPASS
            val d0 = p.fftCutoffD0.toInt()
            val hExpr = when (p.fftFilterType) {
                FrequencyFilterType.IDEAL -> "(D <= D0).astype(np.float32)"
                FrequencyFilterType.BUTTERWORTH -> "1.0 / (1.0 + (D / D0) ** (2 * ${p.fftButterworthOrder}))"
                FrequencyFilterType.GAUSSIAN -> "np.exp(-(D ** 2) / (2 * (D0 ** 2)))"
            }
            """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            rows, cols = gray.shape
            crow, ccol = rows // 2, cols // 2
            u, v = np.ogrid[:rows, :cols]
            D = np.sqrt((u - crow) ** 2 + (v - ccol) ** 2)
            D0 = $d0
            H = $hExpr
            ${if (isHp) "H = 1.0 - H  # Yüksek Geçiren (HPF)" else "# Alçak Geçiren (LPF)"}

            F_shift = np.fft.fftshift(np.fft.fft2(gray))
            img_back = np.real(np.fft.ifft2(np.fft.ifftshift(F_shift * H)))
            result = np.uint8(np.clip(${if (isHp) "img_back * 1.8 + 128" else "img_back"}, 0, 255))
            cv2.imwrite("cikis_fft_filtre.png", result)
            """.trimIndent()
        }

        LabOperation.SALT_PEPPER_RESTORE -> {
            val restoreLine = when (p.restorationFilter) {
                RestorationFilterType.NONE -> "restored = noisy"
                RestorationFilterType.ARITHMETIC_MEAN -> "restored = cv2.blur(noisy, (${p.kernelSize}, ${p.kernelSize}))"
                RestorationFilterType.GEOMETRIC_MEAN -> "restored = np.uint8(np.exp(cv2.blur(np.log(np.maximum(noisy, 1.0)), (${p.kernelSize}, ${p.kernelSize}))))"
                RestorationFilterType.MEDIAN -> "restored = cv2.medianBlur(noisy, ${p.kernelSize.coerceIn(3, 5)})"
            }
            """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            noisy = gray.copy()
            prob = ${String.format(Locale.US, "%.2f", p.noiseAmount)}
            rnd = np.random.rand(*gray.shape)
            noisy[rnd < prob / 2] = 0
            noisy[(rnd >= prob / 2) & (rnd < prob)] = 255

            $restoreLine
            psnr = cv2.PSNR(gray, restored)
            print(f"PSNR: {psnr:.2f} dB")
            """.trimIndent()
        }

        LabOperation.GAUSSIAN_NOISE_RESTORE -> {
            val restoreLine = when (p.restorationFilter) {
                RestorationFilterType.NONE -> "restored = noisy"
                RestorationFilterType.ARITHMETIC_MEAN -> "restored = cv2.blur(noisy, (${p.kernelSize}, ${p.kernelSize}))"
                RestorationFilterType.GEOMETRIC_MEAN -> "restored = np.uint8(np.exp(cv2.blur(np.log(np.maximum(noisy, 1.0)), (${p.kernelSize}, ${p.kernelSize}))))"
                RestorationFilterType.MEDIAN -> "restored = cv2.medianBlur(noisy, ${p.kernelSize.coerceIn(3, 5)})"
            }
            """
            import cv2
            import numpy as np

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            noise = np.random.normal(0, ${p.gaussianNoiseSigma.toInt()}, gray.shape)
            noisy = np.uint8(np.clip(gray + noise, 0, 255))

            $restoreLine
            print(f"PSNR: {cv2.PSNR(gray, restored):.2f} dB")
            """.trimIndent()
        }

        LabOperation.COLOR_CHANNEL -> {
            val channelCode = when (p.colorChannel) {
                ColorChannelMode.RED -> "b, g, r = cv2.split(img)\nresult = cv2.merge([np.zeros_like(r), np.zeros_like(r), r])"
                ColorChannelMode.GREEN -> "b, g, r = cv2.split(img)\nresult = cv2.merge([np.zeros_like(g), g, np.zeros_like(g)])"
                ColorChannelMode.BLUE -> "b, g, r = cv2.split(img)\nresult = cv2.merge([b, np.zeros_like(b), np.zeros_like(b)])"
                ColorChannelMode.HUE -> "hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV)\nresult = hsv[:, :, 0]"
                ColorChannelMode.SATURATION -> "hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV)\nresult = hsv[:, :, 1]"
                ColorChannelMode.INTENSITY -> "result = np.mean(img, axis=2).astype(np.uint8)"
            }
            """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg")
            $channelCode
            cv2.imwrite("cikis_kanal.png", result)
            """.trimIndent()
        }

        LabOperation.PSEUDOCOLOR -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            pseudo = cv2.applyColorMap(gray, ${p.pseudocolorMap.cv2Map})
            cv2.imwrite("cikis_sahte_renk.png", pseudo)
        """.trimIndent()

        LabOperation.HSI_ADJUST -> """
            import cv2
            import numpy as np

            img = cv2.imread("giris.jpg")
            hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV).astype(np.float32)
            hsv[:, :, 0] = (hsv[:, :, 0] + ${p.hueShiftDegrees.toInt() / 2}) % 180
            hsv[:, :, 1] = np.clip(hsv[:, :, 1] * ${String.format(Locale.US, "%.2f", p.saturationGain)}, 0, 255)
            result = cv2.cvtColor(hsv.astype(np.uint8), cv2.COLOR_HSV2BGR)
            cv2.imwrite("cikis_hsi.png", result)
        """.trimIndent()

        LabOperation.MORPH_ERODE,
        LabOperation.MORPH_DILATE,
        LabOperation.MORPH_OPEN,
        LabOperation.MORPH_CLOSE,
        LabOperation.MORPH_BOUNDARY -> {
            val prep = if (p.morphBinaryMode) {
                "_, src = cv2.threshold(gray, ${p.morphThreshold}, 255, cv2.THRESH_BINARY)"
            } else {
                "src = gray"
            }
            val opLine = when (op) {
                LabOperation.MORPH_ERODE -> "result = cv2.erode(src, kernel, iterations=1)"
                LabOperation.MORPH_DILATE -> "result = cv2.dilate(src, kernel, iterations=1)"
                LabOperation.MORPH_OPEN -> "result = cv2.morphologyEx(src, cv2.MORPH_OPEN, kernel)"
                LabOperation.MORPH_CLOSE -> "result = cv2.morphologyEx(src, cv2.MORPH_CLOSE, kernel)"
                LabOperation.MORPH_BOUNDARY -> "eroded = cv2.erode(src, kernel)\nresult = cv2.subtract(src, eroded)  # β(A) = A - (A ⊖ B)"
                else -> "result = src"
            }
            """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            $prep
            kernel = cv2.getStructuringElement(${p.morphShape.cv2Name}, (${p.kernelSize}, ${p.kernelSize}))
            $opLine
            cv2.imwrite("cikis_morfoloji.png", result)
            """.trimIndent()
        }

        LabOperation.GLOBAL_THRESHOLD -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            T = ${p.globalThreshold}
            _, binary = cv2.threshold(gray, T, 255, cv2.THRESH_BINARY)
            cv2.imwrite("cikis_esikleme.png", binary)
        """.trimIndent()

        LabOperation.OTSU_THRESHOLD -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            # Gonzalez & Woods §10.3.3: Sınıflar arası varyansı maksimize eden optimal T*
            optimal_T, otsu_bin = cv2.threshold(gray, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU)
            print(f"Otsu Optimal Eşik T*: {optimal_T}")
            cv2.imwrite("cikis_otsu.png", otsu_bin)
        """.trimIndent()

        LabOperation.ADAPTIVE_THRESHOLD -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            block_size = ${if (p.adaptiveBlockSize % 2 == 0) p.adaptiveBlockSize + 1 else p.adaptiveBlockSize}
            C = ${p.adaptiveC}
            adaptive = cv2.adaptiveThreshold(
                gray, 255, cv2.ADAPTIVE_THRESH_MEAN_C,
                cv2.THRESH_BINARY, block_size, C
            )
            cv2.imwrite("cikis_adaptif.png", adaptive)
        """.trimIndent()

        LabOperation.CANNY_EDGE -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            # 1. Gauss yumuşatma -> 2. Sobel gradyan + NMS -> 3. Çift eşik histerezis
            blurred = cv2.GaussianBlur(gray, (5, 5), sigmaX=${String.format(Locale.US, "%.1f", p.gaussianSigma)})
            edges = cv2.Canny(blurred, threshold1=${p.cannyLow}, threshold2=${p.cannyHigh})
            cv2.imwrite("cikis_canny.png", edges)
        """.trimIndent()

        LabOperation.DCT_COMPRESSION -> """
            import cv2

            gray = cv2.imread("giris.jpg", cv2.IMREAD_GRAYSCALE)
            # JPEG 8x8 blok 2B DCT ve niceleme simülasyonu
            encode_param = [int(cv2.IMWRITE_JPEG_QUALITY), ${p.dctQuality}]
            _, enc = cv2.imencode(".jpg", gray, encode_param)
            decoded = cv2.imdecode(enc, cv2.IMREAD_GRAYSCALE)
            print(f"PSNR: {cv2.PSNR(gray, decoded):.2f} dB")
        """.trimIndent()
    }
}
