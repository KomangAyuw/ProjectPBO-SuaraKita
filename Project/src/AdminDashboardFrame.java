import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JPanel {
    private final Admin admin;
    private final AuthService auth;
    private final PemilihanService jadwal;
    private final VotingService voting;
    private final int id;
    private final Runnable keluar;
    private final JPanel isi = new JPanel(new BorderLayout(0, 20));
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private String halaman = "Dashboard";

    public AdminDashboardFrame(Admin admin,
            AuthService auth,
            PemilihanService jadwal,
            VotingService voting,
            int id,
            Runnable keluar) {
        this.admin = admin;
        this.auth = auth;
        this.jadwal = jadwal;
        this.voting = voting;
        this.id = id;
        this.keluar = keluar;
        setLayout(new BorderLayout());
        setBackground(Theme.WARNA_LATAR);
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.add(Theme.label("SK  SuaraKita", Theme.FONT_JUDUL, Theme.KUNING));
        sidebar.add(Box.createVerticalStrut(24));
        for (String nama : new String[]{"Dashboard", "Data Anggota", "Data Kandidat", "Pengaturan Pemilihan", "Hasil Pemilihan"}) {
            JButton b = tombol(nama, Theme.BIRU, Color.WHITE, () -> tampil(nama));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(b);
            sidebar.add(Box.createVerticalStrut(10));
        }
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(tombol("Keluar", Theme.KUNING, Theme.NAVY, () -> {
            auth.logout();
            if (keluar != null) keluar.run();
        }));
        JPanel header = Theme.buatBanner("Panel Administrasi", admin.getNama());
        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        tampil("Dashboard");
    }

    private Pemilihan pemilihan() {
        return jadwal.cariPemilihan(id);
    }

    private JButton tombol(String teks, Color bg, Color fg, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setFont(Theme.FONT_TOMBOL);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private JButton tombol(String teks, Runnable aksi) {
        return tombol(teks, Theme.BIRU, Color.WHITE, aksi);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private JPanel kolom() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.WARNA_LATAR);
        return p;
    }

    private JPanel kartu(String judul, String nilai) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        p.add(Theme.desc(judul));
        p.add(Theme.judul(nilai));
        return p;
    }

    private void tampil(String nama) {
        halaman = nama;
        isi.removeAll();
        isi.setBackground(Theme.WARNA_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        isi.add(Theme.judul(nama), BorderLayout.NORTH);
        JPanel p;
        if (pemilihan() == null) {
            p = kolom();
            p.add(Theme.desc("Pemilihan tidak ditemukan."));
        } else switch (nama) {
        case "Data Anggota":
            p = anggota();
            break;

        case "Data Kandidat":
            p = kandidat();
            break;

        case "Pengaturan Pemilihan":
            p = pengaturan();
            break;

        case "Hasil Pemilihan":
            p = hasil();
            break;

        default:
            p = dashboard();

        }
        if (nama.equals("Data Anggota") || nama.equals("Data Kandidat")) {
            isi.add(p, BorderLayout.CENTER);
        } else {
            JScrollPane scroll = new JScrollPane(p);
            scroll.setBorder(null);
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            isi.add(scroll, BorderLayout.CENTER);
        }
        isi.revalidate();
        isi.repaint();
    }

    private java.util.List<Anggota> daftarAnggota() {
        java.util.List<Anggota> a = new java.util.ArrayList<>();
        for (Pengguna p : auth.getDaftarPengguna()) if (p instanceof Anggota) a.add((Anggota)p);
        return a;
    }

    private JPanel dashboard() {
        JPanel p = kolom();
        p.add(Box.createVerticalStrut(12));
        int total = 0;
        int sudah = 0;
        int belum = 0;
        for (Anggota a : daftarAnggota()) {
            total++;
            if (a.isSudahMemilih()) sudah++; else if (a.dapatMemilih() && !auth.cekBlacklistPimdang1(a)) belum++;
        }
        JPanel statistik = new JPanel(new GridLayout(1, 4, 12, 12));
        statistik.setOpaque(false);
        statistik.add(kartu("Total anggota", "" + total));
        statistik.add(kartu("Total kandidat", "" + voting.getKandidatPemilihan(id).size()));
        statistik.add(kartu("Sudah memilih", "" + sudah));
        statistik.add(kartu("Belum memilih (berhak)", "" + belum));
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);
        statistik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        statistik.setPreferredSize(new Dimension(600, 108));
        p.add(statistik);
        p.add(Box.createVerticalStrut(18));

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        bawah.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        JPanel kartuInfo = new JPanel(new BorderLayout(0, 14));
        kartuInfo.setBackground(Color.WHITE);
        kartuInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JPanel daftarInfo = new JPanel(new GridLayout(0, 1, 0, 6));
        daftarInfo.setOpaque(false);
        daftarInfo.add(Theme.nama(pemilihan().getNamaPemilihan()));
        daftarInfo.add(Theme.desc("Status: " + jadwal.getStatus(id)));
        daftarInfo.add(Theme.desc(pemilihan().getRingkasanJadwal()));
        daftarInfo.add(Theme.desc("Hasil: " + (pemilihan().isHasilDirilis() ? "Dirilis" : "Belum dirilis")));

        JPanel daftarTombol = new JPanel(new GridLayout(2, 1, 0, 8));
        daftarTombol.setOpaque(false);
        daftarTombol.add(tombol("Generate Kode Akses (NRA)", Theme.KUNING, Theme.NAVY, this::dialogGenerateKodeByNra));
        daftarTombol.add(tombol("Segarkan", () -> tampil(halaman)));

        kartuInfo.add(daftarInfo, BorderLayout.NORTH);
        kartuInfo.add(daftarTombol, BorderLayout.SOUTH);

        HasilGrafikPanel grafikDashboard = new HasilGrafikPanel(voting, id);
        grafikDashboard.setJudulGrafik("Grafik Perolehan Suara Sementara");
        grafikDashboard.setPreferredSize(new Dimension(420, 310));

        gbc.gridx = 0;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(0, 0, 0, 14);
        bawah.add(kartuInfo, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        gbc.insets = new Insets(0, 0, 0, 0);
        bawah.add(grafikDashboard, gbc);

        bawah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        p.add(bawah);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private DefaultTableModel model(String... judul) {
        return new DefaultTableModel(judul, 0){

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel tabel(JTable t, JButton... tombol) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        t.setRowHeight(36);
        t.setIntercellSpacing(new Dimension(10, 4));
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setFont(Theme.FONT_DESC.deriveFont(Font.BOLD));
        t.setFont(Theme.FONT_SUBJUDUL);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setOpaque(false);
        for (JButton b : tombol) bar.add(b);
        p.add(bar, BorderLayout.SOUTH);
        return p;
    }

    private boolean belumMulai() {
        return jadwal.getStatus(id) == Pemilihan.Status.BELUM_DIMULAI && !pemilihan().isHasilDirilis() && voting.hitungTotalSuara(id) == 0;
    }

    private boolean bisaKelolaKandidat() {
        return pemilihan() != null
                && !pemilihan().isHasilDirilis()
                && voting.hitungTotalSuara(id) == 0;
    }

    private boolean bisaKelolaAnggota() {
        return pemilihan() != null
                && !pemilihan().isHasilDirilis();
    }

    private boolean konfirmasi(String teks) {
        return JOptionPane.showConfirmDialog(this, teks, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private JPanel anggota() {
        java.util.List<Anggota> list = daftarAnggota();
        DefaultTableModel m = model("ID", "NRA", "Nama", "Hak pilih", "Sudah memilih", "Status Kode", "Kode Akses");
        for (Anggota a : list) {
            KodeAkses ka = a.getKodeAkses();
            String statusKode = (ka != null) ? ka.getStatus().name() : "BELUM_DIBUAT";
            String kodeTampil = a.isKodeAktif() ? ka.getKode() : "-";
            m.addRow(new Object[]{a.getIdPengguna(),
                    a.getNra(),
                    a.getNama(),
                    !auth.cekBlacklistPimdang1(a) ? "Ya" : "Tidak",
                    a.isSudahMemilih() ? "Ya" : "Tidak",
                    statusKode,
                    kodeTampil});
        }
        JTable t = new JTable(m);
        return tabel(t, tombol("Generate Kode", Theme.KUNING, Theme.NAVY, () -> {
            if (t.getSelectedRow() < 0) {
                dialogGenerateKodeByNra();
                return;
            }
            Anggota a = list.get(t.getSelectedRow());
            generateDanTampilkanKode(a.getNra());
        }), tombol("Tambah", () -> formAnggota(null)), tombol("Ubah", () -> {
            if (t.getSelectedRow() < 0) {
                pesan("Pilih anggota.");
                return;
            }
            formAnggota(list.get(t.getSelectedRow()));
        }), tombol("Hapus", () -> {
            if (t.getSelectedRow() < 0) {
                pesan("Pilih anggota.");
                return;
            }
            Anggota a = list.get(t.getSelectedRow());
            if (!bisaKelolaAnggota() || a.isSudahMemilih()) {
                pesan("Anggota yang sudah memilih atau setelah pemilihan ditutup tidak dapat dihapus.");
                return;
            }
            if (konfirmasi("Hapus anggota ini?")) {
                auth.getDaftarPengguna().remove(a);
                tampil(halaman);
            }
        }), tombol("Ubah hak pilih", () -> {
            if (t.getSelectedRow() < 0) {
                pesan("Pilih anggota.");
                return;
            }
            Anggota a = list.get(t.getSelectedRow());
            if (pemilihan().isHasilDirilis() || jadwal.getStatus(id) == Pemilihan.Status.DITUTUP || a.isSudahMemilih()) {
                pesan("Hak pilih tidak dapat diubah.");
                return;
            }
            if (konfirmasi("Ubah status hak pilih?")) {
                a.setBerhakMemilih(!a.isBerhakMemilih());
                if (!a.isBerhakMemilih()) {
                    a.hanguskanKode();
                }
                tampil(halaman);
            }
        }));
    }

    private void dialogGenerateKodeByNra() {
        String nra = JOptionPane.showInputDialog(this,
                "Masukkan NRA anggota yang melapor untuk mencoblos:",
                "Generate Kode Akses", JOptionPane.QUESTION_MESSAGE);
        if (nra != null && !nra.trim().isEmpty()) {
            generateDanTampilkanKode(nra.trim());
        }
    }

    private void generateDanTampilkanKode(String nra) {
        KodeAkses ka = auth.generateKodeAkses(admin, nra);
        if (ka == null) {
            pesan(auth.getPesanTerakhir());
            return;
        }
        Anggota anggota = auth.cariAnggotaByNra(nra);
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Theme.desc("Berikan kode akses berikut kepada anggota untuk login:"));
        info.add(Box.createVerticalStrut(8));
        info.add(Theme.nama(anggota.getNama() + " (NRA: " + anggota.getNra() + ")"));
        info.add(Box.createVerticalStrut(10));
        JLabel lblKode = Theme.label("KODE AKSES: " + ka.getKode(),
                new Font("Monospaced", Font.BOLD, 22), Theme.NAVY);
        info.add(lblKode);
        info.add(Box.createVerticalStrut(6));
        info.add(Theme.desc("Berlaku selama " + KodeAkses.MASA_BERLAKU_MENIT_DEFAULT + " menit."));
        JOptionPane.showMessageDialog(this, info, "Kode Akses Berhasil Dibuat",
                JOptionPane.INFORMATION_MESSAGE);
        tampil(halaman);
    }

    private void formAnggota(Anggota a) {
        if (!bisaKelolaAnggota()) {
            pesan("Data anggota tidak dapat diubah setelah pemilihan ditutup atau hasil dirilis.");
            return;
        }
        if (a != null && a.isSudahMemilih()) {
            pesan("Data anggota yang sudah memilih tidak dapat diubah.");
            return;
        }
        JTextField nra = new JTextField(a == null ? "" : a.getNra());
        JTextField nama = new JTextField(a == null ? "" : a.getNama());
        JCheckBox hak = new JCheckBox("Berhak memilih", a == null || a.isBerhakMemilih());
        if (JOptionPane.showConfirmDialog(this,
                new Object[]{"NRA",
                nra,
                "Nama",
                nama,
                hak},
                "Data anggota",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String r = nra.getText().trim();
        String s = nama.getText().trim();
        if (r.isEmpty() || s.isEmpty()) {
            pesan("NRA dan nama wajib diisi.");
            return;
        }
        for (Anggota x : daftarAnggota()) if (x != a && r.equalsIgnoreCase(x.getNra())) {
            pesan("NRA sudah digunakan.");
            return;
        }
        if (a == null) {
            int next = 1;
            for (Pengguna x : auth.getDaftarPengguna()) next = Math.max(next, x.getIdPengguna() + 1);
            auth.tambahPengguna(new Anggota(next, r, s, hak.isSelected(), false));
        } else {
            a.setNra(r);
            a.setNama(s);
            a.setBerhakMemilih(hak.isSelected());
        }
        tampil(halaman);
    }

    private JPanel kandidat() {
        java.util.List<Kandidat> list = voting.getKandidatPemilihan(id);
        DefaultTableModel m = model("ID", "Nomor urut", "Nama calon ketua", "Visi");
        for (Kandidat k : list) m.addRow(new Object[]{k.getIdKandidat(), k.getNomorUrut(), k.getNamaKetua(), k.getVisi()});
        JTable t = new JTable(m);
        return tabel(t, tombol("Tambah", () -> formKandidat(null)), tombol("Ubah", () -> {
            if (t.getSelectedRow() < 0) {
                pesan("Pilih kandidat.");
                return;
            }
            formKandidat(list.get(t.getSelectedRow()));
        }), tombol("Hapus", () -> {
            if (t.getSelectedRow() < 0) {
                pesan("Pilih kandidat.");
                return;
            }
            if (!bisaKelolaKandidat()) {
                pesan("Kandidat tidak dapat dihapus setelah ada suara masuk atau hasil dirilis.");
                return;
            }
            if (konfirmasi("Hapus kandidat?")) {
                voting.getDaftarKandidat().remove(list.get(t.getSelectedRow()));
                tampil(halaman);
            }
        }));
    }

    private void formKandidat(Kandidat k) {
        if (!bisaKelolaKandidat()) {
            pesan("Kandidat tidak dapat dikelola setelah ada suara masuk atau hasil dirilis.");
            return;
        }
        JTextField urut = new JTextField(k == null ? "" : String.valueOf(k.getNomorUrut()));
        JTextField nama = new JTextField(k == null ? "" : k.getNamaKetua());
        JTextField visi = new JTextField(k == null ? "" : k.getVisi());
        JTextField misi = new JTextField(k == null ? "" : k.getMisi());
        JTextField rekap = new JTextField(k == null ? "" : k.getRekapKerjaNyata());
        JTextField foto = new JTextField(k == null ? "" : k.getFotoPath());
        JButton pilih = tombol("Pilih foto", () -> {
            JFileChooser f = new JFileChooser();
            if (f.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) foto.setText(f.getSelectedFile().getAbsolutePath());
        });
        if (JOptionPane.showConfirmDialog(this,
                new Object[]{"Nomor urut",
                urut,
                "Nama calon ketua",
                nama,
                "Visi",
                visi,
                "Misi",
                misi,
                "Rekap kerja nyata",
                rekap,
                "Lokasi foto",
                foto,
                pilih},
                "Data kandidat",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        int n;
        try {
            n = Integer.parseInt(urut.getText().trim());
        } catch (NumberFormatException e) {
            pesan("Nomor urut harus angka.");
            return;
        }
        if (n <= 0 || nama.getText().trim().isEmpty()) {
            pesan("Nomor urut dan nama wajib valid.");
            return;
        }
        for (Kandidat x : voting.getKandidatPemilihan(id)) if (x != k && x.getNomorUrut() == n) {
            pesan("Nomor urut sudah digunakan.");
            return;
        }
        if (k == null) {
            k = new Kandidat(n, nama.getText(), visi.getText(), misi.getText(), rekap.getText());
            int next = 1;
            for (Kandidat x : voting.getDaftarKandidat()) next = Math.max(next, x.getIdKandidat() + 1);
            k.setIdKandidat(next);
            k.setIdPemilihan(id);
            k.setFotoPath(foto.getText());
            if (!voting.tambahKandidat(k)) {
                pesan(voting.getPesanTerakhir().isEmpty() ? "Gagal menambah kandidat." : voting.getPesanTerakhir());
                return;
            }
        } else {
            k.setNomorUrut(n);
            k.setNamaKetua(nama.getText());
            k.setVisi(visi.getText());
            k.setMisi(misi.getText());
            k.setRekapKerjaNyata(rekap.getText());
            k.setFotoPath(foto.getText());
        }
        tampil(halaman);
    }

    private JPanel pengaturan() {
        Pemilihan p = pemilihan();
        JPanel panel = kolom();
        panel.add(Box.createVerticalStrut(16));
        JTextField mulai = new JTextField(p.getWaktuMulai().format(format));
        JTextField selesai = new JTextField(p.getWaktuSelesai().format(format));
        JTextField durasi = new JTextField("" + p.getDurasiMemilih());
        JTextField maks = new JTextField("" + p.getMaksPercobaan());
        JPanel form = new JPanel(new GridLayout(4, 2, 24, 14));
        form.setOpaque(false);
        for (JTextField field : new JTextField[]{mulai, selesai, durasi, maks}) {
            field.setFont(Theme.FONT_SUBJUDUL);
            field.setPreferredSize(new Dimension(240, 36));
            field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.WARNA_GARIS), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        }
        form.add(Theme.desc("Mulai (dd-MM-yyyy HH:mm)"));
        form.add(mulai);
        form.add(Theme.desc("Selesai (dd-MM-yyyy HH:mm)"));
        form.add(selesai);
        form.add(Theme.desc("Durasi memilih (detik)"));
        form.add(durasi);
        form.add(Theme.desc("Maksimal percobaan"));
        form.add(maks);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 186));
        form.setPreferredSize(new Dimension(600, 186));
        JPanel kartuForm = new JPanel();
        kartuForm.setLayout(new BoxLayout(kartuForm, BoxLayout.Y_AXIS));
        kartuForm.setBackground(Color.WHITE);
        kartuForm.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        kartuForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartuForm.add(form);
        kartuForm.add(Box.createVerticalStrut(20));
        kartuForm.add(tombol("Simpan pengaturan", () -> {
            if (p.isHasilDirilis()) {
                pesan("Hasil telah dirilis.");
                return;
            }
            try {
                LocalDateTime m = LocalDateTime.parse(mulai.getText().trim(), format);
                LocalDateTime s = LocalDateTime.parse(selesai.getText().trim(), format);
                int d = Integer.parseInt(durasi.getText());
                int a = Integer.parseInt(maks.getText());
                if (!s.isAfter(m) || d <= 0 || a <= 0) {
                    pesan("Jadwal, durasi atau percobaan tidak valid.");
                    return;
                }
                if (!belumMulai() && m.isAfter(LocalDateTime.now())) {
                    pesan("Pemilihan yang telah dimulai tidak boleh dikembalikan ke masa persiapan.");
                    return;
                }
                jadwal.aturJadwal(id, m, s);
                p.setDurasiMemilih(d);
                p.setMaksPercobaan(a);
                tampil(halaman);
            } catch (RuntimeException e) {
                pesan("Format pengaturan tidak valid.");
            }
        }));
        kartuForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, kartuForm.getPreferredSize().height));
        panel.add(kartuForm);
        panel.add(Box.createVerticalStrut(24));
        panel.add(Theme.nama("Status: " + jadwal.getStatus(id)));
        panel.add(Box.createVerticalStrut(12));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setOpaque(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.add(tombol("Buka", () -> {
            if (!p.isHasilDirilis() && konfirmasi("Buka pemilihan?")) {
                jadwal.bukaPemilihan(id);
                tampil(halaman);
            }
        }));
        bar.add(tombol("Tutup", () -> {
            if (!p.isHasilDirilis() && konfirmasi("Tutup pemilihan?")) {
                jadwal.tutupPemilihan(id);
                tampil(halaman);
            }
        }));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
        panel.add(bar);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel hasil() {
        JPanel p = kolom();
        p.add(Box.createVerticalStrut(16));
        if (!voting.bolehLihatHasil(admin, id)) {
            p.add(Theme.desc("Hasil tersedia setelah pemilihan ditutup."));
            p.add(Box.createVerticalStrut(16));
            p.add(tombol("Segarkan", () -> tampil(halaman)));
            return p;
        }
        int total = voting.hitungTotalSuara(id);
        p.add(Theme.nama("Total suara sah: " + total));
        p.add(Box.createVerticalStrut(12));
        HasilGrafikPanel grafikHasil = new HasilGrafikPanel(voting, id);
        grafikHasil.setJudulGrafik("Grafik Hasil Pemilihan");
        grafikHasil.setAlignmentX(Component.LEFT_ALIGNMENT);
        grafikHasil.setPreferredSize(new Dimension(600, 270));
        grafikHasil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        p.add(grafikHasil);
        p.add(Box.createVerticalStrut(16));
        for (Kandidat k : voting.getHasil(admin, id)) {
            int suara = k.getJumlahSuara();
            int persen = total == 0 ? 0 : (int)Math.round(suara * 100.0 / total);
            p.add(Theme.nama(String.format("%02d - %s (%d suara)", k.getNomorUrut(), k.getNamaKetua(), suara)));
            JProgressBar b = new JProgressBar(0, 100);
            b.setValue(persen);
            b.setStringPainted(true);
            b.setForeground(Theme.BIRU);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            p.add(Box.createVerticalStrut(8));
            p.add(b);
            p.add(Box.createVerticalStrut(12));
        }
        p.add(Theme.desc(pemilihan().isHasilDirilis() ? "Hasil telah dirilis" : "Hasil belum dirilis"));
        p.add(Box.createVerticalStrut(18));
        JButton r = tombol("Rilis hasil", () -> {
            if (konfirmasi("Publikasikan hasil kepada anggota?")) {
                if (!jadwal.rilisHasil(id)) pesan("Hasil gagal dirilis.");
                tampil(halaman);
            }
        });
        r.setEnabled(!pemilihan().isHasilDirilis());
        p.add(r);
        p.add(Box.createVerticalGlue());
        return p;
    }
}
