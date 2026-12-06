package sitemu;

import java.util.List;

// Dibantu ChatGPT: pisahkan penyimpanan klaim dari logika tampilan.
public interface KlaimDAO {
    record Riwayat(long id, String pengaju, String bukti, String status,
                   String petugas, String waktuSerah) {}

    List<Riwayat> daftar(String kode) throws SitemuException;
    void ajukan(String kode, String nama, String bukti) throws SitemuException;
    void setujui(String kode, long id) throws SitemuException;
    void serahkan(String kode, long id, String petugas) throws SitemuException;
}
