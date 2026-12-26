# Kebutuhan Fungsional dan Nonfungsional (Revisi Checkpoint 1)

Aplikasi Tripin, Kelompok B5, Pemrograman Berbasis Objek 2.

## 3. Kebutuhan Fungsional

Setiap kebutuhan menyebutkan data yang disimpan dan kondisi ketika sistem menolak masukan.

| Kode | Kebutuhan | Prioritas |
|---|---|---|
| KF-01 | Sistem memvalidasi login dengan username dan password, lalu menampilkan menu sesuai peran (Admin, Petugas Loket, atau Pemilik), dan menyediakan logout. Sistem menolak login jika username atau password salah, atau akun berstatus tidak aktif, dengan pesan kesalahan yang jelas. | Tinggi |
| KF-02 | Sistem menyimpan data pengguna (nama lengkap, username, password, peran, status aktif). Sistem menolak pengguna dengan username kosong atau sudah dipakai, password kosong, atau peran selain Admin, Petugas, dan Pemilik. | Tinggi |
| KF-03 | Sistem menyimpan data rute (kota asal, kota tujuan, jarak dalam km, harga tiket, status aktif). Sistem menolak rute dengan pasangan kota asal dan kota tujuan yang sudah ada, harga tiket kurang dari 0, isian wajib kosong, atau jarak dan harga yang bukan angka. Sistem juga menolak menghapus rute yang sudah dipakai pada jadwal. | Tinggi |
| KF-04 | Sistem menyimpan data armada (nomor polisi, jenis kendaraan, kapasitas kursi, status Aktif atau Perbaikan). Sistem menolak armada dengan nomor polisi kosong atau sudah terdaftar (spasi dan huruf besar-kecil diabaikan), kapasitas kursi yang bukan angka lebih dari 0, atau status yang belum dipilih. Sistem juga menolak menghapus armada yang sudah dipakai pada jadwal. | Tinggi |
| KF-05 | Sistem menyimpan data sopir (nama, nomor telepon, nomor SIM, status aktif). Sistem menolak sopir dengan nama atau nomor SIM kosong, atau nomor SIM yang sudah terdaftar. Sistem juga menolak menghapus sopir yang sudah dipakai pada jadwal. | Sedang |
| KF-06 | Sistem menyimpan data pelanggan (nama, nomor identitas, nomor telepon, alamat). Sistem menolak pelanggan dengan nama atau nomor identitas kosong, atau nomor identitas yang sudah terdaftar. | Tinggi |
| KF-07 | Sistem menyimpan data jadwal keberangkatan (rute, armada, sopir, tanggal, waktu, status jadwal). Sistem menolak jadwal dengan isian wajib kosong, rute tidak aktif, armada berstatus Perbaikan, atau armada yang sama pada tanggal dan waktu yang sama. | Tinggi |
| KF-08 | Sistem menyimpan data pemesanan tiket (kode pemesanan berformat TRP-tanggal-nomor urut, pelanggan, jadwal, nomor kursi, status pembayaran Lunas atau Belum Lunas, total bayar sebesar harga tiket dikali jumlah kursi, petugas, tanggal pemesanan) dalam satu transaksi, sehingga jika satu langkah gagal tidak ada data yang tersimpan. Sistem menolak pemesanan jika pelanggan atau jadwal belum dipilih atau tidak ditemukan, tidak ada kursi yang dipilih atau satu kursi dipilih lebih dari sekali, jadwal tidak berstatus Terjadwal atau tanggal berangkatnya sudah lewat, jumlah kursi melebihi kapasitas armada atau sisa kursi, atau salah satu kursi sudah terpesan pada jadwal yang sama. | Tinggi |
| KF-09 | Sistem mencatat pembatalan pemesanan (pemesanan, petugas yang membatalkan, tanggal pembatalan, alasan) dan membebaskan kursinya kembali. Sistem menolak pembatalan tanpa alasan, atau untuk pemesanan yang sudah dibatalkan. | Sedang |
| KF-10 | Sistem menampilkan laporan pemesanan berdasarkan periode tanggal dan status pembayaran (Semua, Lunas, atau Belum Lunas), memuat kode pemesanan, pelanggan, rute, kursi, status pembayaran, dan total bayar, serta dapat mengekspor data yang tampil ke berkas CSV. Sistem menolak periode dengan tanggal awal setelah tanggal akhir, dan menampilkan pesan data kosong jika tidak ada pemesanan pada periode tersebut. | Tinggi |
| KF-11 | Sistem menampilkan laporan pendapatan per rute berdasarkan periode tanggal, memuat rute, jumlah pemesanan, jumlah kursi, dan total pendapatan, diurutkan dari pendapatan terbesar. Hanya pemesanan berstatus Lunas dan Aktif yang dihitung. Sistem menolak periode dengan tanggal awal setelah tanggal akhir, dan menampilkan pesan data kosong jika tidak ada data pada periode tersebut. | Tinggi |

## 4. Kebutuhan Nonfungsional

| Kode | Kategori | Kebutuhan (terukur) |
|---|---|---|
| KNF-01 | Platform | Aplikasi desktop berjalan di Windows 10 atau lebih baru dengan Java 17. |
| KNF-02 | Basis data | Seluruh data disimpan di MySQL 8. Alamat, user, dan kata sandi database dibaca dari `config.properties` yang tidak ikut diunggah ke repository. |
| KNF-03 | Kinerja | Daftar data (rute, armada, pemesanan) tampil dalam 2 detik atau kurang untuk 1.000 baris. |
| KNF-04 | Keamanan | Password pengguna disimpan dalam bentuk hash BCrypt, bukan teks asli. Semua query memakai PreparedStatement sehingga tahan terhadap SQL injection. |
| KNF-05 | Pesan kesalahan | Pesan kesalahan tampil dalam bahasa Indonesia, menyebut penyebab masalah, dan tidak menampilkan jejak error teknis kepada pengguna. |
| KNF-06 | Integritas data | Satu kursi tidak dapat dipesan dua kali pada jadwal yang sama, dijamin oleh constraint UNIQUE di database. Data master yang sudah dipakai jadwal tidak dapat dihapus, dijamin oleh foreign key. |
| KNF-07 | Kemudahan penggunaan | Petugas loket baru dapat menyelesaikan satu pemesanan tiket dalam 3 menit atau kurang setelah pengenalan aplikasi selama 10 menit. Semua label dan tombol berbahasa Indonesia. |