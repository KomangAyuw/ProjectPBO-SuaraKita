import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class KoneksiDatabase {
    private static final String URL = System.getenv().getOrDefault("SUARAKITA_DB_URL",
            "jdbc:mysql://localhost:3306/db_suarakita?useSSL=false&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("SUARAKITA_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("SUARAKITA_DB_PASSWORD", "");

    private KoneksiDatabase() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Connector/J tidak masuk classpath. Jalankan SuaraKita (F5) atau Project/run.cmd.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static <T> T jalankan(Transaksi<T> operasi) {
        try {
            return transaksi(operasi);
        } catch (SQLException e) {
            String pesan = switch (e.getErrorCode()) {
                case 1062 -> "Data duplikat. Periksa NRA atau nomor urut.";
                case 1451 -> "Data masih memiliki riwayat. Nonaktifkan hak pilih jika diperlukan.";
                case 1049, 1146, 1054 -> "Periksa apakah skema db_suarakita.sql terbaru sudah diimpor.";
                default -> e.getSQLState() == null ? e.getMessage() : "Operasi database gagal. Periksa koneksi dan skema.";
            };
            throw new IllegalStateException(pesan, e);
        }
    }

    @FunctionalInterface
    public interface Transaksi<T> {
        T jalankan(Connection koneksi) throws SQLException;
    }

    // Semua DAO dalam satu transaksi harus menerima koneksi yang sama.
    public static <T> T transaksi(Transaksi<T> operasi) throws SQLException {
        try (Connection db = getConnection()) {
            db.setAutoCommit(false);
            try {
                T hasil = operasi.jalankan(db);
                db.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                try {
                    db.rollback();
                } catch (SQLException gagalRollback) {
                    e.addSuppressed(gagalRollback);
                }
                throw e;
            }
        }
    }
}
