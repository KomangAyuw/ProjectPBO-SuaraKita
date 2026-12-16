import java.awt.*;
import java.io.File;
import javax.swing.*;

public class HasilVoteFrame extends JFrame {

    public enum Status {
        BERHASIL, WAKTU_HABIS
    }

    private static final Color LATAR = new Color(245, 247, 252);
    private static final Color HIJAU = new Color(22, 101, 52);
    private static final Color LATAR_HIJAU = new Color(220, 252, 231);
    private static final Color AMBER = new Color(180, 83, 9);
    private static final Color LATAR_AMBER = new Color(254, 243, 199);

    public HasilVoteFrame(Frame pemilik, Status status, String namaPemilihan,
                          String namaPemilih, String identitasPemilih, Runnable aksiTombol) {
        if (status == null) {
            throw new IllegalArgumentException("Status hasil vote tidak boleh null.");
        }

        String judulPemilihan = teksAtauDefault(namaPemilihan, "Pemilihan");
        String nama = teksAtauDefault(namaPemilih, "");
        String identitas = teksAtauDefault(identitasPemilih, "");

        setTitle(judulPemilihan + " - Hasil Vote");
        setSize(960, 620);
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(pemilik);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LATAR);
        root.add(buatHeader(judulPemilihan, nama, identitas), BorderLayout.NORTH);
        root.add(buatKartu(status, judulPemilihan, aksiTombol), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buatHeader(String judulPemilihan, String namaPemilih, String identitasPemilih) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));

        JLabel logo = new JLabel("SK", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Theme.NAVY);
        logo.setForeground(Theme.KUNING);
        logo.setFont(new Font("SansSerif", Font.BOLD, 11));
        logo.setPreferredSize(new Dimension(28, 28));

        JLabel judul = Theme.label(judulPemilihan, new Font("SansSerif", Font.BOLD, 12), Theme.NAVY);
        JPanel identitasAplikasi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        identitasAplikasi.setOpaque(false);
        identitasAplikasi.add(logo);
        identitasAplikasi.add(judul);

        JLabel pemilih = Theme.label(namaPemilih + (identitasPemilih.isEmpty()
                ? "" : " · " + identitasPemilih), Theme.FONT_DESC, Theme.NAVY);
        header.add(identitasAplikasi, BorderLayout.WEST);
        header.add(pemilih, BorderLayout.EAST);
        return header;
    }

    private JPanel buatKartu(Status status, String namaPemilihan, Runnable aksiTombol) {
        boolean berhasil = status == Status.BERHASIL;
        Color warnaIkon = berhasil ? HIJAU : AMBER;
        Color latarIkon = berhasil ? LATAR_HIJAU : LATAR_AMBER;

        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        kartu.setPreferredSize(new Dimension(440, 250));

        IkonStatus ikon = new IkonStatus(berhasil, warnaIkon, latarIkon);
        ikon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel judul = Theme.label(
                berhasil ? "Suara Anda tercatat" : "Waktu habis, suara belum tercatat",
                new Font("SansSerif", Font.BOLD, 16), Theme.NAVY);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        String pesan = berhasil
                ? "Terima kasih telah berpartisipasi dalam " + namaPemilihan + "."
                : "Silakan kembali ke daftar paslon dan lakukan pemilihan sebelum waktu berakhir.";
        JLabel deskripsi = Theme.label("<html><div style='text-align:center;width:320px'>"
                + escapeHtml(pesan) + "</div></html>", Theme.FONT_DESC, Theme.ABU);
        deskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
        deskripsi.setHorizontalAlignment(SwingConstants.CENTER);

        JButton tombol = new JButton(berhasil ? "Selesai" : "Kembali ke daftar paslon");
        tombol.setBackground(berhasil ? Theme.BIRU : Color.WHITE);
        tombol.setForeground(berhasil ? Color.WHITE : Theme.NAVY);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));
        tombol.setFocusPainted(false);
        tombol.setBorder(berhasil
                ? BorderFactory.createEmptyBorder(8, 12, 8, 12)
                : BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        tombol.setPreferredSize(new Dimension(320, 38));
        tombol.setMaximumSize(new Dimension(320, 38));
        tombol.setAlignmentX(Component.CENTER_ALIGNMENT);
        tombol.addActionListener(e -> {
            dispose();
            if (aksiTombol != null) {
                aksiTombol.run();
            }
        });

        kartu.add(ikon);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(deskripsi);
        kartu.add(Box.createVerticalGlue());
        kartu.add(tombol);

        JPanel pembungkus = new JPanel(new GridBagLayout());
        pembungkus.setBackground(LATAR);
        pembungkus.add(kartu);
        return pembungkus;
    }

    private static String teksAtauDefault(String teks, String nilaiDefault) {
        return teks == null || teks.trim().isEmpty() ? nilaiDefault : teks.trim();
    }

    private static String escapeHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class IkonStatus extends JComponent {
        private final boolean berhasil;
        private final Color warna;
        private final Color latar;
        private final ImageIcon ikonCentang;

        IkonStatus(boolean berhasil, Color warna, Color latar) {
            this.berhasil = berhasil;
            this.warna = warna;
            this.latar = latar;
            this.ikonCentang = berhasil ? muatIkonCentang() : null;
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setPreferredSize(new Dimension(48, 48));
            setMaximumSize(new Dimension(48, 48));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (berhasil) {
                g2.setColor(latar);
                g2.fillOval(1, 1, 46, 46);
                ikonCentang.paintIcon(this, g2,
                        (getWidth() - ikonCentang.getIconWidth()) / 2,
                        (getHeight() - ikonCentang.getIconHeight()) / 2);
            } else {
                g2.setColor(latar);
                g2.fillOval(1, 1, 46, 46);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(15, 15, 18, 18);
                g2.drawLine(24, 19, 24, 24);
                g2.drawLine(24, 24, 28, 27);
            }
            g2.dispose();
        }

        private static ImageIcon muatIkonCentang() {
            String[] lokasi = {
                "Project\\Assets\\check.png",
                "Assets\\check.png",
                "..\\Assets\\check.png"
            };
            for (String path : lokasi) {
                File file = new File(path);
                if (file.isFile()) {
                    ImageIcon sumber = new ImageIcon(file.getAbsolutePath());
                    Image gambar = sumber.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                    return new ImageIcon(gambar);
                }
            }
            throw new IllegalStateException(
                    "Gambar centang tidak ditemukan. Pastikan file Assets\\check.png tersedia.");
        }
    }

    public static void main(String[] args) {
        Status status = Status.BERHASIL;
        // kalok mau liat yang berhasil ubah jadi
        // Status status = Status.BERHASIL;
        SwingUtilities.invokeLater(() -> {
            HasilVoteFrame frame = new HasilVoteFrame(null, status,
                    "Pemilihan Ketua HMIF 2027", "Andi Pratama", "2210512034", null);
            frame.setVisible(true);
        });
    }
}
