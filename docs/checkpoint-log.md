# Log Checkpoint SIRELA

Dokumen ini mencatat bukti progres setiap checkpoint. Isi tanggal, commit hash,
dan hasil demo singkat. Jangan menulis klaim yang belum benar-benar berjalan.

> **Catatan pivot:** sampai 20 November 2026 proyek ini bernama SIMANTAP
> (manajemen tugas dan produktivitas). Karena tema belum dikumpulkan ke dosen,
> pada 27 November 2026 domain diganti menjadi **SIRELA — Sistem Informasi
> Reservasi Lapangan Futsal**. Repositori dan riwayat Git tetap sama; kode,
> SQL, dan dokumen lama diganti. Commit lama tetap ada sebagai jejak proses.

---

## Minggu 10 — Fondasi & Administrasi

**Tanggal:** 7–8 November 2026, diperbarui 27 November 2026
**Fokus:** administrasi, repositori, class diagram, skema database
**Checkpoint berikutnya:** Minggu 11 — OOP inti (CP1)

### Checklist

- [ ] Judul proyek tercatat di spreadsheet kelas (menunggu persetujuan tema baru)
- [ ] Class diagram diunggah ke e-learning/sianakdara
- [x] Repositori Git lokal dibuat
- [x] `.gitignore` mencegah `target/`, IDE, dan `db.properties` masuk repo
- [x] Struktur package MVC dibuat
- [x] Skema SQL empat tabel + view + data contoh dibuat
- [x] SQL dijalankan di MySQL 8.4.3 Laragon
- [x] Constraint `CHECK` diuji: kombinasi kolom tidak valid ditolak
- [x] README lima bagian dibuat
- [x] `pom.xml` dengan Java 17, Connector/J, dan JUnit 5 dibuat
- [x] Remote GitHub ditambahkan dan commit pertama di-push
- [ ] Tautan repositori dicatat di spreadsheet/e-learning

**Repositori:** https://github.com/katapirmaniniaja/SIRELA

### Bukti Teknis

| Item | Hasil |
|---|---|
| Database | `sirela` dibuat |
| Tabel | `lapangan`, `pelanggan`, `reservasi`, `blokir_jadwal` |
| View | `v_jadwal_harian` (reservasi aktif + blokir) |
| Data contoh | 3 lapangan, 3 pelanggan, 4 reservasi, 1 blokir |
| Uji constraint | `INSERT` dengan `jam_selesai <= jam_mulai` ditolak (`ERROR 3819`, `chk_reservasi_jam`) |
| Uji transaksi | Insert reservasi + blokir, lalu `ROLLBACK`: reservasi 5 → 4, blokir tetap 1 |
| Uji query bentrok | Slot 20:00–22:00 pada Lapangan A menghasilkan 2 bentrok; slot bersambung 17:00–19:00 menghasilkan 0 |
| Build | Maven 3.9.11, `mvn -DskipTests package` berhasil (`target/sirela.jar`) |
| Versi MySQL | 8.4.3 |

### Catatan

- Server MySQL Laragon dinyalakan manual untuk validasi.
- Kolom `jam_mulai` dan `jam_selesai` memakai tipe `TIME`, tanggal memakai
  `DATE`, sehingga tidak ada konversi zona waktu yang rumit.
- `total_biaya` dihitung di Java lalu disimpan sebagai snapshot saat transaksi.
  Aturan bisnis tetap satu sumber, tidak diduplikasi di SQL.
- Skema lama SIMANTAP dihapus dari repo; salinannya tetap ada di riwayat Git.

### Commit

| Hash | Pesan | Isi |
|---|---|---|
| `b680fda` | `chore: inisialisasi proyek SIMANTAP minggu 10` | struktur, SQL, README, class diagram, pom, roadmap |
| `d04f480` | `feat: selesaikan checkpoint 1 domain model dan demo CLI` | CP1 versi SIMANTAP (arsip) |
| `b0fbbc5` | `docs: catat bukti checkpoint 1` | log versi SIMANTAP (arsip) |
| `e0e695b` | `refactor: ganti domain menjadi SIRELA reservasi lapangan` | kode, SQL, dokumen, test SIRELA |

---

## Minggu 11 — Checkpoint 1: OOP Inti

**Tanggal:** 9–15 November 2026 (domain SIRELA selesai 27 November 2026)
**Fokus:** abstract class, turunan, interface, collection, exception, unit test

### Checklist

- [x] `Reservasi` abstract + dua turunan (`Reguler`, `Member`)
- [x] Interface `Jadwal` dipakai dua kelas (`Reservasi`, `BlokirJadwal`)
- [x] `List<Reservasi>` + `Map<Lapangan, List<Reservasi>>`
- [x] Comparator/lambda jadwal
- [x] `SirelaException` + tiga turunan
- [x] Demo CLI tanpa GUI dan tanpa database
- [x] Minimal 5 unit test lulus

### Bukti

| Item | Hasil |
|---|---|
| Test | `mvn test` → **27 test**, 0 gagal, 0 error |
| Demo CLI | `java -jar target/sirela.jar` → `RUN_EXIT=0`, 10 bagian tampil |
| Build | `mvn -DskipTests package` → `BUILD_EXIT=0` |
| Commit | `e0e695b` — `refactor: ganti domain menjadi SIRELA reservasi lapangan` |

### Rincian Test

| File | Jumlah | Cakupan |
|---|---|---|
| `ReservasiTest` | 11 | biaya reguler/member, diskon, validasi jam/lapangan/tanggal, alur status, pembatalan |
| `JadwalTest` | 8 | irisan, jam mulai sama, bersambung, containment, beda lapangan/tanggal, blokir, durasi |
| `JadwalCollectionsTest` | 8 | cek bentrok, pengecualian diri sendiri, sorting, grouping, pendapatan, filter, jadwal aktif |

### Rincian Komponen

| Komponen | Keterangan |
|---|---|
| `Reservasi` | abstract, implementasi `Jadwal`, validasi, transisi status, `hitungTarifDasar()` |
| `ReservasiReguler` | total = tarif × durasi |
| `ReservasiMember` | total = tarif × durasi × 90%, wajib pelanggan MEMBER |
| `BlokirJadwal` | implementasi kedua `Jadwal`, untuk perawatan/acara |
| `Lapangan`, `Pelanggan` | data master + enum jenis/tipe |
| `JadwalComparator` | urut tanggal → jam mulai → nama lapangan |
| `JadwalCollections` | cek bentrok, sorting, grouping, total pendapatan, filter |
| `SirelaException` | induk + `ValidasiReservasiException`, `JadwalBentrokException`, `DataTidakDitemukanException` |
| `DemoCheckpoint1` | demo polimorfisme, interface, bentrok, batas bersambung, status, exception |
| `App` | entry point JAR (`com.sirela.App`) |

**Catatan:** tidak ada `instanceof` di loop koleksi. Pemeriksaan bentrok bekerja
pada interface `Jadwal`, dan perhitungan biaya bekerja lewat override
`hitungTotalBiaya()`. Aturan interval memakai setengah terbuka, sehingga
19:00–21:00 dan 21:00–22:00 tidak dianggap bentrok.

---

## Minggu 12 — Checkpoint 2

**Tanggal:** 28 November–7 Desember 2026
**Fokus:** JDBC, DAO, PreparedStatement, transaksi, integration test

### Checklist

- [x] `DatabaseConnection` membaca `src/main/resources/db.properties`
- [x] CRUD lapangan, pelanggan, reservasi, blokir
- [x] Mapping polimorfik `ResultSet` → `ReservasiReguler` / `ReservasiMember`
- [x] Semua query memakai `PreparedStatement`
- [x] Transaksi pembuatan reservasi + cek bentrok + rollback
- [x] Integration test DAO (4 kasus)
- [x] Filter reservasi per lapangan/status dan update blokir
- [x] Data bertahan setelah proses aplikasi ditutup
- [x] Commit CP2 (`1d2435b`)

### Bukti

| Item | Hasil |
|---|---|
| Koneksi | `DatabaseConnectionTest` → `MySQL`, katalog `sirela` |
| Test | `mvn test` → **32 test**, 0 gagal, 0 error (28 CP1 + 4 DAO) |
| Transaksi — slot kosong | Reservasi 10:00–12:00 tersimpan, `total_biaya = 200000` |
| Transaksi — bentrok | Reservasi 11:00–13:00 ditolak `JadwalBentrokException`; jumlah baris tetap |
| Transaksi — bersambung | Reservasi 12:00–13:00 diterima (interval setengah terbuka) |
| Transaksi — blokir | Reservasi 09:00–11:00 vs blokir 08:00–10:00 ditolak |
| Snapshot harga member | 2 jam × Rp100.000 × 90% = Rp180.000 tersimpan di kolom `total_biaya` |
| Idempotensi test | `ReservasiDAOTest` dijalankan dua kali berturut-turut, keduanya lulus |
| Filter reservasi | `getReservasiByLapangan(1)` → 2 baris, semuanya lapangan 1; `getReservasiByStatus(MENUNGGU)` → 2 baris, semuanya MENUNGGU |
| CRUD blokir | insert → update jam 07:00–08:00 menjadi 07:30–09:00 + alasan baru → delete, sisa 0 |
| Build akhir | `mvn clean test` → **32 test**, BUILD SUCCESS |
| Kebersihan data | Setelah dua run: reservasi 4, blokir 1, lapangan 3, pelanggan 3 (sama dengan seed) |
| Commit | `1d2435b` — `feat(dao): lengkapi CP2 dengan transaksi reservasi dan integration test` |

### Komponen

| Komponen | Keterangan |
|---|---|
| `DatabaseConnection` | Utility statis, memuat properti sekali, `DriverManager.getConnection()` |
| `LapanganDAOImpl` | CRUD + filter jenis, generated key |
| `PelangganDAOImpl` | CRUD + filter tipe + cari nama |
| `ReservasiDAOImpl` | CRUD, filter tanggal/pelanggan/lapangan/status, `buatReservasi` transaksional |
| `BlokirJadwalDAOImpl` | Insert, delete, list, filter tanggal |
| `ResultSet` mapping | `switch (jenis_reservasi)` → subclass yang tepat |
| `DatabaseException` | Membungkus `SQLException` menjadi `SirelaException` |

### Catatan

- Pengecekan bentrok dilakukan di dalam transaksi yang sama dengan insert,
  memakai koneksi yang sama (`autoCommit(false)` → `commit`/`rollback`).
- Batasan yang diketahui: `SELECT` pengecekan belum memakai `FOR UPDATE`,
  sehingga dua proses bersamaan secara teori bisa lolos cek. Untuk aplikasi
  admin satu pengguna ini diterima dan dicatat sebagai batasan.
- `total_biaya` dihitung di Java lalu disimpan sebagai snapshot, sehingga
  perubahan tarif di kemudian hari tidak mengubah nilai reservasi lama.

---

## Minggu 13 — Checkpoint 3

**Tanggal:** 30 November–9 Desember 2026
**Fokus:** Swing, controller, validasi, end-to-end

### Checklist

- [x] `MainFrame` + panel lapangan/pelanggan/reservasi/jadwal
- [x] CRUD lapangan dan pelanggan lewat GUI
- [x] Dialog reservasi dengan pratinjau biaya dan validasi
- [x] Sorting tabel dan filter tanggal pada jadwal harian
- [x] `JadwalBentrokException` ditangkap dan ditampilkan sebagai dialog
- [x] Status dan total biaya ter-refresh setelah aksi
- [x] `view` hanya bergantung pada `controller` dan `model`

### Bukti

| Item | Hasil |
|---|---|
| Struktur | Satu `MainFrame`, empat panel, satu dialog reservasi |
| Controller | `LapanganController`, `PelangganController`, `ReservasiController`, `JadwalController` |
| Alur simpan | View → controller → DAO → MySQL (tidak ada `java.sql` di view) |
| Bentrok | Dialog peringatan khusus, data tidak tersimpan (transaksi DAO) |
| Build | `mvn clean compile` → BUILD SUCCESS |
| Smoke test JAR | `java -jar target/sirela.jar` berjalan tanpa error saat start |
| Verifikasi GUI manual | Dilakukan saat review akhir (CRUD, bentrok, status) |

**Catatan:** bukti di atas berasal dari kompilasi, peluncuran JAR, dan review
kode. Uji klik-per-klik end-to-end perlu direkam saat sesi review.

---

## Minggu 14 — Checkpoint 4

**Tanggal:** 2–9 Desember 2026
**Fokus:** Strategy, SwingWorker CSV, JUnit, JAR, dokumentasi

### Checklist

- [x] Strategy Pattern + komentar tiga kalimat + dua skenario
- [x] Ekspor CSV via `SwingWorker` (progress bar + tombol dinonaktifkan)
- [x] Minimal 5 unit test (2 batas, 1 gagal, 1 strategi, 1 koleksi)
- [x] JavaDoc lima method penting
- [x] README final + class diagram final
- [x] JAR `target/sirela.jar` dapat dijalankan
- [x] GitHub Release `v1.0.0` + JAR:
      https://github.com/katapirmaniniaja/SIRELA/releases/tag/v1.0.0

### Bukti

| Item | Hasil |
|---|---|
| Test | `mvn clean test` → **40 test**, 0 gagal, 0 error |
| Strategi | Reguler Rp240.000, member Rp216.000, turnamen Rp276.000 (2 jam × Rp120.000) |
| CSV | `CsvExporterTest`: header, escaping, progres 1..2, kegagalan tulis |
| JAR | `mvn clean package` → BUILD SUCCESS; `java -jar target/sirela.jar` berjalan |
| Build | `target/sirela.jar` (shaded, termasuk Connector/J) |
| Release | `v1.0.0` dipublikasikan: https://github.com/katapirmaniniaja/SIRELA/releases/tag/v1.0.0 |

### Rincian Test Tambahan

| File | Jumlah | Cakupan |
|---|---|---|
| `StrategiBiayaTest` | 5 | reguler, member 90 menit, turnamen, tiga hasil berbeda, delegasi `ReservasiMember` |
| `CsvExporterTest` | 3 | header + dua baris data, escaping kutip/titik koma, `IOException` folder tidak ada |

**Catatan:** `CsvExporter.tulis()` menerima `IntConsumer` untuk progres sehingga
dapat diuji tanpa Swing. `JadwalPanel` memanggilnya dari `doInBackground()` dan
memperbarui progress bar lewat `publish`/`process`.

---

## Minggu 15 — Demo Day

**Tanggal:** 7–13 Desember 2026

### Checklist

- [x] Data demo wajar (3 lapangan, 5 pelanggan, 12 reservasi, 2 blokir)
- [x] Lima screenshot (tersedia 7 file di `docs/screenshots/`)
- [x] Thumbnail 1200 x 630 (`docs/thumbnail-sirela.png`)
- [ ] Video maksimal tiga menit
- [ ] Entri showcase
- [ ] Latihan presentasi tujuh menit (panduan: `docs/demo-script.md`)
- [ ] Repo bersih dan tag rilis tersedia
