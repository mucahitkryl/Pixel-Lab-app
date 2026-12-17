package com.example.data

import com.example.model.LabOperation

data class ChapterBeginnerGuide(
    val everydayAnalogyTr: String,
    val realWorldUseTr: String,
    val keyTakeawayTr: String
)

object BeginnerGuides {

    fun forChapter(chapterNumber: Int): ChapterBeginnerGuide = when (chapterNumber) {
        1 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Bir fotoğrafı dev bir kareli defter gibi düşün: Her küçük kare bir 'piksel'dir. Defterdeki kare sayısı ne kadar çoksa resim o kadar net olur (Örnekleme). Her kareyi boyamak için elinde kaç farklı gri kalem olduğu ise renk/ton derinliğidir (Kuantalama).",
            realWorldUseTr = "Telefon kameralarının megapiksel hesabı, RAW (12-14 bit) vs JPEG (8 bit) farkı ve uydu görüntülerinin dosya boyutu hesabı.",
            keyTakeawayTr = "Örnekleme = kaç tane piksel var? Kuantalama = her piksel kaç farklı parlaklık tonu alabilir?"
        )
        2 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Sınıftaki tüm öğrencilerin notları 45 ile 55 arasına sıkışmışsa kimin daha başarılı olduğunu seçmek zordur. Histogram eşitleme, bu sıkışmış parlaklık notlarını 0'dan 255'e kadar tüm cetvele yayarak gizli detayları anında görünür yapar.",
            realWorldUseTr = "Sisli güvenlik kamerası görüntülerini netleştirme, karanlık röntgen filmlerini aydınlatma ve telefon fotoğraf düzenleyicilerindeki 'Kontrast / Pozlama' ayarları.",
            keyTakeawayTr = "Nokta işlemleri her piksele tek başına bakar; komşularına hiç bakmaz. Gamma < 1 karanlıkları açar, Histogram Eşitleme kontrastı otomatik patlatır."
        )
        3 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Fotoğrafın üzerinde 3×3'lük şeffaf bir büyüteç kaydırdığını hayal et. Eğer her pikseli etrafındaki 8 komşusunun ortalamasıyla değiştirirsen görüntü yumuşar (bulanıklaşır). Komşularla arasındaki farkı büyütürsen kenarlar jilet gibi keskinleşir!",
            realWorldUseTr = "Portre modu arka plan bulanıklaştırma, eski fotoğraflardaki nokta gürültülerini temizleme (Medyan) ve otonom araçlarda yol şeritlerini bulma (Sobel).",
            keyTakeawayTr = "Çekirdek (kernel) büyüdükçe (3×3 → 7×7) daha geniş alana bakıldığı için etki güçlenir. Toplamı 1 olan çekirdekler yumuşatır, toplamı 0 olanlar kenar bulur."
        )
        4 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Bir şarkıdaki sesleri 'bas' (yavaş titreşim) ve 'tiz' (hızlı titreşim) diye ayırabildiğimiz gibi, bir fotoğrafı da Fourier ile ayırırız. Gökyüzü gibi düz renk geçişleri 'bas' (alçak frekans), keskin pencere kenarları ve ince dokular 'tiz' (yüksek frekans) bileşenlerdir.",
            realWorldUseTr = "Taranmış gazete/dergi fotoğraflarındaki periyodik nokta desenlerini silme, MR cihazlarında görüntü oluşturma ve hızlı büyük çekirdek filtreleme.",
            keyTakeawayTr = "Alçak geçiren (LPF) tizleri kesip fotoğrafı yumuşatır; yüksek geçiren (HPF) basları kesip sadece kenar ve detayları bırakır."
        )
        5 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Eski bir televizyonda karıncalanma (tuz-biber) olduğunu düşün: Rastgele pikseller bembeyaz veya simsiyah olmuş. Ortalama alırsan o siyah-beyaz noktalar gri leke olarak dağılır; ama Medyan (ortanca değer) alırsan uç değerler tamamen çöpe gider ve gerçek görüntü tertemiz kalır!",
            realWorldUseTr = "Astronomi teleskoplarından gelen gürültülü yıldız fotoğraflarını temizleme, hareket bulanıklığını (motion blur) geri alma ve uydu haberleşmesi.",
            keyTakeawayTr = "PSNR (dB) ne kadar yüksekse onarılan görüntü orijinale o kadar yakındır. Tuz-biberde Medyan, Gauss gürültüsünde Ortalama/Gauss filtresi kazanır."
        )
        6 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "RGB, bir ressamın kırmızı-yeşil-mavi fenerleri karıştırması gibidir; ama parlaklığı değiştirmek için üç feneri birden ayarlamak gerekir. HSI/HSV ise insan gözü gibi düşünür: 'Hangi renk (Ton)? Ne kadar canlı (Doygunluk)? Ne kadar aydınlık (Yoğunluk)?'",
            realWorldUseTr = "Trafik ışığı/tabela tanıma (renk tonuyla nesne takibi), termal kameralarda ısı haritaları (Sahte Renklendirme) ve profesyonel fotoğraf renk düzenleme.",
            keyTakeawayTr = "Renkli fotoğrafta renkleri bozmadan kontrast artırmak istiyorsan HSI/HSV'ye çevirip sadece parlaklık (I/V) kanalını işle."
        )
        7 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Siyah bir kağıt üstünde beyaz şekiller ve küçük toz zerrecikleri var. Elinde küçük bir kalıp (yapısal eleman) gezdiriyorsun: Aşındırma kalıbın tam sığmadığı ince kenarları ve tozları siler; Genişletme ise kalıbın değdiği her yeri beyaza boyayarak delikleri kapatır.",
            realWorldUseTr = "Belge/OCR metin temizleme (kopuk harfleri birleştirme), mikroskopta hücre sayma, fabrika bantlarında hatalı parça ve kenar tespiti.",
            keyTakeawayTr = "Açma (Aşındır + Genişlet) = dışarıdaki beyaz tozları temizler. Kapama (Genişlet + Aşındır) = nesne içindeki siyah delikleri doldurur."
        )
        8 -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Bir fotoğrafı 'nesne' ve 'arka plan' diye makasla kesip ayırmak istiyoruz. Otsu, histogramdaki iki tepenin tam ortasındaki en mantıklı kesim çizgisini otomatik bulur. Canny ise önce gürültüyü siler, sonra kenarları tek piksel inceliğinde kalem çizimi gibi çıkarır.",
            realWorldUseTr = "Plaka okuma, tümör/organ bölütleme, barkod ve QR kod okuma, belge tarayıcı uygulamalarında sayfa kenarı bulma.",
            keyTakeawayTr = "Işık her yerde eşitse Otsu harika çalışır; gölgeli/düzensiz ışık varsa Adaptif Eşikleme kullan. En temiz kenar haritası için Canny seç."
        )
        else -> ChapterBeginnerGuide(
            everydayAnalogyTr = "Gözümüz yumuşak renk değişimlerini hemen fark eder ama 8×8'lik minik bir karedeki çok ince yüksek frekanslı titreşimleri neredeyse hiç görmez. JPEG (DCT) tam bu göz yanılmasını kullanır: Görmediğimiz detayları sıfırlayıp dosya boyutunu onda birine indirir!",
            realWorldUseTr = "JPEG/WebP/HEIC fotoğraf sıkıştırma, video akışı (H.264/HEVC) ve robotik görüşte nesneleri dönse bile tanıma (Hu Momentleri).",
            keyTakeawayTr = "JPEG kalitesi (Q) düştükçe daha çok DCT katsayısı sıfırlanır; dosya küçülür ama 8×8 kare bloklanmalar görünür hâle gelir."
        )
    }

    fun labTipForOperation(op: LabOperation): String = when (op) {
        LabOperation.GRAYSCALE -> "İpucu: İnsan gözü yeşile en duyarlı olduğu için yeşil kanal %58.7 ağırlık alır; bu yüzden basit (R+G+B)/3 yerine ağırlıklı ortalama kullanılır."
        LabOperation.QUANTIZATION -> "Dene: Bit derinliğini 2 veya 3 bite düşür ve gökyüzü/gölge geçişlerinde oluşan basamaklı şeritlenmeyi (false contouring) incele."
        LabOperation.SUBSAMPLING -> "Dene: Faktörü 10× üzerine çıkar; ince mimari çizgilerin piksel bloklarına (dama tahtası) dönüştüğünü anında göreceksin."
        LabOperation.NEGATIVE -> "İpucu: Siyah (0) beyaza (255), beyaz siyaha döner. Tıbbi röntgenlerde koyu alanlardaki ince yapıları okumak için çok kullanılır."
        LabOperation.LOG_TRANSFORM -> "Dene: Karanlık bölgelerdeki gizli detayları hızla öne çıkarırken çok parlak alanları sıkıştırır."
        LabOperation.GAMMA -> "Dene: Sürgüyü sola (γ < 1) çekince karanlık detaylar açılır; sağa (γ > 1) çekince fotoğraf koyulaşıp kontrastı artar."
        LabOperation.CONTRAST_STRETCH -> "Dene: Alt sınırı yükseltip üst sınırı düşürdükçe aradaki tonlar tüm 0–255 aralığına gerilir ve sisli görüntü canlanır."
        LabOperation.HISTOGRAM_EQ -> "İpucu: Özellikle 'Sisli Vadi' fotoğrafını seçip alttaki canlı histograma bak: dar tepe nasıl tüm 0–255 eksenine yayılıyor!"
        LabOperation.BIT_PLANE -> "Dene: Bit 7 (MSB) ana görüntüyü taşırken Bit 0 (LSB) neredeyse rastgele gürültü gibi görünür!"
        LabOperation.BOX_BLUR -> "Dene: Çekirdek boyutunu 3×3 → 7×7 büyüt; daha fazla komşunun ortalaması alındıkça bulanıklık artar."
        LabOperation.GAUSSIAN_BLUR -> "Dene: σ (sigma) arttıkça merkez pikselle uzak komşular arasındaki ağırlık farkı azalır ve yumuşatma güçlenir."
        LabOperation.MEDIAN_FILTER -> "İpucu: Kutu filtresinin aksine kenarları fazla bozmadan küçük nokta gürültülerini pürüzsüzleştirir."
        LabOperation.LAPLACIAN_SHARPEN -> "İpucu: Merkez piksele +5, dört ana komşuya −1 ağırlık vererek kenarlardaki parlaklık sıçramasını güçlendirir."
        LabOperation.UNSHARP_MASK -> "Dene: k = 1.0 klasik keskinleştirmedir; k > 1.5 yaparsan Highboost etkisiyle ince dokular çok belirginleşir."
        LabOperation.SOBEL_EDGE -> "İpucu: Parlaklık değişiminin en hızlı olduğu yatay ve dikey kenarlar beyaz, düz alanlar siyah görünür."
        LabOperation.PREWITT_EDGE -> "İpucu: Sobel'e benzer ancak merkez satır/sütuna 2 yerine 1 ağırlık verir; biraz daha keskin ama gürültüye daha duyarlıdır."
        LabOperation.CUSTOM_KERNEL -> "Dene: 'Kabartma' veya 'Laplasyen' hazır şablonuna dokun, sonra orta hücreyi (+ / −) değiştirerek konvolüsyonun etkisini canlı gör!"
        LabOperation.FFT_SPECTRUM -> "Nasıl Okunur? Merkezdeki parlak nokta ortalama parlaklık (DC), merkezden yayılan çizgiler ise fotoğraftaki dikey/yatay kenar yönleridir!"
        LabOperation.FFT_LOWPASS -> "Dene: Kesim frekansı D₀'ı küçülttükçe daha çok yüksek frekans kesilir ve görüntü bulanıklaşır. 'İdeal' filtrede kenar çevresinde dalgalanma (ringing) oluştuğuna dikkat et!"
        LabOperation.FFT_HIGHPASS -> "Dene: D₀ büyüdükçe yalnızca en keskin kenarlar ve ince detaylar geçer; düz arka planlar griye söner."
        LabOperation.SALT_PEPPER_RESTORE -> "Dene: Gürültü %15 iken 'Aritmetik Ortalama' ile 'Medyan Filtresi' arasında geçiş yap ve alttaki PSNR (dB) sıçramasını gör!"
        LabOperation.GAUSSIAN_NOISE_RESTORE -> "Dene: Gauss gürültüsünde Aritmetik ve Geometrik Ortalama filtrelerinin PSNR değerini nasıl yükselttiğini kıyasla."
        LabOperation.COLOR_CHANNEL -> "Dene: 'Narenciye & Renk' fotoğrafını seçip R, G, B kanalları ile HSI'daki H (Ton), S (Doygunluk), I (Yoğunluk) farkını incele."
        LabOperation.PSEUDOCOLOR -> "İpucu: Gri parlaklık değerlerini renk haritasına çevirir; insan gözü renk farklarını gri tonlardan çok daha kolay ayırt eder."
        LabOperation.HSI_ADJUST -> "Dene: Ton kaydırma (ΔHue) renk çemberini döndürürken parlaklık dokusunu korur; doygunluğu 0 yaparsan görüntü griye döner."
        LabOperation.MORPH_ERODE -> "Dene: 'Geometrik Formlar' görüntüsünde boyutu 3×3 → 7×7 büyüt; beyaz nesnelerin kenarlarından nasıl tıraşlandığını izle."
        LabOperation.MORPH_DILATE -> "Dene: Beyaz nesnelerin genişlediğini ve düğmelerin ortasındaki küçük siyah deliklerin nasıl kapandığını gör!"
        LabOperation.MORPH_OPEN -> "İpucu: Önce aşındırır sonra genişletir: Küçük beyaz tozları yok eder ama büyük nesnelerin boyutunu korur."
        LabOperation.MORPH_CLOSE -> "İpucu: Önce genişletir sonra aşındırır: Düğmelerin içindeki küçük siyah delikleri kapatmak için idealdir!"
        LabOperation.MORPH_BOUNDARY -> "İpucu: Orijinal şekilden aşındırılmış halini çıkarır (A − (A ⊖ B)); geriye sadece temiz nesne çerçevesi kalır."
        LabOperation.GLOBAL_THRESHOLD -> "Dene: T sürgüsünü hareket ettirirken alttaki histogramdaki sarı kesikli çizginin nasıl kaydığını izle!"
        LabOperation.OTSU_THRESHOLD -> "İpucu: Hiç sürgüyle uğraşmadan iki tepeli histogramın en iyi ayrım noktası T* otomatik hesaplanır ve sarı çizgiyle gösterilir."
        LabOperation.ADAPTIVE_THRESHOLD -> "Dene: Gölge olan yerlerde global eşik bozulurken adaptif eşik her küçük pencereye kendi yerel eşiğini hesaplar."
        LabOperation.CANNY_EDGE -> "Dene: Alt ve Üst eşik (T_low, T_high) sürgüleriyle oyna; eşikler yükseldikçe zayıf gürültü çizgileri elenir, ana hatlar kalır."
        LabOperation.DCT_COMPRESSION -> "Dene: Kalite Q'yu 10'a çek; 8×8 kare bloklanmayı (JPEG artefaktı) ve sıfırlanan katsayı yüzdesini canlı gözlemle!"
    }
}
