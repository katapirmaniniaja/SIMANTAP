# SIRELA v1.0.0 — Catatan Rilis

**Tanggal:** 9 Desember 2026
**Tag:** `v1.0.0`
**JAR:** `target/sirela.jar` (Java 17, MySQL Connector/J termasuk di dalamnya)

## Ringkasan

Rilis pertama SIRELA: aplikasi desktop admin untuk mengelola lapangan futsal,
pelanggan, reservasi, blokir jadwal, dan ekspor jadwal ke CSV.

## Fitur

- CRUD lapangan, pelanggan, dan blokir jadwal.
- Pembuatan reservasi dengan pratinjau biaya otomatis.
- Pengecekan bentrok reservasi + blokir dalam satu transaksi database.
- Perubahan status reservasi: Menunggu → Dikonfirmasi → Selesai, atau Dibatalkan.
- Jadwal harian terurut dengan `TableRowSorter`.
- Strategy Pattern biaya:
  - `TarifRegulerStrategy`
  - `DiskonMemberStrategy`
  - `BiayaTurnamenStrategy` (simulasi di dialog reservasi)
- Ekspor CSV jadwal harian memakai `SwingWorker`, progress bar, dan penanganan error.
- 40 unit/integration test.

## Cara Menjalankan

```bash
mysql -u root < sql/01_schema_sirela.sql
mysql -u root < sql/02_data_demo.sql
copy src\main\resources\db.properties.example src\main\resources\db.properties
mvn clean package
java -jar target/sirela.jar
```

Sesuaikan `db.properties` dengan kredensial MySQL lokal. Untuk demo, jalankan
`02_data_demo.sql` agar tersedia 3 lapangan, 5 pelanggan, 12 reservasi, dan
2 blokir.

## Hasil Pengujian

| Kelompok | Jumlah |
|---|---:|
| Model dan aturan bisnis | 27 |
| DAO / integrasi MySQL | 4 |
| Strategy biaya | 5 |
| Ekspor CSV | 3 |
| Koneksi database | 1 |
| **Total** | **40** |

Semua test lulus dengan `mvn clean test` (BUILD SUCCESS).

## Batasan yang Diketahui

- Aplikasi admin tunggal; belum ada login dan pembayaran.
- Pengecekan bentrok belum memakai `SELECT ... FOR UPDATE`, sehingga dua proses
  admin bersamaan secara teori masih bisa lolos cek.
- Ekspor CSV menulis daftar jadwal yang sedang tampil, bukan laporan lintas
  tanggal.

## Aset

- `docs/thumbnail-sirela.png` — thumbnail showcase 1200 × 630.
- `docs/class-diagram.md` — class diagram final.
- `docs/demo-script.md` — panduan demo dan tanya jawab.
