package sitemu;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Dibantu ChatGPT: gunakan perekam panggilan DAO untuk memeriksa validasi klaim.
class KontrolKlaimTest {
    private final DaoUji dao = new DaoUji();
    private final KontrolKlaim kontrol = new KontrolKlaim(dao);

    @Test
    @DisplayName("Bukti klaim dibersihkan sebelum diteruskan ke DAO")
    void buktiDiteruskanTanpaSpasiPinggir() throws SitemuException {
        kontrol.ajukan("BT-001", "Rani", "  Ada stiker biru  ");
        assertEquals("Ada stiker biru", dao.buktiTersimpan);
    }

    @Test
    @DisplayName("Nama petugas kosong ditolak sebelum serah terima")
    void namaPetugasKosongDitolak() {
        var gagal = assertThrows(SitemuException.class, () -> kontrol.serahkan("BT-001", 1L, "  "));
        assertEquals("Nama petugas wajib diisi.", gagal.getMessage());
        assertFalse(dao.serahDipanggil);
    }

    private static class DaoUji implements KlaimDAO {
        private String buktiTersimpan;
        private boolean serahDipanggil;
        public void ajukan(String kode, String nama, String bukti) { buktiTersimpan = bukti; }
        public void serahkan(String kode, long id, String petugas) { serahDipanggil = true; }
        public List<Riwayat> daftar(String kode) { throw new UnsupportedOperationException(); }
        public void setujui(String kode, long id) { throw new UnsupportedOperationException(); }
    }
}
