-- ============================================================================
-- SIRELA - Data Demo untuk Demo Day
-- Jalankan SETELAH sql/01_schema_sirela.sql.
--
-- Tujuan: melengkapi data contoh menjadi minimal
--   3 lapangan, 5 pelanggan, 12 reservasi (10 aktif), 2 blokir.
--
-- Skrip ini idempoten: aman dijalankan berulang kali. Penanda unik disimpan
-- pada kolom `catatan` reservasi dan `alasan` blokir dengan awalan `demo:`.
-- Semua tanggal relatif terhadap CURDATE() agar demo selalu relevan.
-- ============================================================================

USE sirela;

START TRANSACTION;

-- ----------------------------------------------------------------------------
-- 1. Dua pelanggan tambahan (total menjadi 5).
--    no_hp bertanda unik, sehingga NOT EXISTS mencegah duplikasi.
-- ----------------------------------------------------------------------------
INSERT INTO pelanggan (nama, no_hp, email, tipe)
SELECT 'Dewi Lestari', '081200000004', 'dewi@example.com', 'MEMBER'
WHERE NOT EXISTS (
    SELECT 1 FROM pelanggan WHERE no_hp = '081200000004'
);

INSERT INTO pelanggan (nama, no_hp, email, tipe)
SELECT 'Rizky Pratama', '081200000005', 'rizky@example.com', 'REGULER'
WHERE NOT EXISTS (
    SELECT 1 FROM pelanggan WHERE no_hp = '081200000005'
);

-- ----------------------------------------------------------------------------
-- 2. Delapan reservasi tambahan (total menjadi 12, 11 aktif).
--    Harga sudah dihitung sesuai aturan Strategy:
--      Lapangan A Rp120.000/jam, B Rp100.000/jam, C Rp90.000/jam
--      member = tarif dasar - 10%.
--    Slot tidak beririsan dengan data seed maupun blokir demo.
-- ----------------------------------------------------------------------------
INSERT INTO reservasi
    (id_pelanggan, id_lapangan, tanggal, jam_mulai, jam_selesai,
     jenis_reservasi, status, total_biaya, catatan)
SELECT
    p.id_pelanggan,
    l.id_lapangan,
    DATE_ADD(CURDATE(), INTERVAL d.hari DAY),
    d.jam_mulai,
    d.jam_selesai,
    d.jenis,
    d.status,
    d.biaya,
    d.catatan
FROM (
    SELECT '081200000004' AS no_hp, 'Lapangan A' AS lapangan,
           3 AS hari, '08:00:00' AS jam_mulai, '10:00:00' AS jam_selesai,
           'MEMBER' AS jenis, 'DIKONFIRMASI' AS status, 216000 AS biaya,
           'demo: latihan pagi member' AS catatan
    UNION ALL
    SELECT '081200000005', 'Lapangan B',
           3, '10:00:00', '12:00:00',
           'REGULER', 'MENUNGGU', 200000,
           'demo: futsal kantor'
    UNION ALL
    SELECT '081200000001', 'Lapangan C',
           3, '13:00:00', '15:00:00',
           'REGULER', 'DIKONFIRMASI', 180000,
           'demo: latihan rutin'
    UNION ALL
    SELECT '081200000002', 'Lapangan A',
           3, '16:00:00', '18:00:00',
           'MEMBER', 'MENUNGGU', 216000,
           'demo: sparring member'
    UNION ALL
    SELECT '081200000003', 'Lapangan B',
           4, '09:00:00', '11:00:00',
           'REGULER', 'DIKONFIRMASI', 200000,
           'demo: turnamen internal'
    UNION ALL
    SELECT '081200000004', 'Lapangan C',
           4, '11:00:00', '13:00:00',
           'MEMBER', 'MENUNGGU', 162000,
           'demo: akademi anak'
    UNION ALL
    SELECT '081200000005', 'Lapangan A',
           4, '19:00:00', '21:00:00',
           'REGULER', 'DIKONFIRMASI', 240000,
           'demo: liga malam'
    UNION ALL
    SELECT '081200000001', 'Lapangan B',
           4, '21:00:00', '23:00:00',
           'REGULER', 'MENUNGGU', 200000,
           'demo: sewa komunitas'
) AS d
JOIN pelanggan p ON p.no_hp = d.no_hp
JOIN lapangan l ON l.nama = d.lapangan
WHERE NOT EXISTS (
    SELECT 1 FROM reservasi r WHERE r.catatan = d.catatan
);

-- ----------------------------------------------------------------------------
-- 3. Satu blokir tambahan (total menjadi 2).
--    Berada di Lapangan B pukul 08:00-10:00, bersambung (tidak bentrok)
--    dengan reservasi demo pukul 10:00-12:00.
-- ----------------------------------------------------------------------------
INSERT INTO blokir_jadwal
    (id_lapangan, tanggal, jam_mulai, jam_selesai, alasan)
SELECT
    l.id_lapangan,
    DATE_ADD(CURDATE(), INTERVAL 3 DAY),
    '08:00:00',
    '10:00:00',
    'demo: perawatan lampu lapangan'
FROM lapangan l
WHERE l.nama = 'Lapangan B'
  AND NOT EXISTS (
      SELECT 1 FROM blokir_jadwal b
      WHERE b.alasan = 'demo: perawatan lampu lapangan'
  );

COMMIT;

-- ----------------------------------------------------------------------------
-- 4. Verifikasi cepat.
-- ----------------------------------------------------------------------------
SELECT 'lapangan' AS tabel, COUNT(*) AS jumlah FROM lapangan
UNION ALL SELECT 'pelanggan', COUNT(*) FROM pelanggan
UNION ALL SELECT 'reservasi', COUNT(*) FROM reservasi
UNION ALL SELECT 'blokir_jadwal', COUNT(*) FROM blokir_jadwal;

SELECT tanggal, lapangan, jam_mulai, jam_selesai, sumber, status
FROM v_jadwal_harian
WHERE tanggal >= DATE_ADD(CURDATE(), INTERVAL 1 DAY)
ORDER BY tanggal, lapangan, jam_mulai;
