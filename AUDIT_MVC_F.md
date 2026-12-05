# SITEMU — Jobsheet 11, bagian F

**Fitur yang diperiksa:** aplikasi CRUD barang temuan yang dijalankan dari MenuBarangE5. Sebelum perubahan, satu kelas berfungsi sebagai titik awal sekaligus tampilan. Sesudahnya, MenuBarangE5 hanya merangkai DAO, controller, dan menu; MenuBarang adalah tampilan konsol. MainSitemu tetap menjadi demonstrasi Checkpoint 1 dengan data contoh. UjiStrategiSitemu adalah program uji, bukan tampilan operasional.

## Hasil pemeriksaan berdasarkan versi Checkpoint 2

| Pemeriksaan | Sebelum | Sesudah |
|---|---|---|
| Apakah view membuat DAO atau menjalankan SQL? | MenuBarangE5 membuat BarangTemuanDAOMySQL di main. Tidak ada query di tampilan. | Titik awal membuat DAO; MenuBarang hanya menerima controller. SQL tetap di BarangTemuanDAOMySQL. |
| Apakah view memutuskan nilai domain atau membuat entitas? | Menu lama mengisi nilai "Identitas" sendiri; tidak membuat entitas. | Menu mengirim isian. KontrolDataBarang memeriksa tipe; BarangIdentitas menentukan kategorinya. Konfirmasi hapus tetap di menu karena itu interaksi pengguna. |
| Apakah view perlu mengetahui struktur model? | Untuk mencetak rak, menu memanggil getLokasiSimpan().labelRak() pada objek barang. | Controller mengubah objek barang menjadi BarisBarang; menu cukup membaca kolom yang siap ditampilkan. |
| Apakah controller menyebut Swing atau membaca/menulis ke terminal? | Tidak. | Tetap tidak. KontrolDataBarang dan KontrolTemuan tidak memakai komponen Swing, Scanner, atau System.out. |

## Mengapa menggunakan Strategy?

TERBARU dan NAMA adalah dua strategi untuk kontrak Comparator<BarangTemuan>. Saat serah terima sif, petugas memakai tanggal terima menurun; saat melayani mahasiswa yang menyebut nama barang, petugas memakai nama A–Z. Bila tanggal atau nama sama, kode menaik dipakai agar urutannya pasti. Controller membaca data dari DAO lalu memanggil sorted(strategi); pergantian pilihan tidak menulis data ke database.

## Cara membuktikan

1. Jalankan UjiStrategiSitemu.java. Kedua strategi menerima tiga barang contoh yang sama. Tanggal 19 November lebih baru daripada 18 November, sedangkan "Botol biru" berada sebelum "Dompet hitam" menurut abjad.
2. Hasil yang diharapkan: Terbaru = BT-F03, BT-F01, BT-F02; Nama A-Z = BT-F02, BT-F01, BT-F03. Uji ini tidak membuka koneksi dan tidak menambahkan barang contoh ke MariaDB.
3. Dengan XAMPP menyala, jalankan MenuBarangE5.java. Pilih 2 (Lihat), lalu 1 (Terbaru) atau 2 (Nama). Agar perbedaannya terlihat pada data asli, pastikan ada sedikitnya dua barang yang urutannya berbeda. Jika hasilnya kebetulan sama, itu bukan berarti strategi gagal. CRUD, label rak, dan penyimpanan memakai database E.5 yang sama.
4. Catat hasil yang kamu lihat di NetBeans pada lembar kerja. Untuk pengumpulan, simpan perubahan di repositori SITEMU, push, lalu kirim tautan repositori di e-learning sesuai instruksi jobsheet.
