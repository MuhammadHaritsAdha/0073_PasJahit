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
| Ekspor dan Baca File Lokal | ⬜ | Belum dimulai *(rencana berikutnya)* |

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
- Inisialisasi proyek Android Studio, repositori Git, `.gitignore`, gradle configuration, serta kerangka dasar MainActivity Jetpack Compose.
- **Commit:**
  - `a52073a` - `feat: add MainActivity with Jetpack Compose setup`
  - `b40e8cc` - `Initialize README with project details and features`
  - `6926222` - `chore: add gitignore and project configuration`
  - `f15535e` - `chore: add test and android test scaffolding`
  - `55c25ee` - `chore(deps): update build.gradle.kts and AndroidManifest.xml for dependencies and internet permission`
  - `f03859e` - `res(strings): add string resources for UI texts, validation, and status labels`
  - `05c8da3` - `res(dimens): create dimens.xml with standard spacings, paddings, and font sizes`
  - `2b26cc5` - `style(theme): update Warm Minimalist atelier color scheme and typography`

### Minggu 5 (10 – 16 Desember 2026)
**Persiapan Arsitektur Data, Sesi DataStore, & Layer Network API:**
- Integrasi backend API Vercel (`https://0073pasjahitpws.vercel.app/api/`), penyimpanan sesi DataStore `SessionManager`, `AuthInterceptor`, dan `TokenAuthenticator` untuk auto-refresh token JWT 401.
- **Commit:**
  - `f7d6881` - `feat(data): implement SessionManager for token and user session persistence`
  - `3f8e864` - `feat(network): implement AuthInterceptor for automatic Bearer token insertion`
  - `b40e8cc` - `feat(network): implement TokenAuthenticator for 401 token refresh flow`
  - `ec95f1c` - `feat(network): implement ApiClient configuration with OkHttp logging and authenticators`
  - `097c0c4` - `feat(network): define REST API endpoints in ApiService interface`
  - `816be6c` - `feat(auth): define DTO models for authentication requests and responses`
  - `d607d53` - `feat(auth): implement AuthRepository for login, register, and logout calls`
  - `aff9e8b` - `feat(auth): implement AuthViewModel for authentication UI state management`

### Minggu 6 (17 – 26 Desember 2026)
**Implementasi UI Reusable, Dashboard, & 5 Modul Utama CRUDS:**
- Implementasi desain *Warm Minimalist Palette*, komponen reusable (`AtelierCard`, `StatusBadge`, `SearchFilterBar`, `QuickMenuCard`, `EmptyStateView`, `CommonComponents`), `LoginScreen`, `RegisterScreen`, `HomeScreen`, pola *Compact Card + ModalBottomSheet Detail*, serta seluruh 5 modul CRUDS lengkap beserta validasi form dan role-based guards.
- **Commit Reusable UI & Dashboard:**
  - `19350f4` - `ui(components): create AtelierCard with rounded corners and warm minimalist style`
  - `667f827` - `ui(components): create StatusBadge component for order and fitting statuses`
  - `dcea30e` - `ui(components): create SearchFilterBar pill-shaped search component`
  - `610f655` - `ui(components): create QuickMenuCard component for dashboard modules`
  - `7d0bf78` - `ui(components): create EmptyStateView component for empty data states`
  - `c3080f2` - `ui(components): create LoadingIndicator, ErrorDialog, and ThousandSeparatorVisualTransformation`
  - `fab23cb` - `ui(auth): implement LoginScreen and RegisterScreen composables with warm minimalist styling`
  - `d45268a` - `ui(home): implement HomeScreen interactive dashboard with statistics and quick modules`
- **Commit Modul Pelanggan (`/api/customers`):**
  - `d97cc45` - `feat(customer): create Customer DTO models and CustomerRepository`
  - `920bf1a` - `feat(customer): implement CustomerViewModel for managing customer state`
  - `fa0633d` - `ui(customer): implement CustomerScreen with Compact Card and ModalBottomSheet detail`
- **Commit Modul Katalog Model (`/api/garment-models`):**
  - `32666c4` - `feat(catalog): create GarmentModel DTO models and GarmentModelRepository`
  - `6afcd34` - `feat(catalog): implement GarmentModelViewModel for managing garment model catalog state`
  - `9651b62` - `ui(catalog): implement CatalogScreen with Coil image support and category filter chips`
- **Commit Modul Pesanan & Ukuran (`/api/orders`):**
  - `e3eb052` - `feat(order): create Order DTO models and OrderRepository`
  - `7fc23d2` - `feat(order): implement OrderViewModel for managing order and body measurements state`
  - `8e9b139` - `ui(order): implement OrderScreen with DatePicker, Rupiah formatting, and body measurement validation`
- **Commit Modul Jadwal Fitting (`/api/fittings`):**
  - `db60f2e` - `feat(fitting): create Fitting DTO models and FittingRepository`
  - `577a651` - `feat(fitting): implement FittingViewModel for managing fitting schedule state`
  - `bbe1781` - `ui(fitting): implement FittingScreen with sequential Date-Time picker flow`
- **Commit Modul Karyawan (`/api/users`):**
  - `adf18d9` - `feat(user): create UserItem DTO models and UserRepository`
  - `4b7f4fb` - `feat(user): implement UserViewModel for managing employee user accounts`
  - `de02c04` - `ui(user): implement UserScreen with RoleBadge and self-deletion account protection`
- **Commit Navigasi & Entry Point:**
  - `c087103` - `feat(nav): define navigation routes in Screen and AppNavGraph`
  - `05a0c90` - `feat(main): wire up AppNavGraph and AuthViewModel in MainActivity`
  - `6cc30c4` - `docs: add walkthrough documentation for implementation stages`

### Minggu 7 (27 – 29 Desember 2026)
**Rencana Rilis & Finalisasi:**
- Implementasi fitur **File Tersimpan (`.txt` / `.csv`)**, menghubungkan counter statistik riil di dashboard `HomeScreen`, pengujian akhir (unit test & manual test), dan pengumpulan proyek.

---

## 4. Arsitektur & Teknologi

- **Bahasa**: Kotlin
- **UI Toolkit**: Jetpack Compose dengan Material 3
- **Arsitektur**: MVVM (Model-View-ViewModel) + Repository
- **Navigasi**: Navigation Compose
- **Network**: Retrofit2 + Gson + OkHttp3 Logging Interceptor & Authenticator
- **Storage**: DataStore Preferences (Session token)
- **Image Loading**: Coil Compose

---
