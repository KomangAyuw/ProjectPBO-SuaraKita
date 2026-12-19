import java.awt.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.swing.*;

public class VotingFrame extends JPanel {
    private final Anggota anggota;
    private final PemilihanService pemilihanService;
    private final VotingService votingService;
    private final int idPemilihan;
    private final Pemilihan pemilihan;
    private final Runnable aksiKembali;
    private Consumer<HasilVoteFrame.Status> aksiHasilVote;

    private final Theme.PillLabel pillWaktuBanner = new Theme.PillLabel("", Theme.PILL_BIRU_MUDA, Theme.BIRU, 12);

    private final Timer timer;
    private final long batasWaktu;
    private boolean selesai;
    private boolean dialogAktif;

    public VotingFrame(Anggota anggota, PemilihanService pemilihanService,
                       VotingService votingService, int idPemilihan,
                       Runnable aksiKembali) {
        this(anggota, pemilihanService, votingService, idPemilihan, 0L, aksiKembali);
    }

    public VotingFrame(Anggota anggota, PemilihanService pemilihanService,
                       VotingService votingService, int idPemilihan,
                       long batasWaktuNanos,
                       Runnable aksiKembali) {
        this.anggota = anggota;
        this.pemilihanService = pemilihanService;
        this.votingService = votingService;
        this.idPemilihan = idPemilihan;
        this.aksiKembali = aksiKembali;
        this.pemilihan = pemilihanService.cariPemilihan(idPemilihan);
        if (pemilihan == null || anggota == null || !anggota.dapatMemilih()
                || !pemilihanService.isPemilihanDibuka(idPemilihan)) {
            throw new IllegalStateException("Sesi pemilihan tidak dapat dimulai.");
        }
        List<Kandidat> daftar = votingService.getKandidatPemilihan(idPemilihan);
        if (daftar.isEmpty()) {
            throw new IllegalStateException("Belum ada kandidat.");
        }

        setLayout(new BorderLayout());
        setBackground(Theme.WARNA_LATAR);
        add(Theme.buatBanner(
                pemilihan.getNamaPemilihan(),
                anggota.getNama() + " \u00B7 " + anggota.getNra(),
                pillWaktuBanner), BorderLayout.NORTH);
        add(buatKonten(daftar), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        batasWaktu = (batasWaktuNanos > 0)
                ? batasWaktuNanos
                : System.nanoTime() + TimeUnit.SECONDS.toNanos(pemilihan.getDurasiMemilih());
        timer = new Timer(250, e -> perbaruiWaktu());
        perbaruiWaktu();
        if (!selesai) timer.start();
    }

    public void setAksiHasilVote(Consumer<HasilVoteFrame.Status> aksiHasilVote) {
        this.aksiHasilVote = aksiHasilVote;
    }

    public void hentikanTimer() {
        timer.stop();
    }

    private JPanel buatKonten(List<Kandidat> daftar) {
        JPanel konten = new JPanel(new BorderLayout(0, 20));
        konten.setOpaque(false);
        konten.setBorder(BorderFactory.createEmptyBorder(30, 72, 12, 72));

        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setOpaque(false);

        JPanel judul = new JPanel(new GridLayout(2, 1, 0, 4));
        judul.setOpaque(false);
        judul.add(Theme.label("Pilih satu paslon", new Font("SansSerif", Font.BOLD, 28), Theme.NAVY));
        judul.add(Theme.subjudul("Tekan tombol Pilih pada kandidat pilihan Anda."));

        atas.add(judul, BorderLayout.CENTER);

        int kolom = Math.min(3, daftar.size());
        JPanel kartu = new JPanel(new GridLayout(0, kolom, 22, 22));
        kartu.setOpaque(false);
        for (Kandidat k : daftar) {
            kartu.add(buatKartu(k));
        }

        JScrollPane scroll = new JScrollPane(kartu);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Theme.WARNA_LATAR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        konten.add(atas, BorderLayout.NORTH);
        konten.add(scroll, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartu(Kandidat kandidat) {
        Theme.PanelBulat kartu = new Theme.PanelBulat(16, Color.WHITE, Theme.WARNA_GARIS);
        kartu.setLayout(new BorderLayout(0, 14));
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        Theme.FotoKandidatBox foto = new Theme.FotoKandidatBox(kandidat, 320, 195, 12);

        JLabel nama = Theme.label(kandidat.getNamaKetua(), new Font("SansSerif", Font.BOLD, 16), Theme.WARNA_TEKS);
        nama.setHorizontalAlignment(SwingConstants.CENTER);

        Theme.TombolBulat btnPilih = new Theme.TombolBulat(
                "Pilih", Theme.BIRU, Theme.BIRU_HOVER, Color.WHITE, Theme.BIRU, 10);
        btnPilih.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnPilih.setPreferredSize(new Dimension(100, 42));
        btnPilih.addActionListener(e -> pilihDanKonfirmasi(kandidat));

        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);
        bawah.add(nama, BorderLayout.NORTH);
        bawah.add(btnPilih, BorderLayout.SOUTH);

        kartu.add(foto, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 18, 24));
        JLabel lblFooter = Theme.desc("Jika waktu habis, Anda kembali ke daftar paslon.");
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(lblFooter, BorderLayout.CENTER);
        return footer;
    }

    private long sisaDetik() {
        long nanos = batasWaktu - System.nanoTime();
        return nanos <= 0 ? 0 : (nanos + 999999999L) / 1000000000L;
    }

    private Frame pemilikWindow() {
        Window w = SwingUtilities.getWindowAncestor(this);
        return (w instanceof Frame) ? (Frame) w : null;
    }

    private void perbaruiWaktu() {
        if (selesai) return;
        long sisa = sisaDetik();
        String waktuTeks = String.format("Sisa waktu %02d:%02d", sisa / 60, sisa % 60);
        pillWaktuBanner.setText(waktuTeks);

        if (sisa <= 30) {
            pillWaktuBanner.setWarnaLatar(Theme.PILL_KUNING_MUDA);
            pillWaktuBanner.setForeground(Theme.TEKS_KUNING_TUA);
        } else {
            pillWaktuBanner.setWarnaLatar(Theme.PILL_BIRU_MUDA);
            pillWaktuBanner.setForeground(Theme.BIRU);
        }

        if (sisa == 0 || !pemilihanService.isPemilihanDibuka(idPemilihan)) {
            if (!dialogAktif) {
                if (sisa == 0) tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS);
                else periodeDitutup();
            } else {
                Frame parent = pemilikWindow();
                if (parent != null) {
                    for (Window w : parent.getOwnedWindows()) {
                        if (w instanceof KonfirmasiVoteDialog) w.dispose();
                    }
                }
            }
        }
    }

    private void pilihDanKonfirmasi(Kandidat kandidatPilihan) {
        if (selesai || kandidatPilihan == null) return;
        if (sisaDetik() == 0) { tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS); return; }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) { periodeDitutup(); return; }
        boolean setuju;
        dialogAktif = true;
        try {
            setuju = KonfirmasiVoteDialog.tampilkan(pemilikWindow(), kandidatPilihan);
        } finally {
            dialogAktif = false;
        }
        if (sisaDetik() == 0) { tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS); return; }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) { periodeDitutup(); return; }
        if (!setuju) return;
        if (votingService.simpanSuara(anggota, idPemilihan, kandidatPilihan.getIdKandidat())) {
            tampilkanHasil(HasilVoteFrame.Status.BERHASIL);
        } else {
            JOptionPane.showMessageDialog(this, "Suara tidak dapat disimpan.", "Voting", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void periodeDitutup() {
        if (selesai) return;
        selesai = true;
        timer.stop();
        JOptionPane.showMessageDialog(this, "Periode pemilihan telah ditutup. Suara belum disimpan.");
        jalankanKembali();
    }

    private void tampilkanHasil(HasilVoteFrame.Status status) {
        if (selesai) return;
        selesai = true;
        timer.stop();
        if (status == HasilVoteFrame.Status.WAKTU_HABIS) {
            anggota.tambahPercobaan();
            if (anggota.getJumlahPercobaan() >= pemilihan.getMaksPercobaan()) {
                anggota.hanguskanKode();
            }
        }
        if (aksiHasilVote != null) {
            aksiHasilVote.accept(status);
        } else {
            JOptionPane.showMessageDialog(this, status == HasilVoteFrame.Status.BERHASIL
                    ? "Suara Anda tercatat." : "Waktu habis, suara belum tercatat.");
            jalankanKembali();
        }
    }

    private void jalankanKembali() {
        if (aksiKembali != null) aksiKembali.run();
    }
}
