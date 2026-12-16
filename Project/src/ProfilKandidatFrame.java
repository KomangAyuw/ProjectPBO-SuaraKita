import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class ProfilKandidatFrame extends JFrame {

    private List<Kandidat> daftarKandidat;
    private JPanel panelKartu;
    private Runnable aksiMulai;

    public void setAksiMulai(Runnable aksiMulai) {
        this.aksiMulai = aksiMulai;
    }

    public ProfilKandidatFrame(List<Kandidat> daftarKandidat) {
        if (daftarKandidat != null) {
            this.daftarKandidat = daftarKandidat;
        } else {
            this.daftarKandidat = new ArrayList<>();
        }

        setTitle("SuaraKita - Pemilihan Ketua HMIF");
        setSize(960, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.WARNA_LATAR);

        add(buatKontenDaftarKandidat(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);
    }

    private JPanel buatKontenDaftarKandidat() {
        JPanel konten = new JPanel(new BorderLayout(0, 20));
        konten.setBackground(Theme.WARNA_LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setBackground(Theme.WARNA_LATAR);

        JLabel lblJudul = Theme.judul("Kenali Kandidatmu");
        JLabel lblSub = Theme.subjudul("Tinjau visi dan misi setiap calon ketua sebelum memulai sesi pemilihan.");

        panelJudul.add(lblJudul);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblSub);

        panelKartu = new JPanel(new GridLayout(1, 0, 18, 18));
        panelKartu.setBackground(Theme.WARNA_LATAR);

        for (Kandidat k : daftarKandidat) {
            panelKartu.add(buatKartuKandidat(k));
        }

        konten.add(panelJudul, BorderLayout.NORTH);
        konten.add(panelKartu, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartuKandidat(Kandidat kandidat) {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel lblNomor = Theme.badge(String.format(" %02d ", kandidat.getNomorUrut()));
        lblNomor.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel areaFoto = new JPanel(new BorderLayout());
        areaFoto.setBackground(Theme.AREA_FOTO);
        areaFoto.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        areaFoto.setPreferredSize(new Dimension(220, 140));
        areaFoto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        areaFoto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFoto = Theme.desc("Foto Kandidat " + String.format("%02d", kandidat.getNomorUrut()));
        lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
        areaFoto.add(lblFoto, BorderLayout.CENTER);

        JLabel lblNama = Theme.nama(kandidat.getNamaKetua());
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblVisi = Theme.desc(kandidat.getVisi());
        lblVisi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDetail = new JButton("Lihat Visi & Misi");
        btnDetail.setBackground(Color.WHITE);
        btnDetail.setForeground(Theme.BIRU);
        btnDetail.setFocusPainted(false);
        btnDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        kartu.add(lblNomor);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(areaFoto);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(lblNama);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(lblVisi);
        kartu.add(Box.createVerticalGlue());
        kartu.add(Box.createVerticalStrut(12));
        btnDetail.addActionListener(e -> {
            JTextArea detail = new JTextArea(kandidat.getRingkasanProfil(), 10, 40);
            detail.setEditable(false);
            detail.setLineWrap(true);
            detail.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(detail), "Profil Kandidat", JOptionPane.INFORMATION_MESSAGE);
        });
        kartu.add(btnDetail);

        return kartu;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(Theme.WARNA_LATAR);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 24, 24));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelTombol.setBackground(Theme.WARNA_LATAR);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.setBackground(Color.WHITE);
        btnKembali.setForeground(Theme.NAVY);
        btnKembali.setFont(Theme.FONT_TOMBOL);
        btnKembali.setFocusPainted(false);
        btnKembali.setPreferredSize(new Dimension(140, 40));

        JButton btnMulai = new JButton("Mulai Memilih");
        btnMulai.setBackground(Theme.KUNING);
        btnMulai.setForeground(Theme.NAVY);
        btnMulai.setFont(Theme.FONT_TOMBOL);
        btnMulai.setFocusPainted(false);
        btnMulai.setPreferredSize(new Dimension(190, 40));

        btnKembali.addActionListener(e -> dispose());
        btnMulai.addActionListener(e -> { if (aksiMulai != null) aksiMulai.run(); });
        panelTombol.add(btnKembali);
        panelTombol.add(btnMulai);

        JLabel lblInfo = Theme.desc("Waktu memilih: 5 menit");
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(panelTombol);
        footer.add(Box.createVerticalStrut(8));
        footer.add(lblInfo);
        return footer;
    }

    //buat ngetes hasil tampilannya tanpa perlu hubungin ke main dulu (buat sementara aja)
    public static void main(String[] args) {
        List<Kandidat> contoh = new ArrayList<>();
        contoh.add(new Kandidat(
                1, "Rizky Pratama",
                "HMIF inklusif, kolaboratif, dan unggul dalam inovasi teknologi.",
                "Memperkuat budaya riset dan tata kelola transparan.",
                "HMIF Tech Bootcamp & Klinik Akademik"));
        contoh.add(new Kandidat(
                2, "Dimas Saputra",
                "Ekosistem akademik yang aktif, solid, dan responsif terhadap aspirasi.",
                "Mendorong prestasi lomba dan sinergi alumni.",
                "Forum Aspirasi Mahasiswa"));
        contoh.add(new Kandidat(
                3, "Bagas Mahendra",
                "Transparansi organisasi, pengabdian masyarakat, dan jejaring karier.",
                "Digitalisasi administrasi dan pengabdian desa binaan.",
                "Portal Transparansi Anggaran"));

        SwingUtilities.invokeLater(() -> {
            ProfilKandidatFrame frame = new ProfilKandidatFrame(contoh);
            frame.setVisible(true);
        });
    }
}
