package sitemu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Dibantu ChatGPT: gunakan pengaturan koneksi yang sama untuk barang dan klaim.
final class KoneksiSitemu {
    private KoneksiSitemu() {}

    static Connection buka() throws SQLException {
        String url = System.getenv().getOrDefault("SITEMU_DB_URL",
                "jdbc:mysql://localhost:3306/sitemu?serverTimezone=Asia/Jakarta&connectTimeout=5000&socketTimeout=15000");
        String user = System.getenv().getOrDefault("SITEMU_DB_USER", "root");
        String password = System.getenv().getOrDefault("SITEMU_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }
}
