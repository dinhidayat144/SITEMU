package sitemu;

import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import static sitemu.Tampilan.*;

// Dibantu ChatGPT: tampilan data titipan, pencarian dan navigasi ke klaim.
public class JendelaTemuan extends JFrame {
    private final KontrolDataBarang barang;
    private final KontrolKlaim klaim;
    private final JTextField cari = new JTextField(19);
    private final JLabel jumlah = new JLabel("Belum dimuat");
    private final JComboBox<String> urut = new JComboBox<>(new String[]{"Terbaru", "Nama A–Z"});
    private final JTable tabel = tabel("Kode", "Nama barang", "Kategori", "Lokasi temuan",
            "Diterima", "Rak", "Status");
    private List<KontrolDataBarang.BarisBarang> data = List.of();

    public JendelaTemuan(KontrolDataBarang barang, KontrolKlaim klaim) {
        super("SITEMU | Pos keamanan kampus");
        this.barang = barang;
        this.klaim = klaim;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(850, 480));
        setSize(1060, 595);
        setLocationRelativeTo(null);
        add(judul("SITEMU    /    Barang temuan"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBackground(LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        isi.add(pencarian(), BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(aksi(), BorderLayout.SOUTH);
        add(isi);
        int[] lebar = {95, 175, 130, 160, 105, 80, 140};
        for (int i = 0; i < lebar.length; i++)
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
    }

    private JPanel pencarian() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        p.setOpaque(false);
        p.add(new JLabel("Cari")); p.add(cari);
        cari.setToolTipText("Kode, nama barang, atau kategori");
        p.add(new JLabel("Urutkan")); p.add(urut);
        p.add(tombol("Muat ulang", this::muat));
        p.add(tombol("Tambah barang", this::tambah));
        urut.addActionListener(e -> muat());
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tampilkan(); }
            public void removeUpdate(DocumentEvent e) { tampilkan(); }
            public void changedUpdate(DocumentEvent e) { tampilkan(); }
        });
        return p;
    }

    private JPanel aksi() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(jumlah, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(tombol("Ubah nama", this::ubah));
        kanan.add(tombol("Hapus", this::hapus));
        kanan.add(tombol("Klaim & serah terima", this::bukaKlaim));
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    public void muat() {
        String pilihan = Integer.toString(urut.getSelectedIndex() + 1);
        proses(this, () -> barang.daftarTampil(pilihan), hasil -> {
            data = hasil;
            tampilkan();
        });
    }

    private void tampilkan() {
        String kata = cari.getText().trim().toLowerCase(Locale.ROOT);
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        for (var b : data) {
            String teks = String.join(" ", b.kode(), b.nama(), b.kategori());
            if (teks.toLowerCase(Locale.ROOT).contains(kata))
                model.addRow(new Object[]{b.kode(), b.nama(), b.kategori(), b.lokasi(),
                        b.tanggal(), b.rak(), b.status()});
        }
        jumlah.setText(model.getRowCount() + " dari " + data.size() + " barang");
    }

    private void tambah() {
        JComboBox<String> tipe = new JComboBox<>(new String[]{"Umum", "Identitas"});
        JTextField kode = new JTextField(26), nama = new JTextField(26);
        JTextField kategori = new JTextField(26), lokasi = new JTextField(26);
        JTextField rak = new JTextField("A2", 26);
        tipe.addActionListener(e -> kategori.setEnabled(tipe.getSelectedIndex() == 0));
        if (!form(this, "Tambah barang", "Tipe", tipe, "Kode barang", kode, "Nama barang", nama,
                "Kategori (untuk barang umum)", kategori, "Lokasi penemuan", lokasi,
                "Kode rak, misalnya A2 atau B1", rak)) return;
        String t = (String) tipe.getSelectedItem(), k = kode.getText(), n = nama.getText();
        String kat = kategori.getText(), l = lokasi.getText(), r = rak.getText();
        simpan(this, () -> barang.tambah(t, k, n, kat, l, r), () -> {
            cari.setText("");
            muat();
        });
    }

    private String kodeTerpilih() {
        int i = tabel.getSelectedRow();
        if (i < 0) { pesan(this, "Pilih satu barang di tabel terlebih dahulu."); return null; }
        return tabel.getValueAt(i, 0).toString();
    }

    private void ubah() {
        String kode = kodeTerpilih();
        if (kode == null) return;
        String lama = tabel.getValueAt(tabel.getSelectedRow(), 1).toString();
        String nama = JOptionPane.showInputDialog(this, "Nama baru untuk " + kode, lama);
        if (nama != null) simpan(this, () -> barang.ubahNama(kode, nama), () -> {
            cari.setText("");
            muat();
        });
    }

    private void hapus() {
        String kode = kodeTerpilih();
        if (kode != null && konfirmasi(this, "Hapus barang " + kode + "?"))
            simpan(this, () -> barang.hapus(kode), this::muat);
    }

    private void bukaKlaim() {
        String kode = kodeTerpilih();
        if (kode == null) return;
        String nama = tabel.getValueAt(tabel.getSelectedRow(), 1).toString();
        new DialogKlaim(this, klaim, kode, nama).buka();
        muat();
    }
}
