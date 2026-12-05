package sitemu;

import java.util.List;

// Dibantu ChatGPT: pisahkan kontrak CRUD dari perintah SQL.
public interface BarangTemuanDAO {
    void tambah(BarangTemuan barang) throws SitemuException;
    List<BarangTemuan> daftar() throws SitemuException;
    boolean ubahNama(String kode, String namaBaru) throws SitemuException;
    boolean hapus(String kode) throws SitemuException;
}
