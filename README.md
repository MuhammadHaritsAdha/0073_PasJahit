# PasJahit (Mobile)

Aplikasi manajemen usaha jahit berbasis Android (**Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Navigation Compose**, **DataStore**, dan **Retrofit REST API**).  
Proyek akhir mata kuliah **Pengembangan Aplikasi Mobile 2026**.

- **Mahasiswa:** Muhammad Harits Adha (NIM `20240140073`)
- **Backend Live API (Vercel):** [https://0073pasjahitpws.vercel.app/api/](https://0073pasjahitpws.vercel.app/api/)
- **Swagger Documentation:** [https://0073pasjahitpws.vercel.app/api-docs](https://0073pasjahitpws.vercel.app/api-docs)

---

## 1. Ringkasan Fitur

| No | Fitur | Jenis | Peran |
| :-: | :--- | :--- | :--- |
| 1 | Autentikasi (Login, JWT Access/Refresh Token, Auto Refresh, Logout) | Pendukung | Admin, Tailor |
| 2 | Manajemen Pelanggan | CRUDS | Admin, Tailor *(Delete: Admin)* |
| 3 | Katalog Model Pakaian | CRUDS | Admin *(Create, Update, Delete)*; Tailor *(Read, Search)* |
| 4 | Manajemen Pesanan dan Ukuran Tubuh | CRUDS | Admin, Tailor *(Delete: Admin)* |
| 5 | Manajemen Jadwal Fitting | CRUDS | Admin, Tailor *(Delete: Admin)* |
| 6 | Manajemen Karyawan | CRUDS | Admin |
| 7 | Ekspor dan Baca File Lokal (`.txt`, `.csv`) | File lokal | Admin, Tailor |

---

## 2. Status Fitur (Sisi Mobile)

**Legenda:** ✅ Selesai | 🚧 Sedang dikerjakan | ⬜ Belum dimulai

| Fitur | Status | Catatan |
| :--- | :-: | :--- |
| Dokumen SRS | ✅ | SRS v0.4 selesai dan dikumpulkan |
| Setup proyek Android dan navigasi | ✅ | Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose, Retrofit, OkHttp, DataStore, Coil, serta resources `strings.xml` & `dimens.xml` |
| Autentikasi dan Register oleh admin | ✅ | Login, JWT Access/Refresh Token, `AuthInterceptor`, `TokenAuthenticator` auto-refresh, Logout; tautan register mandiri di Login dihapus karena dikelola Admin |
| Manajemen Pelanggan | ✅ | CRUDS `/api/customers`, compact card + detail sheet, validasi nama huruf-only & nomor HP 10-15 digit, delete khusus admin |
| Katalog Model Pakaian | ✅ | CRUDS `/api/garment-models`, filter chip & dropdown kategori, format harga Rupiah, compact card + detail sheet, CUD khusus admin |
| Manajemen Pesanan dan Ukuran Tubuh | ✅ | CRUDS `/api/orders`, DatePicker target selesai, format harga Rupiah min Rp 1.000, dropdown status, validasi 5 ukuran tubuh desimal > 0, UUID disembunyikan, compact card + detail sheet |
| Manajemen Jadwal Fitting | ✅ | CRUDS `/api/fittings`, DatePicker -> TimePicker berurutan, dropdown status, order_id disembunyikan saat edit, compact card + detail sheet |
| Manajemen Karyawan | ✅ | CRUDS `/api/users` khusus admin, RoleBadge ADMIN/TAILOR, proteksi akun sendiri yang sedang login, compact card + detail sheet |
| Ekspor dan Baca File Lokal | ✅ | Ekspor nota single &amp; rekap pesanan ke .txt/.csv (`Dispatchers.IO`), UTF-8, quote escape, viewer modal sheet (monospace .txt &amp; tabel .csv) dengan konfirmasi hapus |

> *Tabel ini diperbarui setiap minggu.*

---

## 3. Progress Mingguan (Weekly Progress)

### Minggu 1 (12 – 18 November 2026)
**Penyusunan SRS bagian awal:**
- **Bab 1 Introduction:** tujuan dokumen (1.1), konvensi penulisan dan kode `REQ` (1.2), target pembaca (1.3), ruang lingkup PasJahit beserta batasannya (1.4), referensi (1.5), dan daftar singkatan (1.6).
- **Bab 2 Overall Description:** perspektif produk (aplikasi Android, Backend Express.js, PostgreSQL cloud), ringkasan fitur, kelas pengguna `admin` dan `tailor`, lingkungan operasi, batasan desain, dan asumsi.

### Minggu 2 (19 – 25 November 2026)
**Penyusunan SRS bagian fitur:**
- **Bab 3 System Features:** deskripsi dan prioritas, skenario *Stimulus/Response*, dan kebutuhan fungsional (kode `REQ`) untuk Autentikasi (3.1), Manajemen Pelanggan (3.2), Katalog Model Pakaian (3.3), Manajemen Pesanan dan Ukuran Tubuh (3.4), dan Manajemen Jadwal Fitting (3.5).

### Minggu 3 (26 November – 2 Desember 2026)
**Penyusunan SRS bagian pelengkap, draft, dan revisi:**
- **Bab 4 External Interface Requirements:** antarmuka pengguna, perangkat keras, perangkat lunak (rancangan *endpoint* API), dan komunikasi.
- **Bab 5 Other Nonfunctional Requirements & Bab 6 Other Requirements:** kinerja, keselamatan, keamanan, atribut kualitas, basis data, manajemen proyek, internasionalisasi, dan legal.
- **Appendix A (Glossary):** penyusunan glosarium dan draft SRS v0.1 (20 November 2026).
- **Revisi SRS v0.2 – v0.4:** penambahan fitur Manajemen Karyawan (3.6) dan Ekspor/Baca File Lokal (3.7), pembatasan register tailor hanya oleh admin, aturan urutan tanggal fitting 1-3, ERD, Use Case, Activity Diagram, serta Kamus Data.

### Minggu 4 (3 – 9 Desember 2026)
**Inisialisasi Repositori & Structure Setup:**
- Menginisialisasi MainActivity dan setup dasar Jetpack Compose (`a52073a`).
- Membuat dokumentasi awal `README.md` rincian proyek (`b40e8cc`).
- Menambahkan konfigurasi proyek dan file `.gitignore` (`6926222`).
- Menambahkan struktur pengujian unit test dan android test (`f15535e`).
- Memperbarui dependensi `build.gradle.kts` dan izin internet di `AndroidManifest.xml` (`55c25ee`).
- Menambahkan sumber daya string (`strings.xml`) untuk teks UI, validasi, dan label status (`f03859e`).
- Menambahkan sumber daya dimensi (`dimens.xml`) untuk ukuran padding, spacing, dan font (`05c8da3`).
- Mengonfigurasi skema warna *Warm Minimalist* dan tipografi tema aplikasi (`2b26cc5`).

### Minggu 5 (10 – 16 Desember 2026)
**Persiapan Arsitektur Data, Sesi DataStore, & Layer Network API:**
- Mengimplementasikan `SessionManager` untuk penyimpanan sesi dan token JWT via DataStore (`f7d6881`).
- Mengimplementasikan `AuthInterceptor` untuk penyisipan otomatis header Bearer token (`3f8e864`).
- Mengimplementasikan `TokenAuthenticator` untuk penanganan auto-refresh token JWT 401 (`b40e37e`).
- Konfigurasi `ApiClient` dengan OkHttp logging dan authenticator (`ec95f1c`).
- Mendefinisikan antarmuka endpoint REST API pada `ApiService` (`097c0c4`).
- Membuat model data DTO untuk request dan response autentikasi (`816be6c`).
- Mengimplementasikan `AuthRepository` untuk fungsi login, register, dan logout (`d607d53`).
- Mengimplementasikan `AuthViewModel` untuk manajemen state UI autentikasi (`aff9e8b`).

### Minggu 6 (17 – 26 Desember 2026)
**Implementasi UI Reusable, Dashboard, & 5 Modul Utama CRUDS:**
- **Komponen UI Reusable & Dashboard:**
  - Membuat komponen `AtelierCard` dengan sudut membulat gaya *Warm Minimalist* (`19350f4`).
  - Membuat komponen badge status `StatusBadge` untuk pesanan dan fitting (`667f827`).
  - Membuat komponen `SearchFilterBar` berbentuk pill untuk pencarian data (`dcea30e`).
  - Membuat komponen `QuickMenuCard` untuk kartu menu di dashboard (`610f655`).
  - Membuat komponen `EmptyStateView` untuk tampilan data kosong (`7d0bf78`).
  - Membuat komponen `LoadingIndicator`, `ErrorDialog`, dan `ThousandSeparatorVisualTransformation` (`c3080f2`).
  - Mengimplementasikan UI `LoginScreen` dan `RegisterScreen` (`fab23cb`).
  - Mengimplementasikan dashboard interaktif `HomeScreen` dengan kartu statistik dan menu utama (`d45268a`).
- **Modul Pelanggan (`/api/customers`):**
  - Membuat model data DTO dan `CustomerRepository` (`d97cc45`).
  - Mengimplementasikan `CustomerViewModel` untuk manajemen state pelanggan (`920bf1a`).
  - Mengimplementasikan `CustomerScreen` dengan tampilan compact card dan detail sheet (`fa0633d`).
- **Modul Katalog Model (`/api/garment-models`):**
  - Membuat model data DTO dan `GarmentModelRepository` (`32666c4`).
  - Mengimplementasikan `GarmentModelViewModel` untuk manajemen state katalog model (`6afcd34`).
  - Mengimplementasikan `CatalogScreen` dengan dukungan gambar Coil dan filter chip kategori (`9651b62`).
- **Modul Pesanan & Ukuran (`/api/orders`):**
  - Membuat model data DTO dan `OrderRepository` (`e3eb052`).
  - Mengimplementasikan `OrderViewModel` untuk manajemen state pesanan dan ukuran tubuh (`7fc23d2`).
  - Mengimplementasikan `OrderScreen` dengan DatePicker, pemformatan Rupiah, dan validasi ukuran desimal (`8e9b139`).
- **Modul Jadwal Fitting (`/api/fittings`):**
  - Membuat model data DTO dan `FittingRepository` (`db60f2e`).
  - Mengimplementasikan `FittingViewModel` untuk manajemen state jadwal fitting (`577a651`).
  - Mengimplementasikan `FittingScreen` dengan alur pemilih berurutan Date-Time picker (`bbe1781`).
- **Modul Karyawan (`/api/users`):**
  - Membuat model data DTO dan `UserRepository` (`adf18d9`).
  - Mengimplementasikan `UserViewModel` untuk manajemen akun staf dan penjahit (`4b7f4fb`).
  - Mengimplementasikan `UserScreen` dengan `RoleBadge` dan proteksi penghapusan akun sendiri (`de02c04`).
- **Navigasi & Entry Point:**
  - Mendefinisikan rute navigasi pada `Screen` dan `AppNavGraph` (`c087103`).
  - Mengonfigurasi `AppNavGraph` dan `AuthViewModel` pada `MainActivity` (`05a0c90`).
  - Menambahkan dokumentasi *walkthrough* untuk tahapan implementasi (`6cc30c4`).

### Minggu 7 (27 – 30 Desember 2026)
**Implementasi Ekspor/Baca File Lokal, Penyempurnaan Navigasi, & Pengumpulan:**
- Menyesuaikan batas baca file lokal 1 MB (`REQ-44`) dan merapikan tampilan `SavedFilesScreen` (`1a792f3`).
- Memperbaiki label dropdown pilih pesanan dengan resolusi nama pelanggan dan model pakaian asli di `FittingScreen` (`81d79fd`).
- Menambahkan komponen `PasJahitBottomBar` Material 3 dan mendukung badge status fitting `TERJADWAL`/`DIBATALKAN` pada `StatusBadge` (`a1e5278`).
- Menambahkan layar `ProfileScreen` (Profil & Bantuan), `HomeViewModel` statistik riil, section Jadwal Fitting Terdekat, dan integrasi Bottom Navigation (`258b6cf`).
- Merapikan 2 baris tombol & notifikasi Toast/Snackbar ekspor nota di `OrderScreen`, memperbaiki double inset `TopAppBar`, dan menambahkan validasi konfirmasi password di `UserScreen` (`c3f54ae`).

---

## 4. Catatan Penyesuaian Implementasi (vs SRS v0.4)

Karena dokumen SRS v0.4 telah berstatus final, beberapa penyesuaian teknis yang dilakukan selama tahap implementasi dan *deployment* dicatat di sini:

| Aspek | Rancangan Awal (SRS v0.4) | Implementasi Akhir | Alasan Teknis |
| :--- | :--- | :--- | :--- |
| **Deployment Backend** | HTTP lokal | **Vercel (HTTPS)** (`https://0073pasjahitpws.vercel.app`) | Memungkinkan aplikasi Android mengakses API dengan aman tanpa bergantung pada IP lokal laptop. |
| **Ukuran Tubuh (`orders`)** | 1 kolom `measurements` (`JSONB`) | 5 kolom tetap (`chest`, `waist`, `hip`, `shoulder`, `length`) | Mempermudah validasi numerik (`> 0`), konsistensi *query*, dan ekspor tabel `.csv`. |
| **Atribut `orders`** | `created_by`, `order_date`, status `MENUNGGU` | `user_id`, `due_date`, status `ANTRIAN–SELESAI`, tambahan `notes` | Memperjelas alur pengerjaan jahitan hingga tahap `SIAP_FITTING` dan target selesai pesanan. |
| **Kategori `garment_models`** | 3 kategori (`ATASAN`, `BAWAHAN`, `TERUSAN`) | 5 kategori (`Atasan`, `Bawahan`, `Terusan/Gamis`, `Jas/Blazer`, `Lainnya`) + `base_price` | Memperluas cakupan model jahitan dan menyediakan referensi harga dasar otomatis. |
| **Tabel `fittings`** | Kolom `fitting_number` (1–3) & `fitting_notes` | Batas maks. 3x fitting divalidasi di backend, kolom catatan `notes` | Menjaga fleksibilitas penjadwalan sambil tetap membatasi maksimal 3 sesi fitting per pesanan. |
| **Validasi No. HP (`customers`)** | 9–15 digit | 10–15 digit | Menyesuaikan standar panjang nomor telepon/WhatsApp aktif di Indonesia. |

---

## 5. Struktur File

```text
PasJahit/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/pasjahit/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── LocalFileRepository.kt
│       │   │   │   │   └── SessionManager.kt
│       │   │   │   ├── model/
│       │   │   │   │   ├── AuthModels.kt
│       │   │   │   │   ├── CustomerModels.kt
│       │   │   │   │   ├── FittingModels.kt
│       │   │   │   │   ├── GarmentModelModels.kt
│       │   │   │   │   ├── LocalFileItem.kt
│       │   │   │   │   ├── OrderModels.kt
│       │   │   │   │   └── UserModels.kt
│       │   │   │   ├── remote/
│       │   │   │   │   ├── ApiClient.kt
│       │   │   │   │   ├── ApiService.kt
│       │   │   │   │   ├── AuthInterceptor.kt
│       │   │   │   │   └── TokenAuthenticator.kt
│       │   │   │   └── repository/
│       │   │   │       ├── AuthRepository.kt
│       │   │   │       ├── CustomerRepository.kt
│       │   │   │       ├── FittingRepository.kt
│       │   │   │       ├── GarmentModelRepository.kt
│       │   │   │       ├── OrderRepository.kt
│       │   │   │       └── UserRepository.kt
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── AtelierCard.kt
│       │   │       │   ├── CommonComponents.kt
│       │   │       │   ├── EmptyStateView.kt
│       │   │       │   ├── PasJahitBottomBar.kt
│       │   │       │   ├── QuickMenuCard.kt
│       │   │       │   ├── SearchFilterBar.kt
│       │   │       │   └── StatusBadge.kt
│       │   │       ├── navigation/
│       │   │       │   ├── AppNavGraph.kt
│       │   │       │   └── Screen.kt
│       │   │       ├── screen/
│       │   │       │   ├── CatalogScreen.kt
│       │   │       │   ├── CustomerScreen.kt
│       │   │       │   ├── FittingScreen.kt
│       │   │       │   ├── HomeScreen.kt
│       │   │       │   ├── LoginScreen.kt
│       │   │       │   ├── OrderScreen.kt
│       │   │       │   ├── ProfileScreen.kt
│       │   │       │   ├── RegisterScreen.kt
│       │   │       │   ├── SavedFilesScreen.kt
│       │   │       │   └── UserScreen.kt
│       │   │       ├── theme/
│       │   │       │   ├── Color.kt
│       │   │       │   ├── Theme.kt
│       │   │       │   └── Type.kt
│       │   │       └── viewmodel/
│       │   │           ├── AuthViewModel.kt
│       │   │           ├── CustomerViewModel.kt
│       │   │           ├── FittingViewModel.kt
│       │   │           ├── GarmentModelViewModel.kt
│       │   │           ├── HomeViewModel.kt
│       │   │           ├── LocalFileViewModel.kt
│       │   │           ├── OrderViewModel.kt
│       │   │           └── UserViewModel.kt
│       │   └── res/
│       │       └── values/
│       │           ├── colors.xml
│       │           ├── dimens.xml
│       │           ├── strings.xml
│       │           └── themes.xml
├── build.gradle.kts
├── gradle.properties
├── README.md
└── settings.gradle.kts
```

---
