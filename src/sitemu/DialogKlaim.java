package sitemu;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static sitemu.Tampilan.*;

// Dibantu ChatGPT: tampilkan pengajuan, bukti, persetujuan, dan catatan penyerahan per barang.
final class DialogKlaim extends JDialog {
    private final KontrolKlaim kontrol;
    private final String kode;
    private final JTable tabel = tabel("ID", "Pengaju", "Status", "Petugas", "Waktu serah");
    private final JTextArea bukti = new JTextArea(3, 40);
    private List<KontrolKlaim.Baris> data = List.of();

    DialogKlaim(JFrame induk, KontrolKlaim kontrol, String kode, String nama) {
        super(induk, "Klaim & serah terima", true);
        this.kontrol = kontrol;
        this.kode = kode;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(850, 475);
        setMinimumSize(new Dimension(720, 400));
        setLocationRelativeTo(induk);
        add(judul(kode + "    /    " + nama), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(14, 15, 12, 15));
        isi.add(new JScrollPane(tabel));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(190);
        isi.add(detail(), BorderLayout.SOUTH);
        add(isi);
        tabel.getSelectionModel().addListSelectionListener(e -> tampilkanBukti());
    }

    private JPanel detail() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        bukti.setEditable(false);
        bukti.setLineWrap(true);
        bukti.setWrapStyleWord(true);
        p.add(new JLabel("Bukti klaim yang dipilih"), BorderLayout.NORTH);
        p.add(new JScrollPane(bukti));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(tombol("Catat klaim", this::ajukan));
        tombol.add(tombol("Setujui", this::setujui));
        tombol.add(tombol("Serahkan", this::serahkan));
        tombol.add(tombol("Tutup", this::dispose));
        p.add(tombol, BorderLayout.SOUTH);
        return p;
    }

    void buka() {
        SwingUtilities.invokeLater(this::muat);
        setVisible(true);
    }

    private void muat() {
        proses(this, () -> kontrol.daftar(kode), hasil -> {
            DefaultTableModel model = (DefaultTableModel) tabel.getModel();
            model.setRowCount(0);
            data = hasil;
            for (var k : data)
                model.addRow(new Object[]{k.id(), k.pengaju(), k.status(), k.petugas(), k.waktuSerah()});
            if (data.size() == 1) tabel.setRowSelectionInterval(0, 0);
            tampilkanBukti();
        });
    }

    private void tampilkanBukti() {
        int i = tabel.getSelectedRow();
        String awal = data.isEmpty() ? "Belum ada klaim untuk barang ini." : "Pilih baris klaim.";
        bukti.setText(i < 0 ? awal : data.get(i).bukti());
        bukti.setCaretPosition(0);
    }

    private KontrolKlaim.Baris pilihan() {
        int i = tabel.getSelectedRow();
        if (i < 0) { pesan(this, "Pilih baris klaim terlebih dahulu."); return null; }
        return data.get(i);
    }

    private void ajukan() {
        JTextField nama = new JTextField(28);
        JTextArea ciri = new JTextArea(4, 28);
        ciri.setLineWrap(true);
        ciri.setWrapStyleWord(true);
        if (!form(this, "Catat klaim", "Nama pengaju", nama,
                "Bukti atau ciri khusus barang", new JScrollPane(ciri))) return;
        String n = nama.getText(), b = ciri.getText();
        simpan(this, () -> kontrol.ajukan(kode, n, b), this::muat);
    }

    private void setujui() {
        var k = pilihan();
        if (k == null) return;
        if (konfirmasi(this, "Bukti " + k.pengaju() + " sudah diperiksa dan sesuai?"))
            simpan(this, () -> kontrol.setujui(kode, k.id()), this::muat);
    }

    private void serahkan() {
        var k = pilihan();
        if (k == null) return;
        String petugas = JOptionPane.showInputDialog(this, "Nama petugas yang menyerahkan barang:");
        if (petugas == null) return;
        if (konfirmasi(this, "Catat penyerahan " + kode + " kepada " + k.pengaju() + "?"))
            simpan(this, () -> kontrol.serahkan(kode, k.id(), petugas), this::muat);
    }
}
