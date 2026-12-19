import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

public class WelcomeFrame extends JPanel {

    private static final String PATH_HERO = "Assets//welcomepng.jpg";
    private static final String NAMA_HIMPUNAN = "HMIF";

    private static final Color BIRU_TERANG = new Color(37, 80, 222);
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    private PemilihanService pemilihanService;
    private VotingService votingService;
    private int idPemilihan;
    private boolean tampilkanGrafik;
    private Runnable aksiMulai;
    private ImageIcon iconLogo;
    private ImageIcon iconKalender;
    private ImageIcon iconMasuk;
    private ImageIcon iconPaslon;
    private ImageIcon iconPilih;

    public WelcomeFrame(PemilihanService pemilihanService, int idPemilihan) {
        this(pemilihanService, null, idPemilihan, false);
    }

    public WelcomeFrame(PemilihanService pemilihanService,
                        VotingService votingService,
                        int idPemilihan,
                        boolean tampilkanGrafik) {
        if (pemilihanService != null) {
            this.pemilihanService = pemilihanService;
        } else {
            System.out.println("PemilihanService tidak boleh null!");
            this.pemilihanService = new PemilihanService();
        }
        this.votingService = votingService;
        this.idPemilihan = idPemilihan;
        this.tampilkanGrafik = tampilkanGrafik;
        iconLogo = muatIkon("Assets/logo.png");
        iconKalender = muatIkon("Assets/ikon-kalender.png");
        iconMasuk = muatIkon("Assets/ikon-masuk.png");
        iconPaslon = muatIkon("Assets/ikon-paslon.png");
        iconPilih = muatIkon("Assets/ikon-pilih.png");

        setLayout(new BorderLayout(0, 24));
        setBorder(BorderFactory.createEmptyBorder(22, 56, 28, 56));
        segarkan();
        PantauPemilihan.status(this, this.pemilihanService, idPemilihan, this::segarkan);
    }

    private void segarkan() {
        removeAll();
        add(buatHeader(), BorderLayout.NORTH);
        add(buatHero(), BorderLayout.CENTER);
        add(buatLangkah(), BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), BIRU_TERANG));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    public void setAksiMulai(Runnable aksiMulai) {
        this.aksiMulai = aksiMulai;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel teksLogo = new JPanel();
        teksLogo.setLayout(new BoxLayout(teksLogo, BoxLayout.Y_AXIS));
        teksLogo.setOpaque(false);
        teksLogo.add(Theme.label("SuaraKita", new Font("SansSerif", Font.BOLD, 13), Color.WHITE));
        Pemilihan aktif = pemilihanService.cariPemilihan(idPemilihan);
        teksLogo.add(Theme.label(aktif == null ? NAMA_HIMPUNAN : NAMA_HIMPUNAN + " " + aktif.getPeriode(),
                new Font("SansSerif", Font.PLAIN, 11), new Color(200, 214, 255)));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        if (iconLogo != null) {
            kiri.add(new JLabel(iconLogo));
        } else {
            Theme.PillLabel sk = new Theme.PillLabel("SK", Theme.KUNING, Theme.NAVY, 10);
            sk.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            kiri.add(sk);
        }
        kiri.add(teksLogo);

        PanelBulat status = new PanelBulat(new FlowLayout(FlowLayout.CENTER, 8, 7), Color.WHITE, 30);
        if (iconKalender != null) {
            status.add(new JLabel(iconKalender));
        }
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
        Pemilihan pemilihan = pemilihanService.cariPemilihan(idPemilihan);
        boolean resmi = pemilihan != null && pemilihan.isHasilDirilis();
        if ((tampilkanGrafik || resmi) && votingService != null) {
            HasilGrafikPanel grafik = new HasilGrafikPanel(votingService, idPemilihan);
            grafik.setJudulGrafik(resmi ? "Hasil Resmi Pemilihan" : "Hasil Sementara (Quick Count)");
            hero.add(grafik);
        } else {
            hero.add(new GambarHero(muatIkon(PATH_HERO), "Gambar tidak ditemukan: " + PATH_HERO));
        }
        return hero;
    }

    private JPanel buatTeksHero() {
        String kuning = String.format("#%02X%02X%02X",
                Theme.KUNING.getRed(), Theme.KUNING.getGreen(), Theme.KUNING.getBlue());
        JLabel judul = Theme.label("<html>Satu Suara,<br>Arah Baru <font color='" + kuning + "'>"
                + NAMA_HIMPUNAN + "</font></html>", new Font("SansSerif", Font.BOLD, 36), Color.WHITE);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        TeksBungkus sub = new TeksBungkus(
                "Kenali kandidat, lalu tentukan pilihan demi masa depan himpunan",
                new Font("SansSerif", Font.PLAIN, 14), new Color(222, 230, 255), 3);

        Theme.TombolBulat btnMulai = new Theme.TombolBulat(
                "Mulai", Theme.KUNING, Theme.KUNING_HOVER, Theme.NAVY, Theme.KUNING, 10);
        btnMulai.setFont(Theme.FONT_TOMBOL);
        btnMulai.setPreferredSize(new Dimension(280, 44));
        btnMulai.setMaximumSize(new Dimension(320, 44));
        btnMulai.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMulai.addActionListener(e -> {
            if (aksiMulai != null) {
                aksiMulai.run();
            }
        });

        JPanel tombol = new JPanel(new BorderLayout());
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(320, 44));
        tombol.add(btnMulai, BorderLayout.CENTER);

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

    private String[][] daftarLangkah() {
        Pemilihan p = pemilihanService.cariPemilihan(idPemilihan);
        int durasi = (p != null) ? p.getDurasiMemilih() : 120;
        return new String[][]{
                {"1. Masuk", "Minta kode akses dari admin dengan NRA, lalu login."},
                {"2. Kenali kandidat", "Pelajari visi, misi, dan rekam jejak kandidat."},
                {"3. Pilih", "Kirim pilihan maksimal " + teksDurasi(durasi) + " sejak login."}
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

        if (ikon != null) {
            kartu.add(new JLabel(ikon), BorderLayout.WEST);
        }
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }

    private ImageIcon muatIkon(String path) {
        File file = new File(path);
        if (!file.isFile()) {
            return null;
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        return (icon.getIconWidth() > 0) ? icon : null;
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
}
