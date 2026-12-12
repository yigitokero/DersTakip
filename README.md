# DersTakip

Her gün yalnızca iki kısa soruyla sana uygun tek bir çalışma görevi öneren Android uygulaması.

Boş zamanını ve enerjini seçersin; DersTakip yaklaşan ödev ve sınavlarını değerlendirip bugün için en uygun görevi gösterir. Görev ekleyip düzenleyebilir, tamamladıklarını ve haftalık ilerlemeni takip edebilirsin.

## Özellikler

- Günlük boş zaman ve enerji seçimiyle tek görev önerisi
- Son tarih, önem, zorluk ve süreye göre kural tabanlı öneri motoru
- Reddedilen görevi aynı gün yeniden önermeme
- Görev ekleme, düzenleme, silme ve tamamlama
- Ders bazında filtreleme; son tarih veya öneme göre sıralama
- Günlük özet, yarın için kısa bakış, haftalık istatistikler ve ders ilerlemeleri
- İsteğe bağlı günlük bildirim ve hatırlatma saati
- JSON ile yerel yedekleme ve geri yükleme
- Açık/koyu tema; varsayılan olarak sistem temasını takip eder

## Teknolojiler

- Kotlin
- Jetpack Compose ve Material 3
- Room
- MVVM
- DataStore Preferences
- WorkManager
- Kotlinx Serialization
- Gradle Kotlin DSL

## Derleme

Gereksinimler: JDK 17 ve Android SDK 35.

```bash
./gradlew assembleDebug -Pandroid.aapt2FromMavenOverride=/tmp/aapt2-emu-dir/aapt2
```

APK çıktısı: `app/build/outputs/apk/debug/app-debug.apk`

## İndir ve Kur

APK'yı GitHub Releases sayfasından indirin:

[En son sürümü indir](https://github.com/yigitokero/DersTakip/releases)

1. Releases sayfasında en son sürümün altındaki **DersTakip.apk** dosyasını indirin.
2. Dosyayı Android cihazınızda açın.
3. "Bilinmeyen kaynaklardan yükleme" izni istenirse izin verin ve kurulumu tamamlayın.

## GitHub

[https://github.com/yigitokero/DersTakip](https://github.com/yigitokero/DersTakip)
