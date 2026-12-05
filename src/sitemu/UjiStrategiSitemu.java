package sitemu;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

// Dibantu ChatGPT: uji dua strategi pada data yang sama, tanpa menyentuh MariaDB.
public class UjiStrategiSitemu {
    private static BarangTemuan barang(String kode, String nama, int hari) {
        return new BarangUmum(kode, nama, "Umum", "Kampus",
                LocalDate.of(2026, 11, hari), new LokasiSimpan("A2", "Rak A2"));
    }

    private static void periksa(KontrolDataBarang kontrol, String pilihan, String label,
                                String harapan) throws SitemuException {
        String aktual = kontrol.daftarTampil(pilihan).stream()
                .map(KontrolDataBarang.BarisBarang::kode).collect(Collectors.joining(", "));
        if (!harapan.equals(aktual)) throw new AssertionError(label + ": " + aktual);
        System.out.println(label + ": " + aktual);
    }

    public static void main(String[] args) throws SitemuException {
        var data = List.of(barang("BT-F02", "Botol biru", 18),
                           barang("BT-F03", "Kartu mahasiswa", 19),
                           barang("BT-F01", "Dompet hitam", 18));
        // DAO baca-saja khusus uji. List.of juga memastikan data asli tidak diurutkan langsung.
        BarangTemuanDAO daoUji = new BarangTemuanDAO() {
            public List<BarangTemuan> daftar() { return data; }
            public void tambah(BarangTemuan b) { throw new UnsupportedOperationException(); }
            public boolean ubahNama(String k, String n) { throw new UnsupportedOperationException(); }
            public boolean hapus(String k) { throw new UnsupportedOperationException(); }
        };
        KontrolDataBarang kontrol = new KontrolDataBarang(daoUji);
        periksa(kontrol, "1", "Terbaru", "BT-F03, BT-F01, BT-F02");
        periksa(kontrol, "2", "Nama A-Z", "BT-F02, BT-F01, BT-F03");
        System.out.println("Kedua strategi sesuai.");
    }
}
