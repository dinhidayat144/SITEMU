package sitemu;

// Dibantu ChatGPT: berkas awal merangkai objek, lalu menyerahkan interaksi kepada menu.
public class MenuBarangE5 {
    public static void main(String[] args) {
        BarangTemuanDAO dao = new BarangTemuanDAOMySQL();
        KontrolDataBarang kontrol = new KontrolDataBarang(dao);
        new MenuBarang(kontrol).jalankan();
    }
}
