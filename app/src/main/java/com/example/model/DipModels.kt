package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class LabCategory(val titleTr: String, val shortTitleTr: String) {
    FUNDAMENTALS("Temel & Kuantalama", "Temel"),
    INTENSITY("Yoğunluk & Histogram", "Histogram"),
    SPATIAL("Uzamsal Filtreleme", "Uzamsal"),
    FREQUENCY("Frekans (2D FFT)", "FFT"),
    RESTORATION("Gürültü & Restorasyon", "Restorasyon"),
    COLOR("Renk İşleme", "Renk"),
    MORPHOLOGY("Morfolojik İşlemler", "Morfoloji"),
    SEGMENTATION("Bölütleme & DCT", "Bölütleme")
}

enum class LabOperation(
    val titleTr: String,
    val category: LabCategory,
    val bookRef: String,
    val summaryTr: String
) {
    // Fundamentals
    GRAYSCALE("Gri Tonlama (Luminance)", LabCategory.FUNDAMENTALS, "G&W §6.2", "RGB kanallarını insan gözünün parlaklık duyarlılığına göre tek kanala indirger."),
    QUANTIZATION("Bit Derinliği Kuantalama", LabCategory.FUNDAMENTALS, "G&W §2.4", "Yoğunluk seviyelerini 2^k seviyeye indirgeyerek sahte konturlanmayı (false contouring) gösterir."),
    SUBSAMPLING("Uzamsal Alt Örnekleme", LabCategory.FUNDAMENTALS, "G&W §2.4", "Uzamsal çözünürlüğü düşürerek dama tahtası (checkerboard) etkisini gözlemler."),

    // Intensity & Histogram
    NEGATIVE("Görüntü Negatifi", LabCategory.INTENSITY, "G&W §3.2.1", "Koyu bölgelerdeki ince açık detayları ortaya çıkarmak için yoğunlukları ters çevirir."),
    LOG_TRANSFORM("Logaritmik Dönüşüm", LabCategory.INTENSITY, "G&W §3.2.2", "Karanlık piksel aralığını genişletir, parlak aralığı sıkıştırır."),
    GAMMA("Güç Yasası (Gamma)", LabCategory.INTENSITY, "G&W §3.2.3", "γ < 1 karanlık detayları açar, γ > 1 parlak görüntülerin kontrastını artırır."),
    CONTRAST_STRETCH("Kontrast Germe", LabCategory.INTENSITY, "G&W §3.2.4", "Belirli [r_min, r_max] yoğunluk aralığını tüm [0, 255] dinamik aralığına yayar."),
    HISTOGRAM_EQ("Histogram Eşitleme", LabCategory.INTENSITY, "G&W §3.3.1", "Kümülatif dağılım fonksiyonu (CDF) ile histogramı düzleştirerek global kontrastı maksimize eder."),
    BIT_PLANE("Bit Düzlemi Dilimleme", LabCategory.INTENSITY, "G&W §3.2.4", "8-bitlik görüntünün seçilen tek bir bit düzleminin (0..7) yapısal katkısını ayırır."),

    // Spatial Filtering
    BOX_BLUR("Ortalama (Box) Filtresi", LabCategory.SPATIAL, "G&W §3.5", "Ağırlıkları eşit k×k çekirdek ile yumuşatma yapar; kernel büyüdükçe bulanıklık artar."),
    GAUSSIAN_BLUR("Gauss Yumuşatma", LabCategory.SPATIAL, "G&W §3.5", "Merkezden uzaklaştıkça ağırlığı azalan izotropik Gauss çekirdeği ile doğal bulanıklaştırma sağlar."),
    MEDIAN_FILTER("Medyan Filtresi", LabCategory.SPATIAL, "G&W §3.5.2", "Doğrusal olmayan sıra istatistiği filtresi; kenarları koruyarak dürtü gürültüsünü temizler."),
    LAPLACIAN_SHARPEN("Laplasyen Keskinleştirme", LabCategory.SPATIAL, "G&W §3.6.2", "İkinci türev ∇²f ile ince detay ve kenarları keskinleştirir."),
    UNSHARP_MASK("Keskin Olmayan Maskeleme", LabCategory.SPATIAL, "G&W §3.6.3", "Orijinalden bulanık kopyayı çıkarıp maskeyi k katsayısıyla geri ekleyerek keskinleştirir."),
    SOBEL_EDGE("Sobel Gradyan Kenar", LabCategory.SPATIAL, "G&W §3.6.4", "Birinci türev gradyan büyüklüğü √(Gx² + Gy²) ile yatay ve dikey kenarları vurgular."),
    PREWITT_EDGE("Prewitt Gradyan Kenar", LabCategory.SPATIAL, "G&W §10.2", "Eşit ağırlıklı 3×3 yönlü fark maskeleriyle kenar şiddetini hesaplar."),
    CUSTOM_KERNEL("Özel 3×3 Çekirdek", LabCategory.SPATIAL, "G&W §3.4", "Kendi 3×3 konvolüsyon matrisinizi yazarak doğrusal uzamsal filtreyi canlı test edin."),

    // Frequency Domain
    FFT_SPECTRUM("2D FFT Genlik Spektrumu", LabCategory.FREQUENCY, "G&W §4.5", "Görüntünün merkezlenmiş 2B Ayrık Fourier log-genlik spektrumunu log(1 + |F(u,v)|) olarak görselleştirir."),
    FFT_LOWPASS("Frekans Alçak Geçiren (LPF)", LabCategory.FREQUENCY, "G&W §4.8", "İdeal, Butterworth veya Gauss LPF ile D0 kesim frekansının üstündeki yüksek frekansları bastırır."),
    FFT_HIGHPASS("Frekans Yüksek Geçiren (HPF)", LabCategory.FREQUENCY, "G&W §4.9", "Alçak frekansları bastırarak ince detayları ve kenarları frekans bölgesinde ayırır."),

    // Noise & Restoration
    SALT_PEPPER_RESTORE("Tuz-Biber & Restorasyon", LabCategory.RESTORATION, "G&W §5.2-5.3", "Dürtü (impulse) gürültüsü ekleyip Aritmetik, Geometrik veya Medyan ile onarımı PSNR ile karşılaştırın."),
    GAUSSIAN_NOISE_RESTORE("Gauss Gürültüsü & Restorasyon", LabCategory.RESTORATION, "G&W §5.2-5.3", "Toplamsal Gauss gürültüsü ekleyip uzamsal ortalama filtrelerinin MSE/PSNR etkisini ölçün."),

    // Color
    COLOR_CHANNEL("RGB / HSI Kanal Ayırma", LabCategory.COLOR, "G&W §6.2", "Kırmızı, Yeşil, Mavi veya HSI (Ton, Doygunluk, Yoğunluk) bileşenlerini ayrı ayrı inceler."),
    PSEUDOCOLOR("Sahte Renklendirme (LUT)", LabCategory.COLOR, "G&W §6.3", "Gri yoğunluk seviyelerini Termal, Jet veya Viridis renk haritalarına eşler."),
    HSI_ADJUST("HSI Ton & Doygunluk", LabCategory.COLOR, "G&W §6.5", "Yoğunluğu bozmadan renk tonunu (Hue) kaydırır ve doygunluğu (Saturation) ayarlar."),

    // Morphology
    MORPH_ERODE("Aşındırma (Erosion)", LabCategory.MORPHOLOGY, "G&W §9.2.1", "Yapısal eleman B'nin tamamen sığmadığı sınır piksellerini temizleyerek nesneleri inceltir."),
    MORPH_DILATE("Genişletme (Dilation)", LabCategory.MORPHOLOGY, "G&W §9.2.2", "Küçük boşlukları kapatır ve parlak nesne sınırlarını yapısal eleman B boyunca büyütür."),
    MORPH_OPEN("Açma (Opening)", LabCategory.MORPHOLOGY, "G&W §9.3", "Önce aşındırma sonra genişletme (A ∘ B): ince çıkıntıları ve küçük gürültü adacıklarını yok eder."),
    MORPH_CLOSE("Kapama (Closing)", LabCategory.MORPHOLOGY, "G&W §9.3", "Önce genişletme sonra aşındırma (A • B): nesne içi küçük delikleri ve dar yarıkları kapatır."),
    MORPH_BOUNDARY("Morfolojik Sınır & Gradyan", LabCategory.MORPHOLOGY, "G&W §9.5.1", "β(A) = A − (A ⊖ B) veya (A ⊕ B) − (A ⊖ B) ile temiz nesne konturlarını çıkarır."),

    // Segmentation & Compression
    GLOBAL_THRESHOLD("Manuel Eşikleme (T)", LabCategory.SEGMENTATION, "G&W §10.3.2", "Her pikseli canlı T eşik değeriyle karşılaştırarak ikili (binary) bölütleme üretir."),
    OTSU_THRESHOLD("Otsu Optimal Eşikleme", LabCategory.SEGMENTATION, "G&W §10.3.3", "Sınıflar arası varyansı σ²_B(k) maksimize eden optimal T* eşiğini otomatik bulur."),
    ADAPTIVE_THRESHOLD("Adaptif Yerel Eşikleme", LabCategory.SEGMENTATION, "G&W §10.3.7", "Düzensiz aydınlatmada her pikselin yerel komşuluk ortalamasına göre eşik belirler."),
    CANNY_EDGE("Canny Kenar Algılama", LabCategory.SEGMENTATION, "G&W §10.2.6", "Gauss + Gradyan + Maksimum Olmayan Bastırma + Çift Eşik (T_low, T_high) histerezis hattı."),
    DCT_COMPRESSION("8×8 Blok DCT Sıkıştırma", LabCategory.SEGMENTATION, "G&W §8.2.8", "JPEG sıkıştırmasının temeli olan 8×8 2B DCT ve katsayı nicelemesini canlı simüle eder.")
}

enum class FrequencyFilterType(val labelTr: String) {
    IDEAL("İdeal"),
    BUTTERWORTH("Butterworth"),
    GAUSSIAN("Gauss")
}

enum class RestorationFilterType(val labelTr: String) {
    NONE("Filtresiz (Gürültülü)"),
    ARITHMETIC_MEAN("Aritmetik Ortalama"),
    GEOMETRIC_MEAN("Geometrik Ortalama"),
    MEDIAN("Medyan Filtresi")
}

enum class StructuringShape(val labelTr: String, val cv2Name: String) {
    RECT("Kare", "cv2.MORPH_RECT"),
    CROSS("Artı", "cv2.MORPH_CROSS"),
    ELLIPSE("Elips", "cv2.MORPH_ELLIPSE")
}

enum class ColorChannelMode(val labelTr: String) {
    RED("Kırmızı (R)"),
    GREEN("Yeşil (G)"),
    BLUE("Mavi (B)"),
    HUE("Ton (H)"),
    SATURATION("Doygunluk (S)"),
    INTENSITY("Yoğunluk (I)")
}

enum class PseudocolorMap(val labelTr: String, val cv2Map: String) {
    TURBO_JET("Jet Spektrum", "cv2.COLORMAP_JET"),
    THERMAL("Termal (Inferno)", "cv2.COLORMAP_INFERNO"),
    VIRIDIS("Viridis", "cv2.COLORMAP_VIRIDIS")
}

enum class CompareMode {
    SPLIT,
    SIDE_BY_SIDE,
    RESULT_ONLY
}

data class SampleImageAsset(
    val id: String,
    val nameTr: String,
    val subtitleTr: String,
    @DrawableRes val resId: Int
)

object SampleImageCatalog {
    val items = listOf(
        SampleImageAsset(
            id = "architecture",
            nameTr = "Mimari Kemerler",
            subtitleTr = "Kenar & Uzamsal",
            resId = R.drawable.img_sample_architecture_1797513407049
        ),
        SampleImageAsset(
            id = "misty",
            nameTr = "Sisli Vadi",
            subtitleTr = "Histogram & Kontrast",
            resId = R.drawable.img_sample_misty_valley_1797513408025
        ),
        SampleImageAsset(
            id = "botanical",
            nameTr = "Narenciye & Renk",
            subtitleTr = "RGB / HSI Renk",
            resId = R.drawable.img_sample_botanical_1797513406385
        ),
        SampleImageAsset(
            id = "shapes",
            nameTr = "Geometrik Formlar",
            subtitleTr = "Otsu & Morfoloji",
            resId = R.drawable.img_sample_shapes_1797513410232
        )
    )
}

data class LabParameters(
    val bitDepth: Int = 3,
    val subsampleFactor: Int = 6,
    val logScale: Float = 1.0f,
    val gamma: Float = 0.55f,
    val stretchLow: Int = 40,
    val stretchHigh: Int = 210,
    val bitPlane: Int = 7,
    val kernelSize: Int = 3,          // 3, 5, 7
    val gaussianSigma: Float = 1.4f,  // 0.4..4.0
    val unsharpAmount: Float = 1.5f,  // 0.2..3.5
    val customKernel: List<Float> = listOf(
        0f, -1f, 0f,
        -1f, 5f, -1f,
        0f, -1f, 0f
    ),
    val fftFilterType: FrequencyFilterType = FrequencyFilterType.GAUSSIAN,
    val fftCutoffD0: Float = 22f,     // 4..60
    val fftButterworthOrder: Int = 2, // 1..6
    val noiseAmount: Float = 0.08f,   // Salt-pepper probability 0.01..0.30 or Gaussian sigma 5..60
    val gaussianNoiseSigma: Float = 25f,
    val restorationFilter: RestorationFilterType = RestorationFilterType.MEDIAN,
    val colorChannel: ColorChannelMode = ColorChannelMode.RED,
    val pseudocolorMap: PseudocolorMap = PseudocolorMap.THERMAL,
    val hueShiftDegrees: Float = 45f,
    val saturationGain: Float = 1.35f,
    val morphShape: StructuringShape = StructuringShape.RECT,
    val morphBinaryMode: Boolean = true,
    val morphThreshold: Int = 128,
    val globalThreshold: Int = 128,
    val adaptiveBlockSize: Int = 11,
    val adaptiveC: Int = 5,
    val cannyLow: Int = 45,
    val cannyHigh: Int = 125,
    val dctQuality: Int = 25          // 5..95
)

data class ImageStats(
    val histogram: IntArray,
    val mean: Double,
    val stdDev: Double,
    val min: Int,
    val max: Int
)

data class LabMetrics(
    val inputStats: ImageStats,
    val outputStats: ImageStats,
    val mse: Double,
    val psnrDb: Double,
    val computedInfoTr: String = "",
    val thresholdMarker: Int? = null
)

// Curriculum Models
data class FormulaCardData(
    val titleTr: String,
    val equation: String,
    val legendTr: List<String>
)

data class WorkedExampleData(
    val titleTr: String,
    val problemTr: String,
    val stepsTr: List<String>,
    val conclusionTr: String
)

data class PythonCodeExample(
    val titleTr: String,
    val descriptionTr: String,
    val code: String
)

data class ChapterSection(
    val headingTr: String,
    val bodyTr: String,
    val keyPointsTr: List<String> = emptyList(),
    val formula: FormulaCardData? = null
)

data class DipChapter(
    val id: String,
    val number: Int,
    val titleTr: String,
    val subtitleTr: String,
    val bookReference: String,
    val readingMinutes: Int,
    val recommendedOperation: LabOperation,
    val recommendedSampleId: String,
    val summaryTr: String,
    val sections: List<ChapterSection>,
    val workedExample: WorkedExampleData,
    val pythonExamples: List<PythonCodeExample>
)

// Quiz Models
data class QuizQuestion(
    val id: String,
    val chapterNumber: Int,
    val chapterTitleTr: String,
    val questionTr: String,
    val formulaHint: String? = null,
    val optionsTr: List<String>,
    val correctIndex: Int,
    val explanationTr: String,
    val bookRef: String
)
