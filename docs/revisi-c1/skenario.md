# Skenario Use Case (Revisi C1)

Skenario berikut menggantikan bagian 6 pada dokumen Checkpoint 1. Setiap langkah alur utama ditulis satu baris satu langkah. Alur alternatif diberi nomor sesuai langkah alur utama tempat penyimpangan terjadi (contoh: 8a berarti penyimpangan dari langkah 8).

## 6.1 Login

Nama use case: Login

Aktor: Admin, Petugas Loket, Pemilik

Prasyarat: Pengguna sudah memiliki akun yang terdaftar pada tabel pengguna.

Alur utama:

1. Pengguna membuka aplikasi Tripin.
2. Sistem menampilkan halaman login.
3. Pengguna memasukkan username.
4. Pengguna memasukkan password.
5. Pengguna menekan tombol Login.
6. Sistem memeriksa bahwa username dan password sudah diisi.
7. Sistem mencari akun berdasarkan username.
8. Sistem mencocokkan password yang diketik dengan hash password yang tersimpan.
9. Sistem memeriksa bahwa status akun aktif.
10. Sistem menampilkan halaman utama sesuai peran pengguna (Admin, Petugas Loket, atau Pemilik).

Alur alternatif:

- 6a. Username atau password kosong. Sistem menampilkan pesan "Username dan password wajib diisi" dan kembali ke langkah 3.
- 8a. Username tidak ditemukan atau password tidak cocok. Sistem menampilkan pesan "Username atau password salah" (pesan dibuat sama agar tidak menunjukkan mana yang keliru) dan kembali ke langkah 3.
- 9a. Akun berstatus tidak aktif. Sistem menampilkan pesan "Akun tidak aktif, hubungi admin", tidak membuka halaman utama, dan kembali ke langkah 2.

Hasil akhir: Pengguna berhasil masuk dan hanya dapat mengakses menu sesuai perannya.

## 6.2 Pesan Tiket

Nama use case: Pesan Tiket

Aktor: Petugas Loket

Prasyarat: Petugas Loket sudah login dan terdapat minimal satu jadwal berstatus Terjadwal.

Use case terkait: Pilih Kursi (include, langkah 7) dan Catat Pembayaran (include, langkah 9).

Alur utama:

1. Petugas memilih menu Pemesanan Tiket.
2. Sistem menampilkan daftar jadwal keberangkatan yang berstatus Terjadwal.
3. Petugas memilih satu jadwal.
4. Petugas memasukkan data pelanggan (nama, nomor identitas, dan nomor telepon).
5. Sistem memeriksa data pelanggan; pelanggan dengan nomor identitas yang sudah terdaftar memakai data yang ada, sedangkan yang belum terdaftar disimpan sebagai pelanggan baru.
6. Sistem menampilkan denah kursi jadwal tersebut beserta status tiap kursi (kosong atau terisi).
7. Petugas memilih satu atau lebih kursi yang masih kosong (Pilih Kursi).
8. Sistem menghitung total bayar dari harga tiket rute dikalikan jumlah kursi.
9. Petugas memilih status pembayaran, Lunas atau Belum Lunas (Catat Pembayaran).
10. Petugas menekan tombol Simpan.
11. Sistem memeriksa ulang bahwa semua kursi yang dipilih masih kosong.
12. Sistem menyimpan data pemesanan beserta detail kursinya dan membuat kode pemesanan.
13. Sistem menampilkan konfirmasi berisi kode pemesanan dan tombol Cetak Tiket.

Alur alternatif:

- 5a. Data pelanggan kosong (nama atau nomor identitas belum diisi). Sistem menampilkan pesan "Nama dan nomor identitas pelanggan wajib diisi" dan kembali ke langkah 4.
- 6a. Semua kursi pada jadwal sudah terisi. Sistem menampilkan pesan "Kursi pada jadwal ini sudah penuh" dan kembali ke langkah 3 agar petugas memilih jadwal lain.
- 7a. Petugas memilih kursi yang sudah terpesan. Sistem menolak pilihan tersebut, menampilkan pesan "Kursi sudah terpesan, pilih kursi lain", dan petugas kembali ke langkah 7.
- 9a. Pembayaran belum lunas. Petugas memilih Belum Lunas, sistem tetap menerima pemesanan dengan status pembayaran Belum Lunas, lalu alur dilanjutkan ke langkah 10. Konfirmasi pada langkah 13 dan tiket cetak diberi tanda belum lunas.
- 10a. Petugas menekan Simpan tanpa memilih kursi. Sistem menampilkan pesan "Pilih minimal satu kursi" dan kembali ke langkah 7.
- 11a. Kursi yang dipilih ternyata sudah dipesan petugas lain pada saat bersamaan. Sistem membatalkan penyimpanan, menampilkan pesan "Kursi sudah terpesan, pilih kursi lain", dan kembali ke langkah 6.

Hasil akhir: Pemesanan tersimpan dengan kode pemesanan unik, kursi yang dipilih tidak dapat dipesan lagi pada jadwal yang sama, dan tiket dapat dicetak.

## 6.3 Lihat Laporan Pendapatan

Nama use case: Lihat Laporan Pendapatan

Aktor: Pemilik

Prasyarat: Pemilik sudah login ke sistem.

Alur utama:

1. Pemilik memilih menu Laporan Pendapatan.
2. Sistem menampilkan filter tanggal awal, tanggal akhir, dan rute (bawaan: semua rute).
3. Pemilik mengisi tanggal awal.
4. Pemilik mengisi tanggal akhir.
5. Pemilik memilih satu rute atau semua rute.
6. Pemilik menekan tombol Tampilkan.
7. Sistem memeriksa bahwa tanggal awal tidak lebih besar dari tanggal akhir.
8. Sistem mengambil data pemesanan pada periode dan rute yang dipilih yang berstatus Lunas dan tidak dibatalkan.
9. Sistem menjumlahkan pendapatan per rute.
10. Sistem menampilkan laporan berisi rute, jumlah pemesanan, total pendapatan per rute, dan total pendapatan keseluruhan.

Alur alternatif:

- 6a. Tanggal awal atau tanggal akhir belum diisi. Sistem menampilkan pesan "Tanggal awal dan tanggal akhir wajib diisi" dan kembali ke langkah 3.
- 7a. Tanggal awal lebih besar dari tanggal akhir. Sistem menampilkan pesan "Tanggal awal tidak boleh lebih besar dari tanggal akhir" dan kembali ke langkah 3.
- 8a. Tidak ada data pada periode yang dipilih. Sistem menampilkan pesan "Tidak ada data pendapatan pada periode ini" dengan tabel kosong, lalu Pemilik dapat mengubah filter pada langkah 3.

Hasil akhir: Laporan pendapatan per rute untuk periode yang dipilih berhasil ditampilkan.
