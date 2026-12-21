import java.awt.*;
import java.time.LocalDateTime;
import javax.swing.*;

public class MainApp {
    private AuthService authService;
    private final PemilihanService pemilihanService;
    private int idPemilihan;
    private VotingService votingService;

    private JFrame frameUtama;
    private CardLayout cardLayout;
    private JPanel panelKartu;
    private boolean tampilkanGrafikWelcome = false;

    public MainApp(AuthService authService, PemilihanService pemilihanService,
                   int idPemilihan, VotingService votingService) {
        this.authService = authService;
        this.pemilihanService = pemilihanService;
        this.idPemilihan = idPemilihan;
        this.votingService = votingService;
    }

    public void mulai() {
        if (frameUtama == null) {
            cardLayout = new CardLayout();
            panelKartu = new JPanel(cardLayout);

            frameUtama = new JFrame("SuaraKita");
            frameUtama.setSize(1060, 720);
            frameUtama.setMinimumSize(new Dimension(840, 580));
            frameUtama.setLocationRelativeTo(null);
            frameUtama.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frameUtama.setContentPane(panelKartu);
        }
        bukaWelcome(tampilkanGrafikWelcome);
        frameUtama.setVisible(true);
    }

    private void tampilkanLayar(String namaKartu, JPanel panel) {
        // Hapus instance kartu lama dengan nama yang sama agar memori tetap bersih
        for (Component c : panelKartu.getComponents()) {
            if (namaKartu.equals(c.getName())) {
                panelKartu.remove(c);
            }
        }
        panel.setName(namaKartu);
        panel.addPropertyChangeListener(PantauPemilihan.PERIODE_BARU, e -> {
            if ((int) e.getOldValue() == idPemilihan) pindahPemilihan((int) e.getNewValue());
        });
        panelKartu.add(panel, namaKartu);
        cardLayout.show(panelKartu, namaKartu);
        panelKartu.revalidate();
        panelKartu.repaint();
    }

    private void pindahPemilihan(int baru) {
        pemilihanService.perbaruiStatusPemilihan(baru);
        authService = authService.pindahPemilihan(baru);
        idPemilihan = baru;
        votingService = new VotingService(pemilihanService, authService, baru);
        tampilkanGrafikWelcome = false;
        panelKartu.removeAll();
        if (authService.getPenggunaAktif() instanceof Admin admin) bukaDashboard(admin);
        else bukaWelcome(false);
    }

    private void bukaDashboard(Admin admin) {
        AdminDashboardFrame dashboard = new AdminDashboardFrame(admin, authService,
                pemilihanService, votingService, idPemilihan, () -> bukaWelcome(tampilkanGrafikWelcome));
        frameUtama.setTitle("SuaraKita - Dashboard Admin");
        tampilkanLayar("ADMIN", dashboard);
    }

    private void bukaWelcome(boolean tampilkanGrafik) {
        this.tampilkanGrafikWelcome = tampilkanGrafik;
        WelcomeFrame welcome = new WelcomeFrame(
                pemilihanService, votingService, idPemilihan, tampilkanGrafik);
        welcome.setAksiMulai(this::bukaLogin);
        frameUtama.setTitle("SuaraKita");
        tampilkanLayar("WELCOME", welcome);
    }

    private void bukaLogin() {
        LoginFrame login = new LoginFrame(authService, pemilihanService, idPemilihan);
        PantauPemilihan.status(login, pemilihanService, idPemilihan, () -> {});
        login.setAksiKembali(() -> bukaWelcome(tampilkanGrafikWelcome));
        login.setAksiLoginBerhasil(pengguna -> {
            if (pengguna instanceof Anggota) {
                bukaBerandaAnggota((Anggota) pengguna);
            } else if (pengguna instanceof Admin admin) {
                bukaDashboard(admin);
            }
        });
        frameUtama.setTitle("SuaraKita - Login");
        tampilkanLayar("LOGIN", login);
    }

    private void bukaBerandaAnggota(Anggota anggota) {
        Pemilihan pemilihanAktif = pemilihanService.cariPemilihan(idPemilihan);
        String namaPemilihan = (pemilihanAktif != null) ? pemilihanAktif.getNamaPemilihan() : "Pemilihan Ketua HMIF";
        int durasi = (pemilihanAktif != null) ? pemilihanAktif.getDurasiMemilih() : 120;
        boolean sesiVotingAktif = anggota.dapatMemilih() && pemilihanService.isPemilihanDibuka(idPemilihan);
        long batasWaktuSesi = authService.batasSesi();

        AnggotaHomeFrame home = new AnggotaHomeFrame(anggota, pemilihanService, idPemilihan);
        final boolean[] sesiBerakhir = {false};

        java.util.function.Consumer<HasilVoteFrame.Status> akhiri = status -> {
            if (sesiBerakhir[0]) return;
            sesiBerakhir[0] = true;
            if (status == HasilVoteFrame.Status.BERHASIL) tampilkanGrafikWelcome = true;
            home.hentikanTimerSesi();
            authService.logout();
            HasilVoteFrame hasil = new HasilVoteFrame(frameUtama, status, namaPemilihan,
                    anggota.getNama(), anggota.getNra(), () -> bukaWelcome(tampilkanGrafikWelcome));
            frameUtama.setTitle(namaPemilihan + " - Hasil Vote");
            tampilkanLayar("HASIL_VOTE", hasil);
        };
        Runnable waktuHabis = () -> akhiri.accept(pemilihanService.isPemilihanDibuka(idPemilihan)
                ? HasilVoteFrame.Status.WAKTU_HABIS : HasilVoteFrame.Status.DITUTUP);

        if (sesiVotingAktif) {
            home.setBatasWaktuSesi(batasWaktuSesi, waktuHabis);
            PantauPemilihan.sesi(home, pemilihanService, idPemilihan, authService, akhiri);
        }

        home.setAksiKeluar(() -> {
            home.hentikanTimerSesi();
            if (anggota.isSudahMemilih()) {
                tampilkanGrafikWelcome = true;
            }
            authService.logout();
            bukaWelcome(tampilkanGrafikWelcome);
        });

        home.setAksiProfil(() -> {
            if (!pemilihanService.isPemilihanDibuka(idPemilihan)) {
                JOptionPane.showMessageDialog(frameUtama, "Pemilihan sedang tidak dibuka.");
                return;
            }
            ProfilKandidatPanel profil = new ProfilKandidatPanel(
                    votingService.getKandidatPemilihan(idPemilihan),
                    namaPemilihan,
                    anggota.getNama() + " \u00B7 " + anggota.getNra(),
                    durasi);
            if (!anggota.dapatMemilih()) {
                profil.setStatusMemilih(false, anggota.isSudahMemilih()
                        ? "Hak pilih Anda sudah digunakan (mode lihat profil)."
                        : "Anda tidak memiliki hak pilih.");
            }

            profil.setAksiKeluar(() -> {
                profil.hentikanTimerSesi();
                home.hentikanTimerSesi();
                if (anggota.isSudahMemilih()) {
                    tampilkanGrafikWelcome = true;
                }
                authService.logout();
                bukaWelcome(tampilkanGrafikWelcome);
            });

            if (sesiVotingAktif && !anggota.isSudahMemilih()) {
                home.hentikanTimerSesi();
                profil.setBatasWaktuSesi(batasWaktuSesi, waktuHabis);
                PantauPemilihan.sesi(profil, pemilihanService, idPemilihan, authService, status -> {
                    profil.hentikanTimerSesi();
                    akhiri.accept(status);
                });
            }

            profil.setAksiMulai(() -> {
                try {
                    VotingFrame voting = new VotingFrame(
                            anggota,
                            pemilihanService,
                            votingService,
                            idPemilihan,
                            batasWaktuSesi,
                            () -> {
                                home.hentikanTimerSesi();
                                authService.logout();
                                bukaWelcome(tampilkanGrafikWelcome);
                            });
                    voting.setAksiHasilVote(akhiri);
                    PantauPemilihan.sesi(voting, pemilihanService, idPemilihan, authService, voting::tampilkanHasil);
                    profil.hentikanTimerSesi();
                    frameUtama.setTitle("SuaraKita - Voting");
                    tampilkanLayar("VOTING", voting);
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(frameUtama, ex.getMessage());
                }
            });

            frameUtama.setTitle("SuaraKita - " + namaPemilihan);
            tampilkanLayar("PROFIL_KANDIDAT", profil);
        });

        aturHasil(home, anggota);
        frameUtama.setTitle("SuaraKita - " + namaPemilihan);
        tampilkanLayar("HOME_ANGGOTA", home);
    }

    private void aturHasil(AnggotaHomeFrame home, Anggota anggota) {
        home.setAksiHasil(votingService.bolehLihatHasil(anggota, idPemilihan), () -> {
            if (!votingService.bolehLihatHasil(anggota, idPemilihan)) {
                JOptionPane.showMessageDialog(frameUtama, "Hasil belum dirilis.");
                return;
            }
            JDialog dialog = new JDialog(frameUtama, "Hasil Pemilihan Resmi", true);
            dialog.setSize(620, 440);
            dialog.setLocationRelativeTo(frameUtama);
            dialog.setLayout(new BorderLayout(12, 12));
            dialog.getContentPane().setBackground(Theme.WARNA_LATAR);

            HasilGrafikPanel grafik = new HasilGrafikPanel(votingService, idPemilihan);
            grafik.setJudulGrafik("Hasil Resmi Pemilihan");
            grafik.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));

            JButton btnTutup = new JButton("Tutup");
            btnTutup.setBackground(Theme.BIRU);
            btnTutup.setForeground(Color.WHITE);
            btnTutup.setFont(Theme.FONT_TOMBOL);
            btnTutup.setFocusPainted(false);
            btnTutup.addActionListener(e -> dialog.dispose());
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
            footer.setBackground(Theme.WARNA_LATAR);
            footer.add(btnTutup);

            dialog.add(grafik, BorderLayout.CENTER);
            dialog.add(footer, BorderLayout.SOUTH);
            dialog.setVisible(true);
        });
    }

    private static int persiapan() {
        boolean perluAdmin = !KoneksiDatabase.jalankan(db -> new AdminDAO(db).tersedia());
        int terbaru = KoneksiDatabase.jalankan(db -> new PemilihanDAO(db).terbaru());
        if (!perluAdmin && terbaru > 0) return terbaru;

        var format = AdminDashboardFrame.FORMAT_JADWAL;
        JTextField nama = new JTextField(), user = new JTextField(), periode = new JTextField();
        JPasswordField sandi = new JPasswordField();
        JTextField judul = new JTextField("Pemilihan Ketua HMIF");
        JTextField mulai = new JTextField(LocalDateTime.now().plusDays(1).format(format));
        JTextField selesai = new JTextField(LocalDateTime.now().plusDays(1).plusHours(8).format(format));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        if (perluAdmin) {
            form.add(new JLabel("Nama admin")); form.add(nama);
            form.add(new JLabel("Username")); form.add(user);
            form.add(new JLabel("Password")); form.add(sandi);
        }
        if (terbaru == 0) {
            form.add(new JLabel("Nama pemilihan")); form.add(judul);
            form.add(new JLabel("Periode")); form.add(periode);
            form.add(new JLabel("Mulai (dd-MM-yyyy HH:mm)")); form.add(mulai);
            form.add(new JLabel("Selesai (dd-MM-yyyy HH:mm)")); form.add(selesai);
        }
        while (JOptionPane.showConfirmDialog(null, form, "Pengaturan awal SuaraKita",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String password = new String(sandi.getPassword());
                if (perluAdmin && (nama.getText().isBlank() || user.getText().isBlank() || password.isBlank()))
                    throw new IllegalArgumentException("Lengkapi akun admin.");
                LocalDateTime awal = LocalDateTime.parse(mulai.getText(), format);
                LocalDateTime akhir = LocalDateTime.parse(selesai.getText(), format);
                if (terbaru == 0 && (periode.getText().isBlank() || judul.getText().isBlank()
                        || !awal.isAfter(LocalDateTime.now()) || !akhir.isAfter(awal)))
                    throw new IllegalArgumentException("Lengkapi pemilihan dan pilih jadwal mendatang untuk persiapan kandidat.");
                return KoneksiDatabase.jalankan(db -> {
                    if (perluAdmin) new AdminDAO(db).buat(nama.getText().trim(), user.getText().trim(), HashUtil.hash(password));
                    if (terbaru > 0) return terbaru;
                    return new PemilihanDAO(db).tambah(new Pemilihan(judul.getText(), periode.getText(), awal, akhir, 120));
                });
            } catch (java.time.format.DateTimeParseException e) {
                JOptionPane.showMessageDialog(null, "Gunakan format dd-MM-yyyy HH:mm.");
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        return 0;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                int id = persiapan();
                if (id == 0) return;
                PemilihanService jadwal = new PemilihanService();
                AuthService auth = new AuthService(jadwal, id);
                new MainApp(auth, jadwal, id, new VotingService(jadwal, auth, id)).mulai();
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(null, e.getMessage()
                        + "\nPeriksa MySQL XAMPP, Connector/J dan db_suarakita.sql.",
                        "SuaraKita", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
