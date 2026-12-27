# Widget Sholat Android 

 **deteksi lokasi GPS realtime** (nama kota, cuaca, & jadwal sholat Kemenag RI otomatis menyesuaikan saat berpindah lokasi), **izin lokasi langsung di aplikasi**, dan **ikon aplikasi masjid baru**.

## Keterangan Aplikasi
- **Nama Lokasi & Jadwal Otomatis**: Menggunakan `LocationManager` + `Geocoder` untuk membaca nama kecamatan/kabupaten saat ini, lalu otomatis mencari ID kota di API Kemenag RI (MyQuran) dan cuaca Open-Meteo sesuai koordinat GPS.
