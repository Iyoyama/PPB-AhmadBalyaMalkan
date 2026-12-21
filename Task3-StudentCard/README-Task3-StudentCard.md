# ITS Student Profile Card

Aplikasi Android berbasis **Kotlin** dan **Jetpack Compose** untuk membuat kartu profil mahasiswa Institut Teknologi Sepuluh Nopember (ITS) secara interaktif.

## Fitur Utama
- **Alur 2 Layar (Two-Screen Flow):**
    - **Input Data Screen:** Form pengisian foto profil, nama lengkap, NRP, dan pilihan program studi ITS.
    - **Profile Card Screen:** Tampilan kartu mahasiswa ITS lengkap dengan tombol **Edit Data** dan dukungan tombol *Back* untuk kembali mengubah data.
- **Photo Picker:** Memilih foto langsung dari galeri menggunakan `ActivityResultContracts.PickVisualMedia` tanpa perlu izin penyimpanan manual di Android 13+.
- **Dropdown Program Studi ITS:** Pilihan program studi menggunakan komponen Material 3 `ExposedDropdownMenuBox`.
- **Validasi Input:** Tombol buat kartu aktif saat Nama dan NRP sudah terisi, serta input NRP hanya menerima angka.

## Tech Stack
- **Bahasa:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Image Loading:** [Coil Compose](https://coil-kt.github.io/coil/compose/) (`2.7.0`)
- **Icons:** Material Icons Extended

## Struktur Direktori
```text
ItsProfileCard/
├── app/
│   ├── build.gradle.kts                 # Konfigurasi dependency (Coil & Material Icons)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/itsprofilecard/
│       │   ├── MainActivity.kt          # Logika 2 screen & komponen ItsProfileCard
│       │   └── ui/theme/                # Tema, warna, dan tipografi Compose
│       └── res/drawable/
│           └── logo_its.png             # Aset logo ITS (opsional)
└── build.gradle.kts                     # Konfigurasi plugin level project
```
Cara Menjalankan
1. Buka project di Android Studio.
2. Pastikan dependency berikut sudah ada di app/build.gradle.kts (bukan di build.gradle.kts root):
3. **Kotlin**
```
dependencies {
implementation("io.coil-kt:coil-compose:2.7.0")
implementation("androidx.compose.material:material-icons-extended")
}
```
4. Klik Sync Now pada notifikasi Gradle.
5. (Opsional) Tambahkan file logo_its.png ke app/src/main/res/drawable/ untuk mengganti ikon header bawaan.
6. Jalankan aplikasi di Emulator atau perangkat Android (Run app).