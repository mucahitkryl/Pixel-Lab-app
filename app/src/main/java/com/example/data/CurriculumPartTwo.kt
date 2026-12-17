package com.example.data

import com.example.model.ChapterSection
import com.example.model.DipChapter
import com.example.model.FormulaCardData
import com.example.model.LabOperation
import com.example.model.PythonCodeExample
import com.example.model.WorkedExampleData

internal val curriculumChaptersSecondHalf: List<DipChapter> = listOf(
    DipChapter(
        id = "ch6_color",
        number = 6,
        titleTr = "Renkli Görüntü İşleme",
        subtitleTr = "RGB, CMY/CMYK, HSI/HSV Renk Modelleri ve Sahte Renklendirme",
        bookReference = "Gonzalez & Woods Böl. 6 · Intro to DIP Böl. 12",
        readingMinutes = 10,
        recommendedOperation = LabOperation.COLOR_CHANNEL,
        recommendedSampleId = "botanical",
        summaryTr = "Donanım odaklı RGB küpü ile insan algısına uygun HSI (Ton, Doygunluk, Yoğunluk) ayrışımını ve yoğunluktan renge haritalamayı (Pseudocolor) öğrenin.",
        sections = listOf(
            ChapterSection(
                headingTr = "6.1 RGB'den HSI Renk Uzayına Geçiş",
                bodyTr = "RGB renk modeli kameralar ve ekranlar için doğal olsa da parlaklık ile kromatik bilgi her üç kanalda iç içedir. Örneğin RGB kanallarının her birine ayrı ayrı histogram eşitleme uygulamak renk dengesini bozar. HSI (Hue, Saturation, Intensity) modeli ise yoğunluğu (I) renk tonundan (H) ve doygunluktan (S) ayırarak yalnızca I kanalında kontrast artırmaya olanak tanır.",
                keyPointsTr = listOf(
                    "RGB (Toplamsal): Işık yayan ekranlar (monitör, kamera). CMY (Çıkarımsal): C = 1−R, M = 1−G, Y = 1−B (baskı cihazları).",
                    "H (Hue / Ton): Baskın dalga boyunu 0°–360° açısı olarak temsil eder.",
                    "S (Saturation / Doygunluk): Saf rengin beyaz ışıkla ne kadar seyreltildiğini ölçer.",
                    "I (Intensity / Yoğunluk): Akromatik parlaklık bileşenidir: (R + G + B) / 3."
                ),
                formula = FormulaCardData(
                    titleTr = "RGB → HSI Dönüşüm Denklemleri (G&W §6.2.3)",
                    equation = "I = (R + G + B) / 3\nS = 1 − [3 / (R + G + B)] · min(R, G, B)\nθ = arccos( ½[(R-G)+(R-B)] / √((R-G)²+(R-B)(G-B)) )",
                    legendTr = listOf(
                        "R, G, B ∈ [0, 1] normalize kanal değerleridir",
                        "B ≤ G ise H = θ; aksi hâlde H = 360° − θ olarak hesaplanır"
                    )
                )
            ),
            ChapterSection(
                headingTr = "6.2 Sahte Renklendirme (Pseudocolor Processing)",
                bodyTr = "İnsan gözü yalnızca birkaç düzine gri tonunu ayırt edebilirken binlerce renk tonunu kolayca fark eder. Termal kameralar, uydu haritaları ve tıbbi taramalarda tek kanallı gri yoğunluklar renk arama tablolarıyla (LUT — Jet, Inferno, Viridis) renklendirilerek gizli yapılar görsel olarak öne çıkarılır."
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Bir Pikselin RGB → HSI Dönüşümü",
            problemTr = "Normalize edilmiş RGB = (1.0, 0.5, 0.5) açık kırmızı pikselinin Yoğunluk (I) ve Doygunluk (S) değerlerini hesaplayın.",
            stepsTr = listOf(
                "1. Yoğunluk: I = (1.0 + 0.5 + 0.5) / 3 = 2.0 / 3 ≈ 0.667.",
                "2. Minimum kanal: min(1.0, 0.5, 0.5) = 0.5.",
                "3. Doygunluk: S = 1 − (3 / 2.0) × 0.5 = 1 − 0.75 = 0.25 (düşük doygunluk, pastel pembe-kırmızı).",
                "4. R−G = 0.5, R−B = 0.5 olduğundan cos(θ) = 1 → H = 0° (saf kırmızı tonu)."
            ),
            conclusionTr = "HSI gösterimi, rengin hâlâ kırmızı tonunda (0°) olduğunu ancak beyaz katkısı nedeniyle doygunluğunun %25'e düştüğünü doğrudan açıklar."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "HSV Parlaklık Eşitleme ve Sahte Renklendirme (OpenCV)",
                descriptionTr = "Renk tonunu bozmadan yalnızca parlaklık (V) kanalını eşitler ve gri görüntüye termal renk haritası uygular.",
                code = """
import cv2

bgr = cv2.imread("narenciye.jpg")

# 1. Renkleri bozmadan kontrast artırma (yalnızca V/I kanalını eşitle)
hsv = cv2.cvtColor(bgr, cv2.COLOR_BGR2HSV)
h, s, v = cv2.split(hsv)
v_eq = cv2.equalizeHist(v)
enhanced = cv2.cvtColor(cv2.merge([h, s, v_eq]), cv2.COLOR_HSV2BGR)

# 2. Sahte Renklendirme (Pseudocolor LUT)
gray = cv2.cvtColor(bgr, cv2.COLOR_BGR2GRAY)
thermal = cv2.applyColorMap(gray, cv2.COLORMAP_INFERNO)

cv2.imwrite("renk_koruyan_kontrast.png", enhanced)
cv2.imwrite("termal_sahte_renk.png", thermal)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch7_morphology",
        number = 7,
        titleTr = "Morfolojik Görüntü İşleme",
        subtitleTr = "Yapısal Eleman, Aşındırma, Genişletme, Açma, Kapama ve Sınır Çıkarma",
        bookReference = "Gonzalez & Woods Böl. 9 · Intro to DIP Böl. 10",
        readingMinutes = 12,
        recommendedOperation = LabOperation.MORPH_OPEN,
        recommendedSampleId = "shapes",
        summaryTr = "Küme kuramına dayalı morfolojik operatörlerle nesne şekillerini analiz edin, delikleri kapatın, gürültü parçacıklarını silin ve temiz sınır konturları çıkarın.",
        sections = listOf(
            ChapterSection(
                headingTr = "7.1 Aşındırma (Erosion) ve Genişletme (Dilation)",
                bodyTr = "Matematiksel morfoloji, bir görüntüyü (A kümesi) seçilen küçük bir şekil olan Yapısal Eleman (Structuring Element, B) ile tarayarak geometrik yapıları çıkarır. Aşındırma, B'nin tamamının A içinde kaldığı merkez konumlarını koruyarak nesneleri inceltir; Genişletme ise B'nin yansımasının A ile kesiştiği tüm konumları dahil ederek nesneleri büyütür ve küçük kopuklukları birleştirir.",
                formula = FormulaCardData(
                    titleTr = "Temel Morfolojik Operatörler (G&W §9.2–9.5)",
                    equation = "Aşındırma:  A ⊖ B = { z | (B)_z ⊆ A }\nGenişletme: A ⊕ B = { z | (B̂)_z ∩ A ≠ ∅ }\nAçma:       A ∘ B = (A ⊖ B) ⊕ B\nKapama:     A • B = (A ⊕ B) ⊖ B\nSınır:      β(A)  = A − (A ⊖ B)",
                    legendTr = listOf(
                        "A: İkili görüntüdeki ön plan pikselleri kümesi; B: Yapısal eleman (Kare, Artı, Disk)",
                        "Açma (Opening): Dışarıdaki küçük beyaz gürültüleri ve ince köprüleri temizler",
                        "Kapama (Closing): Nesne içindeki küçük siyah delikleri ve dar yarıkları kapatır"
                    )
                )
            ),
            ChapterSection(
                headingTr = "7.2 Bileşik İşlemler: Sınır Çıkarma, Gradyan ve Top-Hat",
                bodyTr = "Aşındırma ve genişletmenin birleşimleri güçlü şekil analiz araçları oluşturur. Sınır çıkarma β(A) = A − (A ⊖ B) ikili nesnenin 1 piksel (veya B kalınlığında) iç konturunu verir. Gri seviye morfolojide Morfolojik Gradyan (A ⊕ B) − (A ⊖ B) parlaklık geçişlerini vurgularken, Top-Hat dönüşümü A − (A ∘ B) düzensiz aydınlatmalı arka plandaki küçük parlak nesneleri ayırır."
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Açma (Opening) ile Beyaz Gürültü Temizliği",
            problemTr = "İkili bir görüntüde 10×10'luk ana nesne yanında 1×1'lik izole beyaz gürültü pikselleri bulunuyor. 3×3 kare yapısal elemanla A ∘ B uygulandığında ne gerçekleşir?",
            stepsTr = listOf(
                "1. Aşındırma (A ⊖ B): 3×3 kare, 1×1 gürültü pikseline sığmadığı için gürültü tamamen yok olur; 10×10 nesne ise her kenardan 1 piksel incelerek 8×8'e düşer.",
                "2. Genişletme ((A ⊖ B) ⊕ B): Yok olan gürültü geri dönemez; 8×8'e inen ana nesne her kenardan 1 piksel büyüyerek özgün 10×10 boyutuna kavuşur."
            ),
            conclusionTr = "Açma işlemi ana nesnenin alanını korurken yapısal elemandan küçük tüm dış gürültü adacıklarını temizler."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Aşındırma, Genişletme, Açma, Kapama ve Sınır Çıkarma",
                descriptionTr = "Otsu ile ikili hale getirilmiş görüntüde tüm temel morfolojik işlemleri OpenCV ile uygular.",
                code = """
import cv2

gray = cv2.imread("geometrik_formlar.jpg", cv2.IMREAD_GRAYSCALE)
_, binary = cv2.threshold(gray, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU)

# 5x5 elips (disk) yapısal eleman
kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (5, 5))

eroded = cv2.erode(binary, kernel, iterations=1)
dilated = cv2.dilate(binary, kernel, iterations=1)
opened = cv2.morphologyEx(binary, cv2.MORPH_OPEN, kernel)
closed = cv2.morphologyEx(binary, cv2.MORPH_CLOSE, kernel)

# Sınır çıkarma: β(A) = A - (A ⊖ B)
boundary = cv2.subtract(binary, eroded)

cv2.imwrite("morfoloji_acma.png", opened)
cv2.imwrite("morfoloji_sinir.png", boundary)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch8_segmentation",
        number = 8,
        titleTr = "Görüntü Bölütleme (Segmentation)",
        subtitleTr = "Canny Kenar Algılama, Global & Otsu Optimal Eşikleme, Adaptif Eşikleme",
        bookReference = "Gonzalez & Woods Böl. 10 · Intro to DIP Böl. 9",
        readingMinutes = 14,
        recommendedOperation = LabOperation.CANNY_EDGE,
        recommendedSampleId = "shapes",
        summaryTr = "Görüntüyü anlamlı nesnelere ve kenarlara ayırmak için Canny çok aşamalı hattını, Otsu'nun varyans maksimizasyonunu ve adaptif yerel eşiklemeyi uygulayın.",
        sections = listOf(
            ChapterSection(
                headingTr = "8.1 Canny Kenar Algılama Algoritması",
                bodyTr = "John Canny tarafından üç optimallik ölçütüne (düşük hata oranı, doğru konumlandırma ve tek yanıt) göre geliştirilen Canny algoritması dört ardışık aşamadan oluşur: (1) Gauss yumuşatma ile gürültüyü azaltma, (2) Sobel ile gradyan büyüklüğü ve yön açısı hesabı, (3) Maksimum Olmayan Bastırma (NMS) ile kenarları 1 piksele inceltme ve (4) Çift Eşik (T_low, T_high) + Histerezis ile zayıf kenarları yalnızca güçlü kenarlara bağlıysa koruma.",
                keyPointsTr = listOf(
                    "Gonzalez & Woods, yüksek/düşük eşik oranının genellikle 2:1 ile 3:1 arasında (ör. T_high = 150, T_low = 50) seçilmesini önerir.",
                    "Gauss σ değerini artırmak gürültülü kenarları eler ancak ince detayları da yumuşatır."
                )
            ),
            ChapterSection(
                headingTr = "8.2 Otsu Optimal Eşikleme ve Adaptif Eşikleme",
                bodyTr = "İki tepeli (bimodal) histogramlarda Otsu yöntemi, her olası k eşik değeri için ön plan ve arka plan sınıfları arasındaki varyansı (σ²_B) hesaplayarak bu varyansı maksimize eden optimal T* değerini otomatik seçer. Ancak sahnede gölge veya düzensiz aydınlatma varsa tek bir global T başarısız olur; bu durumda her pikselin kendi komşuluk ortalamasından türetilen Adaptif Eşikleme kullanılır.",
                formula = FormulaCardData(
                    titleTr = "Otsu Sınıflar Arası Varyans (G&W Denk. 10-57)",
                    equation = "σ²_B(k) = P₁(k)·P₂(k)·[m₁(k) − m₂(k)]²\nT* = argmax_{0 ≤ k ≤ 255} σ²_B(k)",
                    legendTr = listOf(
                        "P₁(k), P₂(k): k eşiğinin altındaki ve üstündeki sınıfların olasılık ağırlıkları",
                        "m₁(k), m₂(k): İki sınıfın ortalama yoğunluk değerleri",
                        "Adaptif Eşik: T(x,y) = μ_yerel(x,y) − C"
                    )
                )
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Canny Çift Eşik Histerezis Kararı",
            problemTr = "T_low = 50 ve T_high = 150 seçilsin. NMS sonrasında birbirine 8-komşu üç pikselin gradyan büyüklükleri sırasıyla A=180, B=95, C=40 olsun; izole bir D pikselinin gradyanı ise 110 olsun. Hangileri nihai kenar haritasında kalır?",
            stepsTr = listOf(
                "1. A = 180 ≥ 150 → Güçlü kenar (kesin kabul).",
                "2. B = 95, [50, 150) aralığında zayıf kenar; ancak güçlü A pikseline 8-komşu olduğu için histerezis ile kabul edilir.",
                "3. C = 40 < 50 → T_low altında olduğundan elenir.",
                "4. D = 110 zayıf kenar, ancak hiçbir güçlü kenara bağlı olmadığı için gürültü kabul edilip elenir."
            ),
            conclusionTr = "Çift eşik histerezisi, tek eşikte yaşanan 'kenar kopması' ile 'gürültü artışı' ikilemini zarifçe çözer."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "Otsu, Adaptif Eşikleme ve Canny Kenar Algılama",
                descriptionTr = "Üç temel bölütleme tekniğini aynı görüntü üzerinde uygulayan OpenCV kodu.",
                code = """
import cv2

gray = cv2.imread("geometrik_formlar.jpg", cv2.IMREAD_GRAYSCALE)

# 1. Otsu Optimal Eşikleme
otsu_T, otsu_mask = cv2.threshold(
    gray, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU
)
print(f"Bulunan Otsu Optimal Eşik T*: {otsu_T}")

# 2. Adaptif Yerel Eşikleme (düzensiz aydınlatma için)
adaptive = cv2.adaptiveThreshold(
    gray, 255, cv2.ADAPTIVE_THRESH_GAUSSIAN_C,
    cv2.THRESH_BINARY, blockSize=15, C=4
)

# 3. Canny Kenar Algılama (Gauss + NMS + Çift Eşik Histerezis)
smooth = cv2.GaussianBlur(gray, (5, 5), sigmaX=1.2)
canny = cv2.Canny(smooth, threshold1=50, threshold2=150)

cv2.imwrite("otsu.png", otsu_mask)
cv2.imwrite("adaptif.png", adaptive)
cv2.imwrite("canny.png", canny)
                """.trimIndent()
            )
        )
    ),

    DipChapter(
        id = "ch9_compression_features",
        number = 9,
        titleTr = "Görüntü Sıkıştırma ve Öznitelik Çıkarımı",
        subtitleTr = "Fazlalık Türleri, Huffman, 8×8 DCT (JPEG) ve Şekil Betimleyicileri",
        bookReference = "Gonzalez & Woods Böl. 8 & 11 · Intro to DIP Böl. 13",
        readingMinutes = 11,
        recommendedOperation = LabOperation.DCT_COMPRESSION,
        recommendedSampleId = "architecture",
        summaryTr = "Kayıpsız Huffman kodlamasını, JPEG standardının kalbi olan 8×8 Blok 2B DCT nicelemesini ve kontur/bölge özniteliklerini (kompaktlık, Hu momentleri) öğrenin.",
        sections = listOf(
            ChapterSection(
                headingTr = "9.1 Fazlalık Türleri ve 8×8 Blok 2B DCT (JPEG)",
                bodyTr = "Görüntü sıkıştırma üç temel fazlalığı ortadan kaldırır: kodlama fazlalığı (sık görülen sembollere kısa bit kodu — Huffman), uzamsal fazlalık (komşu pikseller arası yüksek korelasyon) ve psikogörsel fazlalık (insan gözünün duyarsız olduğu yüksek frekans detayları). JPEG, görüntüyü 8×8 bloklara böler, 2B Ayrık Kosinüs Dönüşümü (DCT) uygular ve yüksek frekans katsayılarını niceler (sıfırlar).",
                formula = FormulaCardData(
                    titleTr = "Entropi, Sıkıştırma Oranı ve 2B DCT",
                    equation = "H = −Σ p(r_k)·log₂ p(r_k)  [bit/piksel]\nC_R = b / b'\nC(u,v) = ¼ α(u)α(v) ΣΣ f(x,y) cos((2x+1)uπ/16) cos((2y+1)vπ/16)",
                    legendTr = listOf(
                        "H: Shannon entropisi (kayıpsız kodlama için kuramsal alt sınır)",
                        "C_R: Sıkıştırma oranı (b: özgün bit sayısı, b': sıkıştırılmış bit sayısı)",
                        "α(0) = 1/√2, u > 0 için α(u) = 1"
                    )
                )
            ),
            ChapterSection(
                headingTr = "9.2 Bölge ve Sınır Betimleyicileri",
                bodyTr = "Bölütlenmiş bir nesneyi tanımak için ham pikseller yerine dönme, ölçekleme ve ötelemeden bağımsız öznitelikler çıkarılır. Sınır için Freeman Zincir Kodları ve Fourier betimleyicileri; bölge için ise Alan (A), Çevre (P), Kompaktlık (P² / A — dairede minimum 4π'dir) ve 7 adet Hu Değişmez Momenti kullanılır."
            )
        ),
        workedExample = WorkedExampleData(
            titleTr = "Shannon Entropisi ve Huffman Kodlama Verimliliği",
            problemTr = "Bir görüntüde yalnızca 4 yoğunluk seviyesi p = [0.50, 0.25, 0.125, 0.125] olasılıklarıyla geçiyorsa Shannon entropisi H kaç bit/pikseldir?",
            stepsTr = listOf(
                "1. H = −(0.5·log₂(0.5) + 0.25·log₂(0.25) + 0.125·log₂(0.125) + 0.125·log₂(0.125)).",
                "2. H = −(0.5×(−1) + 0.25×(−2) + 0.125×(−3) + 0.125×(−3)) = 0.5 + 0.5 + 0.375 + 0.375 = 1.75 bit/piksel.",
                "3. Huffman kodları [0, 10, 110, 111] ile ortalama kod uzunluğu L_ort = 0.5(1)+0.25(2)+0.25(3) = 1.75 bit/piksel (tam optimal!)."
            ),
            conclusionTr = "Sabit 2 bit yerine Huffman kodlaması kullanarak veri kaybı olmadan %12,5 sıkıştırma elde edilir."
        ),
        pythonExamples = listOf(
            PythonCodeExample(
                titleTr = "8×8 DCT Sıkıştırma ve Kontur/Hu Moment Öznitelikleri",
                descriptionTr = "OpenCV ile 8×8 DCT dönüşümü, JPEG kalite karşılaştırması ve şekil öznitelik çıkarımı.",
                code = """
import cv2
import numpy as np

gray = cv2.imread("geometrik_formlar.jpg", cv2.IMREAD_GRAYSCALE)

# 1. JPEG kalite düzeyinin PSNR üzerindeki etkisi
for q in [90, 40, 10]:
    _, enc = cv2.imencode(".jpg", gray, [int(cv2.IMWRITE_JPEG_QUALITY), q])
    dec = cv2.imdecode(enc, cv2.IMREAD_GRAYSCALE)
    print(f"Kalite Q={q:2d} | Boyut: {len(enc):6d} B | PSNR: {cv2.PSNR(gray, dec):.2f} dB")

# 2. Kontur ve Hu Değişmez Momentleri (Öznitelik Çıkarımı)
_, binary = cv2.threshold(gray, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU)
contours, _ = cv2.findContours(binary, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
if contours:
    largest = max(contours, key=cv2.contourArea)
    area = cv2.contourArea(largest)
    perimeter = cv2.arcLength(largest, True)
    compactness = (perimeter ** 2) / max(area, 1.0)
    hu_moments = cv2.HuMoments(cv2.moments(largest)).flatten()
    print(f"Alan={area:.0f}, Çevre={perimeter:.1f}, Kompaktlık={compactness:.2f}")
    print("Hu[0..2]:", np.round(hu_moments[:3], 6))
                """.trimIndent()
            )
        )
    )
)
