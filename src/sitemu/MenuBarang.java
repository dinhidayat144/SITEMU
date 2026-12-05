package sitemu;

import java.util.Scanner;

// Dibantu ChatGPT: menu hanya membaca isian dan menampilkan hasil dari controller.
public class MenuBarang {
    private final KontrolDataBarang kontrol;

    public MenuBarang(KontrolDataBarang kontrol) {
        this.kontrol = kontrol;
    }

    private static String baca(Scanner in, String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    public void jalankan() {
        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n1 Tambah | 2 Lihat | 3 Ubah nama | 4 Hapus | 0 Keluar");
                if (!in.hasNextLine()) return;
                try {
                    switch (in.nextLine().trim()) {
                        case "0" -> { return; }
                        case "1" -> {
                            String tipe = baca(in, "Tipe (umum/identitas)");
                            String kode = baca(in, "Kode barang");
                            String nama = baca(in, "Nama");
                            String kategori = baca(in, "Kategori (untuk identitas tekan Enter)");
                            String lokasi = baca(in, "Lokasi penemuan");
                            String rak = baca(in, "Kode rak (contoh: A2/B1)");
                            kontrol.tambah(tipe, kode, nama, kategori, lokasi, rak);
                            System.out.println("Barang tersimpan.");
                        }
                        case "2" -> {
                            String pilihan = baca(in, "Urutan (1: terbaru, 2: nama A-Z)");
                            var daftar = kontrol.daftarTampil(pilihan);
                            if (daftar.isEmpty()) System.out.println("Belum ada barang.");
                            for (var b : daftar) {
                                System.out.printf("%s | %s | %s | %s | %s | %s | %s%n",
                                        b.kode(), b.nama(), b.kategori(), b.lokasi(),
                                        b.tanggal(), b.rak(), b.status());
                            }
                        }
                        case "3" -> {
                            kontrol.ubahNama(baca(in, "Kode barang"), baca(in, "Nama baru"));
                            System.out.println("Nama barang diperbarui.");
                        }
                        case "4" -> {
                            String kode = baca(in, "Kode barang yang akan dihapus");
                            if ("ya".equalsIgnoreCase(baca(in, "Hapus " + kode + "? (ya/tidak)"))) {
                                kontrol.hapus(kode);
                                System.out.println("Barang dihapus.");
                            }
                        }
                        default -> System.out.println("Pilih angka 0 sampai 4.");
                    }
                } catch (SitemuException e) {
                    System.out.println("Gagal: " + e.getMessage());
                }
            }
        }
    }
}
