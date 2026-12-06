package sitemu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Dibantu ChatGPT: siapkan DAO di memori dan periksa validasi serta urutan barang.
class KontrolDataBarangTest {
    private final DaoUji dao = new DaoUji();
    private final KontrolDataBarang kontrol = new KontrolDataBarang(dao);

    private void tambahUmum(String nama) throws SitemuException {
        kontrol.tambah("Umum", "BT-UJI", nama, "Aksesori", "Kantin", "A2");
    }

    @Test
    @DisplayName("Nama tepat 100 karakter diterima dan diteruskan ke DAO")
    void namaTepatBatasDiterima() throws SitemuException {
        String nama = "A".repeat(100);
        tambahUmum(nama);
        assertEquals(nama, dao.barang.get(0).getNama());
    }

    @Test
    @DisplayName("Nama 101 karakter ditolak sebelum disimpan")
    void namaLewatBatasDitolak() {
        var gagal = assertThrows(SitemuException.class, () -> tambahUmum("A".repeat(101)));
        assertEquals("Nama maksimal 100 karakter.", gagal.getMessage());
        assertTrue(dao.barang.isEmpty());
    }

    @Test
    @DisplayName("Barang identitas otomatis berkategori Identitas")
    void kategoriIdentitasOtomatis() throws SitemuException {
        kontrol.tambah("Identitas", "BT-ID", "Kartu uji", "", "Kantin", "A2");
        assertEquals("Identitas", dao.barang.get(0).getKategori());
    }

    @Test
    @DisplayName("Urutan nama tidak membedakan huruf besar dan kecil")
    void urutNamaTanpaMembedakanKapital() throws SitemuException {
        LocalDate tanggal = LocalDate.of(2026, 11, 6);
        LokasiSimpan rak = new LokasiSimpan("A2", "Rak A2");
        dao.tambah(new BarangUmum("BT-01", "Dompet", "Aksesori", "Kantin", tanggal, rak));
        dao.tambah(new BarangUmum("BT-02", "botol", "Aksesori", "Kantin", tanggal, rak));
        var kode = kontrol.daftarTampil("2").stream().map(KontrolDataBarang.BarisBarang::kode).toList();
        assertEquals(List.of("BT-02", "BT-01"), kode);
    }

    private static class DaoUji implements BarangTemuanDAO {
        private final List<BarangTemuan> barang = new ArrayList<>();
        public void tambah(BarangTemuan baru) { barang.add(baru); }
        public List<BarangTemuan> daftar() { return List.copyOf(barang); }
        public boolean ubahNama(String kode, String namaBaru) { throw new UnsupportedOperationException(); }
        public boolean hapus(String kode) { throw new UnsupportedOperationException(); }
    }
}
