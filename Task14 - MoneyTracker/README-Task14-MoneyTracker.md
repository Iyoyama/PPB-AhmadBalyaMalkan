# Money Tracker (`task14_moneytracker`)

Aplikasi mobile Android pencatat keuangan pribadi berbasis **Kotlin** dan **Jetpack Compose** (*Material Design 3*) dengan arsitektur **MVVM** serta penyimpanan data lokal menggunakan **SQLite (`SQLiteOpenHelper`)**.

## Fitur Utama

- **Dashboard Keuangan (`DashboardScreen`)**: Menampilkan saldo terkini (`Total Pemasukan - Total Pengeluaran`), kartu ringkasan pemasukan & pengeluaran, serta daftar transaksi terbaru.
- **Tambah & Edit Transaksi (`TransactionFormScreen`)**: Formulir terpadu untuk mencatat atau memperbarui transaksi (`income` / `expense`) lengkap dengan kategori, nominal, tanggal, catatan opsional, dan validasi input.
- **Daftar Transaksi (`TransactionsScreen`)**: Menampilkan seluruh riwayat transaksi dengan pembeda visual (hijau untuk pemasukan, merah untuk pengeluaran) serta aksi edit dan hapus dengan konfirmasi.
- **Analitik Keuangan (`AnalyticsScreen`)**: Ringkasan total pemasukan, pengeluaran, saldo akhir, serta rincian transaksi per kategori.
- **Profil (`ProfileScreen`)**: Halaman informasi pengguna dan pengaturan aplikasi.
- **Penyimpanan Lokal Persisten**: Seluruh data transaksi disimpan secara lokal di perangkat menggunakan SQLite (`money_tracker.db`).

## Tech Stack & Arsitektur

- **Platform**: Android Native
- **Bahasa**: Kotlin
- **UI Toolkit**: Jetpack Compose (Material Design 3)
- **Arsitektur**: MVVM (`ViewModel` + `Repository` + `SQLiteOpenHelper`)
- **Local Database**: SQLite (`MoneyTrackerDbHelper`)
- **IDE**: Android Studio

## Struktur Proyek

```text
app/src/main/java/com/example/task14_moneytracker/
├── database/
│   └── MoneyTrackerDbHelper         # Pengelolaan SQLite (SQLiteOpenHelper)
├── model/
│   └── MoneyTransaction.kt          # Data model transaksi
├── repository/
│   └── TransactionRepository.kt     # Abstraksi akses data CRUD
├── ui/
│   ├── components/
│   │   ├── BalanceCard.kt           # Kartu saldo saat ini
│   │   ├── HeaderDashboard.kt       # Header sapaan dashboard
│   │   ├── SummaryCard.kt           # Kartu ringkasan pemasukan/pengeluaran
│   │   └── TransactionTile.kt       # Item baris transaksi reusable
│   ├── screens/
│   │   ├── AnalyticsScreen.kt       # Halaman analitik
│   │   ├── DashboardScreen.kt       # Halaman utama
│   │   ├── ProfileScreen.kt         # Halaman profil
│   │   ├── TransactionFormScreen.kt # Form tambah & edit transaksi
│   │   └── TransactionsScreen.kt    # Halaman daftar transaksi
│   └── theme/
│       ├── Color.kt                 # Palet warna
│       ├── Theme.kt                 # Konfigurasi Material 3 Theme
│       └── Type.kt                  # Tipografi
├── utils/
│   └── Formatters.kt                # Utilitas format Rupiah & tanggal
├── viewmodel/
│   └── MoneyTrackerViewModel.kt     # State management & logika UI
└── MainActivity.kt                  # Entry point aplikasi
```

## Skema Database Lokal (SQLite)

- **Nama Database**: `money_tracker.db`
- **Tabel Utama**: `transactions`

| Kolom | Tipe Data | Keterangan |
| :--- | :--- | :--- |
| `id` | `INTEGER` | Primary Key (Auto Increment) |
| `title` | `TEXT` | Nama transaksi |
| `type` | `TEXT` | Jenis transaksi (`income` / `expense`) |
| `category` | `TEXT` | Kategori transaksi |
| `amount` | `REAL` | Nominal transaksi |
| `date` | `TEXT` | Tanggal transaksi |
| `note` | `TEXT` | Catatan tambahan (opsional) |

## Cara Menjalankan Proyek

1. **Clone repository**
   ```bash
   git clone [URL_REPOSITORY_ANDA]
   cd [NAMA_FOLDER_PROJECT]
   ```

2. **Buka di Android Studio**
   - Pilih **File > Open** lalu arahkan ke folder project ini.
   - Tunggu proses **Gradle Sync** selesai.

3. **Jalankan aplikasi**
   - Pilih emulator Android atau perangkat fisik melalui USB Debugging.
   - Klik tombol **Run (`Shift + F10`)**.

4. **Menjalankan Unit Test**
   - Jalankan `MoneyTrackerUnitTest` di direktori `app/src/test/java/com/example/task14_moneytracker/` melalui Android Studio atau perintah:
     ```bash
     ./gradlew test
     ```