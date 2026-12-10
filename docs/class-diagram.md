# Class Diagram SIRELA

Rancangan kelas Sistem Informasi Reservasi Lapangan Futsal. Diagram sumber ada
di `docs/class-diagram.mmd`; pratinjau Mermaid dapat dibuka di Visual Studio Code
dengan ekstensi Markdown Preview Mermaid Support.

![Class Diagram SIRELA](class-diagram.png)

> Gambar final hasil ekspor Mermaid Chart: `docs/class-diagram.png`
> (8328 × 4073 px). Versi teks tetap disimpan di `docs/class-diagram.mmd` agar
> diagram dapat diedit ulang.

```mermaid
classDiagram
    direction LR

    class Lapangan {
        -int idLapangan
        -String nama
        -JenisLapangan jenis
        -int tarifPerJam
        -boolean aktif
        +getTarifPerJam() int
        +isAktif() boolean
    }

    class Pelanggan {
        -int idPelanggan
        -String nama
        -String noHp
        -String email
        -TipePelanggan tipe
        +isMember() boolean
    }

    class Jadwal {
        <<interface>>
        +getLapangan() Lapangan
        +getTanggal() LocalDate
        +getJamMulai() LocalTime
        +getJamSelesai() LocalTime
        +getDurasiMenit() int
        +getSumber() String
        +bentrokDengan(Jadwal lain) boolean
    }

    class Reservasi {
        <<abstract>>
        -int idReservasi
        -Pelanggan pelanggan
        -Lapangan lapangan
        -LocalDate tanggal
        -LocalTime jamMulai
        -LocalTime jamSelesai
        -StatusReservasi status
        -String catatan
        +hitungTotalBiaya() int
        +hitungTarifDasar() int
        +getJenisReservasi() String
        +konfirmasi() void
        +selesaikan() void
        +batalkan() void
    }

    class ReservasiReguler {
        +hitungTotalBiaya() int
        +getJenisReservasi() String
    }

    class ReservasiMember {
        +hitungTotalBiaya() int
        +getJenisReservasi() String
    }

    class BlokirJadwal {
        -int idBlokir
        -Lapangan lapangan
        -LocalDate tanggal
        -LocalTime jamMulai
        -LocalTime jamSelesai
        -String alasan
    }

    class JadwalComparator {
        +compare(Jadwal kiri, Jadwal kanan) int
    }

    class JadwalCollections {
        <<utility>>
        +cekTidakBentrok(Jadwal calon, Collection jadwalAktif) void
        +urutkanJadwal(Collection daftar) List
        +kelompokkanPerLapangan(Collection daftar) Map
        +totalPendapatan(Collection daftar) int
        +filterTanggal(Collection daftar, LocalDate tanggal) List
    }

    class StrategiBiaya {
        <<interface>>
        +hitungBiaya(Reservasi reservasi) int
        +getNama() String
    }

    class TarifRegulerStrategy {
        +hitungBiaya(Reservasi reservasi) int
        +getNama() String
    }

    class DiskonMemberStrategy {
        +hitungBiaya(Reservasi reservasi) int
        +getNama() String
    }

    class BiayaTurnamenStrategy {
        -int SURCHARGE_PERSEN
        +hitungBiaya(Reservasi reservasi) int
        +getNama() String
    }

    class CsvExporter {
        <<utility>>
        +tulis(List daftar, Path tujuan, IntConsumer progres) void
        -escape(String nilai) String
    }

    class LapanganDAO {
        <<interface>>
        +getAllLapangan() List
        +insertLapangan(Lapangan) void
        +updateLapangan(Lapangan) void
        +deleteLapangan(int) void
    }

    class PelangganDAO {
        <<interface>>
        +getAllPelanggan() List
        +insertPelanggan(Pelanggan) void
        +updatePelanggan(Pelanggan) void
        +deletePelanggan(int) void
    }

    class ReservasiDAO {
        <<interface>>
        +getAllReservasi() List
        +buatReservasi(Reservasi) void
        +getReservasiByTanggal(LocalDate) List
        +updateReservasi(Reservasi) void
    }

    class BlokirJadwalDAO {
        <<interface>>
        +getBlokirJadwalByTanggal(LocalDate) List
        +insertBlokirJadwal(BlokirJadwal) void
        +deleteBlokirJadwal(int) void
    }

    class LapanganController {
        +muatSemua() List
        +simpan(Lapangan) void
        +perbarui(Lapangan) void
        +hapus(int) void
    }

    class PelangganController {
        +muatSemua() List
        +cariNama(String) List
        +simpan(Pelanggan) void
        +hapus(int) void
    }

    class ReservasiController {
        +muatSemua() List
        +buat(Reservasi) void
        +konfirmasi(int) void
        +batalkan(int) void
    }

    class JadwalController {
        +muatJadwal(LocalDate) List
        +tambahBlokir(BlokirJadwal) void
        +hapusBlokir(int) void
    }

    class MainFrame {
        +MainFrame()
    }

    class LapanganPanel
    class PelangganPanel
    class ReservasiPanel
    class JadwalPanel
    class ReservasiDialog {
        +getHasil() Reservasi
    }

    class DatabaseConnection {
        <<utility>>
        +getConnection() Connection
    }

    class SirelaException {
        <<abstract>>
        -String pesanPengguna
        +getPesanPengguna() String
    }

    class ValidasiReservasiException {
        -String namaField
    }

    class JadwalBentrokException {
        -LocalDate tanggal
        -LocalTime mulaiBaru
        -LocalTime selesaiBaru
        -LocalTime mulaiLama
        -LocalTime selesaiLama
    }

    class DataTidakDitemukanException {
        -String namaEntitas
        -Object id
    }

    class JenisLapangan {
        <<enumeration>>
        SINTETIS
        RUMPUT
        VINYL
    }

    class TipePelanggan {
        <<enumeration>>
        REGULER
        MEMBER
    }

    class StatusReservasi {
        <<enumeration>>
        MENUNGGU
        DIKONFIRMASI
        SELESAI
        DIBATALKAN
    }

    Reservasi <|-- ReservasiReguler
    Reservasi <|-- ReservasiMember

    Jadwal <|.. Reservasi
    Jadwal <|.. BlokirJadwal

    Lapangan "1" o-- "0..*" Reservasi : dipesan
    Pelanggan "1" --> "0..*" Reservasi : memesan
    Lapangan "1" o-- "0..*" BlokirJadwal : diblokir

    JadwalCollections ..> Jadwal : memeriksa
    JadwalCollections ..> JadwalComparator : memakai
    JadwalCollections ..> JadwalBentrokException : melempar

    Reservasi ..> StatusReservasi
    Reservasi --> Pelanggan
    Reservasi --> Lapangan
    BlokirJadwal --> Lapangan
    Lapangan --> JenisLapangan
    Pelanggan --> TipePelanggan

    ReservasiReguler ..> TarifRegulerStrategy : memakai
    ReservasiMember ..> DiskonMemberStrategy : memakai
    ReservasiDialog ..> BiayaTurnamenStrategy : simulasi
    StrategiBiaya <|.. TarifRegulerStrategy
    StrategiBiaya <|.. DiskonMemberStrategy
    StrategiBiaya <|.. BiayaTurnamenStrategy

    MainFrame --> LapanganController
    MainFrame --> PelangganController
    MainFrame --> ReservasiController
    MainFrame --> JadwalController
    MainFrame *-- LapanganPanel
    MainFrame *-- PelangganPanel
    MainFrame *-- ReservasiPanel
    MainFrame *-- JadwalPanel

    LapanganPanel --> LapanganController
    PelangganPanel --> PelangganController
    ReservasiPanel --> ReservasiController
    ReservasiPanel --> LapanganController
    ReservasiPanel --> PelangganController
    ReservasiPanel ..> ReservasiDialog : membuka
    JadwalPanel --> JadwalController
    JadwalPanel --> LapanganController
    JadwalPanel ..> CsvExporter : ekspor CSV

    LapanganController --> LapanganDAO
    PelangganController --> PelangganDAO
    ReservasiController --> ReservasiDAO
    JadwalController --> ReservasiDAO
    JadwalController --> BlokirJadwalDAO

    ReservasiDAO ..> DatabaseConnection : koneksi
    LapanganDAO ..> DatabaseConnection : koneksi
    PelangganDAO ..> DatabaseConnection : koneksi
    BlokirJadwalDAO ..> DatabaseConnection : koneksi

    CsvExporter ..> Jadwal : membaca

    SirelaException <|-- ValidasiReservasiException
    SirelaException <|-- JadwalBentrokException
    SirelaException <|-- DataTidakDitemukanException
```

## Penjelasan Relasi

| Relasi | Jenis | Alasan |
|---|---|---|
| `Reservasi` ke `ReservasiReguler` / `ReservasiMember` | generalisasi | Aturan biaya berbeda, tetapi data dan alur status sama. |
| `Jadwal` ke `Reservasi` | realisasi | Reservasi menempati slot waktu pada sebuah lapangan. |
| `Jadwal` ke `BlokirJadwal` | realisasi | Perawatan/acara juga menempati slot dan harus ikut dicek bentrok. |
| `Lapangan` ke `Reservasi` | agregasi | Lapangan bisa dipesan berkali-kali pada waktu berbeda; reservasi tetap bermakna bila lapangan diganti. |
| `Pelanggan` ke `Reservasi` | asosiasi | Satu pelanggan dapat membuat banyak reservasi. |
| `JadwalCollections` ke `Jadwal` | dependency | Pemeriksaan bentrok bekerja pada kontrak interface, bukan kelas konkret. |
| `ReservasiReguler` / `ReservasiMember` ke strategi | dependency | Masing-masing mendelegasikan rumus harga ke strategi yang sesuai. |
| `ReservasiDialog` ke `BiayaTurnamenStrategy` | dependency | Tombol simulasi menampilkan perbandingan tiga strategi. |
| `MainFrame` ke controller | asosiasi | Satu instance controller disuntikkan ke panel yang membutuhkan. |
| Panel ke controller | dependency | View memanggil operasi bisnis tanpa mengetahui SQL/DAO. |
| Controller ke DAO | dependency | Controller menjadi satu-satunya jalur view menuju database. |
| `JadwalPanel` ke `CsvExporter` | dependency | Ekspor CSV dipanggil di dalam `SwingWorker`. |

## Keputusan Rancangan

1. **`Reservasi` abstract** memaksa setiap jenis reservasi mengimplementasikan
   `hitungTotalBiaya()` dan `getJenisReservasi()`.
   - `ReservasiReguler`: `durasiMenit / 60 × tarifPerJam`.
   - `ReservasiMember`: tarif dasar `× 90%`, dengan validasi pelanggan benar-benar
     bertipe MEMBER.
2. **Polimorfisme** terjadi di `JadwalCollections.totalPendapatan()`:
   `reservasi.hitungTotalBiaya()` dipanggil lewat tipe `Reservasi` tanpa
   `instanceof`.
3. **Interface `Jadwal`** dipakai dua kelas yang benar-benar relevan:
   `Reservasi` dan `BlokirJadwal`. Cek bentrok menjadi satu method
   `bentrokDengan()` yang berlaku untuk keduanya.
4. **Interval setengah terbuka**: reservasi 19:00–21:00 dan 21:00–22:00 tidak
   bentrok. Aturan ini diuji unit test sebagai kasus batas.
5. **Single Table Inheritance**: `Reservasi`, `ReservasiReguler`, dan
   `ReservasiMember` dipetakan ke satu tabel `reservasi` dengan diskriminator
   `jenis_reservasi`. `BlokirJadwal` memakai tabel terpisah karena bukan
   reservasi dan tidak punya pelanggan/biaya.
6. **Strategy Pattern** (`StrategiBiaya`) memisahkan aturan harga dari data
   reservasi. `ReservasiReguler` memakai `TarifRegulerStrategy`,
   `ReservasiMember` memakai `DiskonMemberStrategy`, dan
   `BiayaTurnamenStrategy` dipakai untuk simulasi biaya di dialog. Aturan baru
   cukup ditambahkan sebagai kelas strategi baru.
7. **MVC berlapis**: `view → controller → dao → MySQL`. `view` tidak mengimpor
   `java.sql` maupun paket `dao`; `model` bebas Swing dan JDBC.
8. **Ekspor CSV** ditulis oleh `CsvExporter` (bisa diuji tanpa GUI) dan
   dijalankan dari `SwingWorker` di `JadwalPanel` agar EDT tidak membeku.

## Pemetaan ke Tabel

| Kelas | Tabel | Kolom pembeda |
|---|---|---|
| `Lapangan` | `lapangan` | `id_lapangan` |
| `Pelanggan` | `pelanggan` | `id_pelanggan` |
| `Reservasi` | `reservasi` | kolom umum |
| `ReservasiReguler` | `reservasi` | `jenis_reservasi = 'REGULER'` |
| `ReservasiMember` | `reservasi` | `jenis_reservasi = 'MEMBER'` |
| `BlokirJadwal` | `blokir_jadwal` | `id_blokir` |
