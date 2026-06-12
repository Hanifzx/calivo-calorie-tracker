# Calivo - Calorie Tracker

## Deskripsi Aplikasi

Calivo adalah aplikasi pelacak kalori pintar (_Smart Nutrition Tracker_) yang dirancang untuk membantu pengguna memantau asupan makanan harian secara presisi. Aplikasi ini memungkinkan pengguna untuk mencari informasi nutrisi makanan secara _real-time_, mencatat makanan ke dalam jurnal harian, serta memonitor pencapaian target makronutrisi (karbohidrat, protein, dan lemak) melalui antarmuka yang modern, bersih, dan ramah pengguna.

## Fitur Utama

- **Dashboard Nutrisi Harian:** Visualisasi progres kalori dan makronutrisi menggunakan indikator melingkar (_Circular Progress_) yang interaktif.
- **Pencarian Makanan:** Terintegrasi dengan FatSecret API (melalui _proxy server_ khusus) untuk pencarian data makanan secara akurat. Termasuk fitur simulasi pemindaian barcode.
- **Jurnal Makanan:** Pencatatan konsumsi makanan berdasarkan waktu makan (Sarapan, Makan Siang, Makan Malam, dan Camilan).
- **Kalkulator Kebutuhan Kalori:** Personalisasi target kalori harian berdasarkan profil fisik (berat badan, tinggi badan, usia, jenis kelamin), tingkat aktivitas, dan tujuan (menurunkan, mempertahankan, atau menaikkan berat badan).
- **Tema Dinamis:** Mendukung _Light Mode_ dan _Dark Mode_ yang dapat diatur sesuai preferensi pengguna.

## Cara Penggunaan

### Prasyarat

- Android Studio Koala Feature Drop (atau versi terbaru).
- Android SDK dengan `minSdk 24` dan `targetSdk 34`.
- Perangkat fisik atau emulator Android (API Level 24+).

### Langkah Menjalankan Aplikasi

1. **Clone Repositori:**
   ```bash
   git clone https://github.com/Hanifzx/calivo-calorie-tracker.git
   ```
2. **Buka di Android Studio atau IDE lainnya:** Buka folder proyek yang baru saja di-_clone_ menggunakan Android Studio atau IDE lain seperti VS Code.
3. **Sinkronisasi Gradle:** Tunggu hingga proses _Gradle Sync_ selesai mengunduh semua dependensi.
4. **Jalankan Aplikasi:**
   - **Via Android Studio:** Klik tombol **Run** (segitiga hijau) di _toolbar_ atas.
   - **Via VS Code (Terminal):** Pastikan emulator sudah berjalan atau HP tersambung (pastikan debugging USB di HP diaktifkan), lalu jalankan perintah berikut:
     ```bash
     ./gradlew installDebug; adb shell am start -n com.hanif.calivo/.MainActivity
     ```

### Alur Penggunaan

1. **Pengaturan Profil:** Saat pertama kali menggunakan aplikasi, masuk ke menu **Settings** untuk memasukkan data fisik Anda agar target kalori dan makro disesuaikan secara otomatis.
2. **Menambahkan Makanan:** Tekan tombol **(+)** mengambang (FAB) untuk mulai mencari makanan.
3. **Pencarian:** Ketik nama makanan di bilah pencarian. Aplikasi akan mengambil data nutrisi dari server FatSecret. Klik pada item untuk melihat detail dan menambahkannya ke jurnal harian Anda.
4. **Pemantauan:** Pantau ringkasan konsumsi Anda pada halaman **Home**. Data akan terus diperbarui secara otomatis seiring Anda memasukkan log makanan.

## Implementasi Teknis

### Arsitektur dan Teknologi

- **Bahasa Pemrograman:** Java 17
- **UI & Layouting:** Native Android XML, menggunakan pedoman tata letak kustom yang presisi serta aset ikon vektor definisi tinggi.
- **Navigasi:** Android Jetpack Navigation Component dengan arsitektur _Single-Activity_ untuk efisiensi memori.

### Manajemen Data

- **Local Storage:** SQLite Database menggunakan `SQLiteOpenHelper` untuk menyimpan secara permanen riwayat log makanan harian pengguna. Data profil dan preferensi tema (Mode Gelap/Terang) dikelola melalui mekanisme `SharedPreferences`.

### Integrasi API

- **Networking:** Menggunakan **Retrofit2** dan **OkHttp3** untuk menangani pemanggilan REST API secara _asynchronous_.
- **FatSecret Proxy:** Karena kebijakan CORS dan otentikasi OAuth2 dari FatSecret API, pemanggilan API tidak dilakukan langsung dari klien Android, melainkan diarahkan menuju sebuah _Node.js Proxy Server_ (`https://calivo-proxy.onrender.com/`). _Proxy_ ini bertindak sebagai perantara yang aman untuk menautkan token dan mengembalikan data berformat JSON (_Food Search_ dan _Food Details_) ke dalam aplikasi klien.

### Komponen Kustom

- `CircularProgressView`: Komponen UI kustom yang dibangun secara _native_ menggunakan modul `View` dan `Canvas` pada Android. Komponen ini menggambar indikator lingkaran persentase kalori dengan animasi _sweep gradient_ secara komputasional tanpa mengandalkan pustaka eksternal.

---

_Calivo - by gweh Hanifzxz_
