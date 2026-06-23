# Studio Musik Booking

Aplikasi desktop untuk mengelola studio musik dan booking pelanggan. Login menggunakan akun Google — tidak perlu registrasi atau password manual.

## Tech Stack

| Komponen    | Versi  |
| ----------- | ------ |
| Java        | 17     |
| JavaFX      | 21     |
| MySQL       | 8.3+   |
| Maven       | 3.9+   |
| Gson        | 2.10.1 |
| dotenv-java | 3.0    |

## Cara Menjalankan

### 1. Clone & masuk ke folder project

```bash
git clone [url-repository]
cd [nama-project]
```

### 2. Setup database

```bash
mysql -u root -p < database/schema.sql
```

### 3. Setup environment variables

Buat file `.env` di root project:

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=studio_booking_db
DB_USERNAME=root
DB_PASSWORD=your_password

CLIENT_ID=your_google_client_id
CLIENT_SECRET=your_google_client_secret
```

### 4. Jalankan aplikasi

```bash
mvn clean javafx:run
```

---

## Setup Google OAuth2

Aplikasi menggunakan **Google OAuth2 Authorization Code + PKCE** (desktop flow).

1. Buka [Google Cloud Console](https://console.cloud.google.com)
2. Buat project → **APIs & Services** → **Credentials**
3. Klik **Create Credentials** → **OAuth client ID**
4. Pilih tipe: **Desktop app**
5. Salin `Client ID` dan `Client Secret` ke file `.env`
6. Di halaman **OAuth consent screen**:
   - Jika status masih **Testing**, tambahkan email penguji di tab **Test users**

> Port loopback (`127.0.0.1`) otomatis diizinkan untuk tipe Desktop app — tidak perlu mendaftarkan redirect URI secara manual.

---

## Fitur

- **Login Google** — Klik "Sign in with Google", browser terbuka, selesai. Tidak ada register atau reset password.
- **Multi-tenant** — Setiap akun Google punya data studio & booking sendiri. Beda akun = data terpisah.
- **Dashboard** — 7 kartu ringkasan (Booking Hari Ini, On Booking, Selesai, Dibatalkan, Studio Aktif, Pendapatan Hari Ini, Total Pendapatan) plus tabel 5 booking terbaru.
- **Profil** — Klik nama user di sidebar untuk melihat info profil dari akun Google (nama, email, Google ID).
- **Kelola Studio** — Tambah, edit, hapus studio dengan pencarian real-time dan validasi nama duplikat.
- **Booking Studio** — Halaman terpadu yang mencakup:
  - **Tabel Booking** — Daftar booking dengan kolom Customer, Studio, Tanggal, Jam, Durasi, Total Biaya, Status, dan Aksi.
  - **Filter & Pencarian** — Filter tanggal, studio, status, dan pencarian nama customer secara real-time.
  - **Tambah / Edit Booking** — Dialog popup dengan perhitungan biaya otomatis dan validasi overlap jadwal.
  - **Ubah Status Inline** — ComboBox status langsung di tabel dengan dialog konfirmasi.
  - **Hapus Booking** — Dialog konfirmasi dengan peringatan khusus jika booking masih aktif.
- **Jadwal** — Lihat jadwal booking per studio dan per tanggal.

---

## Struktur Project

```
project-root/
├── .env
├── .gitignore
├── README.md
├── pom.xml
├── database/
│   └── schema.sql
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java
        │   └── com/studiobooking/
        │       ├── Main.java
        │       ├── auth/
        │       │   ├── GoogleOAuthService.java   ← orkestrasi flow OAuth2
        │       │   ├── LoopbackReceiver.java     ← server loopback 127.0.0.1
        │       │   ├── PkceUtil.java             ← PKCE S256 + state generator
        │       │   ├── GoogleProfile.java        ← DTO hasil login (record)
        │       │   ├── GoogleTokenResponse.java
        │       │   └── GoogleUserInfo.java
        │       ├── controller/
        │       │   ├── LoginController.java
        │       │   ├── DashboardController.java
        │       │   ├── DashboardContentController.java
        │       │   ├── StudioController.java
        │       │   ├── BookingController.java
        │       │   ├── JadwalController.java
        │       │   └── ProfileController.java
        │       ├── dao/
        │       │   ├── UserDAO.java    ← upsertByGoogleId (create or update)
        │       │   ├── StudioDAO.java  ← owner-scoped queries
        │       │   └── BookingDAO.java ← owner-scoped queries
        │       ├── model/
        │       │   ├── User.java       ← id, googleId, email, fullName, pictureUrl
        │       │   ├── Studio.java
        │       │   └── Booking.java
        │       ├── exception/
        │       │   ├── AuthenticationException.java
        │       │   └── DataAccessException.java
        │       └── util/
        │           ├── EnvConfig.java
        │           ├── DatabaseConnection.java
        │           └── DialogHelper.java
        └── resources/
            ├── fxml/
            │   ├── login.fxml
            │   ├── dashboard.fxml
            │   ├── dashboard_content.fxml
            │   ├── studio.fxml
            │   ├── booking.fxml
            │   └── jadwal.fxml
            └── css/
                └── style.css
```

---

## Troubleshooting

| Masalah | Solusi |
| ------- | ------ |
| Browser tidak terbuka saat login | Pastikan ada browser default di sistem |
| "Login Gagal" setelah consent Google | Jalankan ulang `mysql -u root -p < database/schema.sql` (schema belum ter-migrasi) |
| Error `CLIENT_ID` / `CLIENT_SECRET` | Pastikan file `.env` ada di root project dan sudah terisi |
| Consent screen minta persetujuan berulang | Tambahkan email Anda ke **Test users** di OAuth consent screen |
| Port loopback ditolak firewall | Tipe **Desktop app** di Google Console sudah mengizinkan `127.0.0.1` secara otomatis |
