# Hyrule Companion ID

Aplikasi pendamping Android berbahasa Indonesia untuk **The Legend of Zelda: Tears of the Kingdom**. Proyek independen dan tidak berafiliasi dengan Nintendo.

## Fitur versi 0.2.0
- Navigasi Peta, Tracker, Panduan, dan Progres.
- Peta konsep interaktif dengan lapisan Langit, Permukaan, dan Kedalaman.
- Titik lokasi pilihan dengan detail lokasi dan pencarian.
- Tracker 30 target petualangan yang dapat dicentang.
- Filter kategori dan pencarian target.
- Penyimpanan progres offline otomatis menggunakan Preferences DataStore.
- Ringkasan panduan eksplorasi, Shrine, Lightroot, Korok, Bubbulfrog, armor, dan Zonai.
- Tampilan gelap yang dioptimalkan untuk ponsel.

## Batasan
Peta saat ini adalah ilustrasi skematis, bukan peta navigasi geografis akurat. Lokasi dan tracker masih merupakan subset pilihan, bukan database lengkap game atau persentase penyelesaian resmi. Tidak ada aset proprietary Nintendo.

## Build APK
Workflow GitHub Actions berada di `.github/workflows/android.yml`. Buka tab Actions dan jalankan **Build Hyrule Companion ID APK**. Unduh artifact `Hyrule-Companion-ID-debug-apk` setelah job sukses.

Persyaratan: JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3, compile SDK 35, minimum Android 8.0 (API 26). APK debug bukan rilis Play Store.