<div align="center">

![Schedulyy Showcase Banner](docs/banner.png)

# Schedulyy

**Pendamping jadwal kuliah, tugas, dan kepanitiaan untuk mahasiswa Universitas Jenderal Soedirman (Unsoed)**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Min%20SDK-26%20%7C%20Target%2035-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Release](https://img.shields.io/badge/Release-v1.0.0-466885?style=flat-square)](https://github.com/cattlevya/Schedulyy/releases/tag/v1.0.0)

[Unduh APK v1.0.0](https://github.com/cattlevya/Schedulyy/releases/tag/v1.0.0) · [Fitur Utama](#fitur-utama) · [Sinkronisasi Portal Unsoed](#sinkronisasi-portal-teraversa-dan-eldiru) · [Galeri Layar](#galeri-tangkapan-layar) · [Arsitektur](#arsitektur-dan-skema-data)

</div>

---

## Tentang Schedulyy

Schedulyy adalah aplikasi Android berbasis Jetpack Compose dan Room SQLite yang dirancang untuk mahasiswa Universitas Jenderal Soedirman (Unsoed). Seluruh jadwal kuliah, daftar tugas, proyek organisasi atau himpunan, hingga kegiatan kepanitiaan disimpan secara lokal di perangkat agar tetap cepat dibuka meski tanpa koneksi internet.

Saat aplikasi pertama kali dijalankan, mahasiswa dapat langsung menghubungkan portal **Teraversa** dan **eLDirU** untuk mengisi profil KTM, jadwal kuliah mingguan, serta daftar tugas aktif. Karena sesi web kampus sering kedaluwarsa, Schedulyy menyediakan pintasan **Sync eLDirU** langsung dari Beranda, tab Tugas, maupun menu `+` untuk memperbarui tugas kapan saja tanpa perlu mengulang pengaturan awal.

---

## Fitur Utama

### 1. Inisiasi & Sinkronisasi Portal Unsoed (Teraversa dan eLDirU)
- **Teraversa SSO (`account.unsoed.ac.id` -> `teraversa.unsoed.ac.id`)**: Mengambil nama lengkap, NIM, program studi, semester berjalan, riwayat IPK/KHS, serta tabel jadwal kuliah mingguan melalui ekstraksi DOM WebView.
- **eLDirU Moodle (`eldiru.unsoed.ac.id` + KORI CAS)**: Mendukung autentikasi sesi WebView langsung, pemanggilan RPC Moodle AJAX (`/lib/ajax/service.php` dengan `sesskey`), serta sinkronisasi token/URL kalender `.ics`.
- **Re-sync cepat saat sesi kedaluwarsa**: Pintasan **Sync eLDirU** membuka portal pada layar yang sama; jika sesi masih aktif data langsung ditarik, dan jika sudah kedaluwarsa pengguna cukup login KORI CAS satu kali lalu menekan **Ambil Data Sekarang**.

### 2. Pemindai Screenshot Jadwal & KRS Berbasis Gemini AI
- Mendukung hingga **5 gambar** sekaligus (tangkapan layar SIAKAD/Teraversa, KRS, atau pengumuman grup WhatsApp dosen).
- Gambar dikompresi secara lokal sebelum dikirim ke Google Gemini API (`gemini-2.5-flash`, `gemini-2.0-flash`, atau `gemini-1.5-flash`) menggunakan **API key pribadi** yang dienkripsi dengan **Google Tink AEAD** di perangkat.
- Pengguna dapat meninjau, memilih, atau menolak setiap kandidat jadwal dan tugas di layar **Tinjau Hasil** sebelum disimpan ke database.

### 3. Jadwal Harian, Grid Mingguan & Deteksi Bentrok Otomatis
- Tampilan timeline harian (`07:00` ke atas) dan grid 6 hari (`Sen` sampai `Sab`) per semester aktif.
- Algoritma *interval clustering* mendeteksi dua mata kuliah atau kegiatan yang tumpang tindih jam dan menampilkannya berdampingan lengkap dengan indikator **Bentrok**.

### 4. Manajemen Tugas & Ruang Folder (Kuliah, Himpunan, Kepanitiaan)
- Pengelompokan tenggat otomatis (*Terlambat*, *Hari Ini*, *Minggu Ini*, *Mendatang*, dan *Tanpa Deadline*) beserta progres penyelesaian harian (`0%` - `100%`) dan subtugas.
- Struktur **Folder (Space)** bawaan (*Pribadi*, *Kuliah*) serta template organisasi (*Himpunan*, *Kepanitiaan*, *UKM*) yang otomatis menyiapkan divisi, program kerja (Proker), agenda kegiatan, dan tugas terhubung.

### 5. Pengingat Offline, Maskot Ekspresif & Cadangan JSON
- Penjadwalan notifikasi WorkManager yang tetap bertahan setelah perangkat reboot melalui `BootReceiver` (untuk tugas dan pengulangan sesi kuliah mingguan).
- Ekspor dan impor penuh seluruh data aplikasi dalam format `.json` yang divalidasi terlebih dahulu sebelum transaksi database dijalankan.

---

## Sinkronisasi Portal Teraversa dan eLDirU

| Tahap | Portal Target | Mekanisme Autentikasi | Data yang Diambil |
| :--- | :--- | :--- | :--- |
| **Inisiasi Awal (Onboarding Step 2)** | Teraversa UNSOED | WebView SSO `account.unsoed.ac.id` -> `teraversa.unsoed.ac.id/auth/unsoed/redirect` | Profil KTM (Nama, NIM, Prodi, Semester), riwayat KHS/IPK, dan sesi kelas |
| **Inisiasi Awal / Sync Ulang** | eLDirU UNSOED | WebView + KORI CAS (`login/index.php?authCAS=CAS`) | Daftar mata kuliah aktif, tenggat tugas via Moodle AJAX RPC, atau feed `.ics` |
| **Sesi Kedaluwarsa** | eLDirU UNSOED | Shortcut **Sync eLDirU** dari Beranda, Tugas, atau tombol `+` | Menarik tugas terbaru begitu login KORI CAS selesai tanpa menghapus data lokal |

---

## Galeri Tangkapan Layar

Seluruh tangkapan layar berikut diambil langsung dari APK debug pada perangkat Android fisik (**Realme RMX3630**).

### Onboarding, Portal Kampus & Pengaturan

| Selamat Datang | Login Portal Unsoed | Atur Profil KTM | Sinkronisasi eLDirU | Pengaturan & Backup |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_onboarding_welcome.png" width="180" alt="Onboarding Welcome" /> | <img src="docs/screenshots/02_onboarding_campus_login.png" width="180" alt="Inisiasi Teraversa & eLDirU" /> | <img src="docs/screenshots/03_onboarding_ktm.png" width="180" alt="Pengisian KTM" /> | <img src="docs/screenshots/11_campus_sync.png" width="180" alt="Sync eLDirU WebView" /> | <img src="docs/screenshots/12_settings.png" width="180" alt="Pengaturan" /> |

### Fitur Inti Aplikasi

| Beranda | Jadwal Harian (Deteksi Bentrok) | Grid Mingguan | Daftar Tugas |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/04_home.png" width="200" alt="Beranda" /> | <img src="docs/screenshots/05_schedule_day.png" width="200" alt="Jadwal Harian" /> | <img src="docs/screenshots/06_schedule_week.png" width="200" alt="Grid Mingguan" /> | <img src="docs/screenshots/07_tasks.png" width="200" alt="Daftar Tugas" /> |

| Daftar Folder | Detail Himpunan & Proker | Pindai Screenshot AI | Menu Tambah Cepat (`+`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/08_spaces.png" width="200" alt="Daftar Folder" /> | <img src="docs/screenshots/09_space_detail.png" width="200" alt="Detail HMIF Unsoed" /> | <img src="docs/screenshots/10_scan.png" width="200" alt="Pindai Screenshot" /> | <img src="docs/screenshots/13_quick_action_sheet.png" width="200" alt="Menu Tambah Cepat" /> |

---

## Arsitektur dan Skema Data

Schedulyy menerapkan pola **Clean Architecture MVVM** dengan pemisahan layer UI, Domain, dan Data yang dihubungkan menggunakan **Dagger Hilt**:

- **UI Layer (`ui/`)**: Jetpack Compose Material 3, StateFlow collectors, modal bottom sheets untuk input matkul, semester, tugas, folder, serta `CampusSyncScreen` berbasis `WebView`.
- **Domain Layer (`domain/`)**: Utilitas murni tanpa dependensi Android framework seperti `ScheduleConflictUtil` (*interval clustering*), `DeadlineGroupUtil`, dan `DuplicateDetectorUtil`, beserta interface repository dan `GeminiClient`.
- **Data Layer (`data/`)**:
  - **Room Database (`SchedulyyDatabase`, v1)** dengan 10 entitas: `SpaceEntity`, `SemesterEntity`, `CourseEntity`, `ClassSessionEntity`, `DivisionEntity`, `ProkerEntity`, `EventEntity`, `TaskEntity`, `SubTaskEntity`, dan `ReminderEntity`.
  - **Keamanan & Preferensi**: `CryptoEngine` (Google Tink AEAD) yang dipadukan dengan `Preferences DataStore` serta aturan `data_extraction_rules.xml` dan `backup_rules.xml` untuk mengecualikan kunci enkripsi dan preferensi terenkripsi dari backup cloud maupun transfer perangkat.
  - **Background Work & Network**: `ReminderScheduler` + `ReminderWorker` (WorkManager) dan OkHttp dengan `RedactingLoggingInterceptor` yang menyensor API key dan header sensitif dari log HTTP.

---

## Teknologi yang Digunakan

| Komponen | Pustaka / Teknologi |
| :--- | :--- |
| Bahasa & UI | Kotlin 2.0, Jetpack Compose, Material Design 3 |
| Dependency Injection | Dagger Hilt + Hilt WorkManager |
| Persistensi Lokal | Room SQLite (`exportSchema = true`), Preferences DataStore |
| Enkripsi | Google Tink Android (`Aead`) |
| Jaringan & Portal Kampus | OkHttp, Kotlinx Serialization, Android `WebView` + JS Bridge |
| Kecerdasan Buatan | Google Gemini REST API (`gemini-2.5-flash` / `2.0` / `1.5`) |
| Tugas Latar Belakang | WorkManager (`ReminderWorker`, `BootReceiver`) |
| Pemuatan Gambar | Coil Compose |

---

## Menjalankan Proyek & Verifikasi Lokal

### Prasyarat
- Android Studio Ladybug / Hedgehog atau lebih baru dengan JDK 17
- Android SDK Platform 35 (Minimal SDK 26)

### Perintah Build dan Pengujian

Jalankan unit test, static analysis (Android Lint), dan rakit APK debug:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon
```

APK hasil build tersimpan di:
```text
app/build/outputs/apk/debug/app-debug.apk
```

Untuk memasang langsung ke perangkat Android via ADB:

```powershell
adb install app\build\outputs\apk\debug\app-debug.apk
```

### Ringkasan Verifikasi Terbaru
- **Unit Test (`:app:testDebugUnitTest`)**: 6 pengujian lulus (`CampusWebExtractorsTest`: 4 lulus, `CampusParsersTest`: 2 lulus, 0 gagal, 0 dilewati).
- **Android Lint (`:app:lintDebug`)**: 0 error.
- **Uji Perangkat Nyata**: Dijalankan langsung pada Realme `RMX3630` mencakup alur onboarding, pengisian jadwal bentrok, penandaan tugas selesai, pembuatan organisasi Himpunan (`HMIF Unsoed`) beserta Program Kerja, layar Sync eLDirU, Pemindai Screenshot, dan Pengaturan dengan 0 *fatal exception* di `logcat`.

---

## Unduh Rilis

APK siap pasang tersedia langsung pada halaman [GitHub Releases v1.0.0](https://github.com/cattlevya/Schedulyy/releases/tag/v1.0.0) (`Schedulyy-v1.0.0.apk`).
