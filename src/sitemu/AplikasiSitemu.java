package sitemu;

import javax.swing.*;

// Dibantu ChatGPT: rangkai dua controller dengan DAO MariaDB dan buka GUI pada EDT.
public class AplikasiSitemu {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                System.err.println("Menggunakan tampilan Swing bawaan.");
            }
            var barang = new KontrolDataBarang(new BarangTemuanDAOMySQL());
            var klaim = new KontrolKlaim(new KlaimDAOMySQL());
            var jendela = new JendelaTemuan(barang, klaim);
            jendela.setVisible(true);
            jendela.muat();
        });
    }
}
