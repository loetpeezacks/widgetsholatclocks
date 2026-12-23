# Widget Sholat Android (v3)

Versi v3 menambahkan **deteksi lokasi GPS realtime** (nama kota, cuaca, & jadwal sholat Kemenag RI otomatis menyesuaikan saat berpindah lokasi), **izin lokasi langsung di aplikasi**, dan **ikon aplikasi masjid baru**.

## Yang Baru di v3
- **Izin Lokasi Realtime**: Saat membuka aplikasi **Widget Sholat**, sistem akan langsung meminta izin lokasi (`ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION`).
- **Nama Lokasi & Jadwal Otomatis**: Menggunakan `LocationManager` + `Geocoder` untuk membaca nama kecamatan/kabupaten saat ini, lalu otomatis mencari ID kota di API Kemenag RI (MyQuran) dan cuaca Open-Meteo sesuai koordinat GPS.
- **Ikon Aplikasi Masjid**: Menggunakan *adaptive icon* vektor masjid dengan bulan sabit dan gradasi hijau zamrud.
- **Kalender Tanpa Izin**: Widget memakai `TextClock` bawaan Android untuk tanggal/hari hari ini sehingga tidak memerlukan izin akses Google Calendar.
