import java.time.LocalDateTime;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class MainApp {
    private final AuthService authService;
    private final PemilihanService pemilihanService;
    private final int idPemilihan;
    private final VotingService votingService;

    public MainApp(AuthService authService, PemilihanService pemilihanService,
                   int idPemilihan, VotingService votingService) {
        this.authService = authService;
        this.pemilihanService = pemilihanService;
        this.idPemilihan = idPemilihan;
        this.votingService = votingService;
    }

    public void mulai() {
        WelcomeFrame welcome = new WelcomeFrame(pemilihanService, idPemilihan);
        welcome.setAksiMulai(() -> {
            welcome.dispose();
            bukaLogin();
        });
        welcome.setVisible(true);
    }

    private void bukaLogin() {
        LoginFrame login = new LoginFrame(authService, pemilihanService, idPemilihan);
        login.setAksiLoginBerhasil(pengguna -> {
            if (pengguna instanceof Anggota) {
                login.dispose();
                bukaBerandaAnggota((Anggota) pengguna);
            } else if (pengguna instanceof Admin) {
                login.dispose();
                AdminDashboardFrame dashboard = new AdminDashboardFrame(
                    (Admin) pengguna,
                    authService,
                    pemilihanService,
                    votingService,
                    idPemilihan,
                    this::mulai
                );
                dashboard.setVisible(true);
            }
        });
        login.setVisible(true);
    }

    private void bukaBerandaAnggota(Anggota anggota) {
        AnggotaHomeFrame home = new AnggotaHomeFrame(anggota, pemilihanService, idPemilihan);
        home.setAksiKeluar(() -> {
            authService.logout();
            home.dispose();
            mulai();
        });
        home.setAksiProfil(() -> {
            if (!pemilihanService.isPemilihanDibuka(idPemilihan)) {
                JOptionPane.showMessageDialog(home, "Pemilihan sedang tidak dibuka.");
                return;
            }
            Pemilihan pemilihanAktif = pemilihanService.cariPemilihan(idPemilihan);
            String namaPemilihan = (pemilihanAktif != null) ? pemilihanAktif.getNamaPemilihan() : "Pemilihan Ketua HMIF";
            int durasi = (pemilihanAktif != null) ? pemilihanAktif.getDurasiMemilih() : 300;
            ProfilKandidatPanel profil = new ProfilKandidatPanel(
                    votingService.getKandidatPemilihan(idPemilihan),
                    namaPemilihan,
                    anggota.getNama() + " | " + anggota.getNra(),
                    durasi);
            if (!anggota.dapatMemilih()) {
                profil.setStatusMemilih(false, anggota.isSudahMemilih()
                        ? "Hak pilih Anda sudah digunakan (mode lihat profil)."
                        : "Anda tidak memiliki hak pilih.");
            }
            profil.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            final boolean[] menujuVoting = {false};
            profil.setAksiMulai(() -> {
                try {
                    VotingFrame voting = new VotingFrame(anggota, pemilihanService, votingService, idPemilihan, () -> {
                        home.perbaruiStatus();
                        aturHasil(home, anggota);
                        home.setVisible(true);
                    });
                    menujuVoting[0] = true;
                    profil.setVisible(false);
                    profil.dispose();
                    home.setVisible(false);
                    voting.setVisible(true);
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(profil, ex.getMessage());
                }
            });
            profil.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) {
                    if (menujuVoting[0]) return;
                    home.perbaruiStatus();
                    aturHasil(home, anggota);
                    home.setVisible(true);
                }
            });
            home.setVisible(false);
            profil.setVisible(true);
        });
        aturHasil(home, anggota);
        home.setVisible(true);
    }

    private void aturHasil(AnggotaHomeFrame home, Anggota anggota) {
        home.setAksiHasil(votingService.bolehLihatHasil(anggota, idPemilihan), () -> {
            if (!votingService.bolehLihatHasil(anggota, idPemilihan)) {
                JOptionPane.showMessageDialog(home, "Hasil belum dirilis.");
                return;
            }
            // Rekap sementara sampai HasilGrafikPanel tersedia.
            StringBuilder hasil = new StringBuilder();
            for (Kandidat k : votingService.getHasil(anggota, idPemilihan)) {
                hasil.append(k.getNomorUrut()).append(". ").append(k.getNamaKetua())
                     .append(" : ").append(k.getJumlahSuara()).append(" suara\n");
            }
            JOptionPane.showMessageDialog(home, hasil.toString(), "Hasil pemilihan", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Data dummy untuk pengujian GUI Modul 3, bukan akun produksi.
            AuthService auth = new AuthService();
            auth.tambahPengguna(new Admin(1, "admin", "Panitia HMIF", "admin123"));
            auth.tambahPengguna(new Anggota(2, "NRA-001", "Andi Pratama", true, false));
            PemilihanService service = new PemilihanService();
            LocalDateTime mulai = LocalDateTime.now().plusHours(1);
            Pemilihan pemilihan = new Pemilihan("Pemilihan Ketua HMIF 2027", "2026/2027",
                    mulai, mulai.plusHours(8), 300);
            pemilihan.setIdPemilihan(1);
            service.tambahPemilihan(pemilihan);
            VotingService voting = new VotingService(service);
            Kandidat k1 = new Kandidat(1, "Rizky", "HMIF inklusif", "Kolaborasi", "Tech Bootcamp");
            Kandidat k2 = new Kandidat(2, "Dimas", "HMIF aktif", "Inovasi", "Forum Aspirasi");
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
