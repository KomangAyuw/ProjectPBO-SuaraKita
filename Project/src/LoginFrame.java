import java.awt.*;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import javax.swing.*;

public class LoginFrame extends JFrame {

    private AuthService authService;
    private PemilihanService pemilihanService;
    private int idPemilihan;

    private boolean modeAdmin = false;
    private Consumer<Pengguna> aksiLoginBerhasil;
    private Runnable aksiKembali;
    
    private JLabel lblJudulForm;
    private JLabel lblSubForm;
    private JLabel lblIsianId;
    private JLabel lblIsianKunci;
    private JLabel lblPesan;
    private JTextField fieldId;
    private JTextField fieldKodeAkses;
    private JPasswordField fieldKunci;
    private JPanel panelInputKunci;
    private JToggleButton btnLihat;
    private char echoAwal;
    private JButton btnLupa;
    private JButton btnGantiMode;

    public LoginFrame(AuthService authService, PemilihanService pemilihanService, int idPemilihan) {
        if (authService != null) {
            this.authService = authService;
        } else {
            System.out.println("AuthService tidak boleh null!");
            this.authService = new AuthService();
        }
        if (pemilihanService != null) {
            this.pemilihanService = pemilihanService;
        } else {
            System.out.println("PemilihanService tidak boleh null!");
            this.pemilihanService = new PemilihanService();
        }
        this.idPemilihan = idPemilihan;

        setTitle("SuaraKita - Login");
        setSize(960, 620);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.WARNA_LATAR);
        add(buatKontenLogin(), BorderLayout.CENTER);
    }

    private JPanel buatKontenLogin() {
        JPanel konten = new JPanel(new GridLayout(1, 2));
        konten.add(buatPanelKiri());
        konten.add(buatPanelKanan());
        return konten;
    }

    public void setAksiLoginBerhasil(Consumer<Pengguna> aksiLoginBerhasil) {
        this.aksiLoginBerhasil = aksiLoginBerhasil;
    }

    public void setAksiKembali(Runnable aksiKembali) {
        this.aksiKembali = aksiKembali;
    }

    // Pannel kiri
    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), Theme.BIRU));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        kiri.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JLabel lblLogo = new JLabel("SK", SwingConstants.CENTER);
        lblLogo.setOpaque(true);
        lblLogo.setBackground(Color.WHITE);
        lblLogo.setForeground(Theme.NAVY);
        lblLogo.setFont(Theme.FONT_BADGE);
        lblLogo.setPreferredSize(new Dimension(34, 34));

        JLabel lblNamaApp = Theme.label("SuaraKita", Theme.FONT_NAMA, Color.WHITE);

        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelLogo.setOpaque(false);
        panelLogo.add(lblLogo);
        panelLogo.add(lblNamaApp);

        JLabel lblJudul = Theme.label("<html>Pemilihan Ketua<br>HMIF 2027</html>",
                new Font("SansSerif", Font.BOLD, 30), Color.WHITE);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = Theme.label("<html><div style='width:300px'>Selamat datang di portal e-voting resmi "
                + "Himpunan Mahasiswa Informatika. Suara Anda menentukan arah kepengurusan "
                + "periode mendatang.</div></html>", Theme.FONT_SUBJUDUL, new Color(200, 214, 255));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);
        tengah.add(Box.createVerticalGlue());
        tengah.add(lblJudul);
        tengah.add(Box.createVerticalStrut(12));
        tengah.add(lblDesc);
        tengah.add(Box.createVerticalStrut(110));

        JLabel lblFooter = Theme.label("Panitia Pemilihan Umum HMIF 2027", Theme.FONT_DESC, new Color(200, 214, 255));

        kiri.add(panelLogo, BorderLayout.NORTH);
        kiri.add(tengah, BorderLayout.CENTER);
        kiri.add(lblFooter, BorderLayout.SOUTH);
        return kiri;
    }
    // Pannel kanan
    private JPanel buatPanelKanan() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Theme.WARNA_LATAR);
        GridBagConstraints batas = new GridBagConstraints();
        batas.fill = GridBagConstraints.HORIZONTAL;
        batas.weightx = 1;
        batas.insets = new Insets(16, 16, 16, 16);
        kanan.add(buatKartuLogin(), batas);
        return kanan;
    }

    private JPanel buatKartuLogin() {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)));
        kartu.setMinimumSize(new Dimension(0, 0));
        kartu.setPreferredSize(new Dimension(380, 440));
        kartu.setMaximumSize(new Dimension(380, 440));

        JButton btnKembali = tombolTautan("< Kembali", 12);
        btnKembali.addActionListener(e -> {
            if (aksiKembali != null) {
                aksiKembali.run();
            } else {
                dispose();
            }
        });

        lblJudulForm = Theme.label("Masuk untuk memilih", new Font("SansSerif", Font.BOLD, 20), Theme.NAVY);
        lblSubForm = Theme.subjudul("Masukkan NRA dan kode akses dari admin.");

        lblIsianId = Theme.label("NRA", Theme.FONT_DESC, Theme.WARNA_TEKS);
        fieldId = new JTextField();
        aturGayaIsian(fieldId);

        lblIsianKunci = Theme.label("Kode Akses", Theme.FONT_DESC, Theme.WARNA_TEKS);
        fieldKunci = new JPasswordField();
        fieldKunci.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));
        echoAwal = fieldKunci.getEchoChar();
        fieldKodeAkses = new JTextField();
        fieldKodeAkses.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));
        fieldKodeAkses.setFont(Theme.FONT_SUBJUDUL);
        fieldKunci.setFont(Theme.FONT_SUBJUDUL);

        btnLihat = new JToggleButton("Lihat");
        btnLihat.setFont(Theme.FONT_DESC);
        btnLihat.setForeground(Theme.ABU);
        btnLihat.setBorderPainted(false);
        btnLihat.setContentAreaFilled(false);
        btnLihat.setFocusPainted(false);
        btnLihat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLihat.addActionListener(e -> {
            boolean tampil = btnLihat.isSelected();
            fieldKunci.setEchoChar(tampil ? (char) 0 : echoAwal);
            btnLihat.setText(tampil ? "Sembunyi" : "Lihat");
        });

        JPanel panelKunci = new JPanel(new BorderLayout());
        panelKunci.setBackground(Color.WHITE);
        panelKunci.setBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1));
        panelInputKunci = new JPanel(new CardLayout());
        panelInputKunci.add(fieldKodeAkses, "Kode Akses");
        panelInputKunci.add(fieldKunci, "Password");
        panelKunci.add(panelInputKunci, BorderLayout.CENTER);
        btnLihat.setVisible(false);
        panelKunci.add(btnLihat, BorderLayout.EAST);
        panelKunci.setPreferredSize(new Dimension(100, 38));
        panelKunci.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        lblPesan = Theme.label(" ", Theme.FONT_DESC, new Color(185, 28, 28));

        JButton btnMasuk = new JButton("Masuk");
        btnMasuk.setBackground(Theme.BIRU);
        btnMasuk.setForeground(Color.WHITE);
        btnMasuk.setFont(Theme.FONT_TOMBOL);
        btnMasuk.setOpaque(true);
        btnMasuk.setBorderPainted(false);
        btnMasuk.setFocusPainted(false);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnMasuk.setPreferredSize(new Dimension(100, 40));

        btnLupa = tombolTautan("Lupa NRA? Cek disini!", 12);
        btnGantiMode = tombolTautan("Masuk sebagai admin (username & password)", 12);
        btnGantiMode.setForeground(Theme.ABU);

        JSeparator garis = new JSeparator();
        garis.setForeground(Theme.WARNA_GARIS);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JComponent[] semua = {btnKembali, lblJudulForm, lblSubForm, lblIsianId, fieldId,
                lblIsianKunci, panelKunci, lblPesan, btnMasuk, garis};
        for (JComponent c : semua) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        kartu.add(btnKembali);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(lblJudulForm);
        kartu.add(Box.createVerticalStrut(2));
        kartu.add(lblSubForm);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(lblIsianId);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(fieldId);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(lblIsianKunci);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(panelKunci);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(lblPesan);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(btnMasuk);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(garis);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(ditengah(btnLupa));
        kartu.add(ditengah(btnGantiMode));
        kartu.add(Box.createVerticalGlue());

        // event
        btnMasuk.addActionListener(e -> prosesLogin());
        fieldId.addActionListener(e -> {
            if (modeAdmin) fieldKunci.requestFocusInWindow();
            else fieldKodeAkses.requestFocusInWindow();
        });   // Enter pindah ke kolom berikut
        fieldKodeAkses.addActionListener(e -> prosesLogin());
        fieldKunci.addActionListener(e -> prosesLogin());                    // Enter di kolom terakhir = Masuk
        btnGantiMode.addActionListener(e -> aturMode(!modeAdmin));
        btnLupa.addActionListener(e -> {
            try {
                Desktop.getDesktop().browse(
                    new java.net.URI(
                        "https://docs.google.com/spreadsheets/d/16vBHtpQRs9e7Hvt4MN-ztosDPLutGzlC/edit"
                    )
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Gagal membuka spreadsheet.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        return kartu;
    }
    // logika login
    private void prosesLogin() {
        String id = fieldId.getText().trim();
        String kunci = modeAdmin ? new String(fieldKunci.getPassword())
                                 : fieldKodeAkses.getText().trim();

        if (id.isEmpty() || kunci.trim().isEmpty()) {
            lblPesan.setText(modeAdmin ? "Username dan password wajib diisi."
                                         : "NRA dan Kode wajib diisi.");
            return;
        }

        if (modeAdmin) {
            Admin admin = authService.loginAdmin(id, kunci);
            if (admin == null) {
                lblPesan.setText("Username atau password salah.");
                return;
            }
            loginBerhasil(admin);
        } else {
            Anggota anggota = authService.loginAnggota(id, kunci);
            if (anggota == null) {
                lblPesan.setText("NRA tidak cocok, atau akun tidak berhak memilih.");
                return;
            }
            loginBerhasil(anggota);
        }
    }

    private void loginBerhasil(Pengguna pengguna) {
        kosongkanIsian();
        lblPesan.setText(" ");
        if (aksiLoginBerhasil != null) {
            aksiLoginBerhasil.accept(pengguna);
        } else {
            System.out.println("Login berhasil: " + pengguna.getNama());
        }
    }

    private void aturMode(boolean admin) {
        this.modeAdmin = admin;
        if (admin) {
            lblJudulForm.setText("Masuk sebagai admin");
            lblSubForm.setText("Masukkan username dan password admin.");
            lblIsianId.setText("Username");
            lblIsianKunci.setText("Password");
            btnGantiMode.setText("Masuk sebagai anggota (NRA & Kode)");
        } else {
            lblJudulForm.setText("Masuk untuk memilih");
            lblSubForm.setText("Masukkan NRA yang terdaftar dan Kode memilih dari Admin.");
            lblIsianId.setText("NRA");
            lblIsianKunci.setText("Kode");
            btnGantiMode.setText("Masuk sebagai admin (username & password)");
        }
        ((CardLayout) panelInputKunci.getLayout()).show(panelInputKunci,
                admin ? "Password" : "Kode Akses");
        btnLihat.setVisible(admin);
        btnLihat.setSelected(false);
        btnLihat.setText("Lihat");
        fieldKunci.setEchoChar(echoAwal);
        btnLupa.setVisible(!admin);
        kosongkanIsian();
        lblPesan.setText(" ");
        fieldId.requestFocusInWindow();
    }

    private void kosongkanIsian() {
        fieldId.setText("");
        fieldKunci.setText("");
        fieldKodeAkses.setText("");
    }
    // tampilan tambahan
    private void aturGayaIsian(JTextField field) {
        field.setFont(Theme.FONT_SUBJUDUL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        field.setPreferredSize(new Dimension(100, 38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private JButton tombolTautan(String teks, int ukuran) {
        JButton b = new JButton(teks);
        b.setFont(new Font("SansSerif", Font.BOLD, ukuran));
        b.setForeground(Theme.BIRU);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(2, 0, 2, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel ditengah(JComponent isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setBackground(Color.WHITE);
        p.add(isi);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    //buat ngetes hasil tampilannya tanpa perlu hubungin ke main dulu 
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        auth.tambahPengguna(new Admin(1, "admin", "Panitia HMIF", "admin123"));
        auth.tambahPengguna(new Anggota(2, "NRA-001", "Andi Pratama", true, false));
        auth.tambahPengguna(new Anggota(3, "NRA-002", "Sinta Dewi", true, true));
        auth.tambahPengguna(new Anggota(4, "NRA-003", "Budi Santoso", false, false));

        PemilihanService pemilihanService = new PemilihanService();
        LocalDateTime mulai = LocalDateTime.now().minusHours(1);
        Pemilihan pemilihan = new Pemilihan("Pemilihan Ketua HMIF 2027", "2026/2027",
                mulai, mulai.plusHours(8), 300);
        pemilihan.setIdPemilihan(1);
        pemilihanService.tambahPemilihan(pemilihan);

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(auth, pemilihanService, 1);
            frame.setAksiLoginBerhasil(p -> JOptionPane.showMessageDialog(frame,
                    "Login berhasil: " + p.getNama() + " (" + p.getRole() + ")"));
            frame.setVisible(true);
        });
    }
}