import java.sql.*;
import java.util.Optional;

public final class AdminDAO {
    private final Connection db;

    public AdminDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public boolean tersedia() throws SQLException {
        try (var ps = db.prepareStatement("SELECT id_admin FROM admin LIMIT 1"); var r = ps.executeQuery()) {
            return r.next();
        }
    }

    public void buat(String nama, String username, String hash) throws SQLException {
        try (var ps = db.prepareStatement("INSERT INTO admin(nama,username,password_hash) VALUES (?,?,?)")) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, hash);
            ps.executeUpdate();
        }
    }

    public Optional<Admin> cariByUsername(String username) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT id_admin, username, nama, password_hash FROM admin WHERE username = ?")) {
            ps.setString(1, username.trim());
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(new Admin(r.getInt("id_admin"), r.getString("username"),
                                r.getString("nama"), r.getString("password_hash")));
            }
        }
    }
}
