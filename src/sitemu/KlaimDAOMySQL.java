package sitemu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Dibantu ChatGPT: simpan klaim, keputusan petugas, dan serah terima melalui JDBC.
public class KlaimDAOMySQL implements KlaimDAO {
    private SitemuException gagal(SQLException e) {
        String pesan = switch (e.getErrorCode()) {
            case 1146 -> "Tabel klaim belum tersedia. Jalankan sql/sitemu_e6.sql.";
            case 1062 -> "Barang ini sudah pernah diserahkan.";
            default -> "Kesalahan database: " + e.getMessage();
        };
        SitemuException hasil = new SitemuException(pesan);
        hasil.initCause(e);
        return hasil;
    }

    @Override
    public List<Riwayat> daftar(String kode) throws SitemuException {
        String sql = """
            select k.id_klaim, k.nama_pengaju, k.bukti, k.status, s.nama_petugas, s.waktu_serah
            from klaim_pengambilan k left join serah_terima s
              on s.kode_barang = k.kode_barang and s.id_klaim = k.id_klaim
            where k.kode_barang = ? order by k.id_klaim desc
            """;
        List<Riwayat> hasil = new ArrayList<>();
        try (Connection c = KoneksiSitemu.buka(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, kode);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String waktu = r.getString("waktu_serah");
                    hasil.add(new Riwayat(r.getLong("id_klaim"), r.getString("nama_pengaju"),
                            r.getString("bukti"), waktu == null ? r.getString("status") : "DISERAHKAN",
                            r.getString("nama_petugas"), waktu));
                }
            }
            return hasil;
        } catch (SQLException e) { throw gagal(e); }
    }

    @FunctionalInterface
    private interface Perubahan {
        void jalankan(Connection c) throws SQLException, SitemuException;
    }

    // Dibantu ChatGPT: kunci satu barang selama transaksi agar dua petugas
    // tidak dapat menyerahkan barang yang sama secara bersamaan.
    private void transaksi(String kode, Perubahan aksi) throws SitemuException {
        try (Connection c = KoneksiSitemu.buka()) {
            c.setAutoCommit(false);
            try {
                pastikanDititipkan(c, kode);
                aksi.jalankan(c);
                c.commit();
            } catch (SQLException | SitemuException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException pembatalan) { e.addSuppressed(pembatalan); }
                throw e;
            }
        } catch (SQLException e) { throw gagal(e); }
    }

    private void pastikanDititipkan(Connection c, String kode) throws SQLException, SitemuException {
        String sql = "select status from barang_temuan where kode=? for update";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, kode);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SitemuException("Barang tidak ditemukan. Muat ulang daftar.");
                if (!"DITITIPKAN".equals(r.getString(1)))
                    throw new SitemuException("Barang sudah dikembalikan.");
            }
        }
    }

    @Override
    public void ajukan(String kode, String nama, String bukti) throws SitemuException {
        transaksi(kode, c -> {
            String sql = "insert into klaim_pengambilan (kode_barang,nama_pengaju,bukti) values (?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, kode);
                p.setString(2, nama);
                p.setString(3, bukti);
                p.executeUpdate();
            }
        });
    }

    @Override
    public void setujui(String kode, long id) throws SitemuException {
        transaksi(kode, c -> {
            String sql = """
                    update klaim_pengambilan set status='DISETUJUI'
                    where kode_barang=? and id_klaim=? and status='MENUNGGU'
                    """;
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, kode);
                p.setLong(2, id);
                if (p.executeUpdate() != 1)
                    throw new SitemuException("Klaim tidak ditemukan atau telah disetujui.");
            }
        });
    }

    // Kedua perubahan harus berhasil bersama: simpan riwayat dan perbarui status barang.
    @Override
    public void serahkan(String kode, long id, String petugas) throws SitemuException {
        transaksi(kode, c -> {
            String sql = """
                    insert into serah_terima (kode_barang,id_klaim,nama_petugas)
                    select kode_barang,id_klaim,? from klaim_pengambilan
                    where kode_barang=? and id_klaim=? and status='DISETUJUI'
                    """;
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, petugas);
                p.setString(2, kode);
                p.setLong(3, id);
                if (p.executeUpdate() != 1)
                    throw new SitemuException("Pilih klaim yang sudah disetujui untuk barang ini.");
            }
            String ubah = "update barang_temuan set status='DIKEMBALIKAN' where kode=?";
            try (PreparedStatement p = c.prepareStatement(ubah)) {
                p.setString(1, kode);
                if (p.executeUpdate() != 1) throw new SitemuException("Status barang gagal diubah.");
            }
        });
    }
}
