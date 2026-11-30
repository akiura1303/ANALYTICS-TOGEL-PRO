# Analytics Togel Pro

Aplikasi Android offline-first bertema Black Gold Premium.

## Fitur yang tersedia
- Simpan hasil manual dengan nama pasaran, tanggal, dan angka 2D/3D/4D.
- Database SQLite lokal; data tetap ada saat offline.
- Riwayat hasil, filter pasaran, dan hapus catatan.
- Statistik jumlah data, pembagian 2D/3D/4D, frekuensi digit per posisi, dan peringkat digit.
- Simulasi kombinasi acak 2D/3D/4D (maksimum 50 kombinasi).
- Impor CSV dari penyimpanan HP dan ekspor cadangan CSV.
- Sinkronisasi feed CSV melalui URL HTTPS publik yang ditentukan pengguna.
- Duplikasi dicegah dengan kunci unik pasaran + tanggal + angka.

## Format data CSV
Header (opsional):
```csv
pasaran,tanggal,angka
Singapore,2026-11-30,0427
Hongkong,2026-11-30,831
```
Tanggal harus berformat `YYYY-MM-DD`. Angka harus 2, 3, atau 4 digit; angka nol di depan dipertahankan.
Untuk file Excel `.xlsx`, buka di Excel/Sheets lalu pilih **Simpan sebagai / Download CSV UTF-8** sebelum diimpor. Importer saat ini membaca CSV, bukan workbook XLSX langsung.

## Sumber online
Pada menu Pengaturan, masukkan URL HTTPS langsung ke file CSV yang dapat diakses tanpa login, simpan, lalu pilih **Ambil Data Sekarang**. Aplikasi tidak menganggap halaman web biasa sebagai feed CSV dan tidak mengklaim ada satu API universal untuk seluruh pasaran. Gunakan sumber yang legal dan verifikasi hasilnya.

## Build APK
1. Buka tab **Actions**.
2. Pilih workflow **Build Android APK**.
3. Jalankan **Run workflow** atau tunggu build otomatis setelah commit.
4. Setelah sukses, buka run terbaru dan unduh artifact `Analytics-Togel-Pro-debug-apk`.
5. Ekstrak ZIP dan pasang `app-debug.apk` di perangkat Android.

Build memakai JDK 17, Gradle 8.9, Android Gradle Plugin 8.6.1, compile SDK 35, minimum Android 6.0.

## Batasan analisis
Frekuensi dan simulasi hanya alat deskriptif/acak untuk eksplorasi data historis. Keluaran undian bersifat acak; pola lampau tidak menjamin atau memprediksi hasil berikutnya. Aplikasi tidak menjanjikan kemenangan.
