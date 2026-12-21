import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public final class PemilihanDAO {
    private final Connection db;

    public PemilihanDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public int terbaru() throws SQLException {
        try (var ps = db.prepareStatement("SELECT MAX(id_pemilihan) FROM pemilihan"); var r = ps.executeQuery()) {
            r.next();
            return r.getInt(1);
        }
    }

    public int tambahSetelahRilis(int sebelumnya, Pemilihan baru) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        // Dua admin yang mengirim formulir bersamaan harus memeriksa periode yang sama.
        try (var ps = db.prepareStatement(
                "SELECT status, hasil_dirilis FROM pemilihan WHERE id_pemilihan=? FOR UPDATE")) {
            ps.setInt(1, sebelumnya);
            try (var r = ps.executeQuery()) {
                if (!r.next() || !"ditutup".equals(r.getString(1)) || !r.getBoolean(2))
                    throw new IllegalStateException("Rilis hasil pemilihan sebelumnya terlebih dahulu.");
            }
        }
        try (var ps = db.prepareStatement(
                "SELECT id_pemilihan FROM pemilihan ORDER BY id_pemilihan DESC LIMIT 1 FOR UPDATE");
             var r = ps.executeQuery()) {
            if (!r.next() || r.getInt(1) != sebelumnya)
                throw new IllegalStateException("Pemilihan baru sudah dibuat.");
        }
        return tambah(baru);
    }

    public int tambah(Pemilihan p) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                INSERT INTO pemilihan(nama_pemilihan,periode,waktu_mulai,waktu_selesai,durasi_memilih)
                VALUES (?,?,?,?,?)
                """, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNamaPemilihan());
            ps.setString(2, p.getPeriode());
            ps.setObject(3, p.getWaktuMulai());
            ps.setObject(4, p.getWaktuSelesai());
            ps.setInt(5, p.getDurasiMemilih());
            if (ps.executeUpdate() != 1) throw new SQLException("Data tidak dapat ditambahkan.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID baru tidak tersedia.");
                return keys.getInt(1);
            }
        }
    }

    public Optional<Pemilihan> cari(int id) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT * FROM pemilihan WHERE id_pemilihan=?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(new Pemilihan(
                        id, r.getString("nama_pemilihan"), r.getString("periode"),
                        r.getObject("waktu_mulai", LocalDateTime.class),
                        r.getObject("waktu_selesai", LocalDateTime.class), r.getInt("durasi_memilih"),
                        Pemilihan.Status.dariDb(r.getString("status")), Pemilihan.Mode.dariDb(r.getString("mode_status")),
                        r.getBoolean("hasil_dirilis"), r.getObject("waktu_rilis", LocalDateTime.class)));
            }
        }
    }

    static final String PERSIAPAN = "status='belum_dimulai' AND hasil_dirilis=0 "
            + "AND (mode_status='manual' OR CURRENT_TIMESTAMP<waktu_mulai)";

    public boolean aturJadwal(int id, LocalDateTime mulai, LocalDateTime selesai, int durasi)
            throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("UPDATE pemilihan SET waktu_mulai=?, waktu_selesai=?, durasi_memilih=? "
                + "WHERE id_pemilihan=? AND " + PERSIAPAN)) {
            ps.setObject(1, mulai);
            ps.setObject(2, selesai);
            ps.setInt(3, durasi);
            ps.setInt(4, id);
            return ps.executeUpdate() == 1;
        }
    }

    public void sinkronkan(int id) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE pemilihan SET status=CASE
                  WHEN CURRENT_TIMESTAMP>=waktu_selesai THEN 'ditutup'
                  WHEN CURRENT_TIMESTAMP>=waktu_mulai THEN 'dibuka'
                  ELSE 'belum_dimulai' END
                WHERE id_pemilihan=? AND mode_status='otomatis' AND hasil_dirilis=0
                """)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean bukaManual(int id) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("UPDATE pemilihan SET mode_status='manual', status='dibuka' "
                + "WHERE id_pemilihan=? AND " + PERSIAPAN)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean tutupManual(int id) throws SQLException {
        sinkronkan(id);
        String status = kunciStatus(id);
        if (!"dibuka".equals(status)) return false;
        String statusBerikutnya = adaSuara(id) ? "ditutup" : "belum_dimulai";
        try (PreparedStatement ps = db.prepareStatement("UPDATE pemilihan SET mode_status='manual', status=? "
                + "WHERE id_pemilihan=? AND status='dibuka' AND hasil_dirilis=0")) {
            ps.setString(1, statusBerikutnya);
            ps.setInt(2, id);
            if (ps.executeUpdate() != 1) return false;
        }
        if (!"ditutup".equals(statusBerikutnya)) new KodeAksesDAO(db).hanguskanSemua(id);
        return true;
    }

    public boolean kembalikanKePersiapan(int id) throws SQLException {
        String status = kunciStatus(id);
        if (!"ditutup".equals(status) || adaSuara(id)) return false;
        try (PreparedStatement ps = db.prepareStatement("UPDATE pemilihan SET mode_status='manual', status='belum_dimulai' "
                + "WHERE id_pemilihan=? AND status='ditutup' AND hasil_dirilis=0")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) return false;
        }
        new KodeAksesDAO(db).hanguskanSemua(id);
        return true;
    }

    private String kunciStatus(int id) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(
                "SELECT status, hasil_dirilis FROM pemilihan WHERE id_pemilihan=? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next() || r.getBoolean("hasil_dirilis")) return null;
                return r.getString("status");
            }
        }
    }

    private boolean adaSuara(int id) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(
                "SELECT EXISTS(SELECT 1 FROM suara WHERE id_pemilihan=?)")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getBoolean(1);
            }
        }
    }

    public boolean rilisHasil(int id) throws SQLException {
        sinkronkan(id);
        try (PreparedStatement ps = db.prepareStatement("UPDATE pemilihan SET hasil_dirilis=1, waktu_rilis=CURRENT_TIMESTAMP "
                + "WHERE id_pemilihan=? AND status='ditutup' AND hasil_dirilis=0")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
