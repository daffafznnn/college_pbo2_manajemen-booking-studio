-- =============================================
-- DATABASE
-- =============================================
CREATE DATABASE IF NOT EXISTS studio_booking_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE studio_booking_db;

-- Drop in FK-safe order
DROP TABLE IF EXISTS booking;
DROP TABLE IF EXISTS studio;
DROP TABLE IF EXISTS user;

-- =============================================
-- TABLE: user  (Google OAuth identity)
-- =============================================
CREATE TABLE user (
  id          INT           AUTO_INCREMENT PRIMARY KEY,
  google_id   VARCHAR(255)  NOT NULL UNIQUE,
  email       VARCHAR(255)  NOT NULL UNIQUE,
  full_name   VARCHAR(255)  NOT NULL,
  picture_url VARCHAR(512)  NULL,
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: studio
-- =============================================
CREATE TABLE studio (
  id            INT           AUTO_INCREMENT PRIMARY KEY,
  user_id       INT           NOT NULL,
  nama_studio   VARCHAR(100)  NOT NULL,
  deskripsi     TEXT,
  tarif_per_jam DECIMAL(10,2) NOT NULL,
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_studio_user FOREIGN KEY (user_id)
    REFERENCES user(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_tarif_positif CHECK (tarif_per_jam > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: booking
-- =============================================
CREATE TABLE booking (
  id             INT            AUTO_INCREMENT PRIMARY KEY,
  user_id        INT            NOT NULL,
  nama_customer  VARCHAR(100)   NOT NULL,
  studio_id      INT            NOT NULL,
  tanggal        DATE           NOT NULL,
  jam_mulai      TIME           NOT NULL,
  jam_selesai    TIME           NOT NULL,
  durasi         INT            NOT NULL,
  total_biaya    DECIMAL(10,2)  NOT NULL,
  status         ENUM('On Booking','Selesai','Dibatalkan') NOT NULL DEFAULT 'On Booking',
  created_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_booking_user FOREIGN KEY (user_id)
    REFERENCES user(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_booking_studio FOREIGN KEY (studio_id)
    REFERENCES studio(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_durasi CHECK (durasi >= 1),
  CONSTRAINT chk_biaya  CHECK (total_biaya >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- INDEXES
-- =============================================
CREATE INDEX idx_booking_tanggal    ON booking(tanggal);
CREATE INDEX idx_booking_studio_id  ON booking(studio_id);
CREATE INDEX idx_booking_user_id    ON booking(user_id);
CREATE INDEX idx_studio_user_id     ON studio(user_id);
CREATE INDEX idx_booking_overlap    ON booking(studio_id, tanggal, status);
