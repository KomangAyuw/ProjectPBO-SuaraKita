-- Skema untuk instalasi baru. Tabel versi lama perlu dimigrasikan terpisah.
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
);

CREATE TABLE IF NOT EXISTS anggota (
    id_anggota INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nra VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS pemilihan (
    id_pemilihan INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nama_pemilihan VARCHAR(150) NOT NULL,
    periode VARCHAR(20) NOT NULL,
    waktu_mulai DATETIME NOT NULL,
    waktu_selesai DATETIME NOT NULL,
    durasi_memilih INT UNSIGNED NOT NULL DEFAULT 120 COMMENT 'Durasi sesi dalam detik',
    status ENUM('belum_dimulai','dibuka','ditutup') NOT NULL DEFAULT 'belum_dimulai',
    mode_status ENUM('otomatis','manual') NOT NULL DEFAULT 'otomatis',
    hasil_dirilis BOOLEAN NOT NULL DEFAULT FALSE,
    waktu_rilis DATETIME NULL,
    CONSTRAINT chk_jadwal CHECK (waktu_selesai > waktu_mulai),
    CONSTRAINT chk_durasi CHECK (durasi_memilih > 0),
    CONSTRAINT chk_rilis CHECK (
        (hasil_dirilis = 0 AND waktu_rilis IS NULL) OR
        (hasil_dirilis = 1 AND waktu_rilis IS NOT NULL AND status = 'ditutup')
    )
);

CREATE TABLE IF NOT EXISTS kandidat (
    id_kandidat INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_pemilihan INT UNSIGNED NOT NULL,
    nomor_urut INT UNSIGNED NOT NULL,
    nama_ketua VARCHAR(100) NOT NULL,
    visi TEXT NOT NULL,
    misi TEXT NOT NULL,
    rekap_kerja_nyata TEXT,
    foto_path VARCHAR(255),
    CONSTRAINT uq_nomor_kandidat UNIQUE (id_pemilihan, nomor_urut),
    CONSTRAINT uq_kandidat_pemilihan UNIQUE (id_pemilihan, id_kandidat),
    CONSTRAINT chk_nomor_urut CHECK (nomor_urut > 0),
    CONSTRAINT fk_kandidat_pemilihan FOREIGN KEY (id_pemilihan) REFERENCES pemilihan(id_pemilihan) ON DELETE RESTRICT ON UPDATE RESTRICT
);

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
);

CREATE TABLE IF NOT EXISTS kode_akses (
    id_kode INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_anggota INT UNSIGNED NOT NULL,
    id_pemilihan INT UNSIGNED NOT NULL,
    id_admin INT UNSIGNED NOT NULL,
    kode_hash VARCHAR(255) NOT NULL,
    waktu_dibuat DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_kadaluarsa DATETIME GENERATED ALWAYS AS (waktu_dibuat + INTERVAL 5 MINUTE) STORED,
    waktu_digunakan DATETIME NULL,
    status ENUM('AKTIF','DIGUNAKAN','HANGUS','KADALUARSA') NOT NULL DEFAULT 'AKTIF',
    -- Sebelum menerbitkan kode baru, perbarui status kode lama yang sudah kedaluwarsa.
    kunci_aktif VARCHAR(25) GENERATED ALWAYS AS
        (CASE WHEN status = 'AKTIF' THEN CONCAT(id_anggota, '-', id_pemilihan) ELSE NULL END) STORED,
    CONSTRAINT chk_penggunaan_kode CHECK (
        (status = 'DIGUNAKAN' AND waktu_digunakan IS NOT NULL
         AND waktu_digunakan >= waktu_dibuat AND waktu_digunakan < waktu_kadaluarsa)
        OR (status <> 'DIGUNAKAN' AND waktu_digunakan IS NULL)
    ),
    CONSTRAINT uq_kode_aktif UNIQUE (kunci_aktif),
    CONSTRAINT fk_kode_admin FOREIGN KEY (id_admin) REFERENCES admin(id_admin),
    CONSTRAINT fk_kode_hak FOREIGN KEY (id_anggota, id_pemilihan)
        REFERENCES hak_pilih(id_anggota, id_pemilihan)
);

CREATE TABLE IF NOT EXISTS suara (
    id_suara INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_pemilihan INT UNSIGNED NOT NULL,
    id_kandidat INT UNSIGNED NOT NULL,
    CONSTRAINT fk_suara_pemilihan FOREIGN KEY (id_pemilihan) REFERENCES pemilihan(id_pemilihan),
    CONSTRAINT fk_suara_kandidat FOREIGN KEY (id_pemilihan, id_kandidat)
        REFERENCES kandidat(id_pemilihan, id_kandidat)
);

CREATE OR REPLACE VIEW v_partisipasi_pemilihan AS
SELECT p.id_pemilihan, COUNT(h.id_hak_pilih) AS total_anggota,
       COUNT(CASE WHEN h.berhak_memilih THEN 1 END) AS total_berhak,
       COUNT(CASE WHEN h.berhak_memilih AND h.sudah_memilih THEN 1 END) AS sudah_memilih,
       COUNT(CASE WHEN h.berhak_memilih AND NOT h.sudah_memilih THEN 1 END) AS belum_memilih,
       COALESCE(ROUND(100 * AVG(CASE WHEN h.berhak_memilih THEN h.sudah_memilih END), 2), 0)
           AS persentase_partisipasi
FROM pemilihan p LEFT JOIN hak_pilih h ON h.id_pemilihan = p.id_pemilihan
GROUP BY p.id_pemilihan;

-- Rekap sementara untuk dashboard panitia dan grafik setelah voting.
CREATE OR REPLACE VIEW v_quick_count AS
SELECT k.id_pemilihan, k.id_kandidat, k.nomor_urut, k.nama_ketua,
       COUNT(s.id_suara) AS total_suara
FROM kandidat k
LEFT JOIN suara s ON s.id_pemilihan = k.id_pemilihan AND s.id_kandidat = k.id_kandidat
GROUP BY k.id_pemilihan, k.id_kandidat, k.nomor_urut, k.nama_ketua;

CREATE OR REPLACE VIEW v_hasil_pemilihan AS
SELECT q.* FROM v_quick_count q JOIN pemilihan p ON p.id_pemilihan = q.id_pemilihan
WHERE p.status = 'ditutup' AND p.hasil_dirilis = TRUE;

