# SIRELA

**Sistem Informasi Reservasi Lapangan Futsal**

Aplikasi desktop Java 17 berbasis Swing untuk mengelola lapangan futsal,
pelanggan, reservasi, dan pengecekan bentrok jadwal. Data disimpan di MySQL
melalui JDBC dengan pola DAO.

> Status: **Checkpoint 4 selesai** — GUI admin end-to-end (lapangan, pelanggan,
> reservasi, jadwal harian), Strategy Pattern untuk biaya, ekspor CSV di
> `SwingWorker`, dan 40 unit/integration test hijau. JAR `target/sirela.jar`
> sudah dapat dijalankan. Rilis: [v1.0.0](https://github.com/katapirmaniniaja/SIRELA/releases/tag/v1.0.0).
> Target demo: Minggu 15 (Demo Day).
>
> Repositori ini sebelumnya bernama SIMANTAP. Sejak Desember 2026 namanya
> diubah menjadi SIRELA; tautan lama otomatis dialihkan GitHub.

---

## 1. Deskripsi

SIRELA dipakai oleh admin/operator lapangan untuk:

- mencatat lapangan beserta tarif per jam,
- mencatat pelanggan reguler dan member,
- membuat reservasi pada tanggal dan jam tertentu,
- mencegah dua reservasi (atau reservasi dengan jadwal perawatan) menempati
  slot yang sama.

Reservasi dibagi menjadi dua jenis dengan aturan biaya berbeda:

- **Reguler** — total biaya = tarif lapangan × durasi.
- **Member** — total biaya = tarif lapangan × durasi × 90% (diskon 10%).

Pengecekan bentrok memakai interface `Jadwal`, sehingga reservasi dan blokir
jadwal diperlakukan sama tanpa `instanceof`. Status reservasi mengikuti alur
`MENUNGGU → DIKONFIRMASI → SELESAI`, dengan opsi `DIBATALKAN`.

---

## 2. Fitur

| Fitur | Keterangan | Status |
|---|---|---|
| CRUD lapangan | Nama, jenis permukaan, tarif per jam, status aktif | **Selesai (CP2)** |
| CRUD pelanggan | Nama, no. HP, email, tipe reguler/member | **Selesai (CP2)** |
| CRUD reservasi | Simpan, ubah status/catatan, filter tanggal/pelanggan/lapangan/status | **Selesai (CP2)** |
| CRUD blokir jadwal | Tambah, ubah, hapus, lihat, filter tanggal | **Selesai (CP2)** |
| Cek bentrok | Tolak slot yang beririsan dengan reservasi/blokir lain | **Selesai (domain + DAO)** |
| Transaksi reservasi | Cek bentrok + insert dalam satu transaksi, rollback bila gagal | **Selesai (CP2)** |
| Biaya otomatis | Rumus polimorfik reguler vs member, disimpan sebagai snapshot | **Selesai (domain + DAO)** |
| Status reservasi | Menunggu, dikonfirmasi, selesai, dibatalkan | **Selesai (domain + DAO)** |
| Blokir jadwal | Perawatan/acara internal ikut dicek bentrok | **Selesai (domain + DAO)** |
| Sorting jadwal | Urut tanggal, jam mulai, lalu lapangan | **Selesai (domain)** |
| Pengelompokan | `Map<Lapangan, List<Reservasi>>` | **Selesai (domain)** |
| GUI admin | Panel lapangan, pelanggan, reservasi, jadwal harian | **Selesai (CP3)** |
| Ekspor CSV | Jadwal harian via `SwingWorker` + progress bar | **Selesai (CP4)** |
| Strategy biaya | Reguler, diskon member, simulasi biaya turnamen | **Selesai (CP4)** |
| Validasi | Input salah ditangani exception, aplikasi tidak crash | **Selesai (domain)** |

---

## 3. Cara Menjalankan

### Prasyarat

- JDK 17 atau lebih baru (proyek dikompilasi dengan `--release 17`)
- MySQL 8.x / MariaDB 10.4+ (Laragon)
- Maven 3.9+ atau ekstensi Java di Visual Studio Code
- Git

### Langkah

1. Clone repositori:

   ```bash
   git clone https://github.com/katapirmaniniaja/SIRELA.git
   cd SIRELA
   ```

2. Buat database dan tabel:

   ```bash
   mysql -u root < sql/01_schema_sirela.sql
   ```

   Atau buka file `sql/01_schema_sirela.sql` di HeidiSQL/phpMyAdmin lalu
   jalankan seluruh isinya.

   Untuk data demo (3 lapangan, 5 pelanggan, 12 reservasi, 2 blokir),
   jalankan skrip tambahan:

   ```bash
   mysql -u root < sql/02_data_demo.sql
   ```

   Skrip demo bersifat idempoten, jadi aman dijalankan berulang kali.

3. Salin konfigurasi database:

   ```bash
   copy src\main\resources\db.properties.example src\main\resources\db.properties
   ```

   Sesuaikan `db.url`, `db.user`, dan `db.password` dengan Laragon Anda.
   File `db.properties` dibaca dari classpath, sehingga ikut masuk JAR dan
   tidak perlu disalin ke samping JAR.

4. Jalankan aplikasi:

   ```bash
   mvn clean package
   java -jar target/sirela.jar
   ```

   Saat pengembangan, kelas `com.sirela.App` dapat dijalankan langsung dari
   Visual Studio Code.

5. Jalankan unit test:

   ```bash
   mvn test
   ```

### Catatan

- `db.properties` tidak ikut di-commit karena berisi kredensial lokal.
- Skema SQL aman dijalankan ulang; tabel akan dibuat ulang dan data contoh
  dimuat kembali.
- Test DAO adalah *integration test*: MySQL harus hidup dan database `sirela`
  sudah dibuat, jika tidak `mvn test` akan gagal.
- Sejak CP3 aplikasi dijalankan lewat GUI Swing; demo CLI CP1 tetap tersedia
  melalui kelas `DemoCheckpoint1` untuk kebutuhan presentasi.

### Transaksi pembuatan reservasi

`ReservasiDAO.buatReservasi()` menjalankan urutan berikut pada satu
`Connection`:

```text
setAutoCommit(false)
  -> cek bentrok: reservasi aktif UNION blokir_jadwal
     (jam_mulai < selesai_baru AND jam_selesai > mulai_baru)
  -> jika bentrok: throw JadwalBentrokException, rollback
  -> insert reservasi (total_biaya dihitung polimorfik di Java)
  -> commit
catch (SirelaException | SQLException): rollback, lempar ulang
finally: setAutoCommit(true)
```

Pemeriksaan bentrok dan insert memakai koneksi yang sama, sehingga kegagalan
tidak meninggalkan data setengah jadi. Interval diperlakukan setengah
terbuka: 19:00–21:00 dan 21:00–22:00 tidak bentrok.

### Strategy Pattern untuk biaya

Aturan harga dipisahkan dari data reservasi melalui interface
`StrategiBiaya`:

| Strategi | Rumus | Dipakai oleh |
|---|---|---|
| `TarifRegulerStrategy` | tarif dasar | `ReservasiReguler` |
| `DiskonMemberStrategy` | tarif dasar − 10% | `ReservasiMember` |
| `BiayaTurnamenStrategy` | tarif dasar + 15% | tombol **Simulasi Strategi Biaya** di dialog reservasi |

Dua skenario nyata yang mendasari pemisahan ini: pelanggan member mendapat
diskon 10%, dan penyelenggara turnamen dikenai biaya tambahan 15% untuk wasit
serta penataan lapangan. Menambah aturan baru cukup membuat kelas strategi
baru tanpa mengubah `Reservasi`.

### Ekspor CSV dengan SwingWorker

Panel **Jadwal Harian** mengekspor jadwal yang sedang tampil ke file CSV
(`;` sebagai pemisah). Penulisan file berjalan di `SwingWorker`:

- tombol **Ekspor CSV** dinonaktifkan selama proses,
- `publish`/`process` memperbarui progress bar per baris,
- `done()` mengaktifkan tombol kembali dan menampilkan pesan berhasil/gagal,
- `IOException` dilaporkan sebagai dialog, bukan crash.

Logika penulisan berada di `util/CsvExporter` sehingga dapat diuji tanpa GUI.
Nilai yang mengandung `;`, kutip, atau baris baru dibungkus tanda kutip ganda.

### Pengujian

| Kelompok | Jumlah | Cakupan |
|---|---|---|
| `ReservasiTest` | 11 | biaya, diskon member, validasi, alur status |
| `JadwalTest` | 8 | irisan, bersambung, containment, blokir |
| `JadwalCollectionsTest` | 8 | cek bentrok koleksi, sorting, grouping, pendapatan |
| `DatabaseConnectionTest` | 1 | koneksi MySQL dan database aktif |
| `ReservasiDAOTest` | 4 | insert, rollback saat bentrok, bentrok blokir, harga member |
| `StrategiBiayaTest` | 5 | tarif reguler, diskon member, turnamen, strategi berbeda |
| `CsvExporterTest` | 3 | header, escaping, progres, kegagalan tulis |
| **Total** | **40** | lulus (`mvn clean test`, BUILD SUCCESS) |

Filter `getReservasiByLapangan`, `getReservasiByStatus`, dan
`BlokirJadwalDAO.updateBlokirJadwal` diverifikasi manual terhadap database:
hasil filter sesuai kriteria, dan update blokir mengubah jam serta alasan
tanpa mengganggu data lain.

---

## 4. Struktur Paket

```text
src/main/java/com/sirela/
├── App.java                  # entry point JAR
├── DemoCheckpoint1.java      # demo CLI CP1
├── config/                   # DatabaseConnection + pembacaan db.properties
├── model/                    # entitas domain + aturan bisnis (bebas Swing/SQL)
│   ├── Jadwal.java           # interface slot waktu
│   ├── Reservasi.java        # abstract class
│   ├── ReservasiReguler.java
│   ├── ReservasiMember.java
│   ├── BlokirJadwal.java
│   ├── Lapangan.java
│   └── Pelanggan.java
├── strategy/                 # StrategiBiaya + 3 implementasi (CP4)
├── exception/                # hierarki custom exception + DatabaseException
├── dao/                      # kontrak DAO: Lapangan, Pelanggan, Reservasi, Blokir
│   └── impl/                 # implementasi JDBC + PreparedStatement
├── controller/               # penghubung view dan dao (CP3)
├── view/                     # Swing: frame, panel, dialog (CP3)
│   ├── panel/
│   └── dialog/
└── util/                     # comparator, operasi koleksi, CsvExporter
```

Aturan ketergantungan:

```text
view -> controller -> dao -> MySQL
  |         |
  +---------+-> model
```

`view` tidak boleh mengimpor `java.sql` atau `dao`; `model` tidak boleh
mengimpor Swing maupun JDBC.

Dokumen pendukung:

- `sql/01_schema_sirela.sql` — DDL empat tabel + data contoh + view.
- `sql/02_data_demo.sql` — data demo tambahan yang idempoten.
- `docs/class-diagram.md` — class diagram dan penjelasan relasi.
- `docs/class-diagram.png` — gambar class diagram final (hasil ekspor Mermaid).
- `docs/demo-script.md` — alur demo 7 menit, daftar screenshot, dan tanya jawab.
- `docs/screenshots/` — screenshot aplikasi untuk demo.
- `docs/release-notes-v1.0.0.md` — catatan rilis.
- `docs/thumbnail-sirela.png` — thumbnail showcase 1200 × 630.
- `docs/make-thumbnail.ps1` — skrip pembuat thumbnail.
- `ROADMAP.md` — rencana Minggu 10 sampai 15.
- `docs/checkpoint-log.md` — catatan progres tiap checkpoint.

---

## 5. Atribusi AI

Proyek ini dikembangkan dengan bantuan AI generatif. Bagian yang dibantu AI
ditandai dengan komentar di atas kode terkait, misalnya:

```java
// Dibantu AI (OpenCode/DeepSeek): saran struktur method dan penanganan null.
```

Ringkasan penggunaan:

| Minggu | Bagian | Bantuan AI | Verifikasi mahasiswa |
|---|---|---|---|
| 10 | Skema SQL, struktur paket, roadmap, kerangka README | Saran rancangan dan penulisan awal | SQL dijalankan di MySQL 8.4, constraint diuji |
| 11 | Domain SIMANTAP (tugas/produktivitas) | Implementasi awal CP1 | 20 unit test lulus |
| 11 (revisi) | **Pivot ke SIRELA (reservasi lapangan)** | Penulisan ulang model, SQL, dokumen, dan test | SQL dijalankan ulang, constraint & rollback diuji, 27 test lulus |
| 12 | JDBC, DAO, transaksi (CP2) | Panduan kontrak method dan review kode; implementasi ditulis mahasiswa | 32 test lulus, rollback diuji manual, data seed utuh setelah test |
| 13 | GUI Swing + controller (CP3) | Kerangka panel, dialog, dan alur controller | CRUD lewat GUI, bentrok ditolak dengan dialog, tabel refresh |
| 14 | Strategy, CSV, test (CP4) | Saran struktur strategi dan `SwingWorker` | 40 test lulus, CSV diekspor di background, JAR dijalankan |

Semua kode yang dihasilkan AI dipahami, diuji, dan dapat dijelaskan oleh penulis.
AI tidak digunakan untuk menyalin proyek lain atau menggantikan pemahaman konsep.
