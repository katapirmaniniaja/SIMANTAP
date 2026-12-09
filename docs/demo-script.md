# Panduan Demo SIRELA — 7 Menit

Dokumen ini dipakai saat Demo Day. Urutan dibuat agar semua syarat teknis
terlihat tanpa berpindah-pindah tab terlalu sering.

## Persiapan 10 Menit Sebelum Tampil

1. Nyalakan MySQL Laragon.
2. Jalankan `sql/01_schema_sirela.sql`, lalu `sql/02_data_demo.sql`.
3. Pastikan `src/main/resources/db.properties` sesuai kredensial lokal.
4. Jalankan:

   ```bash
   mvn clean package
   java -jar target/sirela.jar
   ```

5. Buka tab **Jadwal Harian**, pilih tanggal **H+3** (tanggal dengan data demo
   paling banyak).
6. Siapkan folder kosong untuk hasil ekspor CSV.
7. Tutup aplikasi lain agar layar bersih.

## Alur Demo

### 0:00–0:45 — Pembukaan

- Perkenalkan SIRELA: aplikasi desktop admin reservasi lapangan futsal.
- Sebutkan stack: Java 17, Swing, MySQL, JDBC/DAO, Maven.
- Sebutkan pola: MVC berlapis, abstract class, interface, Strategy, SwingWorker.

### 0:45–1:45 — Tab Lapangan dan Pelanggan

- Tunjukkan tabel lapangan: nama, jenis, tarif/jam, status aktif.
- Klik **Tambah**, isi lapangan baru, simpan, lalu tunjukkan baris muncul.
- Buka tab **Pelanggan**, tunjukkan penanda tipe Reguler/Member.
- Jelaskan: data master disimpan lewat controller → DAO → MySQL.

### 1:45–3:15 — Buat Reservasi

- Buka tab **Reservasi**, klik **Tambah Reservasi**.
- Pilih pelanggan **Sari Dewi** (member) dan Lapangan A.
- Atur durasi 2 jam; tunjukkan **Perkiraan biaya** berubah otomatis menjadi
  Rp216.000 (diskon 10%).
- Klik **Simulasi Strategi Biaya**; tunjukkan tiga hasil:
  reguler Rp240.000, member Rp216.000, turnamen Rp276.000.
- Simpan. Tunjukkan reservasi baru muncul dengan status **Menunggu**.

### 3:15–4:15 — Bentrok Ditolak

- Klik **Tambah Reservasi** lagi.
- Pilih lapangan, tanggal, dan jam yang beririsan dengan reservasi tadi.
- Simpan; tunjukkan dialog **Jadwal Bentrok**.
- Jelaskan: DAO menjalankan cek bentrok dan insert dalam satu transaksi;
  kegagalan di-rollback sehingga tidak ada data setengah jadi.
- Sebutkan aturan interval setengah terbuka: 19:00–21:00 dan 21:00–22:00
  tidak bentrok.

### 4:15–5:15 — Status dan Blokir

- Dari tabel reservasi, pilih satu baris, klik **Konfirmasi**, lalu **Selesaikan**.
- Tunjukkan status berubah dan tabel ter-refresh.
- Buka tab **Jadwal Harian**, pilih tanggal demo.
- Tunjukkan reservasi dan blokir tampil dalam satu tabel terurut.
- Klik **Tambah Blokir**, isi slot yang beririsan; tunjukkan blokir ditolak
  karena bentrok.

### 5:15–6:15 — Ekspor CSV

- Di tab **Jadwal Harian**, klik **Ekspor CSV**.
- Pilih lokasi file, lalu tunjukkan progress bar berjalan dan tombol nonaktif
  selama proses.
- Buka file CSV di Excel/Notepad; tunjukkan header, pemisah `;`, dan escaping.
- Jelaskan: penulisan file berjalan di `SwingWorker`, sehingga EDT tetap
  responsif; error `IOException` ditangani di `done()`.

### 6:15–7:00 — Penutup

- Tunjukkan `docs/class-diagram.md` sekilas.
- Sebutkan 40 test lulus dan JAR tersedia di GitHub Release `v1.0.0`.
- Sampaikan batasan: admin tunggal, tanpa login/pembayaran, cek bentrok belum
  `FOR UPDATE`.
- Buka sesi tanya jawab.

## Daftar Screenshot

Screenshot yang sudah tersedia di `docs/screenshots/`:

1. `01-lapangan.png` — daftar lapangan.
2. `02-pelanggan.png` — daftar pelanggan.
3. `03-reservasi.png` — daftar reservasi dengan status berbeda.
4. `04-jadwal-harian.png` — reservasi + blokir dalam satu tabel.
5. `05-form-reservasi.png` — form tambah reservasi dengan perkiraan biaya.
6. `06-bentrok-ditolak.png` — pesan bentrok jadwal.

Satu screenshot lagi perlu diambil manual saat demo:

7. `07-ekspor-csv.png` — progress bar ekspor atau dialog “Ekspor selesai”.

Ambil screenshot ekspor saat progress bar sedang berjalan (gunakan data lebih
banyak bila perlu) atau saat dialog berhasil muncul.

## Tanya Jawab yang Sering Ditanya

**Mengapa `Reservasi` abstract?**
Karena data dan alur status sama, tetapi aturan biaya wajib berbeda per jenis.
Method `hitungTotalBiaya()` dan `getJenisReservasi()` dipaksa diimplementasikan
subclass. Polimorfisme terlihat saat koleksi `List<Reservasi>` dihitung tanpa
`instanceof`.

**Mengapa memakai interface `Jadwal`?**
`Reservasi` dan `BlokirJadwal` sama-sama menempati slot waktu. Cek bentrok cukup
memanggil `bentrokDengan()` pada interface, sehingga kode tidak perlu tahu kelas
konkretnya.

**Di mana polimorfisme muncul?**
Di `hitungTotalBiaya()` (reguler vs member), `getSumber()`, dan
`JadwalCollections.totalPendapatan()`.

**Mengapa single-table inheritance?**
`ReservasiReguler` dan `ReservasiMember` berbagi hampir semua kolom; yang berbeda
hanya diskriminator `jenis_reservasi` dan nilai `total_biaya`. Satu tabel
menghindari join dan tetap mendukung pemetaan polimorfik.

**Bagaimana cek bentrok bekerja?**
Query memakai irisan setengah terbuka:
`jam_mulai < selesai_baru AND jam_selesai > mulai_baru`, untuk reservasi aktif
dan blokir. Reservasi berstatus `DIBATALKAN` diabaikan.

**Bagaimana transaksi menjaga konsistensi?**
`buatReservasi()` memakai satu `Connection`, `autoCommit(false)`, cek bentrok,
insert, lalu `commit`; bila bentrok atau SQL gagal, `rollback`.

**Mengapa `SwingWorker`?**
Penulisan file bisa lambat. `doInBackground()` menulis CSV, `publish/process`
memperbarui progress bar di EDT, dan `done()` menangani sukses/gagal.

**Mengapa Strategy Pattern?**
Aturan harga berubah lebih sering daripada data reservasi. Strategi baru bisa
ditambahkan tanpa mengubah `Reservasi`. Dua skenario: diskon member 10% dan
biaya turnamen +15%.

**Apa batasan aplikasi?**
Admin tunggal, tanpa login/pembayaran, dan cek bentrok belum memakai
`FOR UPDATE`. Untuk demo akademik ini dicatat sebagai batasan yang diketahui.

## Kalimat Pembuka dan Penutup

Pembuka:

> “SIRELA adalah aplikasi desktop untuk admin lapangan futsal. Fokusnya bukan
> sekadar CRUD, tetapi memastikan satu slot tidak pernah dimiliki dua reservasi
> sekaligus.”

Penutup:

> “Semua aturan bisnis diuji dengan 40 test, GUI memakai MVC berlapis, dan
> ekspor CSV berjalan di background. JAR rilis tersedia di GitHub.”
