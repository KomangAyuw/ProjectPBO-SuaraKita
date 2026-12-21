import java.awt.event.HierarchyEvent;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

/** Satu pemeriksaan berjalan per layar, hanya selama layar terlihat. */
final class PantauPemilihan {
    static final String PERIODE_BARU = "periodeBaru";
    private record Tampilan(Pemilihan.Status status, Pemilihan.Mode mode, LocalDateTime mulai,
                            LocalDateTime selesai, int durasi, boolean resmi) {
        Tampilan(Pemilihan p) {
            this(p.getStatus(LocalDateTime.now()), p.getModeStatus(), p.getWaktuMulai(),
                    p.getWaktuSelesai(), p.getDurasiMemilih(), p.isHasilDirilis());
        }
    }

    private record Bacaan(Pemilihan pemilihan, boolean kodeAktif) {}
    private Tampilan terakhir;
    private boolean sibuk;

    static void status(JPanel layar, PemilihanService jadwal, int id, Runnable segarkan) {
        new PantauPemilihan(layar, jadwal, id, segarkan, null, null);
    }

    static void sesi(JPanel layar, PemilihanService jadwal, int id, AuthService auth,
                     Consumer<HasilVoteFrame.Status> akhiri) {
        new PantauPemilihan(layar, jadwal, id, null, auth, akhiri);
    }

    private PantauPemilihan(JPanel layar, PemilihanService jadwal, int id, Runnable segarkan,
                            AuthService auth, Consumer<HasilVoteFrame.Status> akhiri) {
        terakhir = new Tampilan(jadwal.cariPemilihan(id));
        Pengguna pemilih = auth == null ? null : auth.getPenggunaAktif();
        int kode = auth == null ? 0 : auth.idKodeSesi();
        Timer timer = new Timer(1000, e -> {
            if (sibuk || !layar.isShowing()) return;
            Pemilihan lama = jadwal.cariPemilihan(id);
            sibuk = true;
            new SwingWorker<Bacaan, Void>() {
                protected Bacaan doInBackground() {
                    return KoneksiDatabase.jalankan(db -> {
                        var dao = new PemilihanDAO(db);
                        var p = dao.cari(id).orElseThrow();
                        if (auth == null && p.isHasilDirilis()) {
                            int terbaru = dao.terbaru();
                            if (terbaru > id) p = dao.cari(terbaru).orElseThrow();
                        }
                        boolean aktif = pemilih == null || new KodeAksesDAO(db)
                                .cariAktif(pemilih.getIdPengguna(), id)
                                .map(k -> k.id() == kode).orElse(false);
                        return new Bacaan(p, aktif);
                    });
                }

                protected void done() {
                    sibuk = false;
                    if (!layar.isShowing() || (auth != null && auth.getPenggunaAktif() != pemilih)) return;
                    Bacaan hasil;
                    try {
                        hasil = get();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    } catch (ExecutionException ex) {
                        // Gangguan koneksi bukan tanda sesi berakhir. Coba lagi pada tick berikut.
                        System.err.println("Gagal memeriksa pemilihan: " + ex.getCause());
                        return;
                    }
                    if (hasil.pemilihan().getIdPemilihan() != id) {
                        layar.firePropertyChange(PERIODE_BARU, id, hasil.pemilihan().getIdPemilihan());
                        return;
                    }
                    if (!jadwal.terapkan(lama, hasil.pemilihan())) return;
                    Tampilan baru = new Tampilan(hasil.pemilihan());
                    if (auth != null && (baru.status() != Pemilihan.Status.DIBUKA || !hasil.kodeAktif())) {
                        auth.logout();
                        akhiri.accept(baru.status() != Pemilihan.Status.DIBUKA
                                ? HasilVoteFrame.Status.DITUTUP : HasilVoteFrame.Status.KODE_TIDAK_AKTIF);
                    } else if (segarkan != null && !baru.equals(terakhir)) {
                        segarkan.run();
                    }
                    terakhir = baru;
                }
            }.execute();
        });
        timer.setInitialDelay(0);
        layar.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (layar.isShowing()) timer.start();
            else timer.stop();
        });
        if (layar.isShowing()) timer.start();
    }
}
