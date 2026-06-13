# Studio Musik Booking

## Overview
Sistem Manajemen Booking Studio Musik adalah aplikasi desktop berbasis Java yang dirancang untuk membantu pengelola studio musik dalam mengelola operasional harian secara efisien. Sistem ini mengotomatisasi proses autentikasi pengguna, pengelolaan data studio, pencatatan booking pelanggan, penyajian jadwal booking secara visual, serta perhitungan biaya sewa secara otomatis.

Aplikasi menggunakan **JavaFX** untuk antarmuka grafis dan **MySQL** sebagai sistem manajemen basis data, terintegrasi melalui **JDBC**. Dengan arsitektur MVC dan pola DAO, aplikasi ini modular, mudah dipelihara, dan siap untuk dikembangkan lebih lanjut.

## Tech Stack
- **Java** 17+
- **JavaFX** 21.0+
- **MySQL** 8.3+
- **JDBC** (mysql-connector-j 8.3+)
- **dotenv-java** 3.0+
- **Maven** 3.9+

## Prerequisites
Sebelum menjalankan aplikasi, pastikan sudah terinstal:
- JDK 17
- MySQL Server 8
- Maven 3 (atau gunakan IDE)
- IDE (opsional): IntelliJ IDEA / NetBeans / VS Code

## Konfigurasi & Instalasi

### 1. Clone Repository
```bash
git clone [url-repository]
cd [nama-project]
```

### 2. Setup Database
Jalankan script SQL untuk membuat database dan tabel:
```bash
mysql -u root -p < database/schema.sql
```
Atau jalankan script SQL secara manual di MySQL Workbench / phpMyAdmin.

### 3. Setup Environment Variables
```bash
cp .env.example .env
```
Edit file `.env` dan sesuaikan nilai-nilainya dengan konfigurasi MySQL di komputer Anda:
- `DB_HOST` — hostname MySQL (default: localhost)
- `DB_PORT` — port MySQL (default: 3306)
- `DB_NAME` — nama database (default: studio_booking_db)
- `DB_USERNAME` — username MySQL (default: root)
- `DB_PASSWORD` — password MySQL

### 4. Menjalankan Aplikasi
```bash
mvn clean javafx:run
```

**Jika menggunakan IDE (IntelliJ/NetBeans):**
Buka project di IDE, lalu jalankan class `com.studiobooking.Main`.

## Struktur Proyek
```
project-root/
├── .env.example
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
        │       ├── model/
        │       │   ├── User.java
        │       │   ├── Studio.java
        │       │   └── Booking.java
        │       ├── dao/
        │       │   ├── UserDAO.java
        │       │   ├── StudioDAO.java
        │       │   └── BookingDAO.java
        │       ├── controller/
        │       │   ├── LoginController.java
        │       │   ├── RegisterController.java
        │       │   ├── DashboardController.java
        │       │   ├── DashboardContentController.java
        │       │   ├── StudioController.java
        │       │   ├── BookingController.java
        │       │   ├── JadwalController.java
        │       │   └── StatusController.java
        │       └── util/
        │           ├── EnvConfig.java
        │           ├── DialogHelper.java
        │           └── DatabaseConnection.java
        └── resources/
            ├── fxml/
            │   ├── login.fxml
            │   ├── register.fxml
            │   ├── dashboard.fxml
            │   ├── dashboard_content.fxml
            │   ├── studio.fxml
            │   ├── booking.fxml
            │   ├── jadwal.fxml
            │   └── status.fxml
            └── css/
                └── style.css
```

## Fitur
- **Autentikasi** — Register dan Login untuk keamanan akses
- **Dashboard** — Ringkasan data studio, booking hari ini, on booking, dan total pendapatan
- **Kelola Studio** — Tambah, ubah, hapus, dan lihat data studio dengan pencarian
- **Booking Studio** — Buat booking dengan perhitungan biaya otomatis
- **Jadwal Booking** — Lihat dan filter jadwal booking berdasarkan studio dan tanggal
- **Kelola Status** — Ubah status booking (On Booking / Selesai / Dibatalkan)

## Troubleshooting
| Masalah | Solusi |
|---------|--------|
| `Connection refused` | Pastikan MySQL server sudah berjalan dan port sesuai `.env` |
| `Unknown database` | Pastikan database sudah dibuat dengan menjalankan SQL DDL script di `database/schema.sql` |
| `.env file not found` | Pastikan file `.env` ada di root project (salin dari `.env.example`) |
| `Access denied for user` | Cek username dan password di file `.env` |
| JavaFX runtime error | Pastikan JavaFX SDK ter-include di module path (gunakan `mvn javafx:run`) |
