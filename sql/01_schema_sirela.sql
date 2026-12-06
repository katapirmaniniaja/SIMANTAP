-- ============================================================================
-- SIRELA - Skema Basis Data
-- Sistem Informasi Reservasi Lapangan Futsal
-- DBMS    : MySQL 8.x / MariaDB 10.4+ (Laragon)
--
-- Pemetaan pewarisan: SINGLE TABLE INHERITANCE pada tabel `reservasi`
--   Reservasi (abstract) + ReservasiReguler + ReservasiMember
--   dibedakan oleh kolom diskriminator `jenis_reservasi`.
--
-- Interface Jadwal dipetakan ke dua tabel:
--   * reservasi      -> Reservasi
--   * blokir_jadwal  -> BlokirJadwal
-- Keduanya memiliki lapangan, tanggal, jam_mulai, dan jam_selesai sehingga
-- pengecekan bentrok dapat dilakukan seragam di Java.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS sirela
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sirela;

-- Urutan drop harus dari child ke parent (FK).
DROP VIEW IF EXISTS v_jadwal_harian;
DROP TABLE IF EXISTS blokir_jadwal;
DROP TABLE IF EXISTS reservasi;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS lapangan;

-- ----------------------------------------------------------------------------
-- 1. LAPANGAN
--    Kelas domain: Lapangan
-- ----------------------------------------------------------------------------
    CREATE TABLE lapangan (
        id_lapangan     INT UNSIGNED    NOT NULL AUTO_INCREMENT,
        nama            VARCHAR(80)     NOT NULL,
        jenis           ENUM('SINTETIS', 'RUMPUT', 'VINYL') NOT NULL,
        tarif_per_jam   INT UNSIGNED    NOT NULL,
        aktif           BOOLEAN         NOT NULL DEFAULT TRUE,

        PRIMARY KEY (id_lapangan),
        CONSTRAINT uq_lapangan_nama UNIQUE (nama),
        CONSTRAINT chk_lapangan_tarif CHECK (tarif_per_jam > 0)
    ) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- 2. PELANGGAN
--    Kelas domain: Pelanggan
-- ----------------------------------------------------------------------------
CREATE TABLE pelanggan (
    id_pelanggan    INT UNSIGNED    NOT NULL AUTO_INCREMENT,
    nama            VARCHAR(80)     NOT NULL,
    no_hp           VARCHAR(20)     NOT NULL,
    email           VARCHAR(120)    NULL,
    tipe            ENUM('REGULER', 'MEMBER') NOT NULL DEFAULT 'REGULER',

    PRIMARY KEY (id_pelanggan),
    CONSTRAINT uq_pelanggan_no_hp UNIQUE (no_hp)
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- 3. RESERVASI  (single table inheritance)
--    Kelas domain: Reservasi (abstract), ReservasiReguler, ReservasiMember
--
--    | Kolom                              | Reguler | Member |
--    |------------------------------------|---------|--------|
--    | id_reservasi, id_pelanggan, ...    |    v    |   v    |
--    | jenis_reservasi (diskriminator)    | REGULER | MEMBER |
--    | total_biaya                        | tarif   | -10%   |
--
--    total_biaya dihitung di Java agar aturan bisnis tetap satu sumber
--    (bukan diduplikasi di SQL), lalu disimpan sebagai snapshot saat transaksi.
-- ----------------------------------------------------------------------------
CREATE TABLE reservasi (
    id_reservasi    INT UNSIGNED    NOT NULL AUTO_INCREMENT,
    id_pelanggan    INT UNSIGNED    NOT NULL,
    id_lapangan     INT UNSIGNED    NOT NULL,
    tanggal         DATE            NOT NULL,
    jam_mulai       TIME            NOT NULL,
    jam_selesai     TIME            NOT NULL,
    jenis_reservasi ENUM('REGULER', 'MEMBER') NOT NULL,
    status          ENUM('MENUNGGU', 'DIKONFIRMASI', 'SELESAI', 'DIBATALKAN')
                                    NOT NULL DEFAULT 'MENUNGGU',
    total_biaya     INT UNSIGNED    NOT NULL DEFAULT 0,
    catatan         VARCHAR(255)    NULL,
    dibuat_pada     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diperbarui_pada DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id_reservasi),
    CONSTRAINT fk_reservasi_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_reservasi_lapangan
        FOREIGN KEY (id_lapangan) REFERENCES lapangan (id_lapangan)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_reservasi_jam CHECK (jam_selesai > jam_mulai),
    INDEX idx_reservasi_jadwal (tanggal, jam_mulai, jam_selesai),
    INDEX idx_reservasi_lapangan (id_lapangan),
    INDEX idx_reservasi_pelanggan (id_pelanggan),
    INDEX idx_reservasi_status (status)
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- 4. BLOKIR_JADWAL
--    Kelas domain: BlokirJadwal (implementasi lain dari interface Jadwal)
--    Dipakai untuk perawatan lapangan, acara internal, atau hari libur.
-- ----------------------------------------------------------------------------
CREATE TABLE blokir_jadwal (
    id_blokir       INT UNSIGNED    NOT NULL AUTO_INCREMENT,
    id_lapangan     INT UNSIGNED    NOT NULL,
    tanggal         DATE            NOT NULL,
    jam_mulai       TIME            NOT NULL,
    jam_selesai     TIME            NOT NULL,
    alasan          VARCHAR(120)    NOT NULL,

    PRIMARY KEY (id_blokir),
    CONSTRAINT fk_blokir_lapangan
        FOREIGN KEY (id_lapangan) REFERENCES lapangan (id_lapangan)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_blokir_jam CHECK (jam_selesai > jam_mulai),
    INDEX idx_blokir_jadwal (tanggal, jam_mulai, jam_selesai)
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Data contoh
-- ----------------------------------------------------------------------------
INSERT INTO lapangan (nama, jenis, tarif_per_jam, aktif) VALUES
    ('Lapangan A', 'SINTETIS', 120000, TRUE),
    ('Lapangan B', 'RUMPUT',   100000, TRUE),
    ('Lapangan C', 'VINYL',     90000, TRUE);

INSERT INTO pelanggan (nama, no_hp, email, tipe) VALUES
    ('Budi Santoso', '081200000001', 'budi@example.com', 'REGULER'),
    ('Sari Dewi',    '081200000002', 'sari@example.com', 'MEMBER'),
    ('Andi Pratama', '081200000003', NULL,               'REGULER');

INSERT INTO reservasi
    (id_pelanggan, id_lapangan, tanggal, jam_mulai, jam_selesai,
     jenis_reservasi, status, total_biaya, catatan)
VALUES
    (1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '19:00:00', '21:00:00',
     'REGULER', 'DIKONFIRMASI', 240000, 'Latihan rutin'),
    (2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '21:00:00', '23:00:00',
     'MEMBER', 'MENUNGGU', 216000, 'Member'),
    (3, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '18:00:00', '20:00:00',
     'REGULER', 'MENUNGGU', 200000, NULL),
    (1, 3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:00:00', '17:00:00',
     'REGULER', 'DIBATALKAN', 90000, 'Batal karena hujan');

INSERT INTO blokir_jadwal (id_lapangan, tanggal, jam_mulai, jam_selesai, alasan) VALUES
    (3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '10:00:00',
     'Perawatan permukaan lapangan');

-- ----------------------------------------------------------------------------
-- 6. View bantu untuk jadwal harian, laporan, dan ekspor CSV.
--    Reservasi yang dibatalkan tidak ditampilkan.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW v_jadwal_harian AS
SELECT
    r.tanggal,
    l.nama          AS lapangan,
    r.jam_mulai,
    r.jam_selesai,
    'RESERVASI'     AS sumber,
    r.jenis_reservasi,
    p.nama          AS pelanggan,
    r.status,
    r.total_biaya,
    r.catatan
FROM reservasi r
JOIN lapangan l  ON l.id_lapangan = r.id_lapangan
JOIN pelanggan p ON p.id_pelanggan = r.id_pelanggan
WHERE r.status <> 'DIBATALKAN'
UNION ALL
SELECT
    b.tanggal,
    l.nama,
    b.jam_mulai,
    b.jam_selesai,
    'BLOKIR',
    NULL,
    NULL,
    'BLOKIR',
    0,
    b.alasan
FROM blokir_jadwal b
JOIN lapangan l ON l.id_lapangan = b.id_lapangan
ORDER BY tanggal, lapangan, jam_mulai;

-- ----------------------------------------------------------------------------
-- 7. Catatan transaksi pembuatan reservasi (dijalankan DAO pada CP2)
--
--   START TRANSACTION;
--   -- 1. Cek bentrok di Java atau query berikut:
--   SELECT COUNT(*) FROM reservasi
--    WHERE id_lapangan = ?
--      AND tanggal = ?
--      AND status <> 'DIBATALKAN'
--      AND jam_mulai < ?   -- jam_selesai baru
--      AND jam_selesai > ?; -- jam_mulai baru
--   -- 2. Jika 0, insert reservasi:
--   INSERT INTO reservasi
--       (id_pelanggan, id_lapangan, tanggal, jam_mulai, jam_selesai,
--        jenis_reservasi, status, total_biaya, catatan)
--   VALUES (?, ?, ?, ?, ?, ?, 'MENUNGGU', ?, ?);
--   COMMIT;
--
-- Jika bentrok atau insert gagal -> ROLLBACK.
-- ----------------------------------------------------------------------------
