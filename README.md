# SIRELA

**Sistem Informasi Reservasi Lapangan Futsal**

Aplikasi desktop Java 17 berbasis Swing untuk mengelola lapangan futsal,
pelanggan, reservasi, dan pengecekan bentrok jadwal. Data disimpan di MySQL
melalui JDBC dengan pola DAO.

> Status: **Checkpoint 2 selesai** — domain model, JDBC, empat DAO, mapping
> polimorfik, transaksi reservasi dengan cek bentrok + rollback, serta filter
> reservasi dan update blokir jadwal. Total 32 test hijau (28 CP1 + 4 DAO),
> ditambah verifikasi manual filter dan CRUD blokir.
> Target rilis: Minggu 15 (Demo Day).
>
> Repositori ini sebelumnya bernama SIMANTAP. Nama repositori dipertahankan
> agar tautan akademik tidak berubah; isi kode kini sepenuhnya SIRELA.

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
| GUI admin | Panel lapangan, pelanggan, reservasi, jadwal harian | Rencana (CP3) |
| Ekspor CSV | Jadwal/laporan via `SwingWorker` | Rencana (CP4) |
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
   git clone https://github.com/katapirmaniniaja/SIMANTAP.git
   cd SIMANTAP
   ```

2. Buat database dan tabel:

   ```bash
   mysql -u root < sql/01_schema_sirela.sql
   ```

   Atau buka file `sql/01_schema_sirela.sql` di HeidiSQL/phpMyAdmin lalu
   jalankan seluruh isinya.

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
- Sampai CP2 aplikasi masih berupa demo CLI ditambah lapisan DAO. GUI Swing
  masuk CP3.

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

### Pengujian

| Kelompok | Jumlah | Cakupan |
|---|---|---|
| `ReservasiTest` | 11 | biaya, diskon member, validasi, alur status |
| `JadwalTest` | 8 | irisan, bersambung, containment, blokir |
| `JadwalCollectionsTest` | 8 | cek bentrok koleksi, sorting, grouping, pendapatan |
| `DatabaseConnectionTest` | 1 | koneksi MySQL dan database aktif |
| `ReservasiDAOTest` | 4 | insert, rollback saat bentrok, bentrok blokir, harga member |
| **Total** | **32** | lulus (`mvn clean test`, BUILD SUCCESS) |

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
├── strategy/                 # Strategy Pattern biaya tambahan (CP4)
├── exception/                # hierarki custom exception + DatabaseException
├── dao/                      # kontrak DAO: Lapangan, Pelanggan, Reservasi, Blokir
│   └── impl/                 # implementasi JDBC + PreparedStatement
├── controller/               # penghubung view dan dao (CP3)
├── view/                     # Swing: frame, panel, dialog (CP3)
│   ├── panel/
│   └── dialog/
└── util/                     # comparator dan operasi koleksi jadwal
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
- `docs/class-diagram.md` — class diagram dan penjelasan relasi.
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
| 13–15 | *Diisi saat pengerjaan* | *Diisi* | *Diisi* |

Semua kode yang dihasilkan AI dipahami, diuji, dan dapat dijelaskan oleh penulis.
AI tidak digunakan untuk menyalin proyek lain atau menggantikan pemahaman konsep.
