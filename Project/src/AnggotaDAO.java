
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class AnggotaDAO {

    private final Connection db;

    public AnggotaDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    private String normalisasi(String nra) {
        return nra.trim().toUpperCase(Locale.ROOT);
    }

    private Anggota baca(ResultSet r) throws SQLException {
        return new Anggota(
                r.getInt("id_anggota"),
                r.getString("nra"),
                r.getString("nama"),
                r.getBoolean("berhak_memilih"),
                r.getBoolean("sudah_memilih")
        );
    }

    private static final String DATA = """
            SELECT a.id_anggota, a.nra, a.nama,
                   h.berhak_memilih, h.sudah_memilih
            FROM anggota a
            JOIN hak_pilih h
              ON a.id_anggota = h.id_anggota
             AND h.id_pemilihan = ?
            """;

    public Optional<Anggota> cariByNra(int pemilihan, String nra)
            throws SQLException {

        try (PreparedStatement ps =
                db.prepareStatement(DATA + "WHERE a.nra=?")) {

            ps.setInt(1, pemilihan);
            ps.setString(2, normalisasi(nra));

            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    return Optional.empty();
                }

                return Optional.of(baca(r));
            }
        }
    }

    public List<Anggota> cari(int pemilihan, String kata)
            throws SQLException {

        try (PreparedStatement ps = db.prepareStatement(
                DATA + """
                        WHERE LOCATE(?,a.nra)>0
                           OR LOCATE(?,a.nama)>0
                        ORDER BY a.nra
                        """)) {

            ps.setInt(1, pemilihan);
            ps.setString(2, kata.trim());
            ps.setString(3, kata.trim());

            try (ResultSet r = ps.executeQuery()) {
                List<Anggota> hasil = new ArrayList<>();

                while (r.next()) {
                    hasil.add(baca(r));
                }

                return hasil;
            }
        }
    }

    public int tambah(String nra, String nama) throws SQLException {

        try (PreparedStatement ps = db.prepareStatement(
                "INSERT INTO anggota(nra,nama) VALUES (?,?)",
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, normalisasi(nra));
            ps.setString(2, nama.trim());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Data tidak dapat ditambahkan.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID baru tidak tersedia.");
                }

                return keys.getInt(1);
            }
        }
    }

    public boolean perbarui(Anggota a) throws SQLException {

        try (PreparedStatement ps = db.prepareStatement(
                "UPDATE anggota SET nra=?, nama=? WHERE id_anggota=?")) {

            ps.setString(1, normalisasi(a.getNra()));
            ps.setString(2, a.getNama());
            ps.setInt(3, a.getIdPengguna());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(int id) throws SQLException {

        try (PreparedStatement ps =
                db.prepareStatement(
                        "DELETE FROM anggota WHERE id_anggota=?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public void hapusDariPemilihan(int anggota, int pemilihan)
            throws SQLException {

        boolean autoCommitAwal = db.getAutoCommit();
        Savepoint savepoint = null;

        try {
            if (autoCommitAwal) {
                db.setAutoCommit(false);
            } else {
                savepoint = db.setSavepoint();
            }

            try (PreparedStatement ps = db.prepareStatement(
                    "DELETE FROM kode_akses "
                    + "WHERE id_anggota=? AND id_pemilihan=?")) {

                ps.setInt(1, anggota);
                ps.setInt(2, pemilihan);

                ps.executeUpdate();
            }

            try (PreparedStatement ps = db.prepareStatement(
                    "DELETE FROM hak_pilih "
                    + "WHERE id_anggota=? "
                    + "AND id_pemilihan=? "
                    + "AND sudah_memilih=0")) {

                ps.setInt(1, anggota);
                ps.setInt(2, pemilihan);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "Hak pilih tidak bisa dihapus. "
                            + "Anggota mungkin sudah menggunakan hak pilihnya."
                    );
                }
            }

            try (PreparedStatement ps = db.prepareStatement(
                    "DELETE FROM anggota "
                    + "WHERE id_anggota=? "
                    + "AND NOT EXISTS ("
                    + "SELECT 1 FROM hak_pilih "
                    + "WHERE id_anggota=?"
                    + ")")) {

                ps.setInt(1, anggota);
                ps.setInt(2, anggota);

                ps.executeUpdate();
            }

            if (autoCommitAwal) {
                db.commit();
            }

        } catch (SQLException e) {

            if (autoCommitAwal) {
                db.rollback();
            } else if (savepoint != null) {
                db.rollback(savepoint);
            }

            throw e;

        } finally {

            if (autoCommitAwal) {
                db.setAutoCommit(true);
            }
        }
    }

    public void impor(int pemilihan, List<Anggota> anggota)
            throws SQLException {

        if (db.getAutoCommit()) {
            throw new SQLException(
                    "Operasi ini memerlukan transaksi aktif."
            );
        }

        HakPilihDAO hak = new HakPilihDAO(db);

        for (Anggota a : anggota) {

            String nra = normalisasi(a.getNra());

            try (PreparedStatement ps = db.prepareStatement(
                    "INSERT INTO anggota(nra,nama) VALUES (?,?) "
                    + "ON DUPLICATE KEY UPDATE nra=nra")) {

                ps.setString(1, nra);
                ps.setString(2, a.getNama());

                ps.executeUpdate();
            }

            int id;

            try (PreparedStatement ps = db.prepareStatement(
                    "SELECT id_anggota FROM anggota WHERE nra=?")) {

                ps.setString(1, nra);

                try (ResultSet r = ps.executeQuery()) {

                    if (!r.next()) {
                        throw new SQLException("NRA tidak ditemukan.");
                    }

                    id = r.getInt(1);
                }
            }

            hak.daftarAnggota(id, pemilihan);
        }
    }
}
