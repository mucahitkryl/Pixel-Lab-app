package com.example.data

import com.example.model.ChapterSection
import com.example.model.DipChapter
import com.example.model.FormulaCardData
import com.example.model.LabOperation
import com.example.model.PythonCodeExample
import com.example.model.WorkedExampleData

internal val curriculumChaptersFirstHalf: List<DipChapter> = listOf(
    DipChapter(
        id = "ch1_fundamentals",
        number = 1,
        titleTr = "Dijital Görüntü Temelleri",
        subtitleTr = "Örnekleme, Kuantalama, Çözünürlük ve Piksel Komşulukları",
        bookReference = "Gonzalez & Woods Böl. 2 · Intro to DIP Böl. 1–2",
        readingMinutes = 9,
        recommendedOperation = LabOperation.QUANTIZATION,
        recommendedSampleId = "architecture",
        summaryTr = "Sürekli bir sahnenin f(x,y) matrisine nasıl dönüştürüldüğünü, örnekleme ve kuantalama etkilerini, komşuluk ve uzaklık metriklerini öğrenin.",
        sections = listOf(
            ChapterSection(
                headingTr = "1.1 Görüntü Oluşumu ve Sayısallaştırma",
                bodyTr = "Bir görüntü, iki boyutlu sürekli bir yoğunluk fonksiyonu f(x, y) olarak modellenir. Fiziksel olarak bu değer, sahneyi aydınlatan ışık kaynağı i(x, y) ile yüzeyin yansıtıcılık bileşeni r(x, y)'nin çarpımıdır. Dijital bilgisayarda işlenebilmesi için hem koordinatların (örnekleme / sampling) hem de genlik değerlerinin (kuantalama / quantization) ayrıklaştırılması gerekir.",
                keyPointsTr = listOf(
                    "Örnekleme (Sampling): M × N ızgarasında uzamsal koordinatların ayrıklaştırılmasıdır. Düşük örnekleme dama tahtası (checkerboard) ve örtüşme (aliasing) bozulmasına yol açar.",
                    "Kuantalama (Quantization): Yoğunluk değerlerinin L = 2^k ayrık seviyeye indirgenmesidir. k azaldıkça yumuşak geçişlerde sahte konturlanma (false contouring) oluşur.",
                    "Bir görüntüyü saklamak için gereken bit sayısı b = M × N × k formülüyle hesaplanır."
                ),
                formula = FormulaCardData(
                    titleTr = "Görüntü Oluşumu ve Depolama",
                    equation = "f(x, y) = i(x, y) · r(x, y)    |    L = 2^k,   b = M · N · k",
                    legendTr = listOf(
                        "i(x, y): Aydınlatma bileşeni (0 < i < ∞)",
                        "r(x, y): Yansıtıcılık katsayısı (0 ≤ r ≤ 1)",
                        "M × N: Satır ve sütun piksel sayısı; k: piksel başına bit derinliği"
                    )
                )
            ),
            ChapterSection(
                headingTr = "1.2 Pikseller Arası Komşuluk ve Uzaklık Metrikleri",
                bodyTr = "Bağlı bileşen analizi, kenar izleme ve morfoloji gibi algoritmalar piksel komşuluk tanımlarına dayanır. (x, y) konumundaki p pikselinin 4 yatay/dikey komşusu N_4(p), 4 çapraz komşusu N_D(p) ve birleşimleri 8-komşuluk N_8(p) kümesini oluşturur.",
                keyPointsTr = listOf(
                    "Öklid Uzaklığı (D_e): Gerçek geometrik mesafedir; sabit D_e uzaklığındaki noktalar daire oluşturur.",
                    "Şehir Bloğu Uzaklığı (D_4 / Manhattan): Yalnızca yatay ve dikey adımlarla ulaşım; eş uzaklık konturu eşkenar dörtgendir.",
                    "Satranç Tahtası Uzaklığı (D_8 / Chebyshev): Çapraz adımlar da 1 birim sayılır; eş uzaklık konturu karedir."
                ),
                formula = FormulaCardData(
                    titleTr = "Temel Uzaklık Ölçütleri",
                    equation = "D_e(p,q) = √((x-s)² + (y-t)²)\nD_4(p,q) = |x-s| + |y-t|\nD_8(p,q) = max(|x-s|, |y-t|)",
                    legendTr = listOf(
                        "p = (x, y) ve q = (s, t): İki pikselin matris koordinatları",
                        "D_4 yalnızca N_4 komşulukta, D_8 ise N_8 komşulukta birim adıma karşılık gelir"
                    )
                )
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Çözünürlük ve Kuantalama Bit Hesabı",
            problemTr = "512 × 512 boyutunda, 8-bitlik gri tonlamalı bir görüntü 3-bit (8 seviye) kuantalamaya indirgenirse depolama ne kadar azalır ve 183 yoğunluk değeri hangi çıktıya eşlenir?",
            stepsTr = listOf(
                "1. Orijinal boyut: 512 × 512 × 8 bit = 2.097.152 bit (256 KB).",
                "2. 3-bit boyut: 512 × 512 × 3 bit = 786.432 bit (96 KB) → %62,5 bellek tasarrufu.",
                "3. 3-bit kuantalama adımı: 256 / 8 = 32. Seviye indeksi q = ⌊183 / 32⌋ = 5.",
                "4. Ekrana geri ölçekleme: 5 × (255 / 7) ≈ 182."
            ),
            conclusionTr = "Bit derinliğini 8'den 3'e düşürmek belleği dramatik azaltır; ancak gökyüzü gibi yumuşak gradyanlı bölgelerde belirgin şeritlenmeye (false contouring) sebep olur."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Örnekleme ve Bit Derinliği Kuantalama (OpenCV)",
                descriptionTr = "Görüntüyü gri tona çevirir, k-bit kuantalar ve uzamsal çözünürlük düşürmenin etkisini karşılaştırır.",
                code = """
import cv2
import numpy as np

# 1. Gri tonlamalı görüntü yükleme (8-bit, L = 256)
gray = cv2.imread("mimari.jpg", cv2.IMREAD_GRAYSCALE)
h, w = gray.shape

# 2. Kuantalama: 8-bit -> 3-bit (L = 8 seviye)
bits = 3
levels = 2 ** bits
quantized = np.floor(gray / (256 / levels)) * (255 / (levels - 1))
quantized = quantized.astype(np.uint8)

# 3. Uzamsal Alt Örnekleme (8x düşürme ve en yakın komşu ile büyütme)
factor = 8
down = cv2.resize(gray, (w // factor, h // factor), interpolation=cv2.INTER_NEAREST)
subsampled = cv2.resize(down, (w, h), interpolation=cv2.INTER_NEAREST)

print(f"Orijinal boyut: {w}x{h}, Bellek: {gray.nbytes} bayt")
cv2.imwrite("kuantalanmis_3bit.png", quantized)
cv2.imwrite("alt_orneklenmis.png", subsampled)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch2_intensity_histogram",
        number = 2,
        titleTr = "Yoğunluk Dönüşümleri ve Histogram İşleme",
        subtitleTr = "Negatif, Log, Gamma (Güç Yasası), Kontrast Germe ve Histogram Eşitleme",
        bookReference = "Gonzalez & Woods Böl. 3.1–3.3 · Intro to DIP Böl. 4",
        readingMinutes = 12,
        recommendedOperation = LabOperation.HISTOGRAM_EQ,
        recommendedSampleId = "misty",
        summaryTr = "Nokta tabanlı s = T(r) dönüşümleriyle düşük kontrastlı veya karanlık görüntüleri iyileştirin; kümülatif dağılım fonksiyonuyla histogram eşitlemenin matematiğini kavrayın.",
        sections = listOf(
            ChapterSection(
                headingTr = "2.1 Temel Yoğunluk Dönüşüm Fonksiyonları",
                bodyTr = "Nokta işlemleri her (x, y) pikselini yalnızca kendi yoğunluğu r'ye bağlı olarak s = T(r) şeklinde dönüştürür. Üç ana eğri ailesi vardır: doğrusal (negatif ve kontrast germe), logaritmik ve güç yasası (gamma). Tıbbi röntgenlerde karanlık doku içindeki beyaz yapıları görmek için negatif, Fourier spektrumu gibi geniş dinamik aralıkları sıkıştırmak için logaritmik dönüşüm kullanılır.",
                keyPointsTr = listOf(
                    "Görüntü Negatifi: s = L − 1 − r. Koyu ağırlıklı tıbbi/astronomi görüntülerinde etkilidir.",
                    "Logaritmik Dönüşüm: s = c · log(1 + r). Düşük yoğunluk aralığını genişletir, yüksek değerleri sıkıştırır.",
                    "Güç Yasası (Gamma): s = c · r^γ. γ < 1 karanlık görüntüleri aydınlatır; γ > 1 soluk/parlak görüntüleri koyulaştırıp kontrastı artırır."
                ),
                formula = FormulaCardData(
                    titleTr = "Nokta Dönüşüm Denklemleri",
                    equation = "Negatif:  s = (L - 1) - r\nLog:      s = c · log(1 + r)\nGamma:    s = c · r^γ",
                    legendTr = listOf(
                        "r ∈ [0, L-1]: Giriş piksel yoğunluğu (8-bit için L = 256)",
                        "s: Çıkış piksel yoğunluğu; c: ölçekleme sabiti",
                        "γ (gamma): Üs parametresi (monitör kalibrasyonu ve kontrast düzeltme)"
                    )
                )
            ),
            ChapterSection(
                headingTr = "2.2 Histogram Eşitleme (Histogram Equalization)",
                bodyTr = "Bir görüntünün normalize edilmiş histogramı p_r(r_k) = n_k / MN, k yoğunluk seviyesinin görülme olasılığını verir. Histogram eşitleme, çıkış yoğunluklarının [0, L-1] aralığına olabildiğince düzgün (üniform) yayılmasını sağlamak için olasılık yoğunluk fonksiyonunun kümülatif toplamını (CDF) dönüşüm fonksiyonu olarak kullanır.",
                keyPointsTr = listOf(
                    "Tamamen otomatiktir; kullanıcıdan parametre gerektirmez ve monoton artan (sıra koruyan) bir dönüşümdür.",
                    "Sisli veya düşük kontrastlı görüntülerde dar bir banda sıkışmış pikselleri tüm gri skalaya açar.",
                    "Ayrık görüntülerde histogram tam düz olmasa da dinamik aralık ve global kontrast belirgin biçimde yükselir."
                ),
                formula = FormulaCardData(
                    titleTr = "Ayrık Histogram Eşitleme (G&W Denk. 3-15)",
                    equation = "s_k = T(r_k) = (L - 1) · Σ_{j=0}^{k} p_r(r_j) = ((L - 1) / MN) · Σ_{j=0}^{k} n_j",
                    legendTr = listOf(
                        "n_j: Yoğunluğu r_j olan piksel sayısı; MN: toplam piksel sayısı",
                        "p_r(r_j) = n_j / MN: r_j seviyesinin normalize olasılığı",
                        "s_k: En yakın tam sayıya yuvarlanan yeni yoğunluk seviyesi"
                    )
                )
            ),
            ChapterSection(
                headingTr = "2.3 Bit Düzlemi Dilimleme (Bit-Plane Slicing)",
                bodyTr = "8-bitlik her piksel 8 ikili bitten (b_7...b_0) oluşur. En anlamlı 4 bit (b_7, b_6, b_5, b_4) görüntünün görsel yapısının neredeyse tamamını taşırken, en anlamsız bitler (b_0, b_1) ince gürültü benzeri detaylar içerir ve görüntü sıkıştırma ile dijital filigran (watermarking) uygulamalarında kullanılır."
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "3-Bit (L = 8) Görüntüde Histogram Eşitleme (G&W Tablo 3.1)",
            problemTr = "64 × 64 (MN = 4096) boyutlu 3-bitlik bir görüntüde yoğunluk sayıları n₀=790, n₁=1023, n₂=850, n₃=656, n₄=329, n₅=245, n₆=122, n₇=81 olsun. s₀, s₁ ve s₂ eşlenmiş değerlerini bulun.",
            stepsTr = listOf(
                "1. Olasılıklar: p(0)=790/4096=0.19, p(1)=0.25, p(2)=0.21.",
                "2. Kümülatif toplamlar: CDF(0)=0.19, CDF(1)=0.44, CDF(2)=0.65.",
                "3. (L−1)=7 ile çarpım: s₀ = 7×0.19 = 1.33 → 1; s₁ = 7×0.44 = 3.08 → 3; s₂ = 7×0.65 = 4.55 → 5."
            ),
            conclusionTr = "Dar alt aralıktaki 0, 1, 2 seviyeleri 1, 3, 5 seviyelerine yayılarak kontrast belirgin biçimde genişler. Matris Atölyesi sekmesinde bu tabloyu kendi piksellerinizle canlı hesaplayabilirsiniz!"
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Gamma Düzeltme ve Histogram Eşitleme (OpenCV)",
                descriptionTr = "Hem global histogram eşitleme (cv2.equalizeHist) hem CLAHE (yerel uyarlamalı eşitleme) hem de LUT tabanlı Gamma dönüşümünü gösterir.",
                code = """
import cv2
import numpy as np

gray = cv2.imread("sisli_vadi.jpg", cv2.IMREAD_GRAYSCALE)

# 1. Global Histogram Eşitleme (Gonzalez & Woods §3.3.1)
eq_global = cv2.equalizeHist(gray)

# 2. CLAHE (Kontrast Sınırlı Adaptif Histogram Eşitleme)
clahe = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8))
eq_clahe = clahe.apply(gray)

# 3. Güç Yasası (Gamma) Dönüşümü (gamma = 0.55)
gamma = 0.55
lut = np.array([((i / 255.0) ** gamma) * 255 for i in range(256)], dtype=np.uint8)
gamma_img = cv2.LUT(gray, lut)

# 4. Histogram hesaplama (256 aralık)
hist_in = cv2.calcHist([gray], [0], None, [256], [0, 256])
hist_out = cv2.calcHist([eq_global], [0], None, [256], [0, 256])

cv2.imwrite("hist_esitleme.png", eq_global)
cv2.imwrite("clahe.png", eq_clahe)
cv2.imwrite("gamma_055.png", gamma_img)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch3_spatial_filtering",
        number = 3,
        titleTr = "Uzamsal Filtreleme (Spatial Filtering)",
        subtitleTr = "Konvolüsyon, Yumuşatma, Medyan, Laplasyen, Unsharp Masking ve Sobel",
        bookReference = "Gonzalez & Woods Böl. 3.4–3.7 · Intro to DIP Böl. 5",
        readingMinutes = 14,
        recommendedOperation = LabOperation.GAUSSIAN_BLUR,
        recommendedSampleId = "architecture",
        summaryTr = "Komşuluk tabanlı doğrusal (konvolüsyon) ve doğrusal olmayan (medyan) filtrelerle gürültü giderme, keskinleştirme ve gradyan kenar çıkarımını kavrayın.",
        sections = listOf(
            ChapterSection(
                headingTr = "3.1 Korelasyon ve 2B Konvolüsyon Mekaniği",
                bodyTr = "Doğrusal uzamsal filtreleme, m × n boyutlu bir çekirdek (kernel / mask) matrisini görüntü üzerinde kaydırıp komşu piksellerle çarpım-toplam (multiply-accumulate) alarak yeni merkez pikseli üretir. Korelasyonda çekirdek doğrudan uygulanırken, konvolüsyonda çekirdek 180° döndürülür. Simetrik filtrelerde (kutu, Gauss, Laplasyen) iki işlem özdeştir.",
                formula = FormulaCardData(
                    titleTr = "2B Ayrık Konvolüsyon (G&W Denk. 3-34)",
                    equation = "(w ★ f)(x, y) = Σ_{s=-a}^{a} Σ_{t=-b}^{b} w(s, t) · f(x - s, y - t)",
                    legendTr = listOf(
                        "w(s, t): m × n boyutlu filtre çekirdeği (a = (m-1)/2, b = (n-1)/2)",
                        "f(x, y): Giriş görüntüsü; kenarlarda sıfır doldurma veya ayna yansıtma uygulanır",
                        "Yumuşatma filtrelerinde parlaklığı korumak için Σ w(s, t) = 1 seçilir"
                    )
                )
            ),
            ChapterSection(
                headingTr = "3.2 Yumuşatma: Kutu, Gauss ve Medyan Filtreleri",
                bodyTr = "Alçak geçiren uzamsal filtreler keskin geçişleri yumuşatarak rastgele gürültüyü azaltır. Kutu (Box) filtresi tüm komşulara eşit 1/(k²) ağırlık verirken, Gauss filtresi merkez pikseli en yüksek ağırlıkla değerlendirerek çınlama (ringing) olmadan doğal yumuşatma sağlar. Medyan filtresi ise doğrusal olmayan bir sıra istatistiği filtresidir: penceredeki pikselleri sıralayıp ortanca değeri seçtiği için tuz-biber gürültüsünü kenarları bulanıklaştırmadan siler."
            ),
            ChapterSection(
                headingTr = "3.3 Keskinleştirme: Laplasyen, Unsharp Masking ve Gradyan",
                bodyTr = "Keskinleştirme türev operatörlerine dayanır. İkinci türev olan Laplasyen ∇²f izotropiktir (dönmeden bağımsızdır) ve ince detayları vurgular. Birinci türev gradyan operatörleri (Sobel, Prewitt) ise kenar yönünü ve büyüklüğünü tespit eder; Sobel merkez satır/sütuna 2 katsayısı vererek aynı anda hafif yumuşatma sağlar.",
                formula = FormulaCardData(
                    titleTr = "Laplasyen, Unsharp Masking ve Sobel",
                    equation = "∇²f = f(x+1,y)+f(x-1,y)+f(x,y+1)+f(x,y-1) − 4f(x,y)\ng_unsharp = f + k · (f − f̄)\nM(x,y) = √(G_x² + G_y²)",
                    legendTr = listOf(
                        "f̄: Gauss ile bulanıklaştırılmış görüntü; k=1 Unsharp Masking, k>1 Highboost",
                        "G_x, G_y: Yatay ve dikey Sobel/Prewitt türev yanıtları"
                    )
                )
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "3×3 Laplasyen Keskinleştirme Hesabı",
            problemTr = "Merkezi 100, dört ana komşusu (üst, alt, sol, sağ) 80 olan bir piksele 4-komşuluklu Laplasyen keskinleştirme çekirdeği [[0,-1,0],[-1,5,-1],[0,-1,0]] uygulanırsa yeni merkez değeri ne olur?",
            stepsTr = listOf(
                "1. Laplasyen yanıtı ∇²f = (80 + 80 + 80 + 80) − 4×100 = 320 − 400 = −80.",
                "2. Keskinleştirilmiş değer: g = f − ∇²f = 100 − (−80) = 180.",
                "3. Doğrudan çekirdek çarpımı: 5×100 + 4×(−1×80) = 500 − 320 = 180."
            ),
            conclusionTr = "Çevresinden daha parlak olan merkez piksel 100'den 180'e çıkarılarak yerel kenar kontrastı belirginleştirilir."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Gauss, Medyan, Laplasyen ve Sobel Filtreleme (OpenCV)",
                descriptionTr = "Uzamsal yumuşatma ve türev tabanlı keskinleştirme/kenar filtrelerinin eksiksiz Python+OpenCV uygulaması.",
                code = """
import cv2
import numpy as np

img = cv2.imread("mimari.jpg")
gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)

# 1. Gauss Yumuşatma (5x5 çekirdek, sigma=1.4)
gauss = cv2.GaussianBlur(img, (5, 5), sigmaX=1.4)

# 2. Medyan Filtresi (Tuz-Biber gürültüsü için ideal)
median = cv2.medianBlur(gray, 5)

# 3. Laplasyen Keskinleştirme (g = f - laplacian)
lap_kernel = np.array([[ 0, -1,  0],
                       [-1,  5, -1],
                       [ 0, -1,  0]], dtype=np.float32)
sharpened = cv2.filter2D(img, -1, lap_kernel)

# 4. Sobel Gradyan Büyüklüğü
gx = cv2.Sobel(gray, cv2.CV_64F, 1, 0, ksize=3)
gy = cv2.Sobel(gray, cv2.CV_64F, 0, 1, ksize=3)
sobel_mag = np.uint8(np.clip(cv2.magnitude(gx, gy), 0, 255))

cv2.imwrite("gauss_5x5.png", gauss)
cv2.imwrite("keskin_laplasyen.png", sharpened)
cv2.imwrite("sobel_kenar.png", sobel_mag)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch4_frequency_domain",
        number = 4,
        titleTr = "Frekans Bölgesinde Filtreleme (2B DFT / FFT)",
        subtitleTr = "2B Fourier Dönüşümü, Spektrum Merkezleme, İdeal/Butterworth/Gauss LPF & HPF",
        bookReference = "Gonzalez & Woods Böl. 4 · Intro to DIP Böl. 7",
        readingMinutes = 13,
        recommendedOperation = LabOperation.FFT_LOWPASS,
        recommendedSampleId = "architecture",
        summaryTr = "Uzamsal konvolüsyonun frekans bölgesinde noktasal çarpıma dönüşmesini, 2B FFT genlik spektrumunu ve D₀ kesim frekanslı filtreleri keşfedin.",
        sections = listOf(
            ChapterSection(
                headingTr = "4.1 2B Ayrık Fourier Dönüşümü ve Konvolüsyon Teoremi",
                bodyTr = "Fourier dönüşümü, bir görüntüyü farklı uzamsal frekans ve yönelimlerdeki sinüs/kosinüs bileşenlerinin toplamı olarak ifade eder. Alçak frekanslar (spektrumun merkezi) genel parlaklık ve yumuşak bölgeleri; yüksek frekanslar (kenarlara doğru) ise keskin kenarları, ince dokuları ve gürültüyü temsil eder. Konvolüsyon teoremine göre uzamsal konvolüsyon, frekans bölgesinde doğrudan çarpımdır: G(u, v) = H(u, v) · F(u, v).",
                formula = FormulaCardData(
                    titleTr = "2B DFT ve Frekans Filtreleme (G&W Denk. 4-67)",
                    equation = "F(u,v) = Σ_{x=0}^{M-1} Σ_{y=0}^{N-1} f(x,y) · e^(-j2π(ux/M + vy/N))\nG(u,v) = H(u,v) · F(u,v)",
                    legendTr = listOf(
                        "F(u,v): Karmaşık Fourier spektrumu; |F(u,v)| genlik, φ(u,v) faz açısıdır",
                        "Merkezleme: f(x,y)·(-1)^(x+y) çarpımı DC bileşeni (M/2, N/2) merkezine taşır",
                        "Görselleştirme için log(1 + |F(u,v)|) dinamik aralık sıkıştırması uygulanır"
                    )
                )
            ),
            ChapterSection(
                headingTr = "4.2 Alçak Geçiren (LPF) ve Yüksek Geçiren (HPF) Transfer Fonksiyonları",
                bodyTr = "İdeal Alçak Geçiren Filtre (ILPF) D₀ yarıçapında keskin bir kesme yapar; bu keskinlik uzamsal bölgede sinc fonksiyonuna karşılık geldiğinden istenmeyen dalgalanma (ringing) halkaları üretir. Butterworth (BLPF) n derecesiyle keskinlik ve yumuşaklık arasında denge kurarken, Gauss Alçak Geçiren Filtre (GLPF) hiçbir ringing artefaktı oluşturmaz. Yüksek geçiren filtreler ise doğrudan H_HP(u,v) = 1 − H_LP(u,v) bağıntısıyla elde edilir.",
                formula = FormulaCardData(
                    titleTr = "Frekans Filtresi Transfer Fonksiyonları",
                    equation = "İdeal LPF:       H(u,v) = 1 (D ≤ D₀),  0 (D > D₀)\nButterworth LPF: H(u,v) = 1 / [1 + (D / D₀)^(2n)]\nGauss LPF:       H(u,v) = exp(−D² / (2·D₀²))",
                    legendTr = listOf(
                        "D(u,v) = √((u - M/2)² + (v - N/2)²): Spektrum merkezinden uzaklık",
                        "D₀: Kesim frekansı; n: Butterworth filtre derecesi"
                    )
                )
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Butterworth LPF Transfer Değeri Hesabı",
            problemTr = "128 × 128 merkezlenmiş spektrumda kesim frekansı D₀ = 20 ve derece n = 2 olan bir Butterworth LPF için (u, v) = (84, 64) noktasındaki zayıflatma katsayısı H(u,v) nedir?",
            stepsTr = listOf(
                "1. Spektrum merkezi (64, 64). Uzaklık D = √((84−64)² + (64−64)²) = 20.",
                "2. D = D₀ noktasında (D / D₀)^(2n) = 1⁴ = 1.",
                "3. H(84, 64) = 1 / (1 + 1) = 0.50 (genlik %50'ye iner)."
            ),
            conclusionTr = "Butterworth filtrelerin tanımı gereği D = D₀ çemberi üzerindeki tüm frekanslar dereceden bağımsız olarak tam 0.5 katsayısıyla zayıflatılır."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "2B FFT Spektrumu ve Gauss Alçak/Yüksek Geçiren Filtre",
                descriptionTr = "NumPy FFT ile görüntünün genlik spektrumunu çıkarır ve D₀ kesim frekanslı Gauss LPF/HPF uygular.",
                code = """
import cv2
import numpy as np

gray = cv2.imread("mimari.jpg", cv2.IMREAD_GRAYSCALE)
rows, cols = gray.shape
crow, ccol = rows // 2, cols // 2

# 1. 2B FFT ve merkezleme (DC bileşen ortaya alınır)
F = np.fft.fft2(gray)
F_shift = np.fft.fftshift(F)
magnitude_spectrum = 20 * np.log1p(np.abs(F_shift))

# 2. Gauss Alçak Geçiren Filtre (D0 = 25)
u, v = np.ogrid[:rows, :cols]
D = np.sqrt((u - crow) ** 2 + (v - ccol) ** 2)
D0 = 25.0
H_lpf = np.exp(-(D ** 2) / (2 * (D0 ** 2)))
H_hpf = 1.0 - H_lpf

# 3. Frekans çarpımı ve Ters 2B FFT
img_lpf = np.real(np.fft.ifft2(np.fft.ifftshift(F_shift * H_lpf)))
img_hpf = np.real(np.fft.ifft2(np.fft.ifftshift(F_shift * H_hpf)))

cv2.imwrite("fft_spektrum.png", cv2.normalize(magnitude_spectrum, None, 0, 255, cv2.NORM_MINMAX).astype(np.uint8))
cv2.imwrite("fft_gauss_lpf.png", np.uint8(np.clip(img_lpf, 0, 255)))
cv2.imwrite("fft_gauss_hpf.png", np.uint8(np.clip(img_hpf + 128, 0, 255)))
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch5_restoration",
        number = 5,
        titleTr = "Görüntü Restorasyonu ve Gürültü Modelleri",
        subtitleTr = "Gauss & Tuz-Biber Gürültüsü, Ortalama/Medyan Onarımı, MSE, PSNR ve Wiener",
        bookReference = "Gonzalez & Woods Böl. 5 · Intro to DIP Böl. 8",
        readingMinutes = 11,
        recommendedOperation = LabOperation.SALT_PEPPER_RESTORE,
        recommendedSampleId = "architecture",
        summaryTr = "Görüntü iyileştirmeden farklı olarak nesnel matematiksel bozulma modellerine dayalı gürültü giderme ve sinyal-gürültü (PSNR) ölçümünü öğrenin.",
        sections = listOf(
            ChapterSection(
                headingTr = "5.1 Bozulma Modeli ve Gürültü Olasılık Yoğunlukları",
                bodyTr = "Restorasyon, bozulmuş g(x,y) gözleminden özgün f(x,y) görüntüsünü kestirmeyi amaçlar. Doğrusal, konumdan bağımsız bozulma modeli g(x,y) = h(x,y) * f(x,y) + η(x,y) şeklindedir. En yaygın iki gürültü türü sensör ısınmasından kaynaklanan toplamsal Gauss gürültüsü ile iletim/anahtarlama hatalarından doğan Tuz-Biber (Impulse) gürültüsüdür.",
                keyPointsTr = listOf(
                    "Gauss Gürültüsü: Aritmetik ve Geometrik ortalama filtreleriyle etkili biçimde bastırılır; ancak kenarlar hafifçe yumuşar.",
                    "Tuz-Biber (Impulse) Gürültüsü: 0 ve 255 uç değerleri içerir. Ortalama filtreleri bu uçları etrafa yayarken, Medyan filtresi çok yüksek PSNR kazancı sağlar.",
                    "Wiener Filtresi: Hem bulanıklık transfer fonksiyonu H(u,v)'yi hem de gürültü-sinyal güç oranı K'yı hesaba katarak minimum ortalama karesel hata (MMSE) kestirimi verir."
                ),
                formula = FormulaCardData(
                    titleTr = "Bozulma, PSNR ve Wiener Filtresi",
                    equation = "g(x,y) = h(x,y) ★ f(x,y) + η(x,y)\nPSNR = 10 · log₁₀(255² / MSE)  [dB]\nF̂(u,v) = [ H*(u,v) / (|H(u,v)|² + K) ] · G(u,v)",
                    legendTr = listOf(
                        "MSE = (1/MN) Σ (f - f̂)²: Ortalama karesel hata",
                        "PSNR yükseldikçe (> 30 dB) onarılan görüntü orijinale daha yakındır",
                        "K = S_η(u,v) / S_f(u,v): Gürültü/sinyal güç spektrumu oranı"
                    )
                )
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Tuz-Biber Gürültüsünde Ortalama vs. Medyan Karşılaştırması",
            problemTr = "3×3 komşuluk pikselleri [118, 120, 121, 119, 255, 122, 120, 119, 121] olsun (merkezde 255 'tuz' gürültüsü var). Aritmetik ortalama ve medyan filtrelerinin üreteceği sonuçları karşılaştırın.",
            stepsTr = listOf(
                "1. Aritmetik Ortalama: (118+120+121+119+255+122+120+119+121) / 9 = 1215 / 9 = 135 (gürültü hâlâ +15 sapma bırakır).",
                "2. Medyan için sıralama: [118, 119, 119, 120, 120, 121, 121, 122, 255].",
                "3. 5. eleman (ortanca) = 120 → gerçek yerel değere tam isabet!"
            ),
            conclusionTr = "Medyan filtresi aşırı uç (outlier) değerleri tamamen dışladığı için dürtü gürültüsünde doğrusal ortalama filtrelerine göre çok daha yüksek PSNR sağlar."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Tuz-Biber Gürültüsü Ekleme, Medyan Onarım ve PSNR",
                descriptionTr = "Görüntüye %10 tuz-biber gürültüsü ekleyip Ortalama ve Medyan filtrelerinin PSNR performanslarını kıyaslar.",
                code = """
import cv2
import numpy as np

gray = cv2.imread("mimari.jpg", cv2.IMREAD_GRAYSCALE)

# %10 Tuz-Biber (Impulse) gürültüsü üretimi
noisy = gray.copy()
rnd = np.random.rand(*gray.shape)
noisy[rnd < 0.05] = 0      # Biber (Pepper)
noisy[(rnd >= 0.05) & (rnd < 0.10)] = 255  # Tuz (Salt)

# Restorasyon karşılaştırması
mean_restored = cv2.blur(noisy, (3, 3))
median_restored = cv2.medianBlur(noisy, 3)

print(f"Gürültülü PSNR : {cv2.PSNR(gray, noisy):.2f} dB")
print(f"Ortalama PSNR  : {cv2.PSNR(gray, mean_restored):.2f} dB")
print(f"Medyan PSNR    : {cv2.PSNR(gray, median_restored):.2f} dB")
                """.trimIndent()
            )
        )
    )
)
