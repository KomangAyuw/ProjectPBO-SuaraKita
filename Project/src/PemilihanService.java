import java.time.LocalDateTime;
import java.sql.SQLException;

public class PemilihanService implements PenjadwalPemilihan {
    private Pemilihan aktif;
    private AuthService sesiAdmin;

    void masukAdmin(AuthService sesi) {
        sesi.wajibAdmin();
        sesiAdmin = sesi;
    }

    void keluar(AuthService sesi) {
        if (sesiAdmin == sesi) sesiAdmin = null;
    }

    private void wajibAdmin(int id) {
        if (sesiAdmin == null || !sesiAdmin.untukPemilihan(this, id))
            throw new IllegalStateException("Login admin diperlukan.");
        sesiAdmin.wajibAdmin();
    }

    // Abaikan pembacaan latar belakang jika layar telah memuat jadwal lebih baru.
    boolean terapkan(Pemilihan sebelumnya, Pemilihan terbaru) {
        if (aktif != sebelumnya) return false;
        aktif = terbaru;
        return true;
    }

    public Pemilihan cariPemilihan(int id) {
        if (aktif == null || aktif.getIdPemilihan() != id) perbaruiStatusPemilihan(id);
        return aktif;
    }

    public void perbaruiStatusPemilihan(int id) {
        aktif = KoneksiDatabase.jalankan(db -> {
            PemilihanDAO dao = new PemilihanDAO(db);
            dao.sinkronkan(id);
            return dao.cari(id).orElseThrow(() -> new SQLException("Pemilihan tidak ditemukan."));
        });
    }

    public Pemilihan.Status getStatus(int id) {
        return cariPemilihan(id).getStatus(LocalDateTime.now());
    }

    public boolean isPemilihanDibuka(int id) {
        return getStatus(id) == Pemilihan.Status.DIBUKA;
    }

    public boolean hasilDirilis(int id) {
        return KoneksiDatabase.jalankan(db ->
                new PemilihanDAO(db).cari(id).map(Pemilihan::isHasilDirilis).orElse(false));
    }

    public void aturJadwal(int id, LocalDateTime mulai, LocalDateTime selesai) {
        wajibAdmin(id);
        aturJadwal(id, mulai, selesai, cariPemilihan(id).getDurasiMemilih());
    }

    public void aturJadwal(int id, LocalDateTime mulai, LocalDateTime selesai, int durasi) {
        wajibAdmin(id);
        if (!KoneksiDatabase.jalankan(db -> new PemilihanDAO(db).aturJadwal(id, mulai, selesai, durasi)))
            throw new IllegalStateException("Jadwal sudah terkunci.");
        perbaruiStatusPemilihan(id);
    }

    public void bukaPemilihan(int id) {
        wajibAdmin(id);
        if (!KoneksiDatabase.jalankan(db -> new PemilihanDAO(db).bukaManual(id)))
            throw new IllegalStateException("Pemilihan tidak dapat dibuka.");
        perbaruiStatusPemilihan(id);
    }

    public void tutupPemilihan(int id) {
        wajibAdmin(id);
        if (!KoneksiDatabase.jalankan(db -> new PemilihanDAO(db).tutupManual(id)))
            throw new IllegalStateException("Pemilihan tidak dapat ditutup.");
        perbaruiStatusPemilihan(id);
    }

    public void kembalikanKePersiapan(int id) {
        wajibAdmin(id);
        KoneksiDatabase.Transaksi<Boolean> transaksi =
                db -> new PemilihanDAO(db).kembalikanKePersiapan(id);
        boolean berhasil = KoneksiDatabase.jalankan(transaksi);
        if (!berhasil)
            throw new IllegalStateException("Pemilihan hanya dapat dikembalikan ke persiapan jika belum ada suara dan hasil belum dirilis.");
        perbaruiStatusPemilihan(id);
    }

    public boolean rilisHasil(int id) {
        wajibAdmin(id);
        boolean ok = KoneksiDatabase.jalankan(db -> new PemilihanDAO(db).rilisHasil(id));
        perbaruiStatusPemilihan(id);
        return ok;
    }
}
