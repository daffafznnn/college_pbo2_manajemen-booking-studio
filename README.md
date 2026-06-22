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
- **Dashboard** — Ringkasan studio aktif, booking hari ini, status on booking, dan total pendapatan.
- **Kelola Studio** — Tambah, edit, hapus studio dengan validasi nama duplikat.
- **Booking** — Buat booking dengan perhitungan biaya otomatis dan cek jadwal bentrok.
- **Jadwal** — Lihat jadwal booking per studio dan per tanggal.
- **Kelola Status** — Ubah status booking: On Booking → Selesai / Dibatalkan.

---

## Struktur Project

```text
src/main/java/com/studiobooking/
├── Main.java
├── auth/
│   ├── GoogleOAuthService.java   ← orkestrasi flow OAuth2
│   ├── LoopbackReceiver.java     ← server loopback 127.0.0.1
│   ├── PkceUtil.java             ← PKCE S256 + state generator
│   ├── GoogleProfile.java        ← DTO hasil login (record)
│   ├── GoogleTokenResponse.java  ← DTO token dari Google
│   └── GoogleUserInfo.java       ← DTO userinfo dari Google
├── controller/
│   ├── LoginController.java
│   ├── DashboardController.java
│   ├── StudioController.java
│   ├── BookingController.java
│   ├── JadwalController.java
│   └── StatusController.java
├── dao/
│   ├── UserDAO.java    ← upsertByGoogleId (create or update)
│   ├── StudioDAO.java  ← owner-scoped queries
│   └── BookingDAO.java ← owner-scoped queries
├── model/
│   ├── User.java       ← id, googleId, email, fullName, pictureUrl
│   ├── Studio.java
│   └── Booking.java
├── exception/
│   ├── AuthenticationException.java
│   └── DataAccessException.java
└── util/
    ├── EnvConfig.java
    ├── DatabaseConnection.java
    └── DialogHelper.java
```

---
