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

**Repositori:** https://github.com/katapirmaniniaja/SIMANTAP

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

**Tanggal:** 28–29 November 2026
**Fokus:** JDBC, DAO, PreparedStatement, transaksi

### Checklist

- [ ] `DatabaseConnection`
- [ ] CRUD lapangan, pelanggan, reservasi, blokir
- [ ] `ReservasiMapper` polimorfik
- [ ] Transaksi pembuatan reservasi + rollback
- [ ] Data bertahan setelah aplikasi ditutup

### Bukti

| Item | Hasil |
|---|---|
| CRUD | _diisi_ |
| Transaksi | _diisi_ |
| Commit | _diisi_ |

---

## Minggu 13 — Checkpoint 3

**Tanggal:** 30 November–1 Desember 2026
**Fokus:** Swing, controller, validasi, end-to-end

### Checklist

- [ ] `MainFrame` + panel lapangan/pelanggan/reservasi/jadwal
- [ ] CRUD lewat GUI
- [ ] Sorting dan filter
- [ ] Exception bentrok ditangkap dan ditampilkan
- [ ] Status dan total biaya ter-refresh

### Bukti

| Item | Hasil |
|---|---|
| Alur end-to-end | _diisi_ |
| Screenshot | _diisi_ |
| Commit | _diisi_ |

---

## Minggu 14 — Checkpoint 4

**Tanggal:** 2–4 Desember 2026
**Fokus:** Strategy, SwingWorker CSV, JUnit, JAR, dokumentasi

### Checklist

- [ ] Strategy Pattern + komentar tiga kalimat + dua skenario
- [ ] Ekspor CSV via `SwingWorker`
- [ ] Minimal 5 unit test (2 batas, 1 gagal)
- [ ] JavaDoc lima method
- [ ] README final + class diagram final
- [ ] JAR + GitHub Release

### Bukti

| Item | Hasil |
|---|---|
| Test | _diisi_ |
| JAR | _diisi_ |
| CSV | _diisi_ |
| Release | _diisi_ |

---

## Minggu 15 — Demo Day

**Tanggal:** 7–13 Desember 2026

### Checklist

- [ ] Data demo wajar
- [ ] Lima screenshot
- [ ] Thumbnail 1200 x 630
- [ ] Video maksimal tiga menit
- [ ] Entri showcase
- [ ] Latihan presentasi tujuh menit
- [ ] Repo bersih dan tag rilis tersedia
