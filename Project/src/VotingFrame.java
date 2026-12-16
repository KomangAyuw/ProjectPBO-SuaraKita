import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class VotingFrame extends JFrame {
    private final Anggota anggota;
    private final PemilihanService pemilihanService;
    private final VotingService votingService;
    private final int idPemilihan;
    private final Pemilihan pemilihan;
    private final Runnable aksiKembali;
    private final JLabel lblWaktu = new JLabel("", SwingConstants.RIGHT);
    private final JButton btnKonfirmasi = new JButton("Konfirmasi Pilihan");
    private final ButtonGroup pilihan = new ButtonGroup();
    private Kandidat kandidatTerpilih;
    private final Timer timer;
    private final long batasWaktu;
    private boolean selesai;
    private boolean dialogAktif;

    public VotingFrame(Anggota anggota, PemilihanService pemilihanService,
                       VotingService votingService, int idPemilihan,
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
        setTitle("SuaraKita - Voting");
        setSize(960, 620);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.WARNA_LATAR);
        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatKonten(daftar), BorderLayout.CENTER);
        root.add(buatFooter(), BorderLayout.SOUTH);
        setContentPane(root);
        batasWaktu = System.nanoTime() + TimeUnit.SECONDS.toNanos(pemilihan.getDurasiMemilih());
        timer = new Timer(250, e -> perbaruiWaktu());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                kembali();
            }
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                timer.stop();
            }
        });
        perbaruiWaktu();
        if (!selesai) timer.start();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        JLabel logo = Theme.badge(" SK ");
        logo.setForeground(Theme.KUNING);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(logo);
        kiri.add(Theme.nama(pemilihan.getNamaPemilihan()));
        header.add(kiri, BorderLayout.WEST);
        header.add(Theme.desc(anggota.getNama() + " | " + anggota.getNim()), BorderLayout.EAST);
        return header;
    }

    private JPanel buatKonten(List<Kandidat> daftar) {
        JPanel konten = new JPanel(new BorderLayout(0, 18));
        konten.setOpaque(false);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 32, 12, 32));
        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setOpaque(false);
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(Theme.judul("Tentukan pilihanmu"));
        judul.add(Box.createVerticalStrut(5));
        judul.add(Theme.subjudul("Pilih satu calon ketua sebelum waktu habis."));
        atas.add(judul, BorderLayout.WEST);
        JPanel waktu = new JPanel(new BorderLayout());
        waktu.setOpaque(false);
        waktu.add(Theme.desc("Sisa waktu memilih"), BorderLayout.NORTH);
        lblWaktu.setFont(Theme.FONT_JUDUL);
        lblWaktu.setForeground(Theme.NAVY);
        waktu.add(lblWaktu, BorderLayout.CENTER);
        atas.add(waktu, BorderLayout.EAST);
        JPanel kartu = new JPanel(new GridLayout(1, 0, 16, 0));
        kartu.setOpaque(false);
        for (Kandidat k : daftar) kartu.add(buatKartu(k));
        JScrollPane scroll = new JScrollPane(kartu);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WARNA_LATAR);
        konten.add(atas, BorderLayout.NORTH);
        konten.add(scroll, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartu(Kandidat kandidat) {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        kartu.setPreferredSize(new Dimension(235, 300));
        JLabel nomor = Theme.badge(String.format(" Kandidat %02d ", kandidat.getNomorUrut()));
        nomor.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel foto = new JLabel("Foto Kandidat", SwingConstants.CENTER);
        foto.setOpaque(true);
        foto.setBackground(Theme.AREA_FOTO);
        foto.setPreferredSize(new Dimension(200, 140));
        foto.setMaximumSize(new Dimension(200, 140));
        foto.setAlignmentX(Component.CENTER_ALIGNMENT);
        String path = kandidat.getFotoPath();
        if (path != null && new File(path).isFile()) {
            Image img = new ImageIcon(path).getImage().getScaledInstance(200, 140, Image.SCALE_SMOOTH);
            foto.setIcon(new ImageIcon(img));
            foto.setText("");
        }
        JLabel nama = Theme.nama(kandidat.getNamaKetua());
        nama.setAlignmentX(Component.CENTER_ALIGNMENT);
        JRadioButton radio = new JRadioButton("Pilih kandidat");
        radio.setFont(Theme.FONT_TOMBOL);
        radio.setForeground(Theme.NAVY);
        radio.setOpaque(false);
        radio.setAlignmentX(Component.CENTER_ALIGNMENT);
        pilihan.add(radio);
        radio.addActionListener(e -> {
            kandidatTerpilih = kandidat;
            btnKonfirmasi.setEnabled(!selesai);
        });
        kartu.add(nomor);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(foto);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(nama);
        kartu.add(Box.createVerticalGlue());
        kartu.add(radio);
        return kartu;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 32, 24, 32));
        JButton kembali = new JButton("Kembali");
        kembali.setBackground(Color.WHITE);
        kembali.setForeground(Theme.NAVY);
        kembali.setFont(Theme.FONT_TOMBOL);
        kembali.setPreferredSize(new Dimension(140, 40));
        kembali.addActionListener(e -> kembali());
        btnKonfirmasi.setBackground(Theme.KUNING);
        btnKonfirmasi.setForeground(Theme.NAVY);
        btnKonfirmasi.setFont(Theme.FONT_TOMBOL);
        btnKonfirmasi.setPreferredSize(new Dimension(210, 40));
        btnKonfirmasi.setEnabled(false);
        btnKonfirmasi.addActionListener(e -> konfirmasi());
        footer.add(kembali, BorderLayout.WEST);
        footer.add(btnKonfirmasi, BorderLayout.EAST);
        return footer;
    }

    private long sisaDetik() {
        long nanos = batasWaktu - System.nanoTime();
        return nanos <= 0 ? 0 : (nanos + 999999999L) / 1000000000L;
    }

    private void perbaruiWaktu() {
        if (selesai) return;
        long sisa = sisaDetik();
        lblWaktu.setText(String.format("%02d:%02d", sisa / 60, sisa % 60));
        lblWaktu.setForeground(sisa <= 30 ? new Color(185, 28, 28) : Theme.NAVY);
        if (sisa == 0 || !pemilihanService.isPemilihanDibuka(idPemilihan)) {
            btnKonfirmasi.setEnabled(false);
            // Dialog modal tetap menjalankan event Timer; jangan simpan suara setelah batas waktu.
            if (!dialogAktif) {
                if (sisa == 0) tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS);
                else periodeDitutup();
            } else {
                for (Window w : getOwnedWindows()) {
                    if (w instanceof KonfirmasiVoteDialog) w.dispose();
                }
            }
        }
    }

    private void konfirmasi() {
        if (selesai || kandidatTerpilih == null) return;
        if (sisaDetik() == 0) { tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS); return; }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) { periodeDitutup(); return; }
        boolean setuju;
        dialogAktif = true;
        try {
            setuju = KonfirmasiVoteDialog.tampilkan(this, kandidatTerpilih);
        } finally {
            dialogAktif = false;
        }
        if (sisaDetik() == 0) { tampilkanHasil(HasilVoteFrame.Status.WAKTU_HABIS); return; }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) { periodeDitutup(); return; }
        if (!setuju) return;
        if (votingService.simpanSuara(anggota, idPemilihan, kandidatTerpilih.getIdKandidat())) {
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
        dispose();
        jalankanKembali();
    }

    private void tampilkanHasil(HasilVoteFrame.Status status) {
        if (selesai) return;
        selesai = true;
        timer.stop();
        try {
            HasilVoteFrame hasil = new HasilVoteFrame(this, status, pemilihan.getNamaPemilihan(),
                    anggota.getNama(), anggota.getNim(), this::jalankanKembali);
            hasil.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            hasil.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) {
                    hasil.dispose();
                    jalankanKembali();
                }
            });
            dispose();
            hasil.setVisible(true);
        } catch (IllegalStateException ex) {
            // HasilVoteFrame lama membutuhkan Assets/check.png; suara sudah tersimpan jika berhasil.
            JOptionPane.showMessageDialog(this, status == HasilVoteFrame.Status.BERHASIL
                    ? "Suara Anda tercatat." : "Waktu habis, suara belum tercatat.");
            dispose();
            jalankanKembali();
        }
    }

    private void kembali() {
        if (selesai) return;
        selesai = true;
        timer.stop();
        dispose();
        jalankanKembali();
    }

    private void jalankanKembali() {
        if (aksiKembali != null) aksiKembali.run();
    }
}
