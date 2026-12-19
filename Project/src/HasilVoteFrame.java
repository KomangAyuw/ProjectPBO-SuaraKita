import java.awt.*;
import java.io.File;
import javax.swing.*;

public class HasilVoteFrame extends JPanel {

    public enum Status {
        BERHASIL, WAKTU_HABIS, DITUTUP, KODE_TIDAK_AKTIF
    }

    private static final Color HIJAU = new Color(22, 101, 52);
    private static final Color LATAR_HIJAU = new Color(220, 252, 231);
    private static final Color AMBER = new Color(180, 83, 9);
    private static final Color LATAR_AMBER = new Color(254, 243, 199);

    public HasilVoteFrame(Component pemilik, Status status, String namaPemilihan,
                          String namaPemilih, String identitasPemilih, Runnable aksiTombol) {
        if (status == null) {
            throw new IllegalArgumentException("Status hasil vote tidak boleh null.");
        }

        String judulPemilihan = teksAtauDefault(namaPemilihan, "Pemilihan");
        String nama = teksAtauDefault(namaPemilih, "");
        String identitas = teksAtauDefault(identitasPemilih, "");
        String infoUser = nama + (identitas.isEmpty() ? "" : " \u00B7 " + identitas);

        setLayout(new BorderLayout());
        setBackground(Theme.WARNA_LATAR);
        add(Theme.buatBanner(judulPemilihan, infoUser), BorderLayout.NORTH);
        add(buatKartu(status, judulPemilihan, aksiTombol), BorderLayout.CENTER);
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
                switch (status) {
                    case BERHASIL -> "Suara Anda tercatat";
                    case WAKTU_HABIS -> "Waktu memilih habis";
                    case DITUTUP -> "Pemilihan sudah ditutup";
                    case KODE_TIDAK_AKTIF -> "Kode akses tidak aktif";
                },
                new Font("SansSerif", Font.BOLD, 16), Theme.NAVY);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        String pesan = switch (status) {
            case BERHASIL -> "Terima kasih telah berpartisipasi dalam " + namaPemilihan + ".";
            case WAKTU_HABIS -> "Suara belum tercatat. Jika pemilihan masih dibuka, silakan login kembali.";
            case DITUTUP -> "Sesi berakhir. Tidak ada suara yang dikirim dari sesi ini.";
            case KODE_TIDAK_AKTIF -> "Sesi berakhir. Silakan hubungi panitia untuk memeriksa kode akses Anda.";
        };
        JLabel deskripsi = Theme.label("<html><div style='text-align:center;width:320px'>"
                + escapeHtml(pesan) + "</div></html>", Theme.FONT_DESC, Theme.ABU);
        deskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
        deskripsi.setHorizontalAlignment(SwingConstants.CENTER);

        JButton tombol = new JButton(berhasil ? "Selesai" : "Kembali ke halaman awal");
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
        pembungkus.setBackground(Theme.WARNA_LATAR);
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
            g2.setColor(latar);
            g2.fillOval(1, 1, 46, 46);
            if (berhasil) {
                if (ikonCentang != null) {
                    ikonCentang.paintIcon(this, g2,
                            (getWidth() - ikonCentang.getIconWidth()) / 2,
                            (getHeight() - ikonCentang.getIconHeight()) / 2);
                } else {
                    g2.setColor(warna);
                    g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(15, 25, 21, 31);
                    g2.drawLine(21, 31, 33, 18);
                }
            } else {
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
            return null;
        }
    }
}
