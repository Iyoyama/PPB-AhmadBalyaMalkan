# 🛍️ MarketSiswa — Aplikasi Marketplace Karya Siswa

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-blue.svg)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-brightgreen.svg)](https://developer.android.com/about/versions/nougat)

**MarketSiswa** adalah aplikasi Android native berbasis **Jetpack Compose** dan **Material Design 3 (M3)** yang dirancang untuk memfasilitasi siswa dalam memamerkan, menawarkan, dan menjual produk maupun jasa kreatif karya mereka di lingkungan sekolah (makanan/camilan, fashion, jasa desain, dan lainnya).

---

## 🚀 Fitur Utama


- 🎨 **Splash Screen**: Layar pembuka aplikasi berdurasi 2 detik dengan animasi loading modern.
- 🔐 **Autentikasi (Login Screen)**: Form login dengan validasi field, toggle visibilitas password, keyboard IME action, serta akun demo (`siswa` / `123456`).
- 🛒 **Katalog Produk Adaptif (`HomeScreen`)**: Menampilkan daftar produk siswa dalam bentuk Grid Adaptif yang otomatis menyesuaikan ukuran layar smartphone maupun tablet, lengkap dengan *Empty State*.
- ➕ **Tambah Produk Baru (`AddProductScreen`)**: Form pendaftaran produk baru dengan kategori `FilterChip` (MAKANAN, FASHION, JASA), validasi input, serta feedback *Snackbar* dan *Loading Overlay*.
- 👤 **Profil Siswa & Pengaturan Toko**: Menampilkan statistik jumlah produk, identitas toko (nama toko, deskripsi, No. WhatsApp), serta opsi edit data diri & logout.
- 📐 **Material 3 Design**: Penggunaan penuh komponen UI Material 3 (`Scaffold`, `TopAppBar`, `NavigationBar`, `FloatingActionButton`, `ElevatedCard`, `FilterChip`, dll).

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Architecture**: Single Activity Architecture with Compose State Management
- **Asynchronous / Coroutines**: Kotlin Coroutines (`rememberCoroutineScope`, `delay`)
- **Formatters**: `NumberFormat` dengan `Locale.forLanguageTag("id-ID")` untuk format Rupiah (Rp)
- **Build System**: Gradle Version Catalog (`libs.versions.toml`)

---

## 📁 Struktur Proyek

```text
app/src/main/java/com/example/week11_material_studimarketplacesiswa/
├── MainActivity.kt               # Entry point utama aplikasi & Edge-to-Edge setup
├── MarketSiswaApp.kt             # Root App Composable, Navigasi & Global State
├── model/
│   ├── Product.kt                # Data class Produk
│   ├── UserProfile.kt            # Data class Profil Siswa & Toko
│   └── Screen.kt                 # Enum rute halaman aplikasi
└── ui/
    ├── SplashScreen.kt           # Tampilan Splash Screen
    ├── LoginScreen.kt            # Tampilan Form Login
    ├── HomeScreen.kt             # Tampilan Beranda & Katalog Grid Produk
    ├── AddProductScreen.kt       # Tampilan Form Tambah Produk Baru
    ├── ProfileScreen.kt          # Tampilan Profil Siswa
    ├── StoreSettingsScreen.kt    # Tampilan Pengaturan Data Toko
    └── MarketComponents.kt       # Reusable Material 3 Components & Formatting Helpers
```

---

## 💻 Cara Menjalankan Aplikasi

1. **Clone repository ini**:
   ```bash
   git clone https://github.com/username/Week11_Material_StudiMarketplaceSiswa.git
   ```
2. **Buka project di Android Studio**:
   - Gunakan **Android Studio Ladybug (2024.2.1)** atau versi lebih baru.
   - Pastikan Gradle Sync berjalan dengan sukses.
3. **Jalankan Aplikasi**:
   - Buka Emulator (API 24+) atau sambungkan perangkat Android secara langsung melalui USB Debugging.
   - Klik **Run 'app'** (`Shift + F10`).
4. **Login Akun Demo**:
   - **Username**: `siswa`
   - **Password**: `123456`

---

## 📝 Catatan Tugas

- **Tugas**: Week 11 - Penerapan Material 3 & Jetpack Compose Layouts
- **Mata Kuliah**: Pemrograman Perangkat Bergerak (PPB)
