# SITEMU

SITEMU (Sistem Informasi Penitipan dan Serah Terima Barang Temuan di Kampus) membantu petugas pos keamanan mencatat barang temuan, mengetahui rak penitipan, memeriksa klaim, dan menyimpan riwayat penyerahan.

## Masalah yang diselesaikan

Catatan barang yang tersebar menyulitkan petugas mencari barang dan mengetahui apakah barang masih dititipkan atau sudah diserahkan. SITEMU menyatukan inventaris barang, bukti klaim, persetujuan, dan riwayat serah terima di MariaDB.

## Teknologi

Java 17, Swing, Apache NetBeans (Java with Ant), MariaDB melalui JDBC dengan MySQL Connector/J, dan JUnit 5 untuk tes unit.

## Pemasangan

1. Buka proyek SITEMU di NetBeans menggunakan JDK 17. Tambahkan JAR MySQL Connector/J ke **Libraries** jika pustakanya belum terbaca.
2. Nyalakan layanan MySQL di XAMPP. Untuk instalasi baru, jalankan [sql/sitemu_e5.sql](sql/sitemu_e5.sql), lalu [sql/sitemu_e6.sql](sql/sitemu_e6.sql) di MariaDB. Skema menyiapkan database `sitemu` dengan tabel `lokasi_simpan`, `barang_temuan`, `klaim_pengambilan`, dan `serah_terima`.
3. Koneksi lokal bawaan memakai `localhost:3306`, database `sitemu`, dan akun `root` tanpa kata sandi. Untuk instalasi yang berbeda, atur `SITEMU_DB_URL`, `SITEMU_DB_USER`, dan `SITEMU_DB_PASSWORD` di lingkungan yang menjalankan aplikasi.

## Menjalankan aplikasi

Klik kanan `src/sitemu/AplikasiSitemu.java` → **Run File**. Tambah barang, pilih barisnya, lalu buka **Klaim & serah terima**. Catat klaim dan periksa buktinya sebelum memilih **Setujui**. Setelah barang diberikan kepada pemilik, pilih **Serahkan** untuk menyimpan nama petugas, waktu serah, dan status barang.

## Rancangan dan pengujian

- **Strategy pengurutan:** `UrutanBarang` menyediakan **Terbaru** dan **Nama A–Z**. Controller memilih pembanding sesuai pilihan petugas, tanpa menulis ulang data.
- **Pemisahan tanggung jawab:** `JendelaTemuan` dan `DialogKlaim` menampilkan data; `KontrolDataBarang` dan `KontrolKlaim` menerima aksi serta memeriksa isian; DAO menangani akses basis data.
- **Keutuhan serah terima:** klaim harus disetujui. Pencatatan serah terima dan perubahan status menjadi `DIKEMBALIKAN` dilakukan dalam satu transaksi. Setiap kode barang hanya dapat memiliki satu catatan serah terima.
- **Tes unit:** di tab **Files** NetBeans, jalankan `uji-junit5-sitemu.xml` → **Run Target → uji-semua**. Keenam tes memakai DAO pengganti sehingga tidak memerlukan MariaDB.

Lihat [Dokumentasi SITEMU](docs/Dokumentasi_SITEMU.docx) untuk skenario pemeriksaan Checkpoint 4.
