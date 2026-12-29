# 🕌 Widget Sholat Clocks

**A beautiful, minimalist, and customizable Android prayer time widget.**

Widget Sholat adalah aplikasi widget Android yang dirancang untuk membantu pengguna memantau jadwal sholat, waktu, tanggal, dan kondisi cuaca secara praktis langsung dari layar utama smartphone.

Mengusung desain modern dengan konsep *Liquid Glass*, aplikasi ini menghadirkan tampilan yang minimalis, elegan, dan dapat disesuaikan dengan preferensi pengguna.

Tidak perlu membuka aplikasi berulang kali. Informasi penting tersedia langsung di home screen!

---

## ✨ Features

### 🕒 Real-Time Digital Clock
- Jam digital dengan format `HH:MM:SS`.
- Menampilkan hari, tanggal, bulan, dan tahun.
- Tampilan jam yang diperbarui secara otomatis.

### 🕌 Prayer Times
- Jadwal sholat Subuh, Dzuhur, Ashar, Maghrib, dan Isya.
- Jadwal Imsak sebagai fitur tambahan.
- Perhitungan waktu Tahajud secara otomatis berdasarkan awal sepertiga malam terakhir.
- Penyesuaian jadwal berdasarkan lokasi pengguna.
- Mengambil data jadwal melalui API MyQuran yang menyediakan data jadwal sholat Kemenag RI.

### 🌤️ Real-Time Weather
- Menampilkan informasi cuaca berdasarkan koordinat lokasi.
- Informasi temperatur dalam satuan Celsius.
- Simbol dan deskripsi kondisi cuaca.
- Menggunakan Open-Meteo API.

### 📍 Automatic Location Detection
- Mendeteksi lokasi menggunakan GPS.
- Menyesuaikan jadwal sholat dan informasi cuaca berdasarkan lokasi.
- Mendukung pembaruan lokasi secara manual.

### 🎨 Customizable Themes

Tersedia tiga pilihan tema untuk menyesuaikan tampilan widget dengan wallpaper dan launcher smartphone.

| Theme | Description |
|---|---|
| Liquid Glass Light | Tampilan kaca transparan dengan nuansa terang. |
| Liquid Glass Dark | Tampilan kaca gelap dengan nuansa elegan. |
| Clear | Tampilan transparan tanpa latar belakang. |

### 🔔 Prayer Time Notifications
- Pengingat otomatis ketika memasuki waktu sholat.
- Mendukung notifikasi Imsak dan Tahajud.
- Pengaturan pengingat mengikuti pilihan jadwal tambahan.
- Penjadwalan ulang pengingat setelah smartphone dihidupkan kembali.

### ⚙️ Customization
- Aktifkan atau nonaktifkan jadwal Imsak.
- Aktifkan atau nonaktifkan jadwal Tahajud.
- Pilih tema sesuai selera.
- Perbarui lokasi dan jadwal kapan saja.

---

## 🛠️ Built With

Aplikasi ini dikembangkan menggunakan teknologi berikut:

| Technology | Description |
|---|---|
| Kotlin | Bahasa pemrograman utama. |
| Android SDK | Framework pengembangan aplikasi Android. |
| XML | Pembuatan layout dan tampilan widget. |
| Gradle | Build system aplikasi. |
| GitHub Actions | Otomatisasi proses build APK. |
| MyQuran API | Penyedia data jadwal sholat. |
| Open-Meteo API | Penyedia informasi cuaca. |

---

## 📱 Requirements

- Android 8.0 (Oreo) atau lebih baru.
- Koneksi internet untuk mengambil data jadwal sholat dan cuaca.
- Izin lokasi untuk mendeteksi lokasi secara otomatis.
- Izin notifikasi untuk menerima pengingat waktu sholat.

---

## 📥 Installation

1. Download file APK dari bagian **Releases** repository ini.
2. Buka file APK pada smartphone Android.
3. Izinkan instalasi aplikasi jika diminta.
4. Selesaikan proses instalasi.
5. Buka aplikasi Widget Sholat.
6. Berikan izin lokasi dan notifikasi yang diperlukan.
7. Tambahkan widget ke home screen melalui menu widget pada launcher.
8. Sesuaikan tema dan jadwal tambahan sesuai preferensi.

**Note:** Pastikan smartphone terhubung ke internet agar data jadwal sholat dan cuaca dapat diperbarui.

---

## 🏗️ Build From Source

Jika ingin membangun aplikasi secara mandiri, ikuti langkah berikut:

**1. Clone Repository**

```bash
git clone https://github.com/USERNAME/REPOSITORY.git
```

**2. Masuk ke Direktori Proyek**

```bash
cd REPOSITORY
```

**3. Build APK**

Pastikan JDK 17 dan Gradle 8.2 tersedia.

```bash
gradle assembleDebug
```

**4. Locate APK**

File APK hasil build dapat ditemukan di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### GitHub Actions

Repository ini juga menyediakan workflow GitHub Actions untuk membangun APK secara otomatis.

Workflow akan berjalan ketika:
- Ada push ke branch `main`.
- Workflow dijalankan secara manual melalui menu Actions.

Hasil build dapat diunduh melalui bagian **Artifacts** pada workflow yang berhasil dijalankan.

---

## 📡 Data Sources

Aplikasi ini menggunakan layanan API eksternal:

- **Prayer Schedule:** [MyQuran API](https://api.myquran.com/)
- **Weather Information:** [Open-Meteo](https://open-meteo.com/)

Informasi jadwal sholat dan cuaca membutuhkan koneksi internet untuk proses pembaruan.

---

## 🔐 Permissions

Aplikasi membutuhkan beberapa izin Android untuk menjalankan fungsinya:

- `INTERNET` – Mengakses layanan API.
- `ACCESS_FINE_LOCATION` – Mengakses lokasi secara presisi.
- `ACCESS_COARSE_LOCATION` – Mengakses perkiraan lokasi.
- `POST_NOTIFICATIONS` – Menampilkan pengingat waktu sholat.
- `SCHEDULE_EXACT_ALARM` – Mendukung penjadwalan pengingat.
- `RECEIVE_BOOT_COMPLETED` – Menjadwalkan ulang pengingat setelah perangkat dinyalakan.

---

## 🚀 Project Status

**Current Version:** 1.4  
**Version Code:** 5  
**Minimum Android:** 8.0 (API 26)  
**Target Android:** 14 (API 34)

---

## 📄 License

Lisensi proyek belum ditentukan.

Jika ingin mengizinkan orang lain menggunakan, memodifikasi, dan mendistribusikan kode sumber, pertimbangkan untuk menambahkan lisensi seperti MIT License setelah menentukan ketentuan distribusinya.

---

## ❤️ Credits

Dikembangkan dengan tujuan menghadirkan widget jadwal sholat yang sederhana, informatif, dan nyaman digunakan setiap hari.

Terima kasih kepada penyedia layanan API dan seluruh pihak yang mendukung pengembangan proyek ini.

**Made with ❤️ for Android users.**
