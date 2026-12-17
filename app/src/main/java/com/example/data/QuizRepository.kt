package com.example.data

import com.example.model.QuizQuestion

object QuizRepository {
    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1_quant",
            chapterNumber = 1,
            chapterTitleTr = "Temeller",
            questionTr = "Bir görüntüde yoğunluk seviyelerinin (bit derinliğinin) aşırı düşürülmesi sonucu yumuşak geçişli bölgelerde ortaya çıkan şeritlenme bozulmasına ne ad verilir?",
            optionsTr = listOf(
                "Örtüşme (Aliasing)",
                "Sahte Konturlanma (False Contouring)",
                "Çınlama (Ringing)",
                "Dama Tahtası Etkisi (Checkerboard)"
            ),
            correctIndex = 1,
            explanationTr = "Yetersiz kuantalama seviyesi yumuşak gri geçişlerde yapay basamaklar yani sahte konturlanma (false contouring) oluşturur. Dama tahtası etkisi ise düşük uzamsal örneklemeden kaynaklanır.",
            bookRef = "Gonzalez & Woods §2.4.3"
        ),
        QuizQuestion(
            id = "q1_dist",
            chapterNumber = 1,
            chapterTitleTr = "Temeller",
            questionTr = "p = (2, 5) ve q = (6, 2) pikselleri arasındaki Şehir Bloğu (D₄) ve Satranç Tahtası (D₈) uzaklıkları sırasıyla kaçtır?",
            formulaHint = "D₄ = |x−s| + |y−t|,   D₈ = max(|x−s|, |y−t|)",
            optionsTr = listOf(
                "D₄ = 5, D₈ = 4",
                "D₄ = 7, D₈ = 4",
                "D₄ = 7, D₈ = 3",
                "D₄ = 5, D₈ = 5"
            ),
            correctIndex = 1,
            explanationTr = "|2−6| = 4 ve |5−2| = 3 olduğundan D₄ = 4 + 3 = 7 ve D₈ = max(4, 3) = 4 bulunur. Öklid uzaklığı ise √(4² + 3²) = 5'tir.",
            bookRef = "Gonzalez & Woods §2.5.3"
        ),
        QuizQuestion(
            id = "q2_gamma",
            chapterNumber = 2,
            chapterTitleTr = "Yoğunluk & Histogram",
            questionTr = "Çok karanlık (düşük yoğunluklu) çekilmiş bir görüntünün karanlık bölgelerindeki detayları açmak için güç yasası s = c·r^γ dönüşümünde γ nasıl seçilmelidir?",
            formulaHint = "r ∈ [0, 1] normalize aralıkta r^γ davranışı",
            optionsTr = listOf(
                "γ > 1 (örneğin γ = 2.5)",
                "γ < 1 (örneğin γ = 0.45)",
                "γ = 1.0",
                "γ = 0"
            ),
            correctIndex = 1,
            explanationTr = "Normalize [0, 1] aralığında γ < 1 seçildiğinde eğri köşegenin üzerine çıkar; dar karanlık giriş aralığını daha geniş bir çıkış aralığına eşleyerek görüntüyü aydınlatır.",
            bookRef = "Gonzalez & Woods §3.2.3"
        ),
        QuizQuestion(
            id = "q2_histeq",
            chapterNumber = 2,
            chapterTitleTr = "Yoğunluk & Histogram",
            questionTr = "Histogram eşitleme (Histogram Equalization) yönteminde yoğunluk dönüşüm fonksiyonu T(r) olarak hangi matematiksel fonksiyon kullanılır?",
            optionsTr = listOf(
                "Olasılık yoğunluk fonksiyonunun (PDF) türevi",
                "Kümülatif dağılım fonksiyonu (CDF)",
                "2B Fourier genlik spektrumu",
                "Laplasyen ikinci türev operatörü"
            ),
            correctIndex = 1,
            explanationTr = "s_k = (L − 1) · Σ p_r(r_j) bağıntısı doğrudan kümülatif dağılım fonksiyonunu (CDF) kullanır ve monoton artan yapısıyla yoğunluk sırasını korur.",
            bookRef = "Gonzalez & Woods §3.3.1"
        ),
        QuizQuestion(
            id = "q2_bitplane",
            chapterNumber = 2,
            chapterTitleTr = "Yoğunluk & Histogram",
            questionTr = "8-bitlik bir gri tonlamalı görüntüde yapısal ve görsel bilginin en büyük kısmını hangi bit düzlemi taşır?",
            optionsTr = listOf(
                "Bit 0 (LSB — en anlamsız bit)",
                "Bit 3",
                "Bit 7 (MSB — en anlamlı bit)",
                "Tüm bit düzlemleri eşit görsel bilgi taşır"
            ),
            correctIndex = 2,
            explanationTr = "Bit 7 (MSB), 128 ağırlığına sahip olduğundan tek başına görüntünün ana aydınlık/karanlık yapısını taşır; Bit 0 ise yalnızca ±1 yoğunluk katkısı verir.",
            bookRef = "Gonzalez & Woods §3.2.4"
        ),
        QuizQuestion(
            id = "q3_median",
            chapterNumber = 3,
            chapterTitleTr = "Uzamsal Filtreleme",
            questionTr = "Tuz-biber (impulse) gürültüsünü kenarları en az bulanıklaştırarak temizleyen filtre hangisidir?",
            optionsTr = listOf(
                "Kutu (Box) Ortalama Filtresi",
                "Laplasyen Filtresi",
                "Medyan Filtresi",
                "Sobel Filtresi"
            ),
            correctIndex = 2,
            explanationTr = "Medyan filtresi doğrusal olmayan sıra istatistiği filtresidir; 0 veya 255 gibi uç gürültü değerlerini sıralamada kenara ittiği için kenar keskinliğini koruyarak dürtü gürültüsünü yok eder.",
            bookRef = "Gonzalez & Woods §3.5.2"
        ),
        QuizQuestion(
            id = "q3_unsharp",
            chapterNumber = 3,
            chapterTitleTr = "Uzamsal Filtreleme",
            questionTr = "Keskin Olmayan Maskeleme (Unsharp Masking) denklemi g = f + k·(f − f̄) içinde k > 1 seçildiğinde bu işlem özel olarak nasıl adlandırılır?",
            optionsTr = listOf(
                "Yüksek Yükseltmeli Filtreleme (Highboost Filtering)",
                "Morfolojik Açma",
                "Wiener Restorasyonu",
                "Kontrast Germe"
            ),
            correctIndex = 0,
            explanationTr = "k = 1 standart Unsharp Masking iken, k > 1 seçimi detay maskesinin ağırlığını artırır ve Gonzalez & Woods'ta Highboost Filtering olarak adlandırılır.",
            bookRef = "Gonzalez & Woods §3.6.3"
        ),
        QuizQuestion(
            id = "q3_laplacian",
            chapterNumber = 3,
            chapterTitleTr = "Uzamsal Filtreleme",
            questionTr = "Standart bir 3×3 Laplasyen çekirdeğinin [[0,1,0],[1,-4,1],[0,1,0]] tüm katsayılarının toplamı kaçtır ve bunun anlamı nedir?",
            optionsTr = listOf(
                "Toplam = 1; sabit bölgelerde yoğunluğu korur",
                "Toplam = 0; sabit (düz) bölgelerde sıfır yanıt üretir",
                "Toplam = 9; ortalama parlaklığı artırır",
                "Toplam = −4; görüntüyü negatife çevirir"
            ),
            correctIndex = 1,
            explanationTr = "Türev filtrelerinin katsayı toplamı 0'dır; bu sayede yoğunluğun değişmediği düz alanlarda sıfır üretir, yalnızca kenar ve nokta geçişlerinde yanıt verir.",
            bookRef = "Gonzalez & Woods §3.6.2"
        ),
        QuizQuestion(
            id = "q4_ringing",
            chapterNumber = 4,
            chapterTitleTr = "Frekans (2B FFT)",
            questionTr = "Frekans bölgesinde İdeal Alçak Geçiren Filtre (ILPF) uygulandığında uzamsal görüntüde ortaya çıkan dalgalanma (ringing) etkisinin temel nedeni nedir?",
            optionsTr = listOf(
                "D₀ kesim frekansındaki keskin basamak geçişinin uzamsal bölgede sinc salınımlarına karşılık gelmesi",
                "Görüntünün RGB yerine gri tonlamalı olması",
                "FFT'nin yalnızca kare görüntülerde çalışması",
                "Piksel değerlerinin 8-bit ile sınırlı olması"
            ),
            correctIndex = 0,
            explanationTr = "Frekans bölgesindeki dikdörtgen/silindirik keskin kesme, ters Fourier dönüşümünde salınımlı Bessel/sinc çekirdeği üretir; Gauss LPF ise uzamsal alanda da Gauss olduğundan hiç ringing yapmaz.",
            bookRef = "Gonzalez & Woods §4.8.1"
        ),
        QuizQuestion(
            id = "q4_center",
            chapterNumber = 4,
            chapterTitleTr = "Frekans (2B FFT)",
            questionTr = "2B DFT'nin DC (sıfır frekans) bileşenini frekans düzleminin (M/2, N/2) merkezine taşımak için uzamsal görüntü f(x, y) ne ile çarpılır?",
            optionsTr = listOf(
                "log(1 + x + y)",
                "(-1)^(x + y)",
                "1 / (M · N)",
                "cos(x · y)"
            ),
            correctIndex = 1,
            explanationTr = "Fourier öteleme özelliği gereği f(x, y)·(-1)^(x+y) çarpımı spektrumu F(u − M/2, v − N/2) konumuna kaydırır (NumPy'daki np.fft.fftshift ile aynı etki).",
            bookRef = "Gonzalez & Woods §4.6.3"
        ),
        QuizQuestion(
            id = "q5_psnr",
            chapterNumber = 5,
            chapterTitleTr = "Restorasyon",
            questionTr = "Onarılmış iki farklı filtrenin aynı referans görüntüye göre ölçülen PSNR değerleri 24.5 dB ve 31.8 dB ise hangisi orijinal görüntüye daha yakındır?",
            formulaHint = "PSNR = 10 · log₁₀(255² / MSE)",
            optionsTr = listOf(
                "24.5 dB daha yakındır çünkü hata azdır",
                "31.8 dB daha yakındır çünkü daha düşük MSE anlamına gelir",
                "İkisi aynı kaliteyi ifade eder",
                "PSNR yalnızca renkli görüntülerde geçerlidir"
            ),
            correctIndex = 1,
            explanationTr = "MSE paydada yer aldığından, hata (MSE) küçüldükçe PSNR büyür. Bu nedenle 31.8 dB anlamlı biçimde daha yüksek restorasyon kalitesi gösterir.",
            bookRef = "Gonzalez & Woods §5 & §8"
        ),
        QuizQuestion(
            id = "q6_hsi",
            chapterNumber = 6,
            chapterTitleTr = "Renk İşleme",
            questionTr = "Renkli bir fotoğrafın renk tonlarını (Hue) bozmadan kontrastını ve parlaklığını eşitlemek için en doğru yaklaşım hangisidir?",
            optionsTr = listOf(
                "R, G ve B kanallarına bağımsız histogram eşitleme uygulamak",
                "Görüntüyü HSI/HSV uzayına çevirip yalnızca I (veya V) yoğunluk kanalını eşitlemek",
                "Yalnızca R kanalının negatifini almak",
                "Mavi kanalı sıfırlamak"
            ),
            correctIndex = 1,
            explanationTr = "R, G, B kanallarına bağımsız histogram eşitleme uygulamak renk oranlarını değiştirir ve yapay renk kaymalarına yol açar. HSI uzayında yalnızca I kanalını işlemek renk tonunu korur.",
            bookRef = "Gonzalez & Woods §6.6.4"
        ),
        QuizQuestion(
            id = "q7_open_close",
            chapterNumber = 7,
            chapterTitleTr = "Morfoloji",
            questionTr = "İkili bir görüntüde beyaz bir nesnenin içindeki küçük siyah delikleri kapatmak ve dar yarıkları doldurmak için hangi morfolojik işlem uygulanmalıdır?",
            optionsTr = listOf(
                "Aşındırma (Erosion)",
                "Açma (Opening: önce aşındırma, sonra genişletme)",
                "Kapama (Closing: önce genişletme, sonra aşındırma)",
                "Sınır Çıkarma (Boundary Extraction)"
            ),
            correctIndex = 2,
            explanationTr = "Kapama A • B = (A ⊕ B) ⊖ B önce genişletme ile nesne içi küçük siyah boşlukları doldurur, ardından aşındırma ile dış sınırı eski boyutuna getirir.",
            bookRef = "Gonzalez & Woods §9.3"
        ),
        QuizQuestion(
            id = "q7_boundary",
            chapterNumber = 7,
            chapterTitleTr = "Morfoloji",
            questionTr = "İkili bir A kümesinin morfolojik sınırını β(A) elde etmek için kullanılan standart ifade hangisidir?",
            optionsTr = listOf(
                "β(A) = A − (A ⊖ B)",
                "β(A) = A ∪ (A ⊕ B)",
                "β(A) = (A ⊖ B) ⊖ B",
                "β(A) = A ∩ B"
            ),
            correctIndex = 0,
            explanationTr = "A'yı yapısal eleman B ile aşındırıp özgün A'dan çıkardığımızda (A − (A ⊖ B)) yalnızca nesnenin iç sınır pikselleri geriye kalır.",
            bookRef = "Gonzalez & Woods §9.5.1"
        ),
        QuizQuestion(
            id = "q8_otsu",
            chapterNumber = 8,
            chapterTitleTr = "Bölütleme",
            questionTr = "Otsu eşikleme yöntemi optimal eşik değeri T*'yi belirlerken hangi ölçütü maksimize eder?",
            optionsTr = listOf(
                "Görüntünün ortalama parlaklığını",
                "Sınıflar arası varyansı (between-class variance, σ²_B)",
                "Toplam piksel sayısını",
                "Yüksek frekanslı Fourier enerjisini"
            ),
            correctIndex = 1,
            explanationTr = "Otsu yöntemi arka plan ve ön plan sınıflarını birbirinden en iyi ayıran, yani sınıflar arası varyans σ²_B(k)'yı maksimize eden k değerini bulur.",
            bookRef = "Gonzalez & Woods §10.3.3"
        ),
        QuizQuestion(
            id = "q8_canny",
            chapterNumber = 8,
            chapterTitleTr = "Bölütleme",
            questionTr = "Canny kenar algılama algoritmasında kalın gradyan sırtlarını tek piksel inceliğine düşüren aşama hangisidir?",
            optionsTr = listOf(
                "Histogram Eşitleme",
                "Maksimum Olmayan Bastırma (Non-Maximum Suppression)",
                "Bit Düzlemi Dilimleme",
                "8×8 Blok DCT"
            ),
            correctIndex = 1,
            explanationTr = "Maksimum Olmayan Bastırma (NMS), her pikselin gradyan büyüklüğünü gradyan yönündeki iki komşusuyla karşılaştırır; yerel maksimum değilse sıfırlayarak kenarları 1 piksele inceltir.",
            bookRef = "Gonzalez & Woods §10.2.6"
        ),
        QuizQuestion(
            id = "q9_jpeg",
            chapterNumber = 9,
            chapterTitleTr = "Sıkıştırma & Öznitelik",
            questionTr = "Temel JPEG sıkıştırmasında asıl veri kaybı (lossy aşama) hangi adımda meydana gelir?",
            optionsTr = listOf(
                "8×8 bloklara ayırma adımında",
                "İleri 2B DCT dönüşümünde",
                "DCT katsayılarının niceleme (quantization) tablosuna bölünüp yuvarlanmasında",
                "Huffman entropi kodlamasında"
            ),
            correctIndex = 2,
            explanationTr = "2B DCT ve Huffman kodlama kuramsal olarak geri döndürülebilir; asıl kayıplı sıkıştırma yüksek frekanslı DCT katsayılarının niceleme matrisiyle bölünüp sıfırlanması aşamasında gerçekleşir.",
            bookRef = "Gonzalez & Woods §8.2.8"
        ),
        QuizQuestion(
            id = "q9_compactness",
            chapterNumber = 9,
            chapterTitleTr = "Sıkıştırma & Öznitelik",
            questionTr = "Bölge özniteliklerinde Kompaktlık (P² / A) ölçütü en küçük değerini (4π) hangi geometrik şekilde alır?",
            optionsTr = listOf(
                "İnce uzun dikdörtgen",
                "Daire (Disk)",
                "Eşkenar üçgen",
                "Yıldız çokgen"
            ),
            correctIndex = 1,
            explanationTr = "Verilen bir alan için en küçük çevre uzunluğuna sahip şekil dairedir: P = 2πr, A = πr² olduğundan P²/A = 4π²r² / πr² = 4π minimumunu verir.",
            bookRef = "Gonzalez & Woods §11.3.1"
        )
    )
}
