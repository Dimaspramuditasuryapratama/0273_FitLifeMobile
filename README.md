4. Progress Mingguan (Weekly Progress)
Berikut adalah linimasa pengembangan proyek FitLife Mobile yang direkonstruksi secara riil berdasarkan riwayat git commit:

🗓️ ## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek FitLife Mobile yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 🗓️ Minggu 1 (27 November 2026)

- **Inisialisasi Repositori GitHub** (`5e041ed`): Pembuatan repositori GitHub `0273_FitLifeMobile` dan initial commit proyek Android Studio dengan Jetpack Compose dan Material Design 3.

### 🗓️ Minggu 2 (20 Desember 2026)

- **Konfigurasi Dependensi & Izin Jaringan** (`2199f72`): Penambahan Navigation Compose, ViewModel, Retrofit, OkHttp, DataStore, Security Crypto, serta konfigurasi izin internet di `AndroidManifest.xml`.
- **Fondasi Penyimpanan Token & Keamanan** (`5b1222a`): Pembuatan `TokenManager` menggunakan `EncryptedSharedPreferences` (Android Keystore) untuk menyimpan token JWT secara aman di perangkat.
- **Model Data & Kontrak API** (`e08cceb`, `921c820`): Pembuatan DTO request dan response (`ApiResponse`, `RegisterRequest`, `LoginRequest`, `UserDto`, `AuthData`) sesuai format baku SRS, serta pendefinisian endpoint autentikasi (`auth/register`, `auth/login`, `auth/me`) pada `ApiService`.
- **Konfigurasi HTTP Client** (`a5a7008`): Pembuatan `RetrofitClient` dengan `OkHttpClient`, interceptor otomatis header `Authorization: Bearer <token>`, logging interceptor untuk debug, dan batas waktu koneksi 15 detik.

5. Cara Menjalankan Proyek

1.Clone repositori:
git clone [https://github.com/Dimaspramuditasuryapratama/0273_FitLifeMobile.git](https://github.com/Dimaspramuditasuryapratama/0273_FitLifeMobile.git)
2.Buka folder proyek menggunakan Android Studio.
3.Tunggu Gradle Sync selesai.
4.Pastikan server Backend API berjalan di http://localhost:3000/api/v1/ (di emulator Android diakses melalui http://10.0.2.2:3000/api/v1/).
5.Jalankan aplikasi pada emulator atau perangkat Android (minimal Android 8.0 / API 26).
