import java.awt.*;
import javax.swing.*;

public class AnggotaHomeFrame extends JFrame {
    private final Anggota anggota;
    private final PemilihanService pemilihanService;
    private final int idPemilihan;
    private final JLabel lblPemilihan = new JLabel();
    private final JButton btnProfil = new JButton("Kenali Paslonmu");
    private final JButton btnHasil = new JButton("Lihat Hasil Pemilihan");
    private final JButton btnKeluar = new JButton("Keluar");
    private final JLabel lblStatus = new JLabel();

    public AnggotaHomeFrame(Anggota anggota, PemilihanService pemilihanService, int idPemilihan) {
        this.pemilihanService = pemilihanService;
        this.idPemilihan = idPemilihan;
        this.anggota = anggota;
        setTitle("SuaraKita - Beranda Anggota");
        setSize(960, 620);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Theme.WARNA_LATAR);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        header.add(Theme.label("SuaraKita | " + pemilihanService.cariPemilihan(idPemilihan).getNamaPemilihan(),
                Theme.FONT_NAMA, Color.WHITE), BorderLayout.WEST);
        header.add(btnKeluar, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        isi.add(Theme.judul("Selamat datang, " + anggota.getNama()));
        isi.add(Box.createVerticalStrut(8));
        isi.add(Theme.desc("NIM: " + anggota.getNim()));
        isi.add(Box.createVerticalStrut(24));
        isi.add(lblStatus);
        isi.add(Box.createVerticalStrut(8));
        isi.add(lblPemilihan);
        isi.add(Theme.desc(pemilihanService.cariPemilihan(idPemilihan).getRingkasanJadwal()));
        isi.add(Box.createVerticalStrut(20));
        isi.add(Theme.subjudul("Kenali visi, misi, dan kontribusi pasangan calon."));
        isi.add(Box.createVerticalStrut(16));
        gayaTombol(btnProfil);
        gayaTombol(btnHasil);
        isi.add(btnProfil);
        isi.add(Box.createVerticalStrut(12));
        isi.add(btnHasil);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Theme.WARNA_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(12, 32, 32, 32));
        tengah.add(isi, BorderLayout.CENTER);
        root.add(tengah, BorderLayout.CENTER);
        setContentPane(root);
        btnProfil.setEnabled(false);
        btnHasil.setEnabled(false);
        btnKeluar.setEnabled(false);
        perbaruiStatus();
    }

    private void gayaTombol(JButton tombol) {
        tombol.setFont(Theme.FONT_TOMBOL);
        tombol.setBackground(Theme.BIRU);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(300, 42));
    }

    public void perbaruiStatus() {
        lblPemilihan.setText("Status pemilihan: " + pemilihanService.getStatus(idPemilihan));
        lblStatus.setText(anggota.isSudahMemilih() ? "Hak pilih telah digunakan."
                : anggota.isBerhakMemilih() ? "Anda memiliki hak pilih." : "Anda tidak memiliki hak pilih.");
    }

    public void setAksiProfil(Runnable aksi) {
        btnProfil.setEnabled(aksi != null);
        for (java.awt.event.ActionListener l : btnProfil.getActionListeners()) btnProfil.removeActionListener(l);
        if (aksi != null) btnProfil.addActionListener(e -> aksi.run());
    }

    public void setAksiHasil(boolean hasilDirilis, Runnable aksi) {
        btnHasil.setEnabled(hasilDirilis && aksi != null);
        for (java.awt.event.ActionListener l : btnHasil.getActionListeners()) btnHasil.removeActionListener(l);
        if (hasilDirilis && aksi != null) btnHasil.addActionListener(e -> aksi.run());
    }

    public void setAksiKeluar(Runnable aksi) {
        btnKeluar.setEnabled(aksi != null);
        for (java.awt.event.ActionListener l : btnKeluar.getActionListeners()) btnKeluar.removeActionListener(l);
        if (aksi != null) btnKeluar.addActionListener(e -> aksi.run());
    }
}
