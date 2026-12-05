package sitemu;

import java.time.LocalDate;

// Dibantu ChatGPT: buat data fiktif untuk mendemonstrasikan checkpoint lewat konsol.
public class MainSitemu {
    public static void main(String[] args) {
        KontrolTemuan kontrol = new KontrolTemuan();
        LocalDate hariIni = LocalDate.now();
        BarangTemuan dompet = new BarangUmum("BT-001", "Dompet hitam", "Aksesori",
                "Koridor Gedung A", hariIni, new LokasiSimpan("A2", "Rak A2"));
        BarangTemuan kartu = new BarangIdentitas("BT-002", "Kartu mahasiswa",
                "Ruang kelas", hariIni, new LokasiSimpan("B1", "Rak B1"));

        try {
            kontrol.catatBarang(dompet);
            kontrol.catatBarang(kartu);
            System.out.println("=== DAFTAR BARANG TEMUAN ===");
            for (BarangTemuan item : kontrol.cariBarang("")) {
                System.out.println(item.getKode() + " | " + item.getNama() + " | "
                        + item.getLokasiSimpan().labelRak() + " | " + item.getStatus());
                System.out.println("  " + item.petunjukVerifikasi());
            }

            System.out.println("\nHasil pencarian 'dompet': " + kontrol.cariBarang("dompet").size());
            KlaimPengambilan klaim = kontrol.ajukanKlaim("BT-001",
                    "Dompet berwarna hitam dengan jahitan putih.");
            try {
                kontrol.serahkanBarang(klaim.getKode(), "Petugas Uji");
            } catch (SitemuException e) {
                System.out.println("DITOLAK: " + e.getMessage());
            }

            // Simulasikan persetujuan petugas setelah bukti diperiksa.
            kontrol.setujuiKlaim(klaim.getKode());
            SerahTerima catatan = kontrol.serahkanBarang(klaim.getKode(), "Petugas Uji");
            System.out.println("BERHASIL: " + catatan.kodeSerahTerima() + " | " + dompet.getStatus());
        } catch (SitemuException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }
}
