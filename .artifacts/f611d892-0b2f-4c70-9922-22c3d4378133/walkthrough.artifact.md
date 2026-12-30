# Walkthrough - Fitur Ekspor & Baca File Lokal PasJahit

Berikut adalah rangkuman implementasi fitur **Ekspor & Baca File Lokal (`.txt` & `.csv`)**:

## 1. Data & Repository Layer (`Dispatchers.IO`)
- **`LocalFileItem.kt`**: DTO berisi nama, path, ekstensi, ukuran KB, waktu modifikasi, dan objek `File`.
- **`LocalFileRepository.kt`**:
  - Seluruh I/O dilakukan secara asinkron menggunakan `withContext(Dispatchers.IO)`.
  - Lokasi direktori penyimpanan: `context.filesDir/exports`.
  - **Pola Penamaan**:
    - Nota Single: `pasjahit_nota_<yyyyMMdd_HHmmss>.<txt|csv>`
    - Rekap Pesanan: `pasjahit_rekap_pesanan_<yyyyMMdd_HHmmss>.<txt|csv>`
  - Format `.csv` menggunakan UTF-8, separator koma `,`, dan penanganan escape karakter khusus.
  - Pembacaan file dibatasi maksimal **2 MB** dan hanya menerima ekstensi `.txt` / `.csv`.

## 2. ViewModel Layer
- **`LocalFileViewModel.kt`**: Mengelola StateFlow untuk daftar file tersimpan, konten mentah `.txt`, hasil parsing baris & kolom `.csv`, loading state, notifikasi Snackbar, serta dialog konfirmasi hapus file.

## 3. UI Layer (`SavedFilesScreen.kt`)
- **TopAppBar**: Judul **"File Tersimpan"** dengan tombol kembali ke Dashboard.
- **List Card (`LocalFileItemCard`)**: Menggunakan `AtelierCard` menampilkan nama file, tanggal/waktu pembuatan, ukuran (KB), dan badge format (`TXT` / `CSV`).
- **File Viewer ModalBottomSheet**:
  - **.txt**: Teks utuh diformat dengan font `Monospace`, mendukung scroll vertikal dan horizontal.
  - **.csv**: Diparsing menjadi struktur baris & kolom lalu ditampilkan dalam **Tabel** yang dapat digulir.
  - Tombol **Hapus** dengan `AlertDialog` konfirmasi sebelum menghapus file dari penyimpanan perangkat.

## 4. Integrasi `OrderScreen.kt`
- **Ekspor Rekap**: Tombol di `TopAppBar` `OrderScreen` dengan dropdown pilihan format `.txt` atau `.csv` untuk mengekspor seluruh pesanan.
- **Ekspor Nota**: Tombol di dalam Detail Sheet `OrderScreen` dengan dropdown pilihan format `.txt` atau `.csv` untuk mengekspor nota pesanan tersebut.
- Tampilan Snackbar sukses otomatis saat file berhasil disimpan.

## 5. Navigasi & Entry Point
- Rute `SavedFiles` terdaftar di `Screen.kt` dan `AppNavGraph.kt`.
- Kartu menu **File Tersimpan** di `HomeScreen.kt` terhubung langsung ke `SavedFilesScreen`.

## Verifikasi Build
- **Build Status**: `BUILD SUCCESSFUL` (Berhasil dikompilasi tanpa error).
