# Tripin — Aplikasi Pemesanan Tiket Travel

Tugas kelompok Praktikum Pemrograman Berbasis Objek 2 — Kelompok B5, Program Studi Teknik Informatika, Fakultas Teknologi Informasi, UNISKA MAB Banjarmasin.

Tripin adalah aplikasi desktop (Java Swing, FlatLaf, MySQL) untuk agen travel antarkota di Kalimantan Selatan: pemesanan tiket dengan pemeriksaan kursi, pencatatan pembayaran, pembatalan, dan laporan pendapatan per rute.

## Anggota Kelompok

| No | Nama | NPM | Peran |
|----|------|-----|-------|
| 1 | M. Reza Ikhsan Fadila | 2410010279 | Ketua |
| 2 | Dian Satya Permana | 2410010365 | Anggota |
| 3 | Ahmad Verly | 2410010157 | Anggota |
| 4 | Ariefa Salsabilla Azzahra | 2410010519 | Anggota |

## Status

| Checkpoint | Isi | Status |
|-----------|-----|--------|
| 1 | Dokumen kebutuhan, use case, skenario, activity diagram | Selesai |
| 2 | Proyek Maven, class diagram, struktur paket, halaman master Rute dan Armada dengan DAO di memori | Selesai |
| 3 | Integrasi GUI dan database MySQL: DAO JDBC, CRUD master Rute dan Armada, video demo | Selesai |
| 4 | Transaksi pemesanan lewat service, unit test, laporan, uji kegunaan | Dalam pengerjaan |

## Video Demo Checkpoint 3

Demo CRUD master Rute dan Armada yang tersimpan di MySQL: [tonton di Google Drive](https://drive.google.com/file/d/1PNn6fz1HJ_8VYbuGAVyaUyjo8lRwWiqD/view?usp=sharing)

## Cara Menjalankan

Prasyarat: JDK 17 atau lebih baru, Maven 3.9+, dan MySQL 8 (Laragon).

1. Aktifkan MySQL di Laragon (Start All).
2. Buka HeidiSQL, sambungkan ke MySQL, lalu jalankan seluruh isi `database/tripin.sql`. Skrip membuat database `tripin`, semua tabel, dan data contoh (6 rute, 6 armada). Skrip dapat dijalankan ulang, tetapi semua data lama di database `tripin` dihapus dan diganti data contoh. Tanggal jadwal contoh selalu besok dan lusa sejak skrip dijalankan; jalankan ulang bila daftar jadwal di tab Pesan Tiket kosong.
3. Salin `config.example.properties` menjadi `config.properties` di folder proyek, lalu sesuaikan `db.user` dan `db.password` bila perlu. Berkas `config.properties` berisi kredensial dan tercantum di `.gitignore`, jangan di-commit.
4. Jalankan aplikasi:

```
mvn compile exec:java
```

Menjalankan unit test (tidak memerlukan MySQL):

```
mvn test
```

Atau lewat NetBeans: Open Project, pilih folder ini, lalu Run File pada `tripin.app.MainApp`. Jalankan dari folder proyek agar `config.properties` ditemukan.

Bila MySQL mati atau `config.properties` belum ada, aplikasi tetap terbuka dan menampilkan pesan penyebabnya; setelah MySQL aktif, tekan Enter pada kolom cari untuk memuat ulang.

## Struktur Proyek

```
src/main/java/tripin/
  app/          MainApp (titik masuk, memasang FlatLaf dan merangkai view-controller-DAO)
  model/        kelas domain (Rute, Armada, dan lainnya)
  dao/          interface DAO (RuteDAO, ArmadaDAO, ...)
  dao/jdbc/     implementasi DAO dengan MySQL (PreparedStatement), dipakai aplikasi
  dao/memori/   implementasi DAO di memori (untuk pengujian)
  config/       Database (satu-satunya tempat yang membuka koneksi)
  service/      aturan pemesanan tiket dan transaksi JDBC (commit/rollback)
  controller/   penghubung view dengan DAO atau service, tempat validasi input
  view/         halaman Swing: RutePanel, ArmadaPanel, PemesananPanel, LaporanPanel, PendapatanPanel (.java + .form)
  util/         EksporCsv
src/test/java/  unit test JUnit 5 (pemesanan, ekspor CSV, pembacaan harga)
database/       skrip SQL (tripin.sql)
docs/           dokumen desain (PDF/docx) dan diagram (.drawio dan .png)
```

Aturan lapisan: view hanya mengenal controller, controller mengenal interface DAO atau service, dan DAO bekerja pada kelas model. Dengan begitu `dao.memori` dapat diganti `dao.jdbc` tanpa mengubah view dan controller; SQL hanya ada di `dao.jdbc`. Kegagalan database dibungkus `DataAksesException` dan ditampilkan controller sebagai pesan.

## Pembagian Tugas Checkpoint 2

| Anggota | Tugas | Berkas |
|---------|-------|--------|
| 1 (Reza) | Kerangka Maven, FlatLaf, `MainApp`, alur lengkap Rute (contoh pola), memasang tab Armada di `MainApp`, README, unggah ke e-learning | `pom.xml`, `app/`, semua kelas `Rute*`, `README.md` |
| 2 (Dian) | Model dan DAO master Armada, mengikuti pola Rute | `model/Armada.java`, `dao/ArmadaDAO.java`, `dao/memori/ArmadaDAOMemori.java` |
| 3 (Verly) | Tidak ada kontribusi pada Checkpoint 2 | - |
| 4 (Ariefa) | Halaman dan controller master Armada | `view/ArmadaPanel.java`, `controller/ArmadaController.java` |

Setiap anggota membuat commit sendiri dari akunnya dengan pesan yang jelas (contoh: `Tambah model Armada`).

## Pembagian Tugas Checkpoint 3

| Anggota | Tugas | Berkas |
|---------|-------|--------|
| 1 (Reza) | Fondasi database: skrip SQL, `Database`, `DataAksesException`, `config.example.properties`, `.gitignore`, dependency MySQL, `RuteDAOJdbc`, penyesuaian interface DAO dan `MainApp`; `RuteController` (mengambil alih tugas Verly); README, video demo, pengumpulan | `database/`, `config/`, `dao/jdbc/RuteDAOJdbc.java`, `controller/RuteController.java`, `pom.xml`, `app/MainApp.java` |
| 2 (Dian) | `ArmadaDAOJdbc` dengan PreparedStatement, lalu memasangnya di `MainApp` | `dao/jdbc/ArmadaDAOJdbc.java`, `app/MainApp.java` |
| 3 (Verly) | Tidak ada kontribusi pada Checkpoint 3. Tugasnya (`RuteController`: aksi dibungkus `jalankan()`, pencarian lewat DAO, cek rute ganda, validasi format, pesan ramah) dikerjakan Reza | - |
| 4 (Ariefa) | `ArmadaController` dengan pola yang sama, dan `ArmadaPanel` menjadi JPanel Form NetBeans (`.java` dan `.form`) | `controller/ArmadaController.java`, `view/ArmadaPanel.java`, `view/ArmadaPanel.form` |

## Pembagian Tugas Checkpoint 4

| Anggota | Tugas | Berkas | Status |
|---------|-------|--------|--------|
| 1 (Reza) | Transaksi pemesanan lewat service beserta DAO dan modelnya, 11 unit test, memasang tab Pesan Tiket di `MainApp`, tanggal jadwal contoh, README | `service/`, `dao/jdbc/PemesananDAOJdbc.java`, `dao/jdbc/JadwalDAOJdbc.java`, `dao/jdbc/PelangganDAOJdbc.java`, `src/test/`, `app/MainApp.java`, `database/tripin.sql` | Selesai |
| 1 (Reza) | PDF laporan uji kegunaan, pengumpulan | - | Belum |
| 2 (Dian) | Laporan daftar pemesanan dengan filter tanggal dan status pembayaran | `dao/LaporanDAO.java`, `dao/jdbc/LaporanDAOJdbc.java`, `model/LaporanPemesanan.java`, `controller/LaporanController.java`, `view/LaporanPanel.java` | Selesai |
| 2 (Dian) | Ekspor CSV, `LaporanPanel` menjadi JPanel Form | `util/EksporCsv.java`, `view/LaporanPanel.java`, `view/LaporanPanel.form` | Selesai |
| 1 (Reza) | Laporan ringkasan pendapatan per rute (GROUP BY), perbaikan temuan uji kegunaan T-01 dan T-02, pemisah titik koma pada CSV, pesan laporan kosong, harga dengan titik ribuan | `model/LaporanPendapatan.java`, `controller/PendapatanController.java`, `view/PendapatanPanel.java`, `view/PendapatanPanel.form`, `dao/LaporanDAO.java`, `dao/jdbc/LaporanDAOJdbc.java`, `view/RutePanel.java`, `view/ArmadaPanel.java` | Selesai |
| 3 (Verly) | Belum ada commit pada Checkpoint 4 | - | - |
| 4 (Ariefa) | Halaman dan controller Pesan Tiket | `view/PemesananPanel.java`, `view/PemesananPanel.form`, `controller/PemesananController.java` | Selesai |

## Deklarasi Penggunaan AI

Alat: Claude (Anthropic), melalui Claude Code. Keperluan:

1. Menyusun kerangka proyek Maven (FlatLaf) dan kode contoh master Rute (model, DAO, DAO memori, controller, panel) sebagai pola bagi master lain.
2. Menyusun class diagram domain, class diagram lapisan, dan package diagram.
3. Membantu mengisi bagian 8 sampai 11 Dokumen Kebutuhan dan Desain.
4. Memasang tab Master Armada di `MainApp`, menambahkan atribut `jenisKendaraan` pada `Armada` agar sesuai diagram dan rancangan database, serta menyelaraskan class diagram lapisan dan Gambar 8.2 dengan kode master Armada.
5. Memeriksa kesesuaian diagram dengan kode dan menguji alur tambah, ubah, hapus, dan cari master Armada.

Checkpoint 3: menyusun skrip SQL, kelas `Database`, `DataAksesException`, `RuteDAOJdbc`, dan `RuteController`, menyesuaikan interface DAO, membantu mengkaji pembagian tugas, serta menguji kode anggota (`ArmadaDAOJdbc`, `ArmadaController`, `ArmadaPanel`) terhadap database MySQL.

Checkpoint 4: menyusun `PemesananService` beserta DAO, model, dan unit test-nya; memasang tab Pesan Tiket di `MainApp`; mengubah tanggal jadwal contoh di `tripin.sql`; menyusun draf cadangan layar Pesan Tiket dan laporan; menyusun kerangka laporan, naskah moderator, dan lembar observasi uji kegunaan; menyusun laporan pendapatan per rute; memperbaiki temuan uji kegunaan pada halaman Rute dan Armada; membetulkan pemisah CSV; menguji aplikasi terhadap MySQL dan mengambil tangkapan layarnya; menyusun naskah laporan uji kegunaan, termasuk data simulasi yang ditandai pada laporan; serta menyusun README.

Seluruh hasil ditinjau, dijalankan, dan disetujui oleh anggota kelompok sebelum dikumpulkan.

## Dokumen

- `docs/Dokumen_Kebutuhan_dan_Desain_Tripin_KelompokB5.pdf` — bagian 1 sampai 11
- `docs/class_diagram_domain`, `docs/class_diagram_lapisan`, `docs/package_diagram` — masing-masing `.drawio` dan `.png`
- `docs/usecase_diagram`, `docs/activity_pemesanan`, `docs/activity_login` — Checkpoint 1

Diagram `.drawio` dapat dibuka di [draw.io](https://app.diagrams.net).
