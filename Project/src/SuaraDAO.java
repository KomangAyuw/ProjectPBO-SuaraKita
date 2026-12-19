import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class SuaraDAO {
    private final Connection db;

    public SuaraDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public record Hasil(int idKandidat, int nomorUrut, String namaKetua, int totalSuara) {}

    // Service memvalidasi sesi dan memanggil metode ini di dalam KoneksiDatabase.transaksi.
    public void simpan(int anggota, int pemilihan, int kode, int kandidat) throws SQLException {
        if (db.getAutoCommit()) throw new SQLException("Operasi ini memerlukan transaksi aktif.");
        try (PreparedStatement ps = db.prepareStatement("""
                SELECT id_pemilihan FROM pemilihan WHERE id_pemilihan=? AND hasil_dirilis=0 AND
                ((mode_status='manual' AND status='dibuka') OR
                 (mode_status='otomatis' AND waktu_mulai<=CURRENT_TIMESTAMP AND waktu_selesai>CURRENT_TIMESTAMP))
                FOR UPDATE
                """)) {
            ps.setInt(1, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) throw new SQLException("Pemilihan tidak dibuka.");
            }
        }
        new HakPilihDAO(db).tandaiMemilih(anggota, pemilihan);
        new KodeAksesDAO(db).gunakan(kode, anggota, pemilihan);
        try (PreparedStatement ps = db.prepareStatement("INSERT INTO suara(id_pemilihan,id_kandidat) VALUES (?,?)")) {
            ps.setInt(1, pemilihan);
            ps.setInt(2, kandidat);
            ps.executeUpdate();
        }
    }

    public List<Hasil> quickCount(int pemilihan) throws SQLException {
        return bacaHasil(pemilihan, "SELECT * FROM v_quick_count WHERE id_pemilihan=? ORDER BY nomor_urut");
    }

    public List<Hasil> hasilResmi(int pemilihan) throws SQLException {
        return bacaHasil(pemilihan, "SELECT * FROM v_hasil_pemilihan WHERE id_pemilihan=? ORDER BY nomor_urut");
    }

    private List<Hasil> bacaHasil(int pemilihan, String sql) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                List<Hasil> hasil = new ArrayList<>();
                while (r.next()) {
                    hasil.add(new Hasil(r.getInt("id_kandidat"), r.getInt("nomor_urut"),
                                r.getString("nama_ketua"), r.getInt("total_suara")));
                }
                return hasil;
            }
        }
    }
}
