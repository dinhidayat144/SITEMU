package sitemu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Dibantu ChatGPT: simpan dan baca objek Checkpoint 1 melalui JDBC.
public class BarangTemuanDAOMySQL implements BarangTemuanDAO {
    private Connection buka() throws SQLException {
        String url = System.getenv().getOrDefault("SITEMU_DB_URL",
                "jdbc:mysql://localhost:3306/sitemu?serverTimezone=Asia/Jakarta");
        String user = System.getenv().getOrDefault("SITEMU_DB_USER", "root");
        String password = System.getenv().getOrDefault("SITEMU_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    private SitemuException gagal(SQLException e) {
        String pesan = switch (e.getErrorCode()) {
            case 1062 -> "Kode barang sudah terdaftar.";
            case 1452 -> "Kode rak tidak terdaftar di lokasi_simpan.";
            default -> "Kesalahan database: " + e.getMessage();
        };
        SitemuException hasil = new SitemuException(pesan);
        hasil.initCause(e);
        return hasil;
    }

    @Override
    public void tambah(BarangTemuan b) throws SitemuException {
        String sql = "insert into barang_temuan (kode,nama,tipe,kategori,lokasi_penemuan,tanggal_terima,kode_rak,status) values (?,?,?,?,?,?,?,?)";
        try (Connection c = buka(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, b.getKode());
            p.setString(2, b.getNama());
            p.setString(3, b instanceof BarangIdentitas ? "IDENTITAS" : "UMUM");
            p.setString(4, b.getKategori());
            p.setString(5, b.getLokasiPenemuan());
            p.setDate(6, Date.valueOf(b.getTanggalTerima()));
            p.setString(7, b.getLokasiSimpan().kodeLokasi());
            p.setString(8, b.getStatus().name());
            p.executeUpdate();
        } catch (SQLException e) { throw gagal(e); }
    }

    @Override
    public List<BarangTemuan> daftar() throws SitemuException {
        String sql = "select b.*, r.label_rak from barang_temuan b join lokasi_simpan r on r.kode_rak=b.kode_rak order by b.kode";
        List<BarangTemuan> daftar = new ArrayList<>();
        try (Connection c = buka(); PreparedStatement p = c.prepareStatement(sql);
                ResultSet r = p.executeQuery()) {
            while (r.next()) {
                String kode = r.getString("kode");
                String nama = r.getString("nama");
                String lokasi = r.getString("lokasi_penemuan");
                var tanggal = r.getDate("tanggal_terima").toLocalDate();
                var rak = new LokasiSimpan(r.getString("kode_rak"), r.getString("label_rak"));
                BarangTemuan b = "IDENTITAS".equals(r.getString("tipe"))
                        ? new BarangIdentitas(kode, nama, lokasi, tanggal, rak)
                        : new BarangUmum(kode, nama, r.getString("kategori"), lokasi, tanggal, rak);
                if ("DIKEMBALIKAN".equals(r.getString("status"))) b.tandaiDikembalikan();
                daftar.add(b);
            }
            return daftar;
        } catch (SQLException e) { throw gagal(e); }
    }

    @Override
    public boolean ubahNama(String kode, String namaBaru) throws SitemuException {
        String sql = "update barang_temuan set nama=? where kode=?";
        try (Connection c = buka(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, namaBaru);
            p.setString(2, kode);
            if (p.executeUpdate() > 0) return true;
            // Sebagian pengaturan JDBC melaporkan nol jika nama sudah sama.
            try (PreparedStatement cek = c.prepareStatement("select kode from barang_temuan where kode=?")) {
                cek.setString(1, kode);
                try (ResultSet r = cek.executeQuery()) { return r.next(); }
            }
        } catch (SQLException e) { throw gagal(e); }
    }

    @Override
    public boolean hapus(String kode) throws SitemuException {
        try (Connection c = buka(); PreparedStatement p = c.prepareStatement("delete from barang_temuan where kode=?")) {
            p.setString(1, kode);
            return p.executeUpdate() == 1;
        } catch (SQLException e) { throw gagal(e); }
    }
}
