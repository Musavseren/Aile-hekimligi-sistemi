# Aile Hekimliği Sistemi – Combined Yenilik

Java Swing eğitim simülasyonu: dijital reçete kodu, eczane kabul/teslim akışı ve kronik hasta takip görevleri.

## Çalıştırma (JDK 17+)
`javac -encoding UTF-8 -d out src/app/Main.java src/app/model/*.java src/app/ds/*.java src/app/service/*.java src/app/ui/*.java`
`java -cp out app.Main`

## Demo
1. Demo verisi yükle. 2. Reçete oluştur. 3. Eczaneye kabul et. 4. Sıradaki ilacı teslim et. 5. Kronik takip ekle ve sonraki takip görevini görüntüle.

## Veri yapıları
- CustomHashMap: hasta, eczane ve reçete kodu erişimi.
- CustomLinkedList: reçete geçmişi.
- CustomQueue: eczane bekleme sırası (FIFO).
- CustomPriorityQueue: kronik takip görevlerinin idari öncelik sırası.

Bu yazılım gerçek e-reçete/eczane entegrasyonu veya tıbbi karar sistemi değildir. Yalnızca sahte verilerle çalışan eğitim simülasyonudur. Gerçek hasta verisi kullanılmamalıdır.
