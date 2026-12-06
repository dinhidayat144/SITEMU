package sitemu;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import static sitemu.ValidasiTeks.wajib;

// Dibantu ChatGPT: periksa isian petugas sebelum DAO mengakses database.
public class KontrolDataBarang {
    // Dibantu ChatGPT: namai batas isian sesuai kolom barang di database.
    private static final int MAKS_KODE_BARANG = 20;
    private static final int MAKS_NAMA_BARANG = 100;
    private static final int MAKS_LOKASI_PENEMUAN = 120;
    private static final int MAKS_KODE_RAK = 12;
    private static final int MAKS_TIPE = 12;
    private static final int MAKS_KATEGORI = 60;

    private final BarangTemuanDAO dao;

    public KontrolDataBarang(BarangTemuanDAO dao) { this.dao = dao; }

    private String kode(String nilai) throws SitemuException {
        return wajib(nilai, "Kode barang", MAKS_KODE_BARANG).toUpperCase(Locale.ROOT);
    }

    public void tambah(String tipe, String id, String nama, String kategori,
                       String lokasi, String kodeRak) throws SitemuException {
        // Dibantu ChatGPT: bedakan nama masukan dari nilai yang sudah diperiksa.
        String kodeBarang = kode(id);
        String namaBarang = wajib(nama, "Nama", MAKS_NAMA_BARANG);
        String lokasiPenemuan = wajib(lokasi, "Lokasi penemuan", MAKS_LOKASI_PENEMUAN);
        String rakTervalidasi = wajib(kodeRak, "Kode rak", MAKS_KODE_RAK).toUpperCase(Locale.ROOT);
        LokasiSimpan rak = new LokasiSimpan(rakTervalidasi, "Rak " + rakTervalidasi);
        LocalDate tanggalTerima = LocalDate.now();
        BarangTemuan barang = switch (wajib(tipe, "Tipe", MAKS_TIPE).toLowerCase(Locale.ROOT)) {
            case "umum" -> new BarangUmum(kodeBarang, namaBarang,
                    wajib(kategori, "Kategori", MAKS_KATEGORI), lokasiPenemuan, tanggalTerima, rak);
            case "identitas" -> new BarangIdentitas(kodeBarang, namaBarang, lokasiPenemuan, tanggalTerima, rak);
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
        if (!dao.ubahNama(kode(id), wajib(nama, "Nama", MAKS_NAMA_BARANG)))
            throw new SitemuException("Kode barang tidak ditemukan.");
    }

    public void hapus(String id) throws SitemuException {
        if (!dao.hapus(kode(id))) throw new SitemuException("Kode barang tidak ditemukan.");
    }
}
