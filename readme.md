# KaryaOne – Sistem Informasi Manajemen Administrasi dan Kepegawaian

KaryaOne adalah aplikasi berbasis Android yang dikembangkan untuk membantu pengelolaan administrasi dan kepegawaian perusahaan secara terkomputerisasi. Aplikasi ini dirancang untuk mempermudah admin dalam mengelola data jabatan, karyawan, absensi, penggajian, serta melihat laporan.

## 📱 Fitur Aplikasi

### 1. Autentikasi
- Login dan registrasi pengguna.
- Penyimpanan sesi login menggunakan SharedPreferences.
- Password disimpan dalam bentuk hash.
- Fitur logout.

### 2. Manajemen Jabatan
- Menambahkan data jabatan.
- Menampilkan data jabatan.
- Mengubah data jabatan.
- Menghapus data jabatan.

### 3. Manajemen Karyawan
- Menambahkan data karyawan.
- Menampilkan data karyawan.
- Mengubah data karyawan.
- Menghapus data karyawan.
- Menampilkan informasi jabatan menggunakan SQL JOIN.

### 4. Manajemen Absensi
- Menambahkan data absensi karyawan.
- Menampilkan riwayat absensi.
- Mengubah data absensi.
- Menghapus data absensi.

### 5. Manajemen Penggajian
- Menambahkan data penggajian.
- Menampilkan data penggajian.
- Mengubah data penggajian.
- Menghapus data penggajian.
- Menghitung total gaji berdasarkan gaji pokok, tunjangan, dan potongan.

### 6. Laporan
- Laporan absensi karyawan.
- Laporan penggajian karyawan.

## 🛠️ Teknologi yang Digunakan

- **Bahasa Pemrograman:** Kotlin
- **Platform:** Android
- **Database:** SQLite
- **User Interface:** XML Layout
- **Development Environment:** Android Studio
- **Session Management:** SharedPreferences

## 🗄️ Struktur Database

KaryaOne menggunakan lima tabel utama:

| Nama Tabel | Fungsi |
|---|---|
| users | Menyimpan data pengguna |
| jabatan | Menyimpan data jabatan |
| karyawan | Menyimpan data karyawan |
| absensi | Menyimpan data kehadiran karyawan |
| penggajian | Menyimpan data penggajian karyawan |

Database menggunakan relasi Foreign Key untuk menghubungkan data jabatan, karyawan, absensi, dan penggajian.

## 🚀 Cara Menjalankan Project

1. Clone repository KaryaOne dari GitHub.
2. Buka Android Studio.
3. Pilih **Open**, kemudian pilih folder project KaryaOne.
4. Tunggu proses Gradle Sync hingga selesai.
5. Hubungkan perangkat Android atau jalankan emulator.
6. Klik tombol **Run** untuk menjalankan aplikasi.

Database SQLite akan dibuat dan dikelola oleh aplikasi.

## 📂 Struktur Project

```text
KaryaOne/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/veltix/karyaone/
│           │   ├── adapter/
│           │   ├── database/
│           │   ├── model/
│           │   ├── session/
│           │   └── Activity Kotlin
│           ├── res/
│           │   ├── drawable/
│           │   ├── layout/
│           │   └── values/
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 🎯 Tujuan Pengembangan

Aplikasi KaryaOne dikembangkan sebagai implementasi pembelajaran pemrograman Android, pengelolaan database SQLite, relasi antar tabel, operasi CRUD, autentikasi pengguna, dan pengembangan antarmuka aplikasi.

## 👩‍💻 Project

**Nama Aplikasi:** KaryaOne  
**Platform:** Android  
**Kategori:** Sistem Informasi Manajemen Administrasi dan Kepegawaian