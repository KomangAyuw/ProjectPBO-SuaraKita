import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.swing.*;

public class Theme {
    public static final Color NAVY = new Color(13, 31, 107);
    public static final Color BIRU = new Color(24, 59, 181);
    public static final Color BIRU_HOVER = new Color(19, 47, 150);
    public static final Color KUNING = new Color(245, 197, 24);
    public static final Color KUNING_HOVER = new Color(234, 179, 8);
    public static final Color WARNA_LATAR = new Color(245, 247, 252);
    public static final Color WARNA_GARIS = new Color(220, 226, 238);
    public static final Color WARNA_TEKS = new Color(15, 23, 42);
    public static final Color ABU = new Color(100, 116, 139);
    public static final Color AREA_FOTO = new Color(235, 240, 250);
    public static final Color PILL_BIRU_MUDA = new Color(232, 240, 254);
    public static final Color PILL_KUNING_MUDA = new Color(254, 243, 199);
    public static final Color TEKS_KUNING_TUA = new Color(146, 64, 14);
    public static final Color MERAH = new Color(185, 28, 28);

    static {
        Path assets = Path.of("Assets");
        if (!Files.isDirectory(assets)) assets = Path.of("Project", "Assets");
        if (Files.isDirectory(assets)) {
            try (var files = Files.walk(assets)) {
                files.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().matches("(?i).*\\.(ttf|otf)"))
                        .forEach(Theme::muatFont);
            } catch (IOException | java.io.UncheckedIOException e) {
                System.err.println("Folder font tidak terbaca: " + e.getMessage());
            }
        }
    }

    private static void muatFont(Path path) {
        try {
            // Java menggunakan TRUETYPE_FONT untuk file TrueType dan OpenType.
            Font font = Font.createFont(Font.TRUETYPE_FONT, path.toFile());
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
        } catch (IOException | FontFormatException e) {
            System.err.println("Font tidak dapat dimuat: " + path);
        }
    }

    private static Font font(String keluarga, int gaya, int ukuran) {
        Font pilihan = new Font(keluarga, gaya, ukuran);
        return pilihan.getFamily(Locale.ROOT).equalsIgnoreCase(Font.DIALOG)
                ? new Font(Font.SERIF, gaya, ukuran) : pilihan;
    }

    public static final Font FONT_JUDUL = font("Fraunces", Font.BOLD, 24);
    public static final Font FONT_SUBJUDUL = font("Lora", Font.PLAIN, 13);
    public static final Font FONT_NAMA = font("Lora", Font.BOLD, 15);
    public static final Font FONT_DESC = font("Source Serif 4", Font.PLAIN, 12);
    public static final Font FONT_BADGE = font("Fraunces", Font.BOLD, 13);
    public static final Font FONT_TOMBOL = font("Lora", Font.BOLD, 14);

    private static boolean fontLama(Font f) {
        return f != null && (Font.SANS_SERIF.equalsIgnoreCase(f.getName())
                || "Segoe UI".equalsIgnoreCase(f.getName()));
    }

    public static JLabel judul(String teks) {
        return label(teks, FONT_JUDUL, NAVY);
    }

    public static JLabel subjudul(String teks) {
        return label(teks, FONT_SUBJUDUL, ABU);
    }

    public static JLabel nama(String teks) {
        return label(teks, FONT_NAMA, WARNA_TEKS);
    }

    public static JLabel desc(String teks) {
        return label(teks, FONT_DESC, ABU);
    }

    public static JLabel badge(String teks) {
        JLabel l = label(teks, FONT_BADGE, Color.WHITE);
        l.setOpaque(true);
        l.setBackground(NAVY);
        return l;
    }

    public static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        if (fontLama(font)) {
            Font dasar = font.getSize() >= 20 ? FONT_JUDUL : font.isBold() ? FONT_NAMA : FONT_DESC;
            font = dasar.deriveFont(font.getStyle(), font.getSize2D());
        }
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }

    public static JPanel buatBanner(String judulAplikasi, String infoPengguna, JComponent... komponenKanan) {
        JPanel banner = new JPanel(new BorderLayout(16, 0));
        banner.setBackground(Color.WHITE);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_GARIS),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));

        PillLabel logo = new PillLabel("SK", NAVY, KUNING, 10);
        logo.setFont(FONT_BADGE.deriveFont(12f));
        logo.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        String teksJudul = (judulAplikasi == null || judulAplikasi.trim().isEmpty())
                ? "SuaraKita" : judulAplikasi.trim();
        JLabel lblJudul = label(teksJudul, FONT_JUDUL.deriveFont(14f), NAVY);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(logo);
        kiri.add(lblJudul);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        if (infoPengguna != null && !infoPengguna.trim().isEmpty()) {
            JLabel lblUser = label(infoPengguna.trim(), FONT_DESC, WARNA_TEKS);
            lblUser.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            kanan.add(lblUser);
        }
        if (komponenKanan != null) {
            for (JComponent c : komponenKanan) {
                if (c != null) {
                    kanan.add(c);
                }
            }
        }

        banner.add(kiri, BorderLayout.WEST);
        banner.add(kanan, BorderLayout.EAST);
        return banner;
    }

    public static JButton buatTombolKeluar(Runnable aksi) {
        TombolBulat btn = new TombolBulat("Keluar", Color.WHITE, new Color(241, 245, 249),
                WARNA_TEKS, WARNA_GARIS, 10);
        btn.setFont(FONT_TOMBOL.deriveFont(12f));
        btn.setPreferredSize(new Dimension(88, 32));
        if (aksi != null) {
            btn.addActionListener(e -> aksi.run());
        }
        return btn;
    }

    public static class PanelBulat extends JPanel {
        private final int radius;
        private Color bg;
        private Color borderColor;

        public PanelBulat(int radius, Color bg, Color borderColor) {
            this.radius = radius;
            this.bg = bg;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setWarna(Color bg, Color borderColor) {
            this.bg = bg;
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (bg != null) {
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class PillLabel extends JLabel {
        private Color bg;
        private final int radius;

        public PillLabel(String teks, Color bg, Color fg, int radius) {
            super(teks, SwingConstants.CENTER);
            this.bg = bg;
            this.radius = radius;
            setFont(FONT_BADGE.deriveFont(12f));
            setForeground(fg);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        }

        public void setWarnaLatar(Color bg) {
            this.bg = bg;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class TombolBulat extends JButton {
        @Override
        public void setFont(Font f) {
            super.setFont(fontLama(f) ? FONT_TOMBOL.deriveFont(f.getStyle(), f.getSize2D()) : f);
        }

        private final Color bgNormal;
        private final Color bgHover;
        private final Color borderColor;
        private final int radius;
        private boolean hover = false;

        public TombolBulat(String teks, Color bgNormal, Color bgHover, Color fg, Color borderColor, int radius) {
            super(teks);
            this.bgNormal = bgNormal;
            this.bgHover = bgHover;
            this.borderColor = borderColor;
            this.radius = radius;
            setFont(FONT_TOMBOL);
            setForeground(fg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color fill = !isEnabled() ? new Color(226, 232, 240) : (hover ? bgHover : bgNormal);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            if (borderColor != null && isEnabled()) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class FotoKandidatBox extends JComponent {
        private final String nomorTeks;
        private final String namaKetua;
        private final Image gambar;
        private final int radius;

        public FotoKandidatBox(Kandidat kandidat, int width, int height, int radius) {
            this.nomorTeks = String.format("%02d", kandidat.getNomorUrut());
            this.namaKetua = (kandidat.getNamaKetua() != null) ? kandidat.getNamaKetua() : "";
            this.radius = radius;

            String path = kandidat.getFotoPath();
            if (path != null && !path.trim().isEmpty() && new File(path.trim()).isFile()) {
                this.gambar = new ImageIcon(path.trim()).getImage();
            } else {
                this.gambar = null;
            }
            setPreferredSize(new Dimension(width, height));
            setMinimumSize(new Dimension(width, height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius);
            g2.setClip(clip);

            if (gambar != null && gambar.getWidth(null) > 0 && gambar.getHeight(null) > 0) {
                int iw = gambar.getWidth(null);
                int ih = gambar.getHeight(null);
                double scale = Math.max(w / (double) iw, h / (double) ih);
                int dw = (int) Math.ceil(iw * scale);
                int dh = (int) Math.ceil(ih * scale);
                g2.drawImage(gambar, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(226, 232, 240), 0, h, new Color(241, 245, 249)));
                g2.fillRect(0, 0, w, h);

                // Siluet/inisial halus sebagai placeholder foto kandidat
                String inisial = ambilInisial(namaKetua);
                g2.setColor(new Color(203, 213, 225));
                int d = Math.min(w, h) / 2;
                g2.fillOval((w - d) / 2, (h - d) / 2, d, d);
                g2.setColor(NAVY);
                g2.setFont(FONT_NAMA.deriveFont((float) Math.max(18, d / 3)));
                FontMetrics fmIni = g2.getFontMetrics();
                g2.drawString(inisial, (w - fmIni.stringWidth(inisial)) / 2,
                        ((h - fmIni.getHeight()) / 2) + fmIni.getAscent());
            }

            g2.setClip(null);
            g2.setColor(WARNA_GARIS);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, radius, radius));

            // Kartu kecil admin menampilkan nomor di samping foto.
            if (w < 80) {
                g2.dispose();
                return;
            }
            // Badge nomor urut di pojok kiri atas foto (seperti desain referensi)
            g2.setColor(NAVY);
            g2.fill(new RoundRectangle2D.Double(12, 12, 42, 28, 10, 10));
            g2.setColor(KUNING);
            g2.setFont(FONT_BADGE);
            FontMetrics fmNo = g2.getFontMetrics();
            g2.drawString(nomorTeks, 12 + (42 - fmNo.stringWidth(nomorTeks)) / 2,
                    12 + ((28 - fmNo.getHeight()) / 2) + fmNo.getAscent());

            g2.dispose();
        }

        private static String ambilInisial(String nama) {
            if (nama == null || nama.trim().isEmpty()) {
                return "K";
            }
            String[] kata = nama.trim().split("\\s+");
            if (kata.length == 1) {
                return kata[0].substring(0, Math.min(2, kata[0].length())).toUpperCase();
            }
            return ("" + kata[0].charAt(0) + kata[1].charAt(0)).toUpperCase();
        }
    }
}
