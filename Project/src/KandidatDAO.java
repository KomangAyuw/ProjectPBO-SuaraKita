import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class KandidatDAO {
    private final Connection db;

    public KandidatDAO(Connection db) {
        this.db = java.util.Objects.requireNonNull(db);
    }

    public List<Kandidat> daftarKandidat(int pemilihan) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("SELECT * FROM kandidat WHERE id_pemilihan=? ORDER BY nomor_urut")) {
            ps.setInt(1, pemilihan);
            try (ResultSet r = ps.executeQuery()) {
                List<Kandidat> hasil = new ArrayList<>();
                while (r.next()) {
                    hasil.add(new Kandidat(r.getInt("id_kandidat"), pemilihan, r.getInt("nomor_urut"),
                                r.getString("nama_ketua"), r.getString("visi"), r.getString("misi"),
                                r.getString("rekap_kerja_nyata"), r.getString("foto_path"), 0));
                }
                return hasil;
            }
        }
    }

    private static final String BOLEH_UBAH = "SELECT id_pemilihan FROM pemilihan "
            + "WHERE id_pemilihan=? AND " + PemilihanDAO.PERSIAPAN;

    public int tambah(Kandidat k) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("""
                INSERT INTO kandidat(nomor_urut,nama_ketua,visi,misi,rekap_kerja_nyata,foto_path,id_pemilihan)
                SELECT ?,?,?,?,?,?,id_pemilihan FROM pemilihan WHERE id_pemilihan=? AND
                """ + PemilihanDAO.PERSIAPAN, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, k.getNomorUrut());
            ps.setString(2, k.getNamaKetua());
            ps.setString(3, k.getVisi());
            ps.setString(4, k.getMisi());
            ps.setString(5, k.getRekapKerjaNyata());
            ps.setString(6, k.getFotoPath());
            ps.setInt(7, k.getIdPemilihan());
            if (ps.executeUpdate() != 1) throw new SQLException("Data tidak dapat ditambahkan.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID baru tidak tersedia.");
                return keys.getInt(1);
            }
        }
    }

    public boolean perbarui(Kandidat k) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("UPDATE kandidat SET nomor_urut=?,nama_ketua=?,visi=?,misi=?,rekap_kerja_nyata=?,foto_path=? "
                + "WHERE id_kandidat=? AND id_pemilihan IN (" + BOLEH_UBAH + ")")) {
            ps.setInt(1, k.getNomorUrut());
            ps.setString(2, k.getNamaKetua());
            ps.setString(3, k.getVisi());
            ps.setString(4, k.getMisi());
            ps.setString(5, k.getRekapKerjaNyata());
            ps.setString(6, k.getFotoPath());
            ps.setInt(7, k.getIdKandidat());
            ps.setInt(8, k.getIdPemilihan());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(int pemilihan, int kandidat) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement("DELETE FROM kandidat WHERE id_kandidat=? AND id_pemilihan IN (" + BOLEH_UBAH + ")")) {
            ps.setInt(1, kandidat);
            ps.setInt(2, pemilihan);
            return ps.executeUpdate() == 1;
        }
    }
}
