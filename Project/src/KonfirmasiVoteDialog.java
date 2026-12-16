import java.awt.*;
import java.io.File;
import javax.swing.*;

public class KonfirmasiVoteDialog extends JDialog {

    private static final Color LATAR_KARTU = new Color(247, 249, 252);
    private static final Color LATAR_PERINGATAN = new Color(254, 243, 199);
    private static final Color GARIS_PERINGATAN = new Color(252, 211, 77);
    private static final Color TEKS_PERINGATAN = new Color(146, 64, 14);

    private Kandidat kandidat;
    private boolean dikonfirmasi = false;

    public KonfirmasiVoteDialog(Frame pemilik, Kandidat kandidat) {
        super(pemilik, "Konfirmasi Pilihan", true);
        if (kandidat != null) {
            this.kandidat = kandidat;
        } else {
            System.out.println("Data kandidat tidak boleh null!");
            this.kandidat = new Kandidat(1, "-", "", "", "");
        }

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel lblJudul = Theme.label("Konfirmasi pilihan Anda",
                new Font("SansSerif", Font.BOLD, 17), Theme.NAVY);
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblSub = Theme.desc("Pastikan pasangan calon yang Anda pilih sudah sesuai.");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        isi.add(Box.createRigidArea(new Dimension(344, 0)));   // lebar isi dialog
        isi.add(lblJudul);
        isi.add(Box.createVerticalStrut(4));
        isi.add(lblSub);
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatKartuPilihan());
        isi.add(Box.createVerticalStrut(12));
        isi.add(buatPeringatan());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatTombol());

        setContentPane(isi);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(pemilik);
    }

    public boolean isDikonfirmasi() {
        return dikonfirmasi;
    }

    public static boolean tampilkan(Frame pemilik, Kandidat kandidat) {
        if (kandidat == null) {
            System.out.println("Data kandidat tidak boleh null!");
            return false;
        }
        KonfirmasiVoteDialog dialog = new KonfirmasiVoteDialog(pemilik, kandidat);
        dialog.setVisible(true);
        return dialog.isDikonfirmasi();
    }

    private JPanel buatKartuPilihan() {
        JPanel kartu = new JPanel(new BorderLayout(12, 0));
        kartu.setBackground(LATAR_KARTU);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel badge = Theme.badge(String.format(" Paslon %02d ", kandidat.getNomorUrut()));
        badge.setForeground(Theme.KUNING);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nama = Theme.nama("<html><div style='width:220px'>"
                + kandidat.getNamaKetua().replace("&", "&amp;") + "</div></html>");
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(Box.createVerticalGlue());
        info.add(badge);
        info.add(Box.createVerticalStrut(6));
        info.add(nama);
        info.add(Box.createVerticalGlue());

        kartu.add(buatFoto(), BorderLayout.WEST);
        kartu.add(info, BorderLayout.CENTER);
        kartu.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, kartu.getPreferredSize().height));
        return kartu;
    }

    // Foto paslon
    private JLabel buatFoto() {
        JLabel foto = new JLabel("", SwingConstants.CENTER);
        foto.setOpaque(true);
        foto.setBackground(Theme.AREA_FOTO);
        foto.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        foto.setPreferredSize(new Dimension(72, 72));

        String path = kandidat.getFotoPath();
        if (path != null && !path.isEmpty() && new File(path).isFile()) {
            Image gambar = new ImageIcon(path).getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            foto.setIcon(new ImageIcon(gambar));
        }
        return foto;
    }

    private JPanel buatPeringatan() {
        JPanel peringatan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        peringatan.setBackground(LATAR_PERINGATAN);
        peringatan.setBorder(BorderFactory.createLineBorder(GARIS_PERINGATAN, 1));
        peringatan.add(new IkonPeringatan());
        peringatan.add(Theme.label("Pilihan tidak dapat diubah", Theme.FONT_DESC, TEKS_PERINGATAN));
        peringatan.setAlignmentX(Component.CENTER_ALIGNMENT);
        peringatan.setMaximumSize(new Dimension(Integer.MAX_VALUE, peringatan.getPreferredSize().height));
        return peringatan;
    }

    private JPanel buatTombol() {
        JButton btnBatal = new JButton("Batal");
        btnBatal.setBackground(Color.WHITE);
        btnBatal.setForeground(Theme.NAVY);
        btnBatal.setFont(Theme.FONT_TOMBOL);
        btnBatal.setFocusPainted(false);
        btnBatal.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        btnBatal.setPreferredSize(new Dimension(90, 40));

        JButton btnKirim = new JButton("Ya, kirim suara");
        btnKirim.setBackground(Theme.BIRU);
        btnKirim.setForeground(Color.WHITE);
        btnKirim.setFont(Theme.FONT_TOMBOL);
        btnKirim.setOpaque(true);
        btnKirim.setBorderPainted(false);
        btnKirim.setFocusPainted(false);
        btnKirim.setPreferredSize(new Dimension(100, 40));

        btnBatal.addActionListener(e -> {
            dikonfirmasi = false;
            dispose();
        });
        btnKirim.addActionListener(e -> {
            dikonfirmasi = true;
            dispose();
        });

        JPanel tombol = new JPanel(new BorderLayout(10, 0));
        tombol.setBackground(Color.WHITE);
        tombol.add(btnBatal, BorderLayout.WEST);
        tombol.add(btnKirim, BorderLayout.CENTER);
        tombol.setAlignmentX(Component.CENTER_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return tombol;
    }

    // Ikon tanda seru
    private static class IkonPeringatan extends JComponent {
        IkonPeringatan() {
            setPreferredSize(new Dimension(18, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TEKS_PERINGATAN);
            g2.drawOval(1, 1, 15, 15);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("!", (18 - fm.stringWidth("!")) / 2, 14);
            g2.dispose();
        }
    }

    //buat ngetes hasil tampilannya tanpa perlu hubungin ke main
    public static void main(String[] args) {
        Kandidat contoh = new Kandidat(1, "Rizky Pratama",
                "Visi contoh", "Misi contoh", "Rekap contoh");
        SwingUtilities.invokeLater(() -> {
            boolean setuju = tampilkan(null, contoh);
            System.out.println("Pemilih mengirim suara: " + setuju);
            System.exit(0);
        });
    }
}