import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JPanel {

    // #region Inisialisasi dashboard dan sesi admin
    private final Admin admin;
    private final AuthService auth;
    private final PemilihanService jadwal;
    private final VotingService voting;
    private final int id;
    private final JPanel isi = new JPanel(new BorderLayout(0, 20));
    static final DateTimeFormatter FORMAT_JADWAL = DateTimeFormatter.ofPattern("dd-MM-uuuu HH:mm")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);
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
        setLayout(new BorderLayout());
        setBackground(LATAR);
        tambahSidebar();
        JPanel kanan = panel(new BorderLayout());
        JPanel header = panel(new BorderLayout(12, 0));
        header.setOpaque(true);
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,GARIS),
                BorderFactory.createEmptyBorder(0,24,0,24)));
        header.add(teks(pemilihan().getNamaPemilihan() + " · " + pemilihan().getPeriode(), 14, NAVY, true));
        JButton logout = ikon(tombolPutih("Keluar", () -> {
            auth.logout();
            if (keluar != null) keluar.run();
        }), '');
        JLabel peran = badge("Panitia", new Color(0xDEEBFF), NAVY);
        peran.setToolTipText(admin.getNama());
        header.add(baris(peran, logout), BorderLayout.EAST);
        kanan.add(header, BorderLayout.NORTH);
        isi.setOpaque(false);
        kanan.add(isi);
        add(kanan);
        tampil("Dashboard");
        PantauPemilihan.status(this, jadwal, id, () -> aksi(() -> tampil(halaman)));
    }

    private static final Color NAVY = new Color(0x0E1D4C), BIRU = new Color(0x2547D6),
            LATAR = new Color(0xF5F7FB), GARIS = new Color(0xE3E8EF), ABU = new Color(0x536176),
            HIJAU = new Color(0x147C47), MINT = new Color(0xDCFCE7), EMAS = new Color(0xFFCB35);
    private final JPanel menu = panel(new GridLayout(0,1,0,5));

    private static final Font IKON = new Font("Segoe MDL2 Assets",Font.PLAIN,15);
    // #endregion

    // #region Sidebar dan navigasi halaman
    private void tambahSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(196, 0));
        JPanel atas = panel(new BorderLayout());
        JPanel brand = panel(new BorderLayout(10, 0));
        brand.setBorder(BorderFactory.createEmptyBorder(10,18,10,16));
        brand.setPreferredSize(new Dimension(0,56));
        JPanel logo = kartu(EMAS, EMAS, 0);
        logo.setPreferredSize(new Dimension(36,36));
        JLabel monogram = teks("SK", 14, NAVY, true);
        if (IKON.canDisplay('')) {
            monogram.setFont(IKON.deriveFont(19f));
            monogram.setText("");
        }
        monogram.setHorizontalAlignment(SwingConstants.CENTER);
        logo.add(monogram);
        brand.add(logo, BorderLayout.WEST);
        JPanel judul = panel(new GridLayout(2,1));
        judul.add(teks("SuaraKita",15,Color.WHITE,true));
        judul.add(teks("Panitia HMIF",11,new Color(0xC4D1F0),false));
        brand.add(judul);
        atas.add(brand, BorderLayout.NORTH);
        menu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(0x293966)),
                BorderFactory.createEmptyBorder(14,12,14,12)));
        atas.add(menu);
        side.add(atas, BorderLayout.NORTH);
        JLabel footer = teks(pemilihan().getNamaPemilihan(),11,new Color(0xCBD6EE),false);
        footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(0x293966)),
                BorderFactory.createEmptyBorder(14,14,14,14)));
        side.add(footer, BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);
    }

    private void navigasi() {
        menu.removeAll();
        String[] nama = {"Dashboard","Anggota","Kandidat","Hasil pemilihan","Pengaturan"};
        String simbol = "";
        for (int i=0; i<nama.length; i++) {
            String tujuan = nama[i];
            boolean aktif = tujuan.equals(halaman);
            JButton b = new Theme.TombolBulat(tujuan, aktif ? BIRU : NAVY, aktif ? BIRU : new Color(0x1B3066),
                    aktif ? Color.WHITE : new Color(0xDEE6FF), null, 12);
            b.setFont(font(13,aktif));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorder(BorderFactory.createEmptyBorder(0,12,0,6));
            b.setPreferredSize(new Dimension(0,38));
            b.addActionListener(e -> aksi(() -> tampil(tujuan)));
            menu.add(ikon(b,simbol.charAt(i)));
        }
        menu.revalidate();
        menu.repaint();
    }

    private void tampil(String nama) {
        String judul = switch(nama) {
            case "Anggota" -> "Data anggota himpunan";
            case "Kandidat" -> "Manajemen kandidat";
            case "Pengaturan" -> "Pengaturan pemilihan";
            case "Hasil pemilihan" -> "Hasil " + pemilihan().getNamaPemilihan();
            default -> "Dashboard";
        };
        JPanel konten = switch(nama) {
            case "Anggota" -> anggota();
            case "Kandidat" -> kandidat();
            case "Pengaturan" -> pengaturan();
            case "Hasil pemilihan" -> hasil();
            default -> dashboard();
        };
        halaman = nama;
        navigasi();
        isi.removeAll();
        isi.setBorder(BorderFactory.createEmptyBorder(23,24,18,24));
        JPanel atas = panel(new BorderLayout());
        atas.add(teks(judul,21,NAVY,true));
        // Tombol rilis hanya tersedia di halaman hasil pemilihan.
        if (nama.equals("Hasil pemilihan")) {
            JButton rilis = tombol("Rilis hasil", () -> {
                if (konfirmasi("Publikasikan hasil kepada anggota?")) {
                    if (!jadwal.rilisHasil(id)) pesan("Hasil gagal dirilis.");
                    tampil(halaman);
                }
            });
            rilis.setEnabled(jadwal.getStatus(id)==Pemilihan.Status.DITUTUP && !pemilihan().isHasilDirilis());
            atas.add(baris(tombolPutih("Segarkan", () -> tampil(halaman)),rilis), BorderLayout.EAST);
        }
        isi.add(atas,BorderLayout.NORTH);
        isi.add(nama.equals("Anggota") ? konten : gulir(konten));
        isi.revalidate();
        isi.repaint();
    }
    // #endregion

    // #region Status pemilihan dan izin pengelolaan
    private Pemilihan pemilihan() { return jadwal.cariPemilihan(id); }

    private boolean belumMulai() {
        return jadwal.getStatus(id) == Pemilihan.Status.BELUM_DIMULAI && !pemilihan().isHasilDirilis() && voting.hitungTotalSuara(id) == 0;
    }

    private boolean bisaKelolaKandidat() {
        return belumMulai();
    }

    private boolean bisaKelolaAnggota() {
        return jadwal.getStatus(id) != Pemilihan.Status.DITUTUP && !pemilihan().isHasilDirilis();
    }

    private boolean bisaGenerateKode() {
        return jadwal.getStatus(id) == Pemilihan.Status.DIBUKA && !pemilihan().isHasilDirilis();
    }
    // #endregion

    // #region Dashboard, statistik partisipasi dan grafik
    private JPanel dashboard() {
        var h = voting.partisipasi();
        String rasio = String.format("%.1f%%",h.persentase()).replace(",0%","%").replace(".0%","%");
        JPanel p = kolom();
        JPanel stats = panel(new GridLayout(1,4,14,0));
        stats.add(angka("Total anggota",h.totalAnggota(),NAVY));
        stats.add(angka("Sudah memilih",h.sudahMemilih(),HIJAU));
        stats.add(angka("Belum memilih",h.belumMemilih(),new Color(0xB45309)));
        stats.add(angka("Partisipasi",rasio,BIRU));
        susun(p,stats,106);
        JPanel bawah = panel(new GridBagLayout());
        JPanel status = kartu(Color.WHITE,GARIS,16);
        JPanel detail = kolom();
        JPanel judul = panel(new BorderLayout());
        judul.add(teks("Status pemilihan",15,NAVY,true));
        var st = jadwal.getStatus(id);
        boolean buka = st == Pemilihan.Status.DIBUKA;
        String label = buka ? "Dibuka" : st==Pemilihan.Status.DITUTUP ? "Ditutup" : "Persiapan";
        judul.add(badge(label,buka ? MINT : LATAR,buka ? HIJAU : ABU),BorderLayout.EAST);
        susun(detail,judul,24);
        susun(detail,teks(pemilihan().getNamaPemilihan(),13,NAVY,false),20);
        String waktu = st == Pemilihan.Status.BELUM_DIMULAI ? "Mulai " + pemilihan().getWaktuMulai().format(FORMAT_JADWAL)
                : buka && pemilihan().getModeStatus()==Pemilihan.Mode.OTOMATIS ? "Sampai " + pemilihan().getWaktuSelesai().format(FORMAT_JADWAL)
                : buka ? "Penutupan manual" : "Pemungutan suara selesai";
        susun(detail,teks(waktu,12,ABU,false),18);
        JPanel suara = panel(new BorderLayout());
        suara.add(teks("Suara masuk",12,NAVY,true));
        suara.add(teks(h.sudahMemilih()+" / "+h.totalBerhak()+" ("+rasio+")",12,BIRU,true),BorderLayout.EAST);
        susun(detail,suara,18);
        susun(detail,progres(h.persentase(),BIRU),10);
        status.add(detail);
        JPanel tindakan = panel(new GridLayout(1,2,6,0));
        tindakan.add(tombolPutih("Atur jadwal", () -> tampil("Pengaturan")));
        JButton buatKode = tombol("Buat kode",this::dialogGenerateKodeByNra);
        buatKode.setEnabled(bisaGenerateKode());
        if (!buatKode.isEnabled()) buatKode.setToolTipText("Kode hanya dapat dibuat saat pemilihan dibuka.");
        tindakan.add(buatKode);
        status.add(tindakan,BorderLayout.SOUTH);
        JPanel grafik = grafikAdmin();
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty=1;
        gc.weightx=0.42;
        status.setPreferredSize(new Dimension(0,0));
        status.setMinimumSize(new Dimension(248,210));
        grafik.setMinimumSize(new Dimension(200,210));
        grafik.setPreferredSize(new Dimension(0,0));
        gc.insets.right=16;
        bawah.add(status,gc);
        gc.insets.right=0;
        gc.weightx=0.58;
        bawah.add(grafik,gc);
        susun(p,bawah,272);
        return p;
    }

    private JPanel grafikAdmin() {
        var data = voting.rekap(id);
        JPanel grafik = kartu(Color.WHITE,GARIS,18);
        JPanel judul = panel(new BorderLayout());
        judul.add(teks(pemilihan().isHasilDirilis() ? "Hasil resmi" : "Quick count",15,NAVY,true));
        int total = data.stream().mapToInt(Kandidat::getJumlahSuara).sum();
        judul.add(teks(total+" suara",12,ABU,false),BorderLayout.EAST);
        grafik.add(judul,BorderLayout.NORTH);
        if (data.isEmpty()) {
            grafik.add(baris(teks("Belum ada kandidat",13,ABU,false)));
            return grafik;
        }
        JPanel batang = panel(new GridLayout(1,0,8,0));
        int max = data.stream().mapToInt(Kandidat::getJumlahSuara).max().orElse(0);
        for (Kandidat k : data) {
            int jumlah = k.getJumlahSuara();
            Color warna = jumlah==max ? BIRU : NAVY;
            JPanel kol = panel(new BorderLayout(0,8));
            JComponent balok = new JComponent() {
                protected void paintComponent(Graphics g) {
                    Graphics2D gg = (Graphics2D)g.create();
                    gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();
                    int tinggi = max==0 ? 0 : (int)Math.round((h-28.0)*jumlah/max);
                    int lebar = Math.min(66,w*2/3);
                    gg.setColor(warna);
                    gg.fillRoundRect((w-lebar)/2,h-tinggi,lebar,tinggi+10,14,14);
                    gg.setFont(font(12,true));
                    gg.setColor(NAVY);
                    String nilai = String.valueOf(jumlah);
                    gg.drawString(nilai,(w-gg.getFontMetrics().stringWidth(nilai))/2,h-tinggi-8);
                    gg.dispose();
                }
            };
            balok.setToolTipText(k.getNamaKetua()+" · "+jumlah+" suara");
            kol.add(balok);
            JLabel label = teks(String.format("%02d",k.getNomorUrut()),12,ABU,false);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            kol.add(label,BorderLayout.SOUTH);
            batang.add(kol);
        }
        grafik.add(batang);
        return grafik;
    }

    private JPanel angka(String label, Object nilai, Color warna) {
        JPanel p = kartu(Color.WHITE,GARIS,16);
        p.setLayout(new GridLayout(2,1));
        p.add(teks(label,12,ABU,false));
        p.add(teks(nilai.toString(),28,warna,true));
        return p;
    }

    private static JComponent progres(double persen, Color warna) {
        return new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D gg = (Graphics2D)g.create();
                gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                gg.setColor(new Color(0xEDF0F6));
                gg.fillRoundRect(0,0,getWidth(),10,10,10);
                gg.setColor(warna);
                gg.fillRoundRect(0,0,(int)Math.round(getWidth()*persen/100),10,10,10);
                gg.dispose();
            }
        };
    }
    // #endregion

    // #region Anggota, pencarian dan pengelolaan hak pilih
    private java.util.List<Anggota> daftarAnggota() { return auth.getDaftarAnggota(); }

    private JPanel anggota() {
        var semua = daftarAnggota();
        var status = auth.statusKode();
        JPanel root = panel(new BorderLayout(0,16));
        JPanel toolbar = panel(new BorderLayout(14,0));
        JTextField cari = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(ABU);
                    g.drawString("Cari NRA atau nama",12,getHeight()/2+5);
                }
            }
        };
        input(cari);
        cari.setToolTipText("Cari NRA atau nama");
        toolbar.add(cari);
        JButton impor = ikon(tombolPutih("Import CSV",this::pilihCSV),'');
        JButton tambah = ikon(tombol("Tambah anggota",() -> formAnggota(null)),'');
        impor.setEnabled(bisaKelolaAnggota());
        tambah.setEnabled(bisaKelolaAnggota());
        toolbar.add(baris(impor,tambah),BorderLayout.EAST);
        root.add(toolbar,BorderLayout.NORTH);

        // Hanya kolom Aksi yang bisa diedit di tabel.
        DefaultTableModel m = new DefaultTableModel(new String[]{"NRA","Nama","Hak pilih","Voting","Kode","Aksi"},0) {
            public boolean isCellEditable(int row, int col) { return col==5; }
        };
        JTable t = new JTable(m);
        t.setRowHeight(51);
        t.setFont(font(12,false));
        t.setForeground(NAVY);
        t.setShowVerticalLines(false);
        t.setGridColor(GARIS);
        t.setSelectionBackground(new Color(0xEDF3FF));
        t.setSelectionForeground(NAVY);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0,38));
        t.getTableHeader().setDefaultRenderer((table,value,sel,focus,row,col) -> {
            JLabel l = teks(value.toString(),12,ABU,true);
            l.setBorder(BorderFactory.createEmptyBorder(0,8,0,0));
            l.setOpaque(true);
            l.setBackground(new Color(0xF8FAFC));
            if (col==5) l.setHorizontalAlignment(SwingConstants.CENTER);
            return l;
        });
        int[] lebar = {100,180,90,78,105,150};
        for (int i=0;i<lebar.length;i++) t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        t.getColumnModel().getColumn(5).setMinWidth(148);
        t.setDefaultRenderer(Object.class, (table,value,selected,focus,row,col) -> {
            String s = String.valueOf(value);
            JPanel cell = panel(new BorderLayout());
            cell.setOpaque(true);
            cell.setBackground(selected ? t.getSelectionBackground() : Color.WHITE);
            cell.setBorder(BorderFactory.createEmptyBorder(0,8,0,3));
            if (col == 2) {
                boolean aktif = s.equals("Aktif");
                cell.add(baris(badge(s,aktif ? MINT : LATAR,aktif ? HIJAU : ABU)),BorderLayout.WEST);
            } else {
                cell.add(teks(s,12,col<2 ? NAVY : ABU,false));
            }
            cell.setToolTipText(s);
            return cell;
        });

        // Pencarian dan pembagian halaman memakai daftar anggota yang sama.
        JLabel info = teks("",12,ABU,false);
        JLabel nomor = badge("1",BIRU,Color.WHITE);
        JButton prev = tombolPutih("Sebelumnya", null);
        JButton next = tombolPutih("Berikutnya", null);
        class Halaman {
            final int ukuran = 5;
            int posisi;
            java.util.List<Anggota> hasil;
            void cari() {
                String kata = cari.getText().trim().toLowerCase(java.util.Locale.ROOT);
                hasil = semua.stream().filter(a -> a.getNra().toLowerCase(java.util.Locale.ROOT).contains(kata)
                        || a.getNama().toLowerCase(java.util.Locale.ROOT).contains(kata)).toList();
                buka(0);
            }
            void buka(int indeks) {
                if (t.isEditing()) t.getCellEditor().cancelCellEditing();
                posisi = indeks;
                int awal = posisi*ukuran, akhir = Math.min(awal+ukuran,hasil.size());
                m.setRowCount(0);
                for (Anggota a : hasil.subList(awal,akhir)) {
                    String kode = status.getOrDefault(a.getIdPengguna(),"—");
                    m.addRow(new Object[]{a.getNra(),a.getNama(),a.isBerhakMemilih() ? "Aktif" : "Nonaktif",
                            a.isSudahMemilih() ? "Sudah" : "Belum",
                            kode.charAt(0)+kode.substring(1).toLowerCase(java.util.Locale.ROOT),"Aksi"});
                }
                info.setText(hasil.isEmpty() ? "Tidak ada anggota" : "Menampilkan "+(awal+1)+"–"+akhir+" dari "+hasil.size()+" anggota");
                nomor.setText(String.valueOf(posisi+1));
                prev.setEnabled(awal>0);
                next.setEnabled(akhir<hasil.size());
            }
            Anggota pilih(int baris) { return hasil.get(posisi*ukuran+baris); }
        }
        Halaman halamanTabel = new Halaman();
        prev.addActionListener(e -> halamanTabel.buka(halamanTabel.posisi-1));
        next.addActionListener(e -> halamanTabel.buka(halamanTabel.posisi+1));
        cari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { halamanTabel.cari(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { halamanTabel.cari(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { halamanTabel.cari(); }
        });
        halamanTabel.cari();
        // Tombol kode, ubah, dan hapus untuk setiap baris anggota.
        class AksiBaris extends AbstractCellEditor implements javax.swing.table.TableCellEditor, javax.swing.table.TableCellRenderer {
            private Anggota target;
            private final JButton kode = tombolPutih("Kode", () -> generateDanTampilkanKode(pilih().getNra()));
            private final JButton edit = tombolIkon("Ubah data dan hak pilih",'', () -> formAnggota(pilih()));
            private final JButton hapus = tombolIkon("Hapus",'', () -> {
                Anggota a = pilih();
                if (konfirmasi("Hapus "+a.getNama()+" ("+a.getNra()+") dari pemilihan ini?")) {
                    auth.hapus(a);
                    tampil(halaman);
                }
            });
            private final JPanel aksi = baris(kode,edit,hapus);
            private Anggota pilih() {
                fireEditingCanceled();
                return target;
            }
            public Object getCellEditorValue() { return "Aksi"; }
            public Component getTableCellEditorComponent(JTable t,Object value,boolean sel,int row,int col) {
                target=halamanTabel.pilih(row);
                return buat(target);
            }
            public Component getTableCellRendererComponent(JTable t,Object value,boolean sel,boolean focus,int row,int col) {
                return buat(halamanTabel.pilih(row));
            }
            private JPanel buat(Anggota a) {
                boolean boleh = bisaKelolaAnggota() && !a.isSudahMemilih();
                boolean pemilihanDibuka = bisaGenerateKode();
                kode.setEnabled(pemilihanDibuka && boleh && a.isBerhakMemilih());
                kode.setToolTipText(pemilihanDibuka ? null : "Kode hanya dapat dibuat saat pemilihan dibuka.");
                edit.setEnabled(boleh);
                hapus.setEnabled(boleh);
                return aksi;
            }
        }
        t.getColumnModel().getColumn(5).setCellRenderer(new AksiBaris());
        t.getColumnModel().getColumn(5).setCellEditor(new AksiBaris());
        JPanel box = kartu(Color.WHITE,GARIS,2);
        JScrollPane scroll = gulir(t);
        scroll.setColumnHeaderView(t.getTableHeader());
        scroll.setPreferredSize(new Dimension(0,42+5*t.getRowHeight()));
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        box.add(scroll);
        JPanel kaki = panel(new BorderLayout());
        kaki.setBorder(BorderFactory.createEmptyBorder(0,12,8,10));
        kaki.add(info);
        kaki.add(baris(prev,nomor,next),BorderLayout.EAST);
        box.add(kaki,BorderLayout.SOUTH);
        JPanel isiTabel = panel(new BorderLayout());
        isiTabel.add(box,BorderLayout.NORTH);
        root.add(gulir(isiTabel));
        return root;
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
        for (Anggota x : daftarAnggota()) if ((a == null || x.getIdPengguna() != a.getIdPengguna()) && r.equalsIgnoreCase(x.getNra())) {
            pesan("NRA sudah digunakan.");
            return;
        }
        auth.simpanAnggota(a, r, s, hak.isSelected());
        tampil(halaman);
    }
    // #endregion

    // #region Impor CSV dan pratinjau anggota
    private void pilihCSV() {
        JFileChooser file = new JFileChooser();
        file.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV (*.csv)", "csv"));
        if (file.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        var path = file.getSelectedFile().toPath();
        var hasil = prosesCSV("Membaca CSV…", () -> CSVImporter.baca(path));
        if (hasil == null) return;
        var lama = new java.util.HashMap<String,String>();
        for (Anggota a : daftarAnggota()) lama.put(a.getNra(), a.getNama());
        DefaultTableModel preview = model("NRA", "Nama", "Keterangan");
        int baru = 0;
        for (var b : hasil.baris()) {
            String info = b.masalah();
            if (info.isEmpty()) {
                if (lama.containsKey(b.nra())) info = "Sudah terdaftar, data lama tetap";
                else {
                    info = "Daftarkan";
                    baru++;
                }
            }
            preview.addRow(new Object[]{b.nra(), b.nama(), info});
        }
        JTable tabel = new JTable(preview);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(250);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setPreferredSize(new Dimension(640, 300));
        int valid = hasil.valid().size();
        Object[] isi = {"Baru " + baru + "   •   Sudah terdaftar " + (valid - baru)
                + "   •   Tidak valid " + (hasil.baris().size() - valid), scroll,
                "Data lama, status pemblokiran, dan suara tetap dipertahankan."};
        if (baru == 0) {
            JOptionPane.showMessageDialog(this, isi, "Tidak ada anggota baru", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (JOptionPane.showOptionDialog(this, isi, "Preview import anggota", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"Simpan", "Batal"}, "Simpan") != 0) return;
        Integer tersimpan = prosesCSV("Menyimpan anggota…", () -> auth.impor(hasil.valid()));
        if (tersimpan != null) {
            pesan(tersimpan + " anggota baru terdaftar. " + (hasil.baris().size() - tersimpan) + " baris dilewati.");
            tampil(halaman);
        }
    }

    private <T> T prosesCSV(String judul, java.util.concurrent.Callable<T> tugas) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        dialog.add(bar);
        dialog.setSize(320, 80);
        dialog.setLocationRelativeTo(this);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            protected T doInBackground() throws Exception { return tugas.call(); }
            protected void done() { dialog.dispose(); }
        };
        worker.execute();
        dialog.setVisible(true);
        try {
            return worker.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException ex) {
            pesan("Import gagal. " + ex.getCause().getMessage());
        }
        return null;
    }
    // #endregion

    // #region Penerbitan kode akses
    private void dialogGenerateKodeByNra() {
        String nra = JOptionPane.showInputDialog(this,
                "Masukkan NRA anggota yang melapor untuk mencoblos:",
                "Generate Kode Akses", JOptionPane.QUESTION_MESSAGE);
        if (nra != null && !nra.trim().isEmpty()) {
            generateDanTampilkanKode(nra.trim());
        }
    }

    private void generateDanTampilkanKode(String nra) {
        KodeAkses ka;
        try {
            ka = auth.generateKodeAkses(admin, nra);
        } catch (IllegalStateException e) {
            pesan(e.getMessage());
            return;
        }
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
    // #endregion

    // #region Kandidat, profil dan foto
    private JPanel kandidat() {
        JPanel root = panel(new BorderLayout(18,0));
        var daftar = voting.getKandidatPemilihan(id);
        boolean boleh = bisaKelolaKandidat();
        JPanel kiri = kolom();
        kiri.setPreferredSize(new Dimension(280,Math.max(520,daftar.size()*94+60)));
        root.add(kiri,BorderLayout.WEST);
        JPanel form = kolom();
        JPanel kanan = kartu(Color.WHITE,GARIS,16);
        kanan.add(form,BorderLayout.NORTH);
        JPanel pembungkus = panel(new BorderLayout());
        pembungkus.add(kanan,BorderLayout.NORTH);
        root.add(pembungkus);

        JLabel judul = teks("Data kandidat",16,NAVY,true);
        susun(form,judul,24);
        JTextField nama = new JTextField(), urut = new JTextField(), foto = new JTextField();
        JTextArea visi = new JTextArea(), misi = new JTextArea(), rekap = new JTextArea();
        for (JTextField field : new JTextField[]{nama,urut,foto}) {
            input(field);
            field.setEditable(boleh);
        }
        JPanel identitas = panel(new BorderLayout(12,0));
        JPanel label = panel(new BorderLayout(12,0));
        label.add(teks("Nama calon ketua",12,NAVY,true));
        JLabel no = teks("Nomor urut",12,NAVY,true);
        no.setPreferredSize(new Dimension(90,18));
        label.add(no,BorderLayout.EAST);
        susun(form,label,16);
        identitas.add(nama);
        urut.setPreferredSize(new Dimension(90,34));
        identitas.add(urut,BorderLayout.EAST);
        susun(form,identitas,35);
        susun(form,teks("Unggah foto",12,NAVY,true),16);
        JPanel file = panel(new BorderLayout(6,0));
        file.add(foto);
        JButton pilih = tombolPutih("Pilih foto", () -> {
            JFileChooser f = new JFileChooser();
            if (f.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) foto.setText(f.getSelectedFile().getAbsolutePath());
        });
        pilih.setEnabled(boleh);
        file.add(pilih,BorderLayout.EAST);
        susun(form,file,36);
        JTextArea[] area = {visi,misi,rekap};
        String[] judulArea = {"Visi","Misi","Rekap kerja nyata"};
        for (int i=0;i<area.length;i++) {
            JTextArea a = area[i];
            input(a);
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setEditable(boleh);
            susun(form,teks(judulArea[i],12,NAVY,true),16);
            susun(form,gulir(a),i==1 ? 68 : 52);
        }
        var kartuCalon = new java.util.LinkedHashMap<Kandidat,Theme.PanelBulat>();
        // Form yang sama dipakai untuk menambah dan mengubah kandidat.
        class Editor {
            Kandidat aktif;
            void buka(Kandidat k) {
                aktif=k;
                kartuCalon.forEach((item,card) -> card.setWarna(Color.WHITE,item==k ? BIRU : GARIS));
                judul.setText(k==null ? "Tambah kandidat" : "Data kandidat");
                nama.setText(k==null ? "" : k.getNamaKetua());
                urut.setText(k==null ? "" : String.valueOf(k.getNomorUrut()));
                foto.setText(k==null ? "" : k.getFotoPath());
                foto.setCaretPosition(0);
                visi.setText(k==null ? "" : k.getVisi());
                misi.setText(k==null ? "" : k.getMisi());
                rekap.setText(k==null ? "" : k.getRekapKerjaNyata());
                for (var a : area) a.setCaretPosition(0);
            }
            void simpan() {
                if (!bisaKelolaKandidat()) { pesan("Pemilihan sudah dimulai."); return; }
                int n;
                try { n=Integer.parseInt(urut.getText().trim()); }
                catch (NumberFormatException ex) { pesan("Nomor urut harus angka."); return; }
                if (n<=0 || nama.getText().isBlank()) { pesan("Isi nomor urut dan nama kandidat."); return; }
                for (var item : daftar) if (item!=aktif && item.getNomorUrut()==n) {
                    pesan("Nomor urut sudah digunakan."); return;
                }
                Kandidat k = new Kandidat(n,nama.getText(),visi.getText(),misi.getText(),rekap.getText());
                k.setIdPemilihan(id);
                k.setFotoPath(foto.getText());
                if (aktif==null) voting.tambahKandidat(k);
                else {
                    k.setIdKandidat(aktif.getIdKandidat());
                    voting.ubahKandidat(k);
                }
                tampil(halaman);
            }
        }
        Editor editor = new Editor();
        // Kartu kandidat di sebelah kiri membuka profil pada form di sebelah kanan.
        for (var k : daftar) {
            Theme.PanelBulat card = new Theme.PanelBulat(18,Color.WHITE,GARIS);
            kartuCalon.put(k,card);
            card.setLayout(new BorderLayout(9,0));
            card.setBorder(BorderFactory.createEmptyBorder(12,12,12,10));
            card.add(new Theme.FotoKandidatBox(k,52,54,10),BorderLayout.WEST);
            JPanel data = panel(new GridLayout(2,1));
            JPanel nomor = panel(new FlowLayout(FlowLayout.LEFT,0,0));
            nomor.add(badge(String.format("%02d", k.getNomorUrut()),NAVY,Color.WHITE));
            data.add(nomor);
            data.add(teks(k.getNamaKetua(),13,NAVY,true));
            card.add(data);
            JButton edit = tombolIkon(boleh ? "Ubah" : "Lihat",boleh ? '' : '',() -> editor.buka(k));
            JButton hapus = tombolIkon("Hapus",'',() -> {
                if (konfirmasi("Hapus kandidat "+k.getNamaKetua()+"?")) {
                    voting.hapusKandidat(k);
                    tampil(halaman);
                }
            });
            hapus.setEnabled(boleh);
            card.add(baris(edit,hapus),BorderLayout.EAST);
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) { editor.buka(k); }
            });
            susun(kiri,card,82);
        }
        if (boleh) {
            susun(kiri,tombolPutih("+ Tambah kandidat",() -> editor.buka(null)),36);
            JPanel bawah = panel(new BorderLayout());
            bawah.add(baris(tombolPutih("Batal",() -> editor.buka(editor.aktif)),
                    tombol("Simpan",editor::simpan)),BorderLayout.EAST);
            susun(form,bawah,36);
        } else susun(form,teks("Data kandidat terkunci",12,ABU,false),22);
        editor.buka(daftar.isEmpty() ? null : daftar.get(0));
        return root;
    }
    // #endregion

    // #region Pengaturan jadwal dan periode baru
    private JPanel pengaturan() {
        Pemilihan p = pemilihan();
        JPanel panel = kolom();
        panel.add(Box.createVerticalStrut(16));
        if (p.isHasilDirilis()) {
            panel.add(teks("Hasil periode " + p.getPeriode() + " sudah dirilis.", 15, NAVY, true));
            panel.add(Box.createVerticalStrut(14));
            JButton buat = tombol("Buat Pemilihan Baru", this::formPemilihanBaru);
            buat.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(buat);
            panel.add(Box.createVerticalGlue());
            return panel;
        }
        JTextField mulai = new JTextField(p.getWaktuMulai().format(FORMAT_JADWAL));
        JTextField selesai = new JTextField(p.getWaktuSelesai().format(FORMAT_JADWAL));
        JTextField durasi = new JTextField("" + p.getDurasiMemilih());
        JPanel form = new JPanel(new GridLayout(3, 2, 24, 14));
        form.setOpaque(false);
        for (JTextField field : new JTextField[]{mulai, selesai, durasi}) {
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
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 186));
        form.setPreferredSize(new Dimension(600, 186));
        JPanel kartuForm = kartu(Color.WHITE,GARIS,18);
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
                LocalDateTime m = LocalDateTime.parse(mulai.getText().trim(), FORMAT_JADWAL);
                LocalDateTime s = LocalDateTime.parse(selesai.getText().trim(), FORMAT_JADWAL);
                int d = Integer.parseInt(durasi.getText());
                if (!s.isAfter(m) || d <= 0) {
                    pesan("Jadwal atau durasi tidak valid.");
                    return;
                }
                if (!belumMulai()) {
                    pesan("Pemilihan yang telah dimulai tidak boleh dikembalikan ke masa persiapan.");
                    return;
                }
                jadwal.aturJadwal(id, m, s, d);
                tampil(halaman);
            } catch (java.time.format.DateTimeParseException | NumberFormatException e) {
                pesan("Format pengaturan tidak valid.");
            }
        }));
        kartuForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, kartuForm.getPreferredSize().height));
        panel.add(kartuForm);
        panel.add(Box.createVerticalStrut(24));
        panel.add(teks("Status pemilihan  ·  " + jadwal.getStatus(id).name().replace('_',' '),14,NAVY,true));
        panel.add(Box.createVerticalStrut(12));
        // Kontrol manual untuk membuka, menutup, atau kembali ke persiapan.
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
            if (!p.isHasilDirilis() && konfirmasi("Jika belum ada suara, pemilihan kembali ke persiapan dan data dapat diubah. "
                    + "Jika sudah ada suara, pemilihan ditutup final. Lanjutkan?")) {
                jadwal.tutupPemilihan(id);
                tampil(halaman);
            }
        }));
        if (jadwal.getStatus(id) == Pemilihan.Status.DITUTUP && !p.isHasilDirilis()) {
            JButton persiapan = tombolPutih("Kembali ke persiapan", () -> {
                if (konfirmasi("Kembalikan pemilihan ke persiapan? Tindakan ini hanya dapat dilakukan jika belum ada suara.")) {
                    jadwal.kembalikanKePersiapan(id);
                    tampil(halaman);
                }
            });
            boolean belumAdaSuara = voting.hitungTotalSuara(id) == 0;
            persiapan.setEnabled(belumAdaSuara);
            if (!belumAdaSuara) persiapan.setToolTipText("Tidak dapat dikembalikan karena suara sudah masuk.");
            bar.add(persiapan);
            bar.add(tombol("Buat Pemilihan Baru", this::formPemilihanBaru));
        }
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
        panel.add(bar);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void formPemilihanBaru() {
        LocalDateTime besok = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);
        JTextField nama = new JTextField(pemilihan().getNamaPemilihan(), 24);
        JTextField periode = new JTextField();
        JTextField mulai = new JTextField(besok.format(FORMAT_JADWAL));
        JTextField selesai = new JTextField(besok.plusHours(8).format(FORMAT_JADWAL));
        JTextField durasi = new JTextField(String.valueOf(pemilihan().getDurasiMemilih()));
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.add(Theme.desc("Nama pemilihan")); form.add(nama);
        form.add(Theme.desc("Periode")); form.add(periode);
        form.add(Theme.desc("Mulai (dd-MM-yyyy HH:mm)")); form.add(mulai);
        form.add(Theme.desc("Selesai (dd-MM-yyyy HH:mm)")); form.add(selesai);
        form.add(Theme.desc("Durasi memilih (detik)")); form.add(durasi);
        Object[] isiForm = {form, "Daftar anggota dan status blokir disalin. Semua anggota mulai dari status belum memilih.",
                "Kandidat, kode akses, dan suara tetap tersimpan di periode sebelumnya."};
        while (JOptionPane.showOptionDialog(this, isiForm, "Buat Pemilihan Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Buat pemilihan", "Batal"}, "Buat pemilihan") == 0) {
            int baru;
            try {
                baru = jadwal.buatPemilihanBaru(id, nama.getText(), periode.getText(),
                        LocalDateTime.parse(mulai.getText().trim(), FORMAT_JADWAL),
                        LocalDateTime.parse(selesai.getText().trim(), FORMAT_JADWAL),
                        Integer.parseInt(durasi.getText().trim()));
            } catch (java.time.format.DateTimeParseException e) {
                pesan("Gunakan tanggal yang valid dengan format dd-MM-yyyy HH:mm.");
                continue;
            } catch (NumberFormatException e) {
                pesan("Isi durasi dalam detik dengan bilangan bulat.");
                continue;
            } catch (IllegalArgumentException e) {
                pesan(e.getMessage());
                continue;
            } catch (IllegalStateException e) {
                pesan(e.getMessage());
                continue;
            }
            firePropertyChange(PantauPemilihan.PERIODE_BARU, id, baru);
            return;
        }
    }
    // #endregion

    // #region Hasil pemilihan dan perolehan suara
    private JPanel hasil() {
        var data = voting.getHasil(admin,id);
        var h = voting.partisipasi();
        int total = data.stream().mapToInt(Kandidat::getJumlahSuara).sum();
        int max = data.stream().mapToInt(Kandidat::getJumlahSuara).max().orElse(0);
        boolean tunggal = max>0 && data.stream().filter(k -> k.getJumlahSuara()==max).count()==1;
        JPanel root = kolom();
        boolean resmi = pemilihan().isHasilDirilis();
        JPanel banner = kartu(resmi ? MINT : new Color(0xE8EFFF),resmi ? HIJAU : new Color(0xBDCEFF),10);
        banner.add(teks(resmi ? "Hasil resmi telah dirilis" : "Quick count  ·  Hasil sementara",13,resmi ? HIJAU : BIRU,true));
        susun(root,banner,42);
        JPanel stats = panel(new GridLayout(1,3,14,0));
        stats.add(angka("Total suara masuk",total,NAVY));
        stats.add(angka("Anggota terdaftar",h.totalAnggota(),NAVY));
        stats.add(angka("Partisipasi",String.format("%.1f%%",h.persentase()),BIRU));
        susun(root,stats,106);
        JPanel box = kartu(Color.WHITE,GARIS,18);
        JPanel atas = panel(new BorderLayout());
        atas.add(teks("Perolehan suara",16,NAVY,true));
        atas.add(teks("Total "+total+" suara",12,ABU,false),BorderLayout.EAST);
        box.add(atas,BorderLayout.NORTH);
        JPanel daftar = panel(new GridLayout(0,1,0,10));
        if (data.isEmpty()) daftar.add(teks("Belum ada kandidat.",13,ABU,false));
        for (var k : data) {
            boolean unggul = tunggal && k.getJumlahSuara()==max;
            double persen = total==0 ? 0 : k.getJumlahSuara()*100.0/total;
            JPanel row = kartu(unggul ? new Color(0xEBF0FF) : new Color(0xF8FAFC),unggul ? BIRU : GARIS,12);
            JPanel line = panel(new BorderLayout(10,0));
            JLabel nama = teks(String.format("%02d  %s",k.getNomorUrut(),k.getNamaKetua()),13,NAVY,true);
            JPanel kiri = panel(new BorderLayout(8,0));
            kiri.add(nama);
            if (unggul) kiri.add(badge("Unggul",EMAS,NAVY),BorderLayout.EAST);
            line.add(kiri);
            line.add(teks(String.format("%d suara (%.1f%%)",k.getJumlahSuara(),persen),12,unggul ? BIRU : ABU,true),BorderLayout.EAST);
            row.add(line);
            JComponent bar = progres(persen,unggul ? BIRU : NAVY);
            bar.setPreferredSize(new Dimension(0,10));
            row.add(bar,BorderLayout.SOUTH);
            daftar.add(row);
        }
        box.add(daftar);
        susun(root,box,60+Math.max(1,data.size())*80);
        return root;
    }
    // #endregion

    // #region Komponen tampilan, tombol dan dialog
    private JButton ikon(JButton b, char kode) {
        if (!IKON.canDisplay(kode)) return b;
        b.setIconTextGap(9);
        b.setIcon(new Icon() {
            public int getIconWidth() { return 16; }
            public int getIconHeight() { return 16; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D gg = (Graphics2D)g.create();
                gg.setFont(IKON);
                gg.setColor(c.getForeground());
                gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gg.drawString(String.valueOf(kode),x,y+14);
                gg.dispose();
            }
        });
        return b;
    }

    private static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    private static JLabel teks(String label, int size, Color warna, boolean bold) {
        return Theme.label(label,font(size,bold),warna);
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JPanel kartu(Color bg, Color garis, int pad) {
        JPanel p = new Theme.PanelBulat(20,bg,garis);
        p.setLayout(new BorderLayout(10,12));
        p.setBorder(BorderFactory.createEmptyBorder(pad,pad,pad,pad));
        return p;
    }

    private static JPanel baris(JComponent... item) {
        JPanel p = panel(new GridBagLayout());
        for (var c : item) {
            if (p.getComponentCount()>0) p.add(Box.createHorizontalStrut(9));
            p.add(c);
        }
        return p;
    }

    private static JLabel badge(String nilai, Color bg, Color fg) {
        JLabel l = new JLabel(nilai) {
            protected void paintComponent(Graphics g) {
                Graphics2D gg = (Graphics2D)g.create();
                gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                gg.setColor(bg);
                gg.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                gg.dispose();
                super.paintComponent(g);
            }
        };
        l.setBorder(BorderFactory.createEmptyBorder(3,10,4,10));
        l.setFont(font(11,true));
        l.setForeground(fg);
        return l;
    }

    private void aksi(Runnable aksi) {
        try { aksi.run(); }
        catch (IllegalStateException e) { pesan(e.getMessage()); }
    }

    private JButton tombol(String label, Color bg, Color fg, Runnable aksi) {
        boolean putih = bg.equals(Color.WHITE);
        JButton b = new Theme.TombolBulat(label,bg,putih ? LATAR : bg.darker(),fg,putih ? GARIS : null,12);
        b.setBorder(BorderFactory.createEmptyBorder(8,13,9,13));
        b.setFont(font(12,true));
        if (aksi != null) b.addActionListener(e -> aksi(aksi));
        return b;
    }

    private JButton tombol(String label, Runnable aksi) { return tombol(label,BIRU,Color.WHITE,aksi); }
    private JButton tombolPutih(String label, Runnable aksi) { return tombol(label,Color.WHITE,NAVY,aksi); }
    private void pesan(String teks) { JOptionPane.showMessageDialog(this,teks); }

    private static JPanel kolom() {
        JPanel p = panel(null);
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        return p;
    }

    private static void susun(JPanel p, JComponent c, int tinggi) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE,tinggi));
        c.setPreferredSize(new Dimension(0,tinggi));
        p.add(c);
        p.add(Box.createVerticalStrut(8));
    }

    private static JScrollPane gulir(JComponent c) {
        JScrollPane pane = new JScrollPane(c);
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUnitIncrement(20);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return pane;
    }

    private DefaultTableModel model(String... judul) {
        return new DefaultTableModel(judul, 0){

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private boolean konfirmasi(String teks) {
        return JOptionPane.showConfirmDialog(this, teks, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static void input(JComponent c) {
        c.setFont(font(13,false));
        c.setForeground(NAVY);
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(7,10,7,10)));
    }

    private JButton tombolIkon(String label, char simbol, Runnable aksi) {
        JButton b = tombolPutih(IKON.canDisplay(simbol) ? "" : label,aksi);
        b.setToolTipText(label);
        b.getAccessibleContext().setAccessibleName(label);
        b.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        return ikon(b,simbol);
    }
    // #endregion
}
