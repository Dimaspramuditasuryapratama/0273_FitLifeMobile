# FitLife Mobile — Aplikasi Kalkulator IMT & Pelacak Target Kalori Harian

Aplikasi mobile Android native berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** dengan arsitektur **MVVM** yang terhubung ke Backend REST API FitLife.

- **Nama:** Dimas Pramudita Surya Pratama
- **NIM:** 20240140273
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (Semester 5)
- **Repositori Backend API:** `https://github.com/Dimaspramuditasuryapratama/0273_API_FitLife.git`
- **Repositori Mobile:** `https://github.com/Dimaspramuditasuryapratama/0273_FitLifeMobile.git`

---

## 1. Deskripsi Proyek

FitLife membantu pengguna dewasa (18+) mengetahui status berat badan melalui perhitungan **Indeks Massa Tubuh (IMT)**, mengestimasi kebutuhan kalori harian (**BMR/TDEE** dengan rumus Mifflin-St Jeor), mencatat asupan kalori makanan harian secara manual, serta memantau grafik perkembangan berat badan.

---

## 2. Teknologi yang Digunakan

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Arsitektur:** MVVM (Model-View-ViewModel)
- **Networking:** Retrofit, OkHttp, Gson, Logging Interceptor
- **Penyimpanan Lokal:** Android Keystore (`EncryptedSharedPreferences` untuk token JWT) & DataStore
- **Konkurensi:** Kotlin Coroutines & Flow
- **Minimum SDK:** API 26 (Android 8.0 Oreo)

---

## 3. Struktur Folder (`app/src/main/java/com/example/fitlifemobile`)
```text
com.example.fitlifemobile/
├── data/
│   ├── local/        # TokenManager (penyimpanan JWT terenkripsi)
│   ├── model/        # DTO Request & Response (ApiResponse, AuthModels)
│   └── remote/       # ApiService & RetrofitClient (interceptor Bearer token)
├── domain/           # Logika perhitungan & validasi
└── ui/               # Layar Jetpack Compose & ViewModel
```

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek FitLife Mobile yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 🗓️ Minggu 1 (27 November 2026)

- **Inisialisasi Repositori GitHub** (`5e041ed`): Pembuatan repositori GitHub `0273_FitLifeMobile` dan initial commit proyek Android Studio dengan Jetpack Compose dan Material Design 3.

### 🗓️ Minggu 2 (20 Desember 2026)

- **Konfigurasi Dependensi & Izin Jaringan** (`2199f72`): Penambahan Navigation Compose, ViewModel, Retrofit, OkHttp, DataStore, Security Crypto, serta konfigurasi izin internet di `AndroidManifest.xml`.
- **Fondasi Penyimpanan Token & Keamanan** (`5b1222a`): Pembuatan `TokenManager` menggunakan `EncryptedSharedPreferences` (Android Keystore) untuk menyimpan token JWT secara aman di perangkat.
- **Model Data & Kontrak API** (`e08cceb`, `921c820`): Pembuatan DTO request dan response (`ApiResponse`, `RegisterRequest`, `LoginRequest`, `UserDto`, `AuthData`) sesuai format baku SRS, serta pendefinisian endpoint autentikasi (`auth/register`, `auth/login`, `auth/me`) pada `ApiService`.
- **Konfigurasi HTTP Client** (`a5a7008`): Pembuatan `RetrofitClient` dengan `OkHttpClient`, interceptor otomatis header `Authorization: Bearer <token>`, logging interceptor untuk debug, dan batas waktu koneksi 15 detik.

### 🗓️ Minggu 3 (21 Desember 2026 - 30 Desember 2026)

- **Domain & Validasi (21–22 Des)** (`49f4dce`, `41f22f6`, `74d852a`): Implementasi `FitLifeCalculator.kt` (perhitungan IMT, BMR Mifflin-St Jeor, TDEE, dan target kalori), `InputValidators.kt` (validasi form autentikasi & profil), serta unit test `FitLifeCalculatorTest.kt`.
- **Autentikasi — Login & Daftar (22 Des)** (`9ddb45a`, `2574ea6`, `d337842`, `998f7c6`): Implementasi `AuthRepository.kt` (login, register, manajemen sesi), `AuthViewModel.kt` + `AuthViewModelFactory`, serta antarmuka `LoginScreen.kt` dan `RegisterScreen.kt` lengkap dengan validasi form, toggle tampil/sembunyi kata sandi, dan *loading state*.
- **Profil & Onboarding (23–24 Des)** (`c6e09eb`, `a086301`, `65130e9`, `8e41a26`, `599b774`): Penambahan `ProfileModels.kt`, endpoint `GET`/`PUT profile` di `ApiService.kt`, `ProfileRepository.kt`, `ProfileViewModel.kt` + factory dengan validasi input, serta antarmuka `OnboardingScreen.kt` untuk pengisian data fisik awal.
- **Kalkulator IMT & Target Kalori (24 Des)** (`a1503ca`, `4849267`, `51bc468`): Penambahan `SummaryModels.kt`, `CalculatorViewModel.kt`, serta antarmuka `CalculatorScreen.kt` untuk menampilkan hasil perhitungan IMT, kategori, BMR, TDEE, dan target kalori harian.
- **Catatan Makanan Harian (25 Des)** (`ebbdfcf`, `1030ba6`, `419632a`, `402468a`, `5b9abe4`, `f5557fc`): Penambahan `FoodModels.kt`, endpoint CRUD `food-logs` di `ApiService.kt`, `FoodRepository.kt`, `FoodViewModel.kt` dengan fitur *undo* hapus 5 detik, `FoodFormDialog.kt` (tambah/ubah makanan), serta antarmuka `FoodScreen.kt`.
- **Berat Badan & Grafik (26–27 Des)** (`fee0f70`, `1d9bff5`, `afbdf6d`, `bb21658`, `a13b142`, `d48ef5f`): Penambahan `WeightModels.kt`, endpoint `weight-logs` di `ApiService.kt`, `WeightRepository.kt`, `ProgressViewModel.kt` + factory, komponen grafik garis Compose `Canvas` (`WeightChart.kt`), serta antarmuka `ProgressScreen.kt` lengkap dengan dialog catat berat badan.
- **Beranda & Navigasi Utama (27 Des)** (`6812313`, `87a5148`, `316a5af`, `46bc708`): Penambahan `DashboardModels.kt`, `DashboardViewModel.kt` + factory (agregasi profil, kalori harian, dan berat terakhir), antarmuka `HomeScreen.kt` dengan *progress bar* kalori, serta `FitLifeNavGraph.kt` dengan *bottom navigation bar*.
- **Pengaturan & Preferensi (28 Des)** (`fe7fcee`, `814e95a`, `51fa47c`, `043ad90`): Penambahan `ThemeManager.kt` berbasis `DataStore` untuk preferensi mode gelap, `SettingsViewModel.kt` + factory, antarmuka `SettingsScreen.kt` (switch mode gelap & dialog konfirmasi keluar), serta integrasi tab ke-5 **Pengaturan** ke `FitLifeNavGraph.kt`.
- **Finalisasi & Lokalisasi (29 Des)** (`e501a7b`): Penyesuaian label navigasi dan string aplikasi ke Bahasa Indonesia pada `res/values/strings.xml` serta pembaruan dokumentasi `README.md`.
- **Polish UI/UX, DatePicker Progres & Auto-Refresh (30 Des)**: Penerapan palet tema **Teal/Emerald (`#0F766E`)** pada `Color.kt`/`Theme.kt` (dengan `dynamicColor = false`), pembaruan visual seluruh layar (`Login`, `Register`, `Home`, `Food`, `Calculator`, `Settings`), penambahan `DatePicker` pada dialog catat berat badan di `ProgressScreen.kt`, sanitasi `trim()` di `AuthViewModel.kt`, serta auto-refresh data (`LaunchedEffect`) saat berpindah tab dan setelah login.

## 5. Cara Menjalankan Proyek

1. **Clone repositori**

   ```bash
   git clone https://github.com/Dimaspramuditasuryapratama/0273_FitLifeMobile.git
   ```

2. **Buka folder proyek** menggunakan Android Studio.

3. **Tunggu Gradle Sync** sampai selesai.

4. **Pastikan server Backend API berjalan** pada alamat berikut:
   - Lokal: `http://localhost:3000/api/v1/`
   - Emulator Android: `http://10.0.2.2:3000/api/v1/`

5. **Jalankan aplikasi** pada emulator atau perangkat Android (minimal Android 8.0 / API 26).
