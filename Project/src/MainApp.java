import java.awt.*;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class MainApp {
    private final AuthService authService;
    private final PemilihanService pemilihanService;
    private final int idPemilihan;
    private final VotingService votingService;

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
        panelKartu.add(panel, namaKartu);
        cardLayout.show(panelKartu, namaKartu);
        panelKartu.revalidate();
        panelKartu.repaint();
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
        login.setAksiKembali(() -> bukaWelcome(tampilkanGrafikWelcome));
        login.setAksiLoginBerhasil(pengguna -> {
            if (pengguna instanceof Anggota) {
                bukaBerandaAnggota((Anggota) pengguna);
            } else if (pengguna instanceof Admin) {
                AdminDashboardFrame dashboard = new AdminDashboardFrame(
                        (Admin) pengguna,
                        authService,
                        pemilihanService,
                        votingService,
                        idPemilihan,
                        () -> bukaWelcome(tampilkanGrafikWelcome));
                frameUtama.setTitle("SuaraKita - Dashboard Admin");
                tampilkanLayar("ADMIN", dashboard);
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
        long batasWaktuSesi = sesiVotingAktif
                ? System.nanoTime() + TimeUnit.SECONDS.toNanos(durasi)
                : 0L;

        AnggotaHomeFrame home = new AnggotaHomeFrame(anggota, pemilihanService, idPemilihan);
        final boolean[] sesiBerakhir = {false};

        Runnable keHasilVote = null;
        final Runnable[] refTanganiWaktuHabis = new Runnable[1];
        refTanganiWaktuHabis[0] = () -> {
            if (sesiBerakhir[0] || anggota.isSudahMemilih()) {
                return;
            }
            sesiBerakhir[0] = true;
            anggota.tambahPercobaan();
            if (pemilihanAktif != null && anggota.getJumlahPercobaan() >= pemilihanAktif.getMaksPercobaan()) {
                anggota.hanguskanKode();
            }
            home.hentikanTimerSesi();
            authService.logout();
            HasilVoteFrame hasil = new HasilVoteFrame(
                    frameUtama,
                    HasilVoteFrame.Status.WAKTU_HABIS,
                    namaPemilihan,
                    anggota.getNama(),
                    anggota.getNra(),
                    () -> bukaWelcome(tampilkanGrafikWelcome));
            frameUtama.setTitle(namaPemilihan + " - Waktu Habis");
            tampilkanLayar("HASIL_VOTE", hasil);
        };

        if (sesiVotingAktif) {
            home.setBatasWaktuSesi(batasWaktuSesi, refTanganiWaktuHabis[0]);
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
                profil.setBatasWaktuSesi(batasWaktuSesi, refTanganiWaktuHabis[0]);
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
                                if (!anggota.isKodeAktif()
                                        || (batasWaktuSesi > 0 && System.nanoTime() >= batasWaktuSesi)) {
                                    home.hentikanTimerSesi();
                                    authService.logout();
                                    bukaWelcome(tampilkanGrafikWelcome);
                                } else {
                                    home.perbaruiStatus();
                                    aturHasil(home, anggota);
                                    tampilkanLayar("HOME_ANGGOTA", home);
                                }
                            });
                    voting.setAksiHasilVote(status -> {
                        if (status == HasilVoteFrame.Status.BERHASIL) {
                            tampilkanGrafikWelcome = true;
                        }
                        home.hentikanTimerSesi();
                        authService.logout();
                        HasilVoteFrame hasil = new HasilVoteFrame(
                                frameUtama,
                                status,
                                namaPemilihan,
                                anggota.getNama(),
                                anggota.getNra(),
                                () -> bukaWelcome(tampilkanGrafikWelcome));
                        frameUtama.setTitle(namaPemilihan + " - Hasil Vote");
                        tampilkanLayar("HASIL_VOTE", hasil);
                    });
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthService auth = new AuthService();
            auth.tambahPengguna(new Admin(1, "admin", "Panitia HMIF", "admin123"));
            auth.tambahPengguna(new Anggota(2, "NRA-001", "Andi Pratama", true, false));
            auth.tambahPengguna(new Anggota(3, "NRA-002", "Bima Saputra", true, false));
            auth.tambahPengguna(new Anggota(4, "NRA-003", "Citra Lestari", true, false));
            auth.tambahPengguna(new Anggota(5, "NRA-004", "Daffa Nugraha", true, false));
            auth.tambahBlacklistPimdang1("NRA-004");

            PemilihanService service = new PemilihanService();
            LocalDateTime mulai = LocalDateTime.now().plusHours(1);
            Pemilihan pemilihan = new Pemilihan("Pemilihan Ketua HMIF 2027", "2026/2027",
                    mulai, mulai.plusHours(8), 120);
            pemilihan.setIdPemilihan(1);
            service.tambahPemilihan(pemilihan);
            VotingService voting = new VotingService(service);
            Kandidat k1 = new Kandidat(
                    1,
                    "Rizky Pratama",
                    "Mewujudkan Himpunan Mahasiswa Informatika (HMIF) yang inklusif, kolaboratif, dan unggul dalam inovasi teknologi serta tata kelola organisasi yang transparan.",
                    "Memperkuat budaya riset dan prestasi kompetisi nasional.\nMembangun tata kelola organisasi yang transparan dan akuntabel.\nMenyelenggarakan pendampingan akademik bersama praktisi industri.",
                    "HMIF Tech Bootcamp & Mentoring Mingguan (Divisi Keilmuan)\nPortal Transparansi Anggaran & Laporan Kegiatan (Sekretaris Umum)\nKlinik Akademik dan Bank Materi Kuliah Terbuka (Divisi Pendidikan)");
            Kandidat k2 = new Kandidat(
                    2,
                    "Dimas Saputra",
                    "Ekosistem akademik yang aktif, solid, dan responsif terhadap aspirasi seluruh mahasiswa informatika.",
                    "Mendorong prestasi lomba tingkat nasional.\nMemperkuat sinergi alumni dan jejaring karier.\nMengoptimalkan layanan advokasi akademik mahasiswa.",
                    "Forum Aspirasi Mahasiswa HMIF (Divisi Advokasi)\nInformatics Career & Alumni Connect (Divisi Hubungan Eksternal)\nPendampingan Tim Gemastik (Divisi Riset & Teknologi)");
            k1.setIdKandidat(1);
            k2.setIdKandidat(2);
            k1.setIdPemilihan(1);
            k2.setIdPemilihan(1);
            voting.tambahKandidat(k1);
            voting.tambahKandidat(k2);
            service.aturJadwal(1, LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(7));
            new MainApp(auth, service, 1, voting).mulai();
        });
    }
}
