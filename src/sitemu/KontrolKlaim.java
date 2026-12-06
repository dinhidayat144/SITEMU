package sitemu;

import java.util.List;
import static sitemu.ValidasiTeks.wajib;

// Dibantu ChatGPT: periksa masukan dan siapkan riwayat untuk jendela klaim.
public class KontrolKlaim {
    // Dibantu ChatGPT: beri nama batas panjang isian klaim.
    private static final int MAKS_NAMA_PENGAJU = 80;
    private static final int MAKS_BUKTI = 300;
    private static final int MAKS_NAMA_PETUGAS = 80;
    private final KlaimDAO dao;

    public KontrolKlaim(KlaimDAO dao) { this.dao = dao; }

    public record Baris(long id, String pengaju, String bukti, String status,
                        String petugas, String waktuSerah) {}

    public List<Baris> daftar(String kode) throws SitemuException {
        return dao.daftar(kode).stream().map(r -> new Baris(
                r.id(), r.pengaju(), r.bukti(), r.status(),
                r.petugas() == null ? "-" : r.petugas(),
                r.waktuSerah() == null ? "-" : r.waktuSerah())).toList();
    }

    public void ajukan(String kode, String nama, String bukti) throws SitemuException {
        dao.ajukan(kode, wajib(nama, "Nama pengaju", MAKS_NAMA_PENGAJU), wajib(bukti, "Bukti klaim", MAKS_BUKTI));
    }

    public void setujui(String kode, long id) throws SitemuException {
        dao.setujui(kode, id);
    }

    public void serahkan(String kode, long id, String petugas) throws SitemuException {
        dao.serahkan(kode, id, wajib(petugas, "Nama petugas", MAKS_NAMA_PETUGAS));
    }
}
