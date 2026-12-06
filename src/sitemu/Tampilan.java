package sitemu;

import java.awt.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Dibantu ChatGPT: komponen tampilan bersama dan akses data di luar thread Swing.
final class Tampilan {
    private Tampilan() {}
    static final Color HIJAU = new Color(15, 82, 78);
    static final Color LATAR = new Color(243, 247, 246);

    static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setMargin(new Insets(7, 12, 7, 12));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 21));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(HIJAU);
        label.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        return label;
    }

    static JTable tabel(String... kolom) {
        JTable tabel = new JTable(new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int baris, int kolom) { return false; }
        });
        tabel.setRowHeight(32);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(224, 231, 229));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(new Color(209, 237, 230));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 32));
        return tabel;
    }

    static boolean konfirmasi(Component pemilik, String pesan) {
        return JOptionPane.showConfirmDialog(pemilik, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static void pesan(Component pemilik, String isi) {
        JOptionPane.showMessageDialog(pemilik, isi, "SITEMU", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean form(Component pemilik, String judul, Object... isian) {
        return JOptionPane.showConfirmDialog(pemilik, isian, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    // Dialog modal mencegah klik ganda; SwingWorker tetap membiarkan EDT menggambar layar.
    static <T> void proses(Window pemilik, Callable<T> tugas, Consumer<T> sukses) {
        JDialog tunggu = new JDialog(pemilik, "SITEMU", Dialog.ModalityType.APPLICATION_MODAL);
        tunggu.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        tunggu.add(new JLabel("Memproses data…", SwingConstants.CENTER));
        tunggu.setSize(255, 105);
        tunggu.setLocationRelativeTo(pemilik);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return tugas.call(); }
            @Override protected void done() {
                tunggu.dispose();
                try { sukses.accept(get()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                catch (ExecutionException e) { pesan(pemilik, e.getCause().getMessage()); }
            }
        }.execute();
        tunggu.setVisible(true);
    }

    @FunctionalInterface
    interface Aksi { void jalankan() throws SitemuException; }

    static void simpan(Window pemilik, Aksi aksi, Runnable muatUlang) {
        proses(pemilik, () -> { aksi.jalankan(); return true; }, hasil -> muatUlang.run());
    }
}
