# Aile Hekimliği | Java Swing

## Başlatma

ZIP dosyasını tamamen çıkarın. Windows'ta BASLAT.cmd dosyasına çift tıklayın. Diğer sistemlerde proje dizininde `java -jar AileHekimligi.jar` komutuyla açabilirsiniz. JAR, Java 8 ve üzeriyle uyumludur. Harici kütüphane gerekmez.

Uygulama örnek verilerle açılır. Sol alttaki **Yeni oturum** ile örnekleri yeniden yükleyebilir veya boş başlayabilirsiniz. Oturum değişince ya da pencere kapanınca kayıtlar silinir. Bu eğitim simülasyonunda yalnızca kurgu veriler kullanın. Gerçek sağlık sistemi bağlantısı yoktur.

## Bir dakikalık deneme

1. **Genel bakış** ekranında 4 hasta, 3 reçete, eczanede 1 reçete ve 3 takip görürsünüz.
2. **Hastalar** ekranında 1001 numaralı hastayı seçin. **Reçete oluştur** ile örnek ilaç ve doz girin. Yeni kod REC0004 olacaktır.
3. **Reçeteler** ekranında yeni kayıt otomatik seçilir. **Seçileni eczaneye kabul et** düğmesine basın. Diğer yöntem olarak Eczane ekranında bir kayıt kodu girebilirsiniz.
4. **Eczane** ekranındaki **Sıradakini teslim et** düğmesine basın. Önce daha erken kabul edilmiş REC0002 çıkar. İkinci kez bastığınızda REC0004 çıkar. Durumları Reçeteler ekranından doğrulayın.
5. **Kronik takip** ekranında iki görevin önceliği 5'tir. Erken tarihli görevi ilk satırda görürsünüz. **İlk görevi tamamla** ilk görevi kaldırır. **Takip ekle** formunda kronik hastayı, açıklamayı, önceliği ve tarihi belirleyebilirsiniz.

## Kaynak kod

IDE içinde src klasörünü kaynak dizini olarak açın. Başlangıç sınıfı `app.Main`. JDK 17 veya üzeri önerilir. Kaynak dosyaları UTF-8 olarak okuyun.

- src/app/model temel nesneleri, src/app/ds özel veri yapılarını içerir.
- src/app/service kayıt, teslim ve takip kurallarını yönetir.
- src/app/ui/MainFrame.java ekranları ve formları servislere bağlar.
- src/app/ui/Style.java renkleri, simgeleri, tablo hücrelerini ve düğmeleri çizer.

PowerShell üzerinden kaynaktan çalıştırma ve test için JDK 17 veya üzeriyle aşağıdaki komutları proje klasöründe çalıştırın.

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter *.java
javac -encoding UTF-8 -d out $sources.FullName
javac -encoding UTF-8 -cp out -d out tests/ProjeTest.java
java -cp out ProjeTest
java -cp out app.Main
```

Uygulama, Musavseren/Aile-hekimligi-sistemi deposunun e8b5e2d sürümündeki model, özel veri yapıları ve servisleri temel alır. Dağınık kaynaklar tek src ağacında birleştirildi. Tekrarlanan başlangıç sınıfı çıkarıldı. Swing ekranları ve verileri sıradan çıkarmadan göstermek için gerekli okuma metotları eklendi.
