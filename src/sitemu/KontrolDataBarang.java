package sitemu;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

// Dibantu ChatGPT: periksa isian petugas sebelum DAO mengakses database.
public class KontrolDataBarang {
    private final BarangTemuanDAO dao;

    public KontrolDataBarang(BarangTemuanDAO dao) { this.dao = dao; }

    private String teks(String nilai, String label, int maks) throws SitemuException {
        if (nilai == null || nilai.isBlank()) throw new SitemuException(label + " wajib diisi.");
        String bersih = nilai.trim();
        if (bersih.length() > maks) throw new SitemuException(label + " maksimal " + maks + " karakter.");
        return bersih;
    }

    private String kode(String nilai) throws SitemuException {
        return teks(nilai, "Kode barang", 20).toUpperCase(Locale.ROOT);
    }

    public void tambah(String tipe, String id, String nama, String kategori,
                       String lokasi, String kodeRak) throws SitemuException {
        String k = kode(id);
        String n = teks(nama, "Nama", 100);
        String l = teks(lokasi, "Lokasi penemuan", 120);
        String r = teks(kodeRak, "Kode rak", 12).toUpperCase(Locale.ROOT);
        LokasiSimpan rak = new LokasiSimpan(r, "Rak " + r);
        LocalDate hariIni = LocalDate.now();
        BarangTemuan barang = switch (teks(tipe, "Tipe", 12).toLowerCase(Locale.ROOT)) {
            case "umum" -> new BarangUmum(k, n, teks(kategori, "Kategori", 60), l, hariIni, rak);
            case "identitas" -> new BarangIdentitas(k, n, l, hariIni, rak);
            default -> throw new SitemuException("Tipe harus umum atau identitas.");
        };
        dao.tambah(barang);
    }

    public List<BarangTemuan> daftar() throws SitemuException { return dao.daftar(); }

    // Dibantu ChatGPT: serahkan urutan ke Strategy dan kirim hanya kolom tampilan ke menu.
    public record BarisBarang(String kode, String nama, String kategori, String lokasi,
                              LocalDate tanggal, String rak, String status) {}

    public List<BarisBarang> daftarTampil(String pilihan) throws SitemuException {
        UrutanBarang strategi = switch (pilihan) {
            case "1" -> UrutanBarang.TERBARU;
            case "2" -> UrutanBarang.NAMA;
            default -> throw new SitemuException("Pilih urutan 1 (terbaru) atau 2 (nama).");
        };
        return dao.daftar().stream().sorted(strategi)
                .map(b -> new BarisBarang(b.getKode(), b.getNama(), b.getKategori(),
                        b.getLokasiPenemuan(), b.getTanggalTerima(),
                        b.getLokasiSimpan().labelRak(), b.getStatus().name()))
                .toList();
    }

    public void ubahNama(String id, String nama) throws SitemuException {
        if (!dao.ubahNama(kode(id), teks(nama, "Nama", 100)))
            throw new SitemuException("Kode barang tidak ditemukan.");
    }

    public void hapus(String id) throws SitemuException {
        if (!dao.hapus(kode(id))) throw new SitemuException("Kode barang tidak ditemukan.");
    }
}
