import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class KodeAksesDAO {
    private final Connection db;

    public KodeAksesDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public record Riwayat(int id, int admin, LocalDateTime dibuat, LocalDateTime kadaluarsa,
                          LocalDateTime digunakan, KodeAkses.Status status) {}

    private static final String DATA_RIWAYAT = """
            SELECT id_kode, id_admin, waktu_dibuat, waktu_kadaluarsa, waktu_digunakan,
                   CASE WHEN status='AKTIF' AND waktu_kadaluarsa<=CURRENT_TIMESTAMP
                        THEN 'KADALUARSA' ELSE status END AS status_efektif
            FROM kode_akses WHERE id_anggota=? AND id_pemilihan=?
            """;

    public java.util.Map<Integer, String> statusTerakhir(int pemilihan) throws SQLException {
        var status = new java.util.HashMap<Integer, String>();
        try (var ps = db.prepareStatement("""
                SELECT id_anggota, CASE WHEN status='AKTIF' AND waktu_kadaluarsa<=CURRENT_TIMESTAMP
                    THEN 'KADALUARSA' ELSE status END AS efektif
                FROM kode_akses WHERE id_pemilihan=? ORDER BY id_kode
                """)) {
            ps.setInt(1, pemilihan);
            try (var r = ps.executeQuery()) {
                while (r.next()) status.put(r.getInt(1), r.getString(2));
            }
        }
        return status;
    }

    public Optional<Riwayat> cariAktif(int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(DATA_RIWAYAT
                + "AND status='AKTIF' AND waktu_kadaluarsa>CURRENT_TIMESTAMP")) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(baca(r));
            }
        }
    }

    public Optional<String> hashAktif(int id, int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                SELECT kode_hash FROM kode_akses WHERE id_kode=? AND id_anggota=? AND id_pemilihan=?
                AND status='AKTIF' AND waktu_kadaluarsa>CURRENT_TIMESTAMP
                """)) {
            ps.setInt(1, id);
            ps.setInt(2, anggota);
            ps.setInt(3, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(r.getString(1));
            }
        }
    }

    private Riwayat baca(ResultSet r) throws SQLException {
        return new Riwayat(r.getInt("id_kode"), r.getInt("id_admin"),
                r.getObject("waktu_dibuat", LocalDateTime.class),
                r.getObject("waktu_kadaluarsa", LocalDateTime.class),
                r.getObject("waktu_digunakan", LocalDateTime.class),
                KodeAkses.Status.valueOf(r.getString("status_efektif")));
    }

    public List<Riwayat> riwayat(int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(DATA_RIWAYAT + "ORDER BY id_kode DESC")) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                List<Riwayat> hasil = new ArrayList<>();
                while (r.next()) {
                    hasil.add(baca(r));
                }
                return hasil;
            }
        }
    }

    public void hanguskan(int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE kode_akses SET status=IF(waktu_kadaluarsa<=CURRENT_TIMESTAMP,'KADALUARSA','HANGUS')
                WHERE id_anggota=? AND id_pemilihan=? AND status='AKTIF'
                """)) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            ps.executeUpdate();
        }
    }

    public void hanguskanSemua(int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE kode_akses SET status=IF(waktu_kadaluarsa<=CURRENT_TIMESTAMP,'KADALUARSA','HANGUS')
                WHERE id_pemilihan=? AND status='AKTIF'
                """)) {
            ps.setInt(1, pemilihan);
            ps.executeUpdate();
        }
    }

    // Service mengirim hash yang sudah dibuat, bukan kode yang ditampilkan kepada pemilih.
    public int terbitkan(int anggota, int pemilihan, int admin, String kodeHash) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        if (kodeHash == null || kodeHash.isBlank()) throw new SQLException("Hash kode wajib diisi.");
        // Kunci pemilihan sebelum hak pilih, sama seperti transaksi voting.
        try (var ps = db.prepareStatement("""
                SELECT id_pemilihan FROM pemilihan WHERE id_pemilihan=? AND hasil_dirilis=0
                AND status<>'ditutup' AND (mode_status='manual' OR CURRENT_TIMESTAMP<waktu_selesai)
                FOR UPDATE
                """)) {
            ps.setInt(1, pemilihan);
            try (var r = ps.executeQuery()) {
                if (!r.next()) throw new SQLException("Pemilihan sudah ditutup.");
            }
        }
        try (PreparedStatement ps = db.prepareStatement("""
                SELECT id_hak_pilih FROM hak_pilih WHERE id_anggota=? AND id_pemilihan=?
                AND berhak_memilih=1 AND sudah_memilih=0 FOR UPDATE
                """)) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) throw new SQLException("Hak pilih tidak tersedia.");
            }
        }
        hanguskan(anggota, pemilihan);
        try (PreparedStatement ps = db.prepareStatement("INSERT INTO kode_akses(id_anggota,id_pemilihan,id_admin,kode_hash) VALUES (?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            ps.setInt(3, admin);
            ps.setString(4, kodeHash);
            if (ps.executeUpdate() != 1) throw new SQLException("Data tidak dapat ditambahkan.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID baru tidak tersedia.");
                return keys.getInt(1);
            }
        }
    }

    void gunakan(int kode, int anggota, int pemilihan) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE kode_akses SET status='DIGUNAKAN', waktu_digunakan=CURRENT_TIMESTAMP
                WHERE id_kode=? AND id_anggota=? AND id_pemilihan=?
                AND status='AKTIF' AND waktu_kadaluarsa>CURRENT_TIMESTAMP
                """)) {
            ps.setInt(1, kode);
            ps.setInt(2, anggota);
            ps.setInt(3, pemilihan);
            if (ps.executeUpdate() != 1) throw new SQLException("Kode tidak aktif.");
        }
    }
}
