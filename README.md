# Tripin — Aplikasi Pemesanan Tiket Travel

Tugas kelompok Praktikum Pemrograman Berbasis Objek 2 — Kelompok B5, Program Studi Teknik Informatika, Fakultas Teknologi Informasi, UNISKA MAB Banjarmasin.

Tripin adalah aplikasi desktop (Java Swing, FlatLaf, MySQL pada tahap akhir) untuk agen travel antarkota di Kalimantan Selatan: pemesanan tiket dengan pemeriksaan kursi, pencatatan pembayaran, pembatalan, dan laporan pendapatan per rute.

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

## Cara Menjalankan

Prasyarat: JDK 17 atau lebih baru dan Maven 3.9+.

```
mvn compile exec:java
```

Atau lewat NetBeans: Open Project, pilih folder ini, lalu Run (kelas utama `tripin.app.MainApp`). Data masih disimpan di memori, sehingga hilang saat aplikasi ditutup.

## Struktur Proyek

```
src/main/java/tripin/
  app/          MainApp (titik masuk, memasang FlatLaf dan merangkai view-controller-DAO)
  model/        kelas domain (Rute, Armada, dan lainnya)
  dao/          interface DAO (RuteDAO, ArmadaDAO, ...)
  dao/memori/   implementasi DAO di memori (tahap ini)
  controller/   penghubung view dan DAO, tempat validasi input
  view/         halaman Swing: RutePanel (JPanel Form NetBeans, .java + .form), ArmadaPanel (kode Swing tanpa .form)
docs/           dokumen desain (PDF/docx) dan diagram (.drawio dan .png)
```

Aturan lapisan: view hanya mengenal controller, controller hanya mengenal interface DAO, dan DAO bekerja pada kelas model. Dengan begitu `dao.memori` dapat diganti `dao.jdbc` pada tahap database tanpa mengubah view dan controller.

## Pembagian Tugas Checkpoint 2

| Anggota | Tugas | Berkas |
|---------|-------|--------|
| 1 (Reza) | Kerangka Maven, FlatLaf, `MainApp`, alur lengkap Rute (contoh pola), memasang tab Armada di `MainApp`, README, unggah ke e-learning | `pom.xml`, `app/`, semua kelas `Rute*`, `README.md` |
| 2 (Dian) | Model dan DAO master Armada, mengikuti pola Rute | `model/Armada.java`, `dao/ArmadaDAO.java`, `dao/memori/ArmadaDAOMemori.java` |
| 3 (Verly) | Tidak ada kontribusi pada Checkpoint 2 | - |
| 4 (Ariefa) | Halaman dan controller master Armada | `view/ArmadaPanel.java`, `controller/ArmadaController.java` |

Setiap anggota membuat commit sendiri dari akunnya dengan pesan yang jelas (contoh: `Tambah model Armada`).

## Deklarasi Penggunaan AI

Alat: Claude (Anthropic). Keperluan: membantu menyusun kerangka proyek Maven, kode contoh master Rute (model, DAO, DAO memori, controller, panel), menyusun class diagram domain, class diagram lapisan, dan package diagram, serta mengisi bagian 8 sampai 11 dokumen desain. Seluruh hasil ditinjau dan dijalankan oleh anggota kelompok sebelum dikumpulkan.

(Anggota kelompok: ubah pernyataan ini bila penggunaannya berbeda dari yang sebenarnya.)

## Dokumen

- `docs/Dokumen_Kebutuhan_dan_Desain_Tripin_KelompokB5.pdf` — bagian 1 sampai 11
- `docs/class_diagram_domain`, `docs/class_diagram_lapisan`, `docs/package_diagram` — masing-masing `.drawio` dan `.png`
- `docs/usecase_diagram`, `docs/activity_pemesanan`, `docs/activity_login` — Checkpoint 1

Diagram `.drawio` dapat dibuka di [draw.io](https://app.diagrams.net).
