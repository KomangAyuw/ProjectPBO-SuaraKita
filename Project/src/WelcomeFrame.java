import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

public class WelcomeFrame extends JFrame {

    private static final String FILE_HERO = "welcome-hero.jpg";
    private static final String[] FOLDER_ASSETS = {"Assets", "assets", "Project/Assets", "../Assets"};
    private static final String NAMA_HIMPUNAN = "HMIF";
    private static final String LABEL_PERIODE = "HMIF 2027";

    private static final Color BIRU_TERANG = new Color(37, 80, 222);
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    private PemilihanService pemilihanService;
    private int idPemilihan;
    private Runnable aksiMulai;
    private ImageIcon iconLogo;
    private ImageIcon iconKalender;
    private ImageIcon iconMasuk;
    private ImageIcon iconPaslon;
    private ImageIcon iconPilih;

    public WelcomeFrame(PemilihanService pemilihanService, int idPemilihan) {
        if (pemilihanService != null) {
            this.pemilihanService = pemilihanService;
        } else {
            System.out.println("PemilihanService tidak boleh null!");
            this.pemilihanService = new PemilihanService();
        }
        this.idPemilihan = idPemilihan;
        iconLogo = new ImageIcon("Assets/logo.png");
        iconKalender = new ImageIcon("Assets/ikon-kalender.png");
        iconMasuk = new ImageIcon("Assets/ikon-masuk.png");
        iconPaslon = new ImageIcon("Assets/ikon-paslon.png");
        iconPilih = new ImageIcon("Assets/ikon-pilih.png");

        setTitle("SuaraKita");
        setSize(960, 620);
        setMinimumSize(new Dimension(800, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(buatLatar());
    }

    public void setAksiMulai(Runnable aksiMulai) {
        this.aksiMulai = aksiMulai;
    }

    private JPanel buatLatar() {
        JPanel latar = new JPanel(new BorderLayout(0, 24)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), BIRU_TERANG));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        latar.setBorder(BorderFactory.createEmptyBorder(22, 56, 28, 56));
        latar.add(buatHeader(), BorderLayout.NORTH);
        latar.add(buatHero(), BorderLayout.CENTER);
        latar.add(buatLangkah(), BorderLayout.SOUTH);
        return latar;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel teksLogo = new JPanel();
        teksLogo.setLayout(new BoxLayout(teksLogo, BoxLayout.Y_AXIS));
        teksLogo.setOpaque(false);
        teksLogo.add(Theme.label("SuaraKita", new Font("SansSerif", Font.BOLD, 13), Color.WHITE));
        teksLogo.add(Theme.label(LABEL_PERIODE, new Font("SansSerif", Font.PLAIN, 11), new Color(200, 214, 255)));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(new JLabel(iconLogo));
        kiri.add(teksLogo);

        PanelBulat status = new PanelBulat(new FlowLayout(FlowLayout.CENTER, 8, 7), Color.WHITE, 30);
        status.add(new JLabel(iconKalender));
        status.add(Theme.label(teksStatus(), new Font("SansSerif", Font.BOLD, 11), Theme.NAVY));

        header.add(kiri, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private String teksStatus() {
        Pemilihan p = pemilihanService.cariPemilihan(idPemilihan);
        if (p == null) {
            return "Pemilihan belum tersedia";
        }
        Pemilihan.Status status = pemilihanService.getStatus(idPemilihan);
        if (status == Pemilihan.Status.DIBUKA) {
            if (p.getModeStatus() == Pemilihan.Mode.OTOMATIS && p.getWaktuSelesai() != null) {
                return "Pemilihan dibuka sampai " + p.getWaktuSelesai().format(FORMAT_TANGGAL);
            }
            return "Pemilihan sedang dibuka";
        }
        if (status == Pemilihan.Status.BELUM_DIMULAI) {
            if (p.getModeStatus() == Pemilihan.Mode.OTOMATIS && p.getWaktuMulai() != null) {
                return "Pemilihan dimulai " + p.getWaktuMulai().format(FORMAT_TANGGAL);
            }
            return "Pemilihan belum dimulai";
        }
        return "Pemilihan telah ditutup";
    }

    private JPanel buatHero() {
        JPanel hero = new JPanel(new GridLayout(1, 2, 48, 0));
        hero.setOpaque(false);
        hero.add(buatTeksHero());
        hero.add(new GambarHero(muatGambar(FILE_HERO), "Letakkan gambar di folder Assets: " + FILE_HERO));
        return hero;
    }

    private JPanel buatTeksHero() {
        String kuning = String.format("#%02X%02X%02X",
                Theme.KUNING.getRed(), Theme.KUNING.getGreen(), Theme.KUNING.getBlue());
        JLabel judul = Theme.label("<html>Satu Suara,<br>Arah Baru <font color='" + kuning + "'>"
                + NAMA_HIMPUNAN + "</font></html>", new Font("SansSerif", Font.BOLD, 36), Color.WHITE);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        TeksBungkus sub = new TeksBungkus(
                "Kenali paslonmu, lalu tentukan pilihan demi masa depan himpunan",
                new Font("SansSerif", Font.PLAIN, 14), new Color(222, 230, 255), 3);

        JButton btnMulai = new JButton("Mulai  \u2192");
        btnMulai.setBackground(Theme.KUNING);
        btnMulai.setForeground(Theme.NAVY);
        btnMulai.setFont(Theme.FONT_TOMBOL);
        btnMulai.setOpaque(true);
        btnMulai.setBorderPainted(false);
        btnMulai.setFocusPainted(false);
        btnMulai.setPreferredSize(new Dimension(120, 40));
        btnMulai.setMaximumSize(new Dimension(120, 40));
        btnMulai.addActionListener(e -> {
            if (aksiMulai != null) {
                aksiMulai.run();
            } else {
                System.out.println("Tombol Mulai belum dihubungkan ke LoginFrame.");
            }
        });

        JButton btnCara = new JButton("Cara memilih");
        btnCara.setForeground(Color.WHITE);
        btnCara.setFont(Theme.FONT_TOMBOL);
        btnCara.setOpaque(false);
        btnCara.setContentAreaFilled(false);
        btnCara.setFocusPainted(false);
        btnCara.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 1));
        btnCara.setPreferredSize(new Dimension(140, 40));
        btnCara.setMaximumSize(new Dimension(140, 40));
        btnCara.addActionListener(e -> tampilkanCaraMemilih());

        JPanel tombol = new JPanel();
        tombol.setLayout(new BoxLayout(tombol, BoxLayout.X_AXIS));
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.add(btnMulai);
        tombol.add(Box.createHorizontalStrut(12));
        tombol.add(btnCara);

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        teks.add(Box.createVerticalGlue());
        teks.add(judul);
        teks.add(Box.createVerticalStrut(14));
        teks.add(sub);
        teks.add(Box.createVerticalStrut(18));
        teks.add(tombol);
        teks.add(Box.createVerticalGlue());
        return teks;
    }

    private void tampilkanCaraMemilih() {
        StringBuilder isi = new StringBuilder();
        for (String[] langkah : daftarLangkah()) {
            isi.append(langkah[0]).append("\n").append(langkah[1]).append("\n\n");
        }
        isi.append("Pilihan yang sudah dikirim tidak dapat diubah.");
        JOptionPane.showMessageDialog(this, isi.toString(), "Cara memilih", JOptionPane.INFORMATION_MESSAGE);
    }

    private String[][] daftarLangkah() {
        Pemilihan p = pemilihanService.cariPemilihan(idPemilihan);
        int durasi = (p != null) ? p.getDurasiMemilih() : 300;
        return new String[][]{
                {"1. Masuk", "Gunakan NIM dan kode NRA anggota aktif."},
                {"2. Kenali paslon", "Pelajari visi, misi, dan program kerja paslon."},
                {"3. Pilih", "Kirim pilihan Anda dalam batas waktu " + teksDurasi(durasi) + "."}
        };
    }

    private String teksDurasi(int detik) {
        if (detik % 60 == 0) {
            return (detik / 60) + " menit";
        }
        return detik + " detik";
    }

    private JPanel buatLangkah() {
        String[][] langkah = daftarLangkah();

        JPanel baris = new JPanel(new GridLayout(1, 3, 16, 0));
        baris.setOpaque(false);
        baris.add(buatKartuLangkah(iconMasuk, langkah[0]));
        baris.add(buatKartuLangkah(iconPaslon, langkah[1]));
        baris.add(buatKartuLangkah(iconPilih, langkah[2]));
        return baris;
    }

    private JPanel buatKartuLangkah(ImageIcon ikon, String[] isi) {
        PanelBulat kartu = new PanelBulat(new BorderLayout(12, 0), Color.WHITE, 14);
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel judul = Theme.label(isi[0], new Font("SansSerif", Font.BOLD, 13), Theme.NAVY);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        TeksBungkus desc = new TeksBungkus(isi[1], Theme.FONT_DESC, Theme.ABU, 3);

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(Box.createVerticalStrut(3));
        teks.add(desc);

        kartu.add(new JLabel(ikon), BorderLayout.WEST);
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }
    // muat gambar
    private static ImageIcon muatGambar(String namaFile) {
        for (String folder : FOLDER_ASSETS) {
            File file = new File(folder, namaFile);
            if (file.isFile()) {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                if (icon.getIconWidth() > 0) {
                    return icon;
                }
            }
        }
        return null;
    }

    // Panel dengan sudut membulat.
    private static class PanelBulat extends JPanel {
        private final Color warna;
        private final int radius;

        PanelBulat(LayoutManager layout, Color warna, int radius) {
            super(layout);
            this.warna = warna;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Teks yang membungkus otomatis mengikuti lebar komponen
    private static class TeksBungkus extends JComponent {
        private final String teks;

        TeksBungkus(String teks, Font font, Color warna, int jumlahBaris) {
            this.teks = teks;
            setFont(font);
            setForeground(warna);
            int tinggi = jumlahBaris * getFontMetrics(font).getHeight() + 2;
            setPreferredSize(new Dimension(100, tinggi));
            setMinimumSize(new Dimension(0, tinggi));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int y = fm.getAscent();
            String sedang = "";
            for (String kata : teks.split(" ")) {
                String coba = sedang.isEmpty() ? kata : sedang + " " + kata;
                if (!sedang.isEmpty() && fm.stringWidth(coba) > getWidth()) {
                    g2.drawString(sedang, 0, y);
                    y += fm.getHeight();
                    sedang = kata;
                } else {
                    sedang = coba;
                }
            }
            if (!sedang.isEmpty()) {
                g2.drawString(sedang, 0, y);
            }
            g2.dispose();
        }
    }

    // Gambar utama
    private static class GambarHero extends JComponent {
        private static final double RASIO = 4.0 / 3.0;
        private final Image gambar;
        private final String petunjuk;

        GambarHero(ImageIcon icon, String petunjuk) {
            this.gambar = (icon != null) ? icon.getImage() : null;
            this.petunjuk = petunjuk;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = Math.min(getWidth(), (int) (getHeight() * RASIO));
            int h = (int) (w / RASIO);
            g2.translate((getWidth() - w) / 2, (getHeight() - h) / 2);
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

            if (gambar != null) {
                int iw = gambar.getWidth(null);
                int ih = gambar.getHeight(null);
                double skala = Math.max(w / (double) iw, h / (double) ih);
                int lebar = (int) Math.ceil(iw * skala);
                int tinggi = (int) Math.ceil(ih * skala);
                g2.drawImage(gambar, (w - lebar) / 2, (h - tinggi) / 2, lebar, tinggi, null);
            } else {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 170));
                g2.setFont(Theme.FONT_DESC);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(petunjuk, Math.max(8, (w - fm.stringWidth(petunjuk)) / 2), h / 2);
            }
            g2.dispose();
        }
    }
    public static void main(String[] args) {
        MainApp.main(args);
    }
}