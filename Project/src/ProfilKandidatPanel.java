import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class ProfilKandidatPanel extends JFrame {

    private final List<Kandidat> daftarKandidat;
    private final String namaPemilihan;
    private final int durasiDetik;

    private JPanel panelKartu;
    private JButton btnMulai;
    private JLabel lblInfo;
    private Runnable aksiMulai;
    private Runnable aksiKembali;

    public ProfilKandidatPanel(List<Kandidat> daftarKandidat) {
        this(daftarKandidat, "Pemilihan Ketua HMIF", null, 300);
    }

    public ProfilKandidatPanel(List<Kandidat> daftarKandidat, String namaPemilihan, String infoPemilih, int durasiDetik) {
        this.daftarKandidat = (daftarKandidat != null) ? new ArrayList<>(daftarKandidat) : new ArrayList<>();
        this.namaPemilihan = (namaPemilihan != null && !namaPemilihan.trim().isEmpty())
                ? namaPemilihan.trim() : "Pemilihan Ketua HMIF";
        this.durasiDetik = (durasiDetik > 0) ? durasiDetik : 300;

        setTitle("SuaraKita - " + this.namaPemilihan);
        setSize(960, 640);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.WARNA_LATAR);

        add(buatKontenDaftarKandidat(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);
    }

    public void setAksiMulai(Runnable aksiMulai) {
        this.aksiMulai = aksiMulai;
    }

    public void setAksiKembali(Runnable aksiKembali) {
        this.aksiKembali = aksiKembali;
    }

    public void setStatusMemilih(boolean bolehMulai, String keterangan) {
        boolean adaKandidat = !daftarKandidat.isEmpty();
        btnMulai.setEnabled(bolehMulai && adaKandidat);
        if (keterangan != null && !keterangan.trim().isEmpty()) {
            lblInfo.setText(keterangan.trim());
        }
    }

    private JPanel buatKontenDaftarKandidat() {
        JPanel konten = new JPanel(new BorderLayout(0, 18));
        konten.setBackground(Theme.WARNA_LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(22, 32, 12, 32));

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setBackground(Theme.WARNA_LATAR);

        JLabel lblJudul = Theme.judul("Kenali Kandidatmu");
        JLabel lblSub = Theme.subjudul("Tinjau visi, misi, dan rekap kerja nyata setiap pasangan calon sebelum memulai sesi memilih.");

        panelJudul.add(lblJudul);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblSub);
        konten.add(panelJudul, BorderLayout.NORTH);

        if (daftarKandidat.isEmpty()) {
            JPanel kosong = new JPanel(new GridBagLayout());
            kosong.setBackground(Color.WHITE);
            kosong.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
            kosong.add(Theme.subjudul("Belum ada pasangan calon yang terdaftar pada pemilihan ini."));
            konten.add(kosong, BorderLayout.CENTER);
            return konten;
        }

        int kolom = Math.min(3, daftarKandidat.size());
        panelKartu = new JPanel(new GridLayout(0, kolom, 18, 18));
        panelKartu.setBackground(Theme.WARNA_LATAR);

        for (Kandidat k : daftarKandidat) {
            panelKartu.add(buatKartuKandidat(k));
        }

        JScrollPane scroll = new JScrollPane(panelKartu);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WARNA_LATAR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        konten.add(scroll, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartuKandidat(Kandidat kandidat) {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel lblNomor = Theme.label(String.format("Paslon %02d", kandidat.getNomorUrut()),
        Theme.FONT_BADGE,
        Theme.BIRU);
        lblNomor.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFoto = buatKomponenFoto(kandidat, 220, 140);
        lblFoto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNama = Theme.nama(kandidat.getNamaKetua());
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);

        String teksVisi = (kandidat.getVisi() == null || kandidat.getVisi().isEmpty())
                ? "Visi belum diisi." : kandidat.getVisi();
        JTextArea areaVisi = buatTeksWrap(teksVisi, Theme.FONT_DESC, Theme.ABU);
        areaVisi.setAlignmentX(Component.LEFT_ALIGNMENT);
        areaVisi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JButton btnDetail = new JButton("Lihat Visi, Misi & Kerja Nyata");
        btnDetail.setBackground(Color.WHITE);
        btnDetail.setForeground(Theme.BIRU);
        btnDetail.setFont(Theme.FONT_DESC.deriveFont(Font.BOLD));
        btnDetail.setFocusPainted(false);
        btnDetail.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDetail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        btnDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnDetail.addActionListener(e -> tampilkanDetailKandidat(kandidat));

        kartu.add(lblNomor);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblFoto);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(lblNama);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(areaVisi);
        kartu.add(Box.createVerticalGlue());
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(btnDetail);

        return kartu;
    }

    private JLabel buatKomponenFoto(Kandidat kandidat, int lebar, int tinggi) {
        JLabel foto = new JLabel("Foto Kandidat " + String.format("%02d", kandidat.getNomorUrut()),
                SwingConstants.CENTER);
        foto.setFont(Theme.FONT_DESC);
        foto.setForeground(Theme.ABU);
        foto.setOpaque(true);
        foto.setBackground(Theme.AREA_FOTO);
        foto.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        foto.setPreferredSize(new Dimension(lebar, tinggi));
        foto.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));

        String path = kandidat.getFotoPath();
        if (path != null && !path.isEmpty() && new File(path).isFile()) {
            Image img = new ImageIcon(path).getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            foto.setIcon(new ImageIcon(img));
            foto.setText("");
        }
        return foto;
    }

    private JTextArea buatTeksWrap(String teks, Font font, Color warna) {
        JTextArea area = new JTextArea(teks);
        area.setFont(font);
        area.setForeground(warna);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        return area;
    }

    private void tampilkanDetailKandidat(Kandidat kandidat) {
        JDialog dialog = new JDialog(this, String.format("Profil Paslon %02d", kandidat.getNomorUrut()), true);
        dialog.setSize(520, 480);
        dialog.setMinimumSize(new Dimension(420, 380));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Theme.BIRU);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel foto = buatKomponenFoto(kandidat, 84, 84);
        foto.setMaximumSize(new Dimension(84, 84));

        JPanel infoKanan = new JPanel();
        infoKanan.setLayout(new BoxLayout(infoKanan, BoxLayout.Y_AXIS));
        infoKanan.setOpaque(false);

        JLabel badge = Theme.label(String.format("PASLON %02d", kandidat.getNomorUrut()),
                Theme.FONT_BADGE, Theme.KUNING);
        JLabel nama = Theme.label(kandidat.getNamaKetua(),
                new Font("SansSerif", Font.BOLD, 18), Color.WHITE);
        infoKanan.add(badge);
        infoKanan.add(Box.createVerticalStrut(4));
        infoKanan.add(nama);

        header.add(foto, BorderLayout.WEST);
        header.add(infoKanan, BorderLayout.CENTER);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        tambahBagianDetail(isi, "Visi", kandidat.getVisi());
        tambahBagianDetail(isi, "Misi", kandidat.getMisi());
        tambahBagianDetail(isi, "Rekap Kerja Nyata", kandidat.getRekapKerjaNyata());

        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        footer.setBackground(Color.WHITE);
        JButton btnTutup = new JButton("Tutup");
        btnTutup.setBackground(Theme.BIRU);
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFont(Theme.FONT_TOMBOL);
        btnTutup.setFocusPainted(false);
        btnTutup.setPreferredSize(new Dimension(110, 36));
        btnTutup.addActionListener(e -> dialog.dispose());
        footer.add(btnTutup);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void tambahBagianDetail(JPanel container, String judul, String isi) {
        JLabel lblJudul = Theme.nama(judul);
        lblJudul.setForeground(Theme.NAVY);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        String teks = (isi == null || isi.trim().isEmpty()) ? "-" : isi.trim();
        JTextArea area = buatTeksWrap(teks, Theme.FONT_SUBJUDUL, Theme.WARNA_TEKS);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(lblJudul);
        container.add(Box.createVerticalStrut(4));
        container.add(area);
        container.add(Box.createVerticalStrut(14));
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(Theme.WARNA_LATAR);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 22, 24));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelTombol.setBackground(Theme.WARNA_LATAR);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.setBackground(Color.WHITE);
        btnKembali.setForeground(Theme.NAVY);
        btnKembali.setFont(Theme.FONT_TOMBOL);
        btnKembali.setFocusPainted(false);
        btnKembali.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnKembali.setPreferredSize(new Dimension(140, 40));

        btnMulai = new JButton("Mulai Memilih");
        btnMulai.setBackground(Theme.KUNING);
        btnMulai.setForeground(Theme.NAVY);
        btnMulai.setFont(Theme.FONT_TOMBOL);
        btnMulai.setFocusPainted(false);
        btnMulai.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMulai.setPreferredSize(new Dimension(190, 40));
        btnMulai.setEnabled(!daftarKandidat.isEmpty());

        btnKembali.addActionListener(e -> {
            dispose();
            if (aksiKembali != null) {
                aksiKembali.run();
            }
        });
        btnMulai.addActionListener(e -> {
            if (aksiMulai != null) {
                aksiMulai.run();
            } 
        });
        panelTombol.add(btnKembali);
        panelTombol.add(btnMulai);

        lblInfo = Theme.desc("Waktu sesi memilih: " + formatDurasi(durasiDetik));
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(panelTombol);
        footer.add(Box.createVerticalStrut(8));
        footer.add(lblInfo);
        return footer;
    }

    private String formatDurasi(int detik) {
        int menit = detik / 60;
        int sisa = detik % 60;
        if (sisa == 0) {
            return menit + " menit";
        }
        if (menit == 0) {
            return sisa + " detik";
        }
        return menit + " menit " + sisa + " detik";
    }

    public static void main(String[] args) {
        List<Kandidat> contoh = new ArrayList<>();
        contoh.add(new Kandidat(
                1, "Rizky Pratama",
                "HMIF inklusif, kolaboratif, dan unggul dalam inovasi teknologi.",
                "Memperkuat budaya riset, komunitas minat teknologi, dan tata kelola organisasi yang transparan.",
                "HMIF Tech Bootcamp & Klinik Akademik"));
        contoh.add(new Kandidat(
                2, "Dimas Saputra",
                "Ekosistem akademik yang aktif, solid, dan responsif terhadap aspirasi.",
                "Mendorong prestasi lomba tingkat nasional dan memperkuat sinergi alumni.",
                "Forum Aspirasi Mahasiswa & Pendampingan Gemastik"));
        contoh.add(new Kandidat(
                3, "Bagas Mahendra",
                "Transparansi organisasi, pengabdian masyarakat, dan jejaring karier.",
                "Digitalisasi administrasi himpunan dan program pengabdian desa binaan.",
                "Portal Transparansi Anggaran & HMIF Mengajar"));

        SwingUtilities.invokeLater(() -> {
            ProfilKandidatPanel frame = new ProfilKandidatPanel(
                    contoh, "Pemilihan Ketua HMIF 2027", "Pratinjau Kandidat", 300);
            frame.setVisible(true);
        });
    }
}
