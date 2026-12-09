# TernakKU — UCP 2 PAM 2026

Aplikasi Android untuk mengelola katalog ternak (login JWT + CRUD data hewan).
Dibuat dengan Kotlin + Jetpack Compose (MVVM), Retrofit, dan DataStore.

## Fitur

- Login dan registrasi pengguna (token JWT disimpan aman di DataStore)
- Daftar katalog ternak dengan pencarian dan filter status
- Detail ternak, tambah data, ubah data, dan hapus data
- Umur hewan dihitung otomatis dari tanggal lahir
- Semua teks UI ada di `strings.xml`, semua warna di `colors.xml`,
  semua ukuran di `dimens.xml` (tanpa hardcode)

## Cara menjalankan backend

1. Clone repo ini, lalu checkout branch `backend` untuk source code servernya.
2. Jalankan MySQL lewat XAMPP, buat database bernama `ternak`.
3. Masuk ke folder backend, jalankan `npm install`, lalu nyalakan servernya.
4. Server berjalan di port 3000.

## Cara menjalankan aplikasi

1. Buka project di Android Studio, tunggu Gradle selesai.
2. Default alamat server ada di `repository/ServerSettings.kt`
   (`http://127.0.0.1:3000/`). Untuk emulator/HP via USB jalankan dulu:

   ```bash
   adb reverse tcp:3000 tcp:3000
   ```

3. Jalankan aplikasi. Akun contoh untuk login:

   - Email: `demo@ternakku.id`
   - Password: `password123`

## Teknologi

- Kotlin + Jetpack Compose + Navigation Compose
- MVVM (ViewModel per layar)
- Retrofit + OkHttp + Gson
- DataStore Preferences
- Backend: Node.js + Express + MySQL (branch `backend`)
