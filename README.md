# CampKu - Sistem Rental Alat Camping

Aplikasi Android untuk mengelola rental alat camping: katalog alat, stok, penyewaan, pengembalian, dan denda keterlambatan.

- **Android**: Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM (ViewModel + StateFlow + Repository), Retrofit + OkHttp, Coil, DataStore, ZXing (QR Generator & Portrait Scanner). Tanpa XML layout dan tanpa Room.
- **Backend**: Node.js, Express, MySQL, bcrypt, JSON Web Token, multer.
- **Mobile Repository**: [`0024_CampKu`](https://github.com/wpiskaa/0024_CampKu) · **API Repository**: [`0024_API_CampKu`](https://github.com/wpiskaa/0024_API_CampKu)
- **Dokumentasi**: [SRS (`docs/SRS_CampKu.pdf`)](docs/SRS_CampKu.pdf) · [Panduan Pengguna (`docs/Panduan_Penggunaan_CampKu.pdf`)](docs/Panduan_Penggunaan_CampKu.pdf) · [OpenAPI 3.0 (`docs/CampKu_OpenAPI_Swagger.yaml`)](docs/CampKu_OpenAPI_Swagger.yaml)

## Pratinjau Aplikasi

| Beranda (Mode Siang) | Beranda (Mode Malam) | Katalog Alat (Grid 3 Kolom) | Profil & Akses Cepat |
| :---: | :---: | :---: | :---: |
| ![Beranda Siang](docs/screenshots/home_light.png) | ![Beranda Malam](docs/screenshots/home_dark.png) | ![Katalog Alat](docs/screenshots/catalog.png) | ![Profil](docs/screenshots/profile.png) |

## Struktur Proyek

```
CampKu/
├── app/                      Aplikasi Android
│   └── src/main/java/com/example/campku/
│       ├── data/
│       │   ├── model/        Model data (Gson)
│       │   ├── remote/       ApiService (Retrofit), AuthInterceptor (refresh token otomatis)
│       │   ├── local/        TokenStore (DataStore), PhotoStorage (filesDir)
│       │   └── repository/   Repository per fitur
│       ├── ui/
│       │   ├── theme/        Warna & tema
│       │   ├── components/   Komponen UI bersama (form, dialog, foto, state)
│       │   ├── navigation/   Rute + NavHost + menu bawah
│       │   └── auth, home, equipment, category, customer, rental, user, profile
│       └── util/             Format Rupiah/tanggal, validator
├── backend/                  REST API
│   ├── CampKu_OpenAPI_Swagger.yaml  Spesifikasi OpenAPI 3.0.3 (Swagger)
│   ├── sql/schema.sql        Skema database (ERD)
│   └── src/                  routes, middleware, utils
└── docs/                     SRS, Panduan Pengguna (DOCX/PDF), OpenAPI YAML & Screenshot
```

## Cara Menjalankan

### 1. Backend

Prasyarat: Node.js 18+ dan MySQL (mis. **Laragon** atau XAMPP, nyalakan modul MySQL).

**Cara paling cepat (Windows):** klik 2x file [`start-backend.bat`](start-backend.bat) di root proyek. Script tersebut otomatis menyalin `.env`, menginstal paket, membuat database + data contoh beserta gambar ilustrasi alat, lalu menjalankan server di `http://localhost:3000`.

Atau secara manual melalui terminal:

```bash
cd backend
npm install
cp .env.example .env      # Windows: copy .env.example .env  (sesuaikan DB_PASSWORD bila perlu)
npm run db:init           # membuat database, tabel, akun admin, dan data contoh
npm start                 # API berjalan di http://localhost:3000
```

Akun admin awal (ubah di `.env`): **admin@campku.com** / **admin123**

Uji logika biaya/denda: `npm test`

### 2. Aplikasi Android

1. Buka folder proyek di Android Studio, tunggu Gradle sync selesai.
2. Alamat server diatur di [`NetworkModule.kt`](app/src/main/java/com/example/campku/data/remote/NetworkModule.kt) pada `baseUrl`:
   - **Emulator**: `http://10.0.2.2:3000/` (sudah default)
   - **HP fisik**: gunakan IP laptop, mis. `http://192.168.1.10:3000/` (HP dan laptop harus satu Wi-Fi, izinkan port 3000 di firewall). Harus diakhiri `/`.
3. Jalankan aplikasi (Run ▶). Login dengan akun admin, atau daftar sebagai penyewa lewat layar Register.

## Peran dan Hak Akses

| Fitur | Admin | Penyewa |
|---|---|---|
| Login, register, profil | Ya | Ya |
| Lihat katalog alat dan kategori | Ya | Ya |
| CRUDS alat dan kategori | Ya | Tidak |
| CRUDS pelanggan dan pengguna | Ya | Tidak |
| Buat pesanan sewa | Ya | Ya (untuk dirinya) |
| Ubah status sewa (Disewa, Dikembalikan) | Ya | Tidak |
| Lihat semua penyewaan | Ya | Hanya miliknya |
| Dashboard laporan | Ya | Tidak |

## Alur Status Sewa

```
Dipesan ──(Admin: Verifikasi QR/Kode Booking* + Foto Sebelum Sewa + Mulai Sewa, stok berkurang)──▶ Disewa ──(Admin: Foto Pengembalian + Dikembalikan, stok bertambah, denda dihitung)──▶ Dikembalikan
                                                                        │
                                                                        └─ lewat tanggal kembali ⇒ penanda "Terlambat" otomatis
```
*\*Verifikasi QR / Kode Booking wajib untuk pesanan yang diajukan Penyewa melalui aplikasi; penyewaan yang diinput manual oleh Admin/Kasir otomatis terverifikasi.*

- **Pilih banyak alat sekaligus & Paket Otomatis**: Saat membuat penyewaan baru, pengguna/admin dapat memilih beberapa jenis alat sekaligus melalui dialog katalog visual maupun menggunakan fitur **Paket Otomatis** (input angka manual jumlah orang & durasi), dilengkapi dialog konfirmasi yang langsung mengarahkan ke Detail Sewa.
- **QR Booking Pass, Struk Digital & Bagikan WhatsApp**: QR Booking Pass (`CK-...`) tampil di aplikasi Penyewa untuk ditunjukkan ke kasir. Di sisi Admin, QR dan kode booking disembunyikan (termasuk disamarkan dari respons API) sampai Admin memindai QR (mode Portrait) atau memasukkan kode booking dari penyewa; setelah terverifikasi (atau untuk input manual kasir), Admin dapat mengakses Nota Digital & Kirim WA.
- **Pemisahan riwayat per Tanggal / Bulan / Tahun (2 Tingkat)**: Di halaman **Sewa Saya** (Penyewa) dan **Daftar Penyewa** (Admin), transaksi ditampilkan dalam daftar vertikal per tanggal/bulan/tahun sebelum membuka detail alat agar rapi dan tidak tercampur.
- **Notifikasi In-App & Laporan Pendapatan**: Admin dan Penyewa mendapatkan notifikasi in-app terkait pembaruan status, validasi, dan keterlambatan; Admin juga memiliki Laporan Pendapatan dengan grafik 6 bulan terakhir.
- **Orientasi Layar Portrait & Mode Siang/Malam**: Seluruh layar aplikasi dan kamera pemindai QR dikunci pada orientasi Portrait; tema otomatis mengikuti sistem HP sebagai default dan dapat diubah manual antara **Siang** dan **Malam** (tersimpan di DataStore).
- **Sistem Diskon & Bonus Hari (Admin)**: Admin dapat memberikan potongan diskon (`0%–100%`) maupun bonus `+1` hari gratis (untuk sewa minimal 2 hari) melalui Form Sewa atau Detail Sewa.
- **Wajib dokumentasi foto sebelum & sesudah sewa**: Perubahan status `Dipesan -> Disewa` mewajibkan foto kondisi alat sebelum disewa (`pickup_photo_path`), dan `Disewa -> Dikembalikan` mewajibkan foto kondisi alat saat dikembalikan (`return_photo_path`).
- **Biaya sewa** = jumlah hari × harga sewa per hari × jumlah alat − diskon (sewa dan kembali di hari yang sama dihitung 1 hari).
- **Denda keterlambatan** = hari terlambat × tarif sewa 1 hari penuh (`harga sewa per hari × jumlah alat`). Untuk sewa yang masih berjalan dan lewat jatuh tempo, denda tampil sebagai hitungan berjalan sampai hari ini.
- Data sewa hanya dapat diubah selama berstatus **Dipesan** agar stok tetap konsisten.

## Desain Database (ERD)

```mermaid
erDiagram
    categories ||--o{ equipments : "punya banyak"
    equipments ||--o{ rentals : "disewa"
    customers  ||--o{ rentals : "menyewa"
    users      ||--o{ rentals : "memproses (admin)"
    users      |o--o| customers : "akun penyewa"

    users { int id PK  string name  string email UK  string password_hash  enum role  string refresh_token  timestamp created_at }
    categories { int id PK  string name UK  string description }
    equipments { int id PK  int category_id FK  string name  int daily_price  int stock  text description  string photo_path }
    customers { int id PK  int user_id FK  string name  string phone  string address  string id_number }
    rentals { int id PK  int customer_id FK  int equipment_id FK  int processed_by FK  int quantity  date rent_date  date due_date  date return_date  int total_price  int discount_percent  int bonus_days  int late_fee  enum status  boolean booking_verified  string pickup_photo_path  string return_photo_path  timestamp created_at }
```

## Daftar Endpoint REST API

Semua endpoint selain register, login, dan refresh wajib header `Authorization: Bearer <access token>`. Parameter `?search=` dipakai untuk fitur Search. Error selalu berbentuk `{ "message": "..." }`.

| Method | Endpoint | Fungsi | Akses |
|---|---|---|---|
| POST | `/api/auth/register` | Daftar akun penyewa baru | Publik |
| POST | `/api/auth/login` | Login, dapat access + refresh token | Publik |
| POST | `/api/auth/refresh` | Tukar & rotasi refresh token baru | Publik |
| POST | `/api/auth/logout` | Hapus refresh token di server | Login |
| GET | `/api/auth/me` | Data profil akun sendiri | Login |
| PUT | `/api/auth/me` | Ubah profil, kontak, alamat, identitas & password sendiri | Login |
| GET | `/api/equipments?search=&category_id=` | Daftar, cari, dan filter kategori alat | Login |
| GET | `/api/equipments/popular` | Daftar 5 alat paling sering disewa | Login |
| GET | `/api/equipments/:id` | Detail alat | Login |
| POST, PUT, DELETE | `/api/equipments(/:id)` | Tambah, ubah, hapus alat | Admin |
| POST | `/api/equipments/:id/photo` | Unggah foto alat (field `photo`) | Admin |
| GET | `/api/categories?search=` | Daftar dan cari kategori | Login |
| GET | `/api/categories/:id` | Detail kategori | Login |
| POST, PUT, DELETE | `/api/categories(/:id)` | Tambah, ubah, hapus kategori | Admin |
| GET | `/api/customers?search=` | Daftar dan cari pelanggan (nama/HP) | Admin |
| GET | `/api/customers/:id` | Detail pelanggan | Admin |
| POST, PUT, DELETE | `/api/customers(/:id)` | Tambah, ubah, hapus pelanggan | Admin |
| GET | `/api/rentals?search=&status=` | Daftar sewa (cari nama/alat/kode booking; Penyewa hanya miliknya) | Login |
| GET | `/api/rentals/code/:code` | Cari & verifikasi penyewaan berdasarkan Kode Booking (`CK-...`) | Login |
| POST | `/api/rentals/:id/verify-booking` | Verifikasi wajib QR / Kode Booking untuk pesanan dari aplikasi | Admin |
| GET | `/api/rentals/:id` | Detail sewa | Login |
| POST | `/api/rentals` | Buat penyewaan (status awal Dipesan) | Login |
| PUT | `/api/rentals/:id` | Ubah penyewaan (hanya status Dipesan) | Admin |
| PATCH | `/api/rentals/:id/status` | Ubah status, stok otomatis, hitung denda (wajib verifikasi QR/kode & foto) | Admin |
| POST | `/api/rentals/:id/discount` | Terapkan potongan diskon (0–100%) pada sewa | Admin |
| POST | `/api/rentals/:id/bonus-day` | Berikan bonus +1 hari gratis (sewa min. 2 hari) | Admin |
| POST | `/api/rentals/:id/pickup-photo` | Unggah foto kondisi alat sebelum disewa | Admin |
| POST | `/api/rentals/:id/return-photo` | Unggah foto kondisi alat saat dikembalikan | Admin |
| DELETE | `/api/rentals/:id` | Hapus penyewaan (kembalikan stok jika Disewa) | Admin |
| GET | `/api/users?search=` | Daftar dan cari pengguna (nama/email) | Admin |
| GET | `/api/users/:id` | Detail pengguna | Admin |
| POST, PUT, DELETE | `/api/users(/:id)` | Tambah, ubah, hapus pengguna | Admin |
| GET | `/api/dashboard` | Ringkasan dashboard laporan | Admin |
| GET | `/api/dashboard/reports` | Laporan pendapatan, grafik 6 bulan & top alat menguntungkan | Admin |
| GET | `/api/notifications` | Notifikasi in-app untuk Admin dan Penyewa | Login |

Nilai `status` untuk filter: `dipesan`, `disewa`, `dikembalikan`, `terlambat`.

## Keamanan

- Password di-hash dengan bcrypt; refresh token disimpan di database dalam bentuk hash SHA-256.
- Access token JWT 15 menit, refresh token 7 hari (dirotasi setiap dipakai). `AuthInterceptor` OkHttp memperbarui token otomatis saat menerima 401.
- Endpoint dilindungi middleware JWT dan pengecekan peran. Penyewa hanya dapat mengakses data sewa miliknya.
- Query memakai parameter terikat (aman dari SQL injection).

## File Storage (FR-14)

Foto dari kamera atau galeri diperkecil lalu disimpan ke `context.filesDir/photos`, dibaca kembali dengan File API dan ditampilkan memakai Coil di Detail Alat dan Detail Sewa. Salinannya juga diunggah ke server (`backend/uploads`). Jika file lokal tidak ada (mis. di perangkat lain), foto dimuat dari server.

## Progres Mingguan (Pertemuan 9 – Pertemuan 16)

Berikut adalah linimasa pengembangan proyek **CampKu** (`0024_CampKu`) yang direkonstruksi secara riil berdasarkan riwayat Git commit:

### Pertemuan 9 — Inisialisasi Proyek, Database ERD & Autentikasi Backend
- **Setup Repositori, SRS & Skema Database** (`0306bae`, `3175adf`, `c86d759`, `6390f00`, `730a948`): Konfigurasi awal repo dan `.gitignore`, kerangka README & SRS, skema database MySQL 5 tabel sesuai ERD (`users`, `categories`, `equipments`, `customers`, `rentals`), inisialisasi proyek Android Jetpack Compose + Gradle, serta setup server Express + koneksi pool MySQL.
- **Autentikasi JWT, RBAC & Seed Awal** (`f6d9ad6`, `d902181`, `df91420`, `7cbc44d`, `90d7809`): Implementasi middleware autentikasi JWT & otorisasi peran (`adminOnly`), endpoint Register/Login/Refresh Token (rotasi SHA-256), skrip `npm run db:init`, dan konfigurasi routing REST API.

### Pertemuan 10 — Pondasi Android: Tema, Sesi DataStore, AuthInterceptor & Navigasi
- **Tema, Model & Jaringan Android** (`f5e0b2d`, `6d6dd92`, `d830291`): Pembuatan palet warna & tema Material 3 CampKu, model data Gson, `TokenStore` berbasis DataStore Preferences, serta `AuthInterceptor` OkHttp (refresh token otomatis saat HTTP 401) dan Retrofit.
- **Layar Autentikasi & Navigasi** (`75a9755`, `67d0c3c`): Pembuatan komponen UI bersama (`AppTextField`, `LoadingButton`, `StateContent`), layar Login & Register, serta kerangka `Navigation Compose` berbasis peran.

### Pertemuan 11 — CRUDS Kategori, CRUDS Alat & Penyimpanan Foto
- **Backend Kategori, Alat & Upload Foto** (`d48475f`, `fc64db8`): Implementasi endpoint CRUDS Kategori dan CRUDS Alat beserta middleware `multer` untuk unggah foto alat (`backend/uploads`, maks 5 MB).
- **Android CRUDS Kategori, Alat & File Storage** (`596a70b`, `234ce99`, `415adae`, `2766e36`): Implementasi `PhotoStorage` (`context.filesDir/photos`, resize maks 1280 px, EXIF rotation) + Coil fallback server, serta ViewModel dan layar CRUDS Kategori, CRUDS Alat, dan Detail Alat.

### Pertemuan 12 — CRUDS Pelanggan, CRUDS Pengguna & Role-Based UI
- **Backend Pelanggan & Pengguna** (`f74c664`, `faea300`): Implementasi endpoint CRUDS Pelanggan dan CRUDS Pengguna (khusus Admin, termasuk proteksi hapus/ubah peran akun sendiri).
- **Android Pelanggan, Pengguna & Profil** (`c8c4a24`, `4ea7f8f`, `403f6d9`): Implementasi ViewModel & layar CRUDS Pelanggan, CRUDS Pengguna, layar Profil, dan pemisahan hak akses UI antara Admin dan Penyewa.

### Pertemuan 13 — CRUDS Penyewaan, Stok Otomatis, Denda, Dashboard & Validasi
- **Logika Bisnis & Backend Penyewaan + Dashboard** (`55bc667`, `ab021f6`, `a513695`): Utilitas kalkulasi hari sewa & denda keterlambatan, endpoint CRUDS Penyewaan dengan pembaruan stok atomik (`SELECT ... FOR UPDATE`) & foto kondisi, ringkasan Dashboard Admin, dan unit test backend (`logic.test.js`).
- **Android Penyewaan, Beranda & Validasi Form** (`50b23da`, `9d44875`, `58a0931`, `f346802`, `efed023`, `97818de`, `5528ac5`): Lapisan Repository MVVM, utilitas format Rupiah & tanggal, layar Daftar/Form/Detail Sewa, layar Beranda dengan metrik Dashboard & 5 Alat Populer, validator form (`Validators.kt`), dan unit test Android (`ExampleUnitTest.kt`).

### Pertemuan 14 — Penyewaan Multi-Item, Diskon, Bonus Hari, Grid 3 Kolom & Denda 1 Hari Penuh
- **Stabilitas Jaringan & Alur Profil/Sewa** (`46c718c`, `6580c60`, `8bc4e0e`, `36e59a7`): Deteksi host otomatis (USB `adb reverse` / Emulator / Wi-Fi) + penyempurnaan `start-backend.bat`, fitur ubah profil & password (`PUT /api/auth/me`), serta pembaruan tema dan navigasi.
- **Katalog 3 Kolom, Promo & Tarif Denda** (`efc1a5d`, `0843943`, `16b96e1`, `f068eb1`, `a0f90c6`, `b9e0a87`): Transformasi katalog alat menjadi grid 3 kolom, penambahan sistem Diskon (`0–100%`) & Bonus `+1 hari` gratis (sewa min. 2 hari), dukungan multi-alat, format input Rupiah otomatis (`RupiahVisualTransformation`), ikon tenda Beranda, penyesuaian denda keterlambatan menjadi tarif sewa 1 hari penuh, dan pembaruan skema/dokumentasi.

### Pertemuan 15 — QR Booking Pass, Verifikasi Wajib Kasir, Paket Otomatis, Laporan 6 Bulan & Notifikasi
- **Orientasi Portrait, QR Pass, Struk WA & Laporan** (`81b9517`, `447a00e`): Penguncian orientasi Portrait pada aplikasi & pemindai kamera QR (`PortraitCaptureActivity`), kartu QR Booking Pass (`CK-...`), Struk Digital + bagikan WhatsApp, dan Laporan Pendapatan dengan grafik batang 6 bulan terakhir.
- **Paket Otomatis, Notifikasi In-App & Riwayat 2 Tingkat** (`aaf71eb`, `dd9a48c`, `b909c95`, `b4afc3b`, `0c22fb3`, `6958a4c`): Fitur Paket Otomatis ringkas (input angka manual jumlah orang & durasi), pengurutan kategori `Lainnya` di posisi paling kanan, Pusat Notifikasi In-App (`GET /api/notifications`), animasi sliding bottom bar dengan Beranda di kiri, dialog konfirmasi pengajuan sewa + redirect otomatis ke detail, serta tampilan riwayat sewa vertikal 2 tingkat per tanggal/bulan/tahun.
- **Verifikasi Wajib QR/Kode Booking & Anti-Kebocoran** (`5c09f74`, `bb3e417`, `a6a3c3f`, `e3aad19`, `513a09d`): Aturan wajib verifikasi QR/Kode Booking (`POST /api/rentals/:id/verify-booking`) untuk pesanan dari aplikasi Penyewa (input manual kasir otomatis terverifikasi), penyamaran QR & kode booking di sisi Admin sebelum verifikasi, serta sinkronisasi dokumen SRS PDF.

### Pertemuan 16 — Mode Siang/Malam, Audit Validasi & Keamanan Penuh, serta Perombakan UI/UX
- **Tema Adaptif & Kategori Lainnya** (`4103ded`, `cd68bc8`): Implementasi tema Mode Siang/Malam (default mengikuti sistem HP, tersimpan di DataStore) serta penambahan seed kategori `Lainnya` di database.
- **Audit Validasi, RBAC & Live E2E Testing** (`f644cae`): Penutupan kebocoran `booking_code` pada notifikasi Admin, pengetatan guard status & verifikasi pada endpoint unggah foto (`pickup-photo` / `return-photo`), sinkronisasi panjang karakter seluruh form dengan Kamus Data SRS, perbaikan bug bonus hari ganda saat edit sewa, proteksi rute RBAC Android, serta pengujian live E2E penuh (`14/14` lulus).
- **Perombakan Visual UI/UX & Sakelar Tema Ringkas** (`24327d1`, `c8f0824`): Peningkatan kedalaman visual dengan hero siluet pegunungan, kartu statistik bergradien + watermark, tombol CTA api unggun berdimensi, floating pill bottom dock, animasi pegas taktil (`pressScale`), serta sakelar kapsul kecil Siang/Malam di Top Bar.

### Checklist Kebutuhan (SRS)

- [x] FR-01 Register · [x] FR-02 Login · [x] FR-03 Refresh token, Profil & Logout
- [x] FR-04 CRUDS Alat · [x] FR-05 CRUDS Kategori · [x] FR-06 CRUDS Pelanggan
- [x] FR-07 CRUDS Penyewaan · [x] FR-08 CRUDS Pengguna
- [x] FR-09 Hitung biaya · [x] FR-10 Stok otomatis · [x] FR-11 Denda 1 hari penuh
- [x] FR-12 Status sewa + penanda Terlambat · [x] FR-13 Validasi · [x] FR-14 File storage · [x] FR-15 Dashboard, Laporan 6 Bulan & Notifikasi
- [x] FR-16 QR Booking Pass & Verifikasi Wajib · [x] FR-17 Struk Digital & WA · [x] FR-18 Paket Otomatis · [x] FR-19 Diskon & Bonus Hari

