import java.sql.*;
import java.util.Optional;

public final class HakPilihDAO {
    private final Connection db;

    public HakPilihDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public record HakPilih(int id, int idAnggota, int idPemilihan, boolean berhakMemilih,
                           boolean sudahMemilih, String alasanPemblokiran) {}

    public record Partisipasi(int totalAnggota, int totalBerhak, int sudahMemilih,
                              int belumMemilih, double persentase) {}

    public void salinDaftarPemilih(int sebelumnya, int baru) throws SQLException {
        try (var ps = db.prepareStatement("""
                INSERT INTO hak_pilih (id_anggota, id_pemilihan, berhak_memilih, sudah_memilih, alasan_pemblokiran)
                SELECT id_anggota, ?, berhak_memilih, 0, alasan_pemblokiran
                FROM hak_pilih WHERE id_pemilihan=?
                """)) {
            ps.setInt(1, baru);
            ps.setInt(2, sebelumnya);
            ps.executeUpdate();
        }
    }

    public void daftarAnggota(int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                INSERT INTO hak_pilih(id_anggota,id_pemilihan) VALUES (?,?)
                ON DUPLICATE KEY UPDATE id_hak_pilih=id_hak_pilih
                """)) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            ps.executeUpdate();
        }
    }

    public Optional<HakPilih> cari(int anggota, int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT * FROM hak_pilih WHERE id_anggota=? AND id_pemilihan=?")) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(new HakPilih(r.getInt("id_hak_pilih"), anggota, pemilihan,
                                r.getBoolean("berhak_memilih"), r.getBoolean("sudah_memilih"),
                                r.getString("alasan_pemblokiran")));
            }
        }
    }

    public boolean aturHak(int anggota, int pemilihan, boolean berhak, String alasan) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        boolean berubah;
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE hak_pilih SET berhak_memilih=?, alasan_pemblokiran=?
                WHERE id_anggota=? AND id_pemilihan=? AND sudah_memilih=0
                """)) {
            ps.setBoolean(1, berhak);
            ps.setString(2, berhak ? null : alasan);
            ps.setInt(3, anggota);
            ps.setInt(4, pemilihan);
            berubah = ps.executeUpdate() == 1;
        }
        if (berubah && !berhak) new KodeAksesDAO(db).hanguskan(anggota, pemilihan);
        return berubah;
    }

    void tandaiMemilih(int anggota, int pemilihan) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        try (PreparedStatement ps = db.prepareStatement("""
                UPDATE hak_pilih SET sudah_memilih=1 WHERE id_anggota=? AND id_pemilihan=?
                AND berhak_memilih=1 AND sudah_memilih=0
                """)) {
            ps.setInt(1, anggota);
            ps.setInt(2, pemilihan);
            if (ps.executeUpdate() != 1) throw new SQLException("Hak pilih tidak tersedia.");
        }
    }

    public Optional<Partisipasi> partisipasi(int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT * FROM v_partisipasi_pemilihan WHERE id_pemilihan=?")) {
            ps.setInt(1, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(new Partisipasi(r.getInt("total_anggota"), r.getInt("total_berhak"),
                                r.getInt("sudah_memilih"), r.getInt("belum_memilih"),
                                r.getDouble("persentase_partisipasi")));
            }
        }
    }
}
