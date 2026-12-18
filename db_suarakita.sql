CREATE DATABASE IF NOT EXISTS db_suarakita
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_suarakita;

CREATE TABLE IF NOT EXISTS admin (
    id_admin INT UNSIGNED NOT NULL DEFAULT 1,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_admin),
    CONSTRAINT chk_admin_tunggal CHECK (id_admin = 1)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS anggota (
    id_anggota INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nra VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pemilihan (
    id_pemilihan INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nama_pemilihan VARCHAR(150) NOT NULL,
    periode VARCHAR(20) NOT NULL,
    waktu_mulai DATETIME NOT NULL,
    waktu_selesai DATETIME NOT NULL,
    durasi_memilih INT UNSIGNED NOT NULL COMMENT 'Detik; ditetapkan admin saat membuat pemilihan',
    status ENUM('belum_dimulai','dibuka','ditutup') NOT NULL DEFAULT 'belum_dimulai',
    mode_status ENUM('otomatis','manual') NOT NULL DEFAULT 'otomatis',
    hasil_dirilis BOOLEAN NOT NULL DEFAULT FALSE,
    waktu_rilis DATETIME NULL,
    CONSTRAINT chk_jadwal CHECK (waktu_selesai > waktu_mulai),
    CONSTRAINT chk_durasi CHECK (durasi_memilih > 0),
    CONSTRAINT chk_rilis CHECK ((hasil_dirilis = 0 AND waktu_rilis IS NULL) OR (hasil_dirilis = 1 AND waktu_rilis IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS paslon (
    id_paslon INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_pemilihan INT UNSIGNED NOT NULL,
    nomor_urut INT UNSIGNED NOT NULL,
    nama_ketua VARCHAR(100) NOT NULL,
    visi TEXT NOT NULL,
    misi TEXT NOT NULL,
    rekap_kerja_nyata TEXT,
    foto VARCHAR(255),
    CONSTRAINT uq_nomor_paslon UNIQUE (id_pemilihan, nomor_urut),
    CONSTRAINT chk_nomor_urut CHECK (nomor_urut > 0),
    CONSTRAINT fk_paslon_pemilihan FOREIGN KEY (id_pemilihan) REFERENCES pemilihan(id_pemilihan) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS hak_pilih (
    id_hak_pilih INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_anggota INT UNSIGNED NOT NULL,
    id_pemilihan INT UNSIGNED NOT NULL,
    berhak_memilih BOOLEAN NOT NULL DEFAULT TRUE,
    sudah_memilih BOOLEAN NOT NULL DEFAULT FALSE,
    alasan_pemblokiran VARCHAR(255),
    CONSTRAINT uq_hak_pilih UNIQUE (id_anggota, id_pemilihan),
    CONSTRAINT fk_hak_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_hak_pemilihan FOREIGN KEY (id_pemilihan) REFERENCES pemilihan(id_pemilihan) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kode_akses (
    id_kode INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_anggota INT UNSIGNED NOT NULL,
    id_pemilihan INT UNSIGNED NOT NULL,
    kode VARCHAR(20) NOT NULL,
    status ENUM('ACTIVE','USED') NOT NULL DEFAULT 'ACTIVE',
    kunci_aktif VARCHAR(25) GENERATED ALWAYS AS
        (CASE WHEN status = 'ACTIVE' THEN CONCAT(id_anggota, '-', id_pemilihan) ELSE NULL END) STORED,
    CONSTRAINT uq_kode UNIQUE (kode),
    CONSTRAINT uq_kode_aktif UNIQUE (kunci_aktif),
    CONSTRAINT fk_kode_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_kode_pemilihan FOREIGN KEY (id_pemilihan) REFERENCES pemilihan(id_pemilihan) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS suara (
    id_suara INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_paslon INT UNSIGNED NOT NULL,
    CONSTRAINT fk_suara_paslon FOREIGN KEY (id_paslon) REFERENCES paslon(id_paslon) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW v_hasil_pemilihan AS
SELECT p.id_pemilihan, p.id_paslon, p.nomor_urut, p.nama_ketua,
       COUNT(s.id_suara) AS total_suara
FROM paslon p LEFT JOIN suara s ON s.id_paslon = p.id_paslon
GROUP BY p.id_pemilihan, p.id_paslon, p.nomor_urut, p.nama_ketua;

CREATE OR REPLACE VIEW v_hasil_publik AS
SELECT h.* FROM v_hasil_pemilihan h
JOIN pemilihan p ON p.id_pemilihan = h.id_pemilihan
WHERE p.hasil_dirilis = TRUE;

