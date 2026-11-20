# Tripin — Aplikasi Pemesanan Tiket Travel

Tugas kelompok Praktikum Pemrograman Berbasis Objek 2 (Checkpoint 1) — Kelompok B5, Program Studi Teknik Informatika, Fakultas Teknologi Informasi, UNISKA MAB Banjarmasin.

## Anggota Kelompok

| No | Nama | NPM | Peran |
|----|------|-----|-------|
| 1 | M. Reza Ikhsan Fadila | 2410010279 | Ketua |
| 2 | Dian Satya Permana | 2410010365 | Anggota |
| 3 | Ahmad Verly | 2410010157 | Anggota |
| 4 | Ariefa Salsabilla Azzahra | 2410010519 | Anggota |

## Gambaran aplikasi

Tripin adalah sistem informasi berbasis desktop (Java, NetBeans, MySQL) untuk agen travel antarkota di Kalimantan Selatan. Pengelolaan tiket yang masih manual (buku tulis dan spreadsheet) menyebabkan kursi terpesan ganda, data penumpang tidak lengkap, dan laporan pendapatan sulit dipantau. Tripin menangani pemesanan tiket dengan pemeriksaan kursi otomatis, pencatatan status pembayaran, cetak tiket, dan laporan per rute.

## Isi repository

```
docs/
  Dokumen_Kebutuhan_dan_Desain_Tripin_KelompokB5.pdf    Dokumen kebutuhan dan desain bagian 1-7
  Dokumen_Kebutuhan_dan_Desain_Tripin_KelompokB5.docx   Sumber dokumen (editable)
  usecase_diagram.drawio / .png                         Use case diagram (include & extend)
  activity_pemesanan.drawio / .png                      Activity diagram Pemesanan Tiket (swimlane)
  activity_login.drawio / .png                          Activity diagram Login (swimlane)
```

## Ringkasan dokumen

- 10 kebutuhan fungsional (KF-01 s.d. KF-10) dan 3 kebutuhan nonfungsional (KNF-01 s.d. KNF-03)
- Use case diagram dengan relasi `«include»` (Pesan Tiket → Validasi Ketersediaan Kursi) dan `«extend»` (Batalkan Pemesanan → Pesan Tiket)
- 3 skenario use case: Login, Pesan Tiket, Lihat Laporan Pendapatan
- 2 activity diagram dengan swimlane (Pemesanan Tiket, Login)

Diagram `.drawio` dapat dibuka di [draw.io](https://app.diagrams.net)
