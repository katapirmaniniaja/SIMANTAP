# ROADMAP SIRELA — Minggu 10 s.d. 15

> Status saat ini: **Checkpoint 4 selesai** (GUI, Strategy, CSV, 40 test, JAR).
> Tanggal 27 November 2026 domain resmi dipivot dari SIMANTAP (manajemen tugas)
> ke SIRELA (reservasi lapangan futsal) karena tema lama belum dikumpulkan ke
> dosen. Rilis GitHub `v1.0.0` menunggu review akhir.
>
> Kalender asli: CP1 = 9–15 Nov, CP2 = 16–22 Nov, CP3 = 23–29 Nov,
> CP4 = 30 Nov–6 Des, Demo Day = 7–13 Des 2026. Karena pivot, CP2–CP4
> dipadatkan seperti pada tabel di bawah.

---

## 0. Prinsip Eksekusi

1. **Checkpoint dulu, penyempurnaan kemudian.** Setiap tahap harus punya demo
   yang bisa dijalankan.
2. **Satu commit = satu unit kerja kecil.** Jangan menumpuk sampai akhir minggu.
3. **Layer tidak boleh bocor.** `view` tidak boleh import `java.sql`/`dao`;
   `model` tidak boleh import Swing/SQL.
4. **Aturan biaya dan bentrok wajib bebas Swing.** Semua di `model`/`util`.
5. **Siapkan buffer 1 hari** untuk bug dan revisi dosen.
6. **Rekam bukti checkpoint**: screenshot, commit hash, dan catatan singkat.

---

## 1. Critical Path

```text
Minggu 10  : administrasi + repo + skema SQL + class diagram
Minggu 11  : hierarki Reservasi + interface Jadwal + collection + exception -> CP1
Minggu 12  : JDBC + DAO + CRUD + transaksi reservasi                        -> CP2
Minggu 13  : Swing + controller + aplikasi end-to-end                      -> CP3
Minggu 14  : Strategy + SwingWorker CSV + JUnit + JAR + README              -> CP4
Minggu 15  : screenshot, thumbnail, video, showcase, latihan demo
```

Jangan mengerjakan GUI sebelum DAO stabil. Jangan mengerjakan Strategy sebelum
perhitungan biaya dasar lulus unit test.

---

## 2. Ringkasan Mingguan (setelah pivot)

| Minggu | Tanggal | Fokus | Bukti Checkpoint | Status |
|---|---|---|---|---|
| 10 | 7–8 Nov | Administrasi, repo, SQL, class diagram | Link repo + commit pertama | Selesai (SQL diperbarui 27 Nov) |
| 11 | 9–15 Nov | OOP inti, collection, exception, unit test | Demo CLI + 27 test lulus | **Selesai 27 Nov** |
| 12 | 28–29 Nov | JDBC DAO, CRUD, transaksi reservasi | 32 test lulus, rollback terbukti, data seed utuh | **Selesai** |
| 13 | 30 Nov–1 Des | Swing, controller, validasi, end-to-end | Aplikasi admin berjalan | **Selesai** |
| 14 | 2–4 Des | Strategy, SwingWorker CSV, JUnit, JAR | 40 test lulus, CSV, JAR | **Selesai (rilis menunggu review)** |
| 15 | 7–13 Des | Showcase & demo | 5 screenshot, video, presentasi | Rencana |

---

## 3. Rincian per Minggu

### Minggu 10 — Fondasi & Administrasi

- [x] Repo GitHub, `.gitignore`, struktur paket MVC.
- [x] Skema SQL empat tabel + view + data contoh.
- [x] Constraint `CHECK` diuji di MySQL 8.4.3.
- [x] Transaksi rollback diuji.
- [x] `pom.xml` Java 17, Connector/J, JUnit 5.
- [ ] Tautan repo dicatat di spreadsheet/e-learning (setelah tema baru disetujui).

### Minggu 11 — Checkpoint 1: OOP Inti

- [x] `Reservasi` abstract: field umum, `hitungTotalBiaya()` abstract.
- [x] `ReservasiReguler`: tarif normal.
- [x] `ReservasiMember`: diskon 10% + validasi tipe pelanggan.
- [x] Interface `Jadwal` dipakai `Reservasi` dan `BlokirJadwal`.
- [x] `Lapangan`, `Pelanggan`, `BlokirJadwal` sebagai kelas domain.
- [x] Hierarki `SirelaException` + 3 turunan, termasuk `JadwalBentrokException`.
- [x] `List<Reservasi>` + `Comparator`/lambda untuk urut jadwal.
- [x] `Map<Lapangan, List<Reservasi>>` untuk pengelompokan.
- [x] Cek bentrok tanpa `instanceof` di loop koleksi.
- [x] Demo CLI 10 bagian.
- [x] 27 unit test lulus (termasuk batas bentrok/bersambung).

**Definition of Done:** `mvn test` lulus; demo CLI berjalan; tidak ada
`instanceof` di kode pemroses koleksi.

### Minggu 12 — Checkpoint 2: JDBC & DAO

**Tujuan:** data benar-benar tersimpan di MySQL dan bertahan setelah aplikasi
ditutup.

- [x] `db.properties` + `DatabaseConnection` (utility statis, tanpa hardcode password).
- [x] `LapanganDAO` + impl: CRUD + filter jenis.
- [x] `PelangganDAO` + impl: CRUD + cari berdasarkan nama.
- [x] `ReservasiDAO` + impl: CRUD, filter tanggal/pelanggan/lapangan/status.
- [x] `BlokirJadwalDAO` + impl: CRUD lengkap (insert, update, delete, list, filter tanggal).
- [x] `ReservasiMapper`: `ResultSet` → objek polimorfik berdasarkan `jenis_reservasi`.
- [x] Semua query memakai `PreparedStatement`.
- [x] Transaksi pembuatan reservasi: cek bentrok + insert dalam satu
      `Connection` dengan `autoCommit(false)`; `rollback` bila gagal.
- [x] Uji persistensi: data tetap ada setelah proses JVM ditutup (dibuktikan
      lewat uji manual dan integration test).
- [x] Perbarui README: cara setup database dan koneksi.

**Definition of Done:** CRUD berjalan lewat kode, transaksi tidak meninggalkan
data setengah jadi, exception SQL dibungkus menjadi `SirelaException`.

### Minggu 13 — Checkpoint 3: Swing End-to-End

**Tujuan:** admin bisa memakai aplikasi dari awal sampai akhir tanpa CLI.

- [x] `MainFrame` dengan tab/panel: Lapangan, Pelanggan, Reservasi, Jadwal Harian.
- [x] `LapanganPanel`: tabel + tombol tambah/edit/hapus.
- [x] `PelangganPanel`: CRUD + penanda member.
- [x] `ReservasiDialog`: pilih pelanggan, lapangan, tanggal, jam; tampilkan biaya
      otomatis; validasi sebelum menyimpan.
- [x] `JadwalPanel`: daftar slot per tanggal, termasuk blokir.
- [x] Controller menghubungkan view ↔ DAO; view tidak menyentuh SQL.
- [x] Sorting jadwal via `TableRowSorter`; filter lapangan/tanggal.
- [x] Aksi simpan menangkap `JadwalBentrokException` dan menampilkan dialog jelas.
- [x] Refresh otomatis tabel setelah transaksi.
- [x] UI dasar rapi: layout, ukuran minimum, konfirmasi hapus.

**Definition of Done:** alur "tambah reservasi → bentrok ditolak → jadwal tampil →
status berubah" berjalan penuh lewat GUI, input salah tidak mematikan aplikasi.

### Minggu 14 — Checkpoint 4: Pattern, Multithreading, Test, Rilis

- [x] Strategy Pattern: `StrategiBiaya`, `TarifRegulerStrategy`,
      `DiskonMemberStrategy`, `BiayaTurnamenStrategy`.
- [x] Komentar 3 kalimat di atas kelas Strategy: alasan + **2 skenario nyata**.
- [x] `SwingWorker` untuk ekspor CSV jadwal/laporan: progress bar, disable tombol,
      `publish/process`, penanganan `IOException` di `done()`.
- [x] Ekspor memakai daftar jadwal yang tampil; header dan escaping benar.
- [x] Genapkan 5+ kasus JUnit: 2 nilai batas, 1 keadaan gagal, 1 strategi berbeda,
      1 comparator/collection.
- [x] JavaDoc minimal 5 method penting.
- [x] README final + class diagram final.
- [x] Build JAR: `mvn clean package`; uji `java -jar target/sirela.jar`.
- [ ] GitHub Release `v1.0.0` + upload JAR (tag `v1.0.0` sudah di-push; tinggal
      membuat release dan mengunggah `target/sirela.jar`).
- [x] `docs/checkpoint-log.md` diperbarui.

**Definition of Done:** dosen bisa menjalankan JAR, 5 test hijau, ekspor CSV
berjalan di background, komentar pattern bisa dijelaskan.

### Minggu 15 — Demo Day

- [x] Data wajar: 3 lapangan, 5 pelanggan, 12 reservasi, 2 blokir
      (`sql/02_data_demo.sql`).
- [ ] 5 screenshot: daftar reservasi, form tambah, bentrok ditolak, jadwal harian,
      proses ekspor CSV. Enam screenshot sudah ada di `docs/screenshots/`;
      tinggal screenshot proses ekspor.
- [x] Thumbnail 1200 × 630 px (`docs/thumbnail-sirela.png`).
- [ ] Video demo maksimal 3 menit.
- [ ] Kirim entri showcase kategori Desktop Application.
- [ ] Latihan presentasi 7 menit (panduan: `docs/demo-script.md`).
- [x] Siapkan jawaban: mengapa `Reservasi` abstract, mengapa interface `Jadwal`,
      di mana polimorfisme, mengapa single-table inheritance, bagaimana cek
      bentrok, bagaimana transaksi menjaga konsistensi, mengapa `SwingWorker`.
- [x] Repo bersih, tag rilis tersedia.

---

## 4. Rencana Commit per Minggu

| Minggu | Minimal commit | Contoh pesan |
|---|---|---|
| 10 | 3 | `chore: init repo`, `feat(db): skema sirela`, `docs: class diagram` |
| 11 | 6 | `feat(model): Reservasi abstract`, `feat(model): member diskon`, `test: bentrok` |
| 12 | 8 | `feat(dao): lapangan CRUD`, `feat(dao): transaksi reservasi` |
| 13 | 10 | `feat(view): MainFrame`, `feat(controller): simpan reservasi` |
| 14 | 8 | `feat(strategy): diskon member`, `feat(export): SwingWorker CSV` |
| 15 | 3 | `docs: screenshot & video`, `docs: finalisasi README` |

Gunakan prefix `feat/fix/test/docs/chore/refactor`. Jangan commit `target/`,
password database, atau file CSV hasil ekspor.

---

## 5. Matriks Uji JUnit Minimal

| No | Kasus | Jenis | Ekspektasi |
|---|---|---|---|
| 1 | Reservasi reguler 2 jam | normal | Rp240.000 pada tarif Rp120.000/jam |
| 2 | Reservasi member 2 jam | normal | Rp216.000 (diskon 10%) |
| 3 | Member dengan pelanggan reguler | gagal | `ValidasiReservasiException` |
| 4 | Slot bersambung 19–21 dan 21–22 | batas | tidak bentrok |
| 5 | Slot beririsan 19–21 dan 20–22 | batas | `JadwalBentrokException` |
| 6 | Reservasi vs blokir perawatan | batas | bentrok |
| 7 | Jam selesai ≤ jam mulai | gagal | exception validasi, bukan crash |
| 8 | Comparator jadwal | collection | urut tanggal + jam |
| 9 | Total pendapatan | collection | reservasi batal tidak dihitung |
| 10 | Strategi biaya berbeda (CP4) | strategi | hasil berbeda dan dapat dijelaskan |

Minimal 5 wajib; tabel di atas memberi nilai lebih saat tanya jawab.

---

## 6. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Pivot di akhir November | CP2–CP4 mepet | Scope inti: tanpa login/payment gateway |
| GUI memakan waktu | CP3 mundur | Satu `JFrame` + 4 panel, tanpa animasi |
| Cek bentrok hanya di Java | Data ganda saat dua admin | Transaksi + query cek bentrok di DAO |
| Zona waktu `TIME`/`DATE` | Jam bergeser | Simpan `LocalDate`/`LocalTime`, tanpa konversi zona |
| Koneksi DB hardcode | repo tidak aman | `db.properties` di `.gitignore` |
| Ekspor freeze | nilai multithreading gagal | Wajib `SwingWorker` |
| Test bercampur Swing | test tidak bisa jalan | Logika di `model`/`util` |
| Tidak bisa menjelaskan kode | nilai demo turun | Latihan menjelaskan per method |

---

## 7. Checklist Akhir Sebelum Demo

- [x] Semua syarat teknis bisa ditunjukkan satu per satu.
- [x] Tidak ada `instanceof` di loop pemroses koleksi.
- [x] Tidak ada `catch` kosong.
- [x] CRUD GUI benar-benar menulis ke MySQL.
- [x] Cek bentrok berjalan di GUI dan tidak menyimpan data ganda.
- [x] Ekspor CSV berjalan dengan progress dan tidak membekukan UI.
- [x] 5+ JUnit lulus, termasuk 2 batas dan 1 gagal.
- [x] Strategy punya komentar 3 kalimat + 2 skenario.
- [x] JavaDoc 5 method, README 5 bagian, class diagram final.
- [x] JAR bisa dijalankan `java -jar`.
- [ ] 5 screenshot + thumbnail + video + entri showcase.
- [x] Atribusi AI ditulis di komentar kode dan README.
