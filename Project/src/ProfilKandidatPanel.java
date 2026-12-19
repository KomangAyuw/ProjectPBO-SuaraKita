import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class ProfilKandidatPanel extends JPanel {

    private final List<Kandidat> daftarKandidat;
    private final String namaPemilihan;
    private final String infoPemilih;
    private final int durasiDetik;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelUtama = new JPanel(cardLayout);
    private final JPanel containerDetail = new JPanel(new BorderLayout());

    private JButton btnMulai;
    private JLabel lblInfo;
    private Theme.PillLabel pillTimer;
    private Runnable aksiMulai;
    private Runnable aksiKembali;
    private Runnable aksiKeluar;

    private Timer timerSesi;
    private long batasWaktuSesiNanos;
    private Runnable aksiWaktuHabis;
    private boolean waktuHabisDiproses = false;

    public ProfilKandidatPanel(List<Kandidat> daftarKandidat) {
        this(daftarKandidat, "Pemilihan Ketua HMIF", null, 120);
    }

    public ProfilKandidatPanel(List<Kandidat> daftarKandidat, String namaPemilihan, int durasiDetik) {
        this(daftarKandidat, namaPemilihan, null, durasiDetik);
    }

    public ProfilKandidatPanel(List<Kandidat> daftarKandidat, String namaPemilihan, String infoPemilih, int durasiDetik) {
        this.daftarKandidat = (daftarKandidat != null) ? new ArrayList<>(daftarKandidat) : new ArrayList<>();
        this.namaPemilihan = (namaPemilihan != null && !namaPemilihan.trim().isEmpty())
                ? namaPemilihan.trim() : "Pemilihan Ketua HMIF";
        this.infoPemilih = (infoPemilih != null && !infoPemilih.trim().isEmpty())
                ? infoPemilih.trim() : null;
        this.durasiDetik = (durasiDetik > 0) ? durasiDetik : 120;

        setLayout(new BorderLayout());
        setBackground(Theme.WARNA_LATAR);

        pillTimer = new Theme.PillLabel("", Theme.PILL_BIRU_MUDA, Theme.BIRU, 12);
        pillTimer.setVisible(false);

        JButton btnKeluarBanner = Theme.buatTombolKeluar(() -> {
            hentikanTimerSesi();
            if (aksiKeluar != null) {
                aksiKeluar.run();
            } else if (aksiKembali != null) {
                aksiKembali.run();
            }
        });

        add(Theme.buatBanner(this.namaPemilihan, this.infoPemilih, pillTimer, btnKeluarBanner), BorderLayout.NORTH);

        panelUtama.setBackground(Theme.WARNA_LATAR);
        panelUtama.add(buatHalamanDaftar(), "DAFTAR");
        containerDetail.setBackground(Theme.WARNA_LATAR);
        panelUtama.add(containerDetail, "DETAIL");
        add(panelUtama, BorderLayout.CENTER);
    }

    public void setBatasWaktuSesi(long batasWaktuNanos, Runnable aksiWaktuHabis) {
        hentikanTimerSesi();
        this.batasWaktuSesiNanos = batasWaktuNanos;
        this.aksiWaktuHabis = aksiWaktuHabis;
        this.waktuHabisDiproses = false;
        if (batasWaktuNanos <= 0) {
            pillTimer.setVisible(false);
            return;
        }
        pillTimer.setVisible(true);
        timerSesi = new Timer(250, e -> perbaruiTimerSesi());
        perbaruiTimerSesi();
        if (!waktuHabisDiproses) {
            timerSesi.start();
        }
    }

    public void hentikanTimerSesi() {
        if (timerSesi != null) {
            timerSesi.stop();
            timerSesi = null;
        }
    }

    private void perbaruiTimerSesi() {
        if (waktuHabisDiproses || batasWaktuSesiNanos <= 0) {
            return;
        }
        long nanos = batasWaktuSesiNanos - System.nanoTime();
        long sisa = nanos <= 0 ? 0 : (nanos + 999999999L) / 1000000000L;
        String teksSisa = String.format("Sisa waktu %02d:%02d", sisa / 60, sisa % 60);
        pillTimer.setText(teksSisa);
        if (sisa <= 30) {
            pillTimer.setWarnaLatar(Theme.PILL_KUNING_MUDA);
            pillTimer.setForeground(Theme.TEKS_KUNING_TUA);
        } else {
            pillTimer.setWarnaLatar(Theme.PILL_BIRU_MUDA);
            pillTimer.setForeground(Theme.BIRU);
        }
        if (sisa == 0 && isShowing()) {
            waktuHabisDiproses = true;
            hentikanTimerSesi();
            if (aksiWaktuHabis != null) {
                aksiWaktuHabis.run();
            }
        }
    }

    public void setAksiMulai(Runnable aksiMulai) {
        this.aksiMulai = aksiMulai;
    }

    public void setAksiKembali(Runnable aksiKembali) {
        this.aksiKembali = aksiKembali;
    }

    public void setAksiKeluar(Runnable aksiKeluar) {
        this.aksiKeluar = aksiKeluar;
    }

    public void setStatusMemilih(boolean bolehMulai, String keterangan) {
        boolean adaKandidat = !daftarKandidat.isEmpty();
        btnMulai.setEnabled(bolehMulai && adaKandidat);
        if (keterangan != null && !keterangan.trim().isEmpty()) {
            lblInfo.setText(keterangan.trim());
        }
    }

    private JPanel buatHalamanDaftar() {
        JPanel halaman = new JPanel(new BorderLayout(0, 12));
        halaman.setBackground(Theme.WARNA_LATAR);
        halaman.add(buatKontenDaftarKandidat(), BorderLayout.CENTER);
        halaman.add(buatFooter(), BorderLayout.SOUTH);
        return halaman;
    }

    private JPanel buatKontenDaftarKandidat() {
        JPanel konten = new JPanel(new BorderLayout(0, 18));
        konten.setBackground(Theme.WARNA_LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(26, 60, 10, 60));

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 0, 4));
        panelJudul.setBackground(Theme.WARNA_LATAR);

        JLabel lblJudul = Theme.label("Kenali Paslonmu", new Font("SansSerif", Font.BOLD, 28), Theme.NAVY);
        JLabel lblSub = Theme.subjudul("Tinjau visi, misi, serta rekap kerja pengurus HMIF setiap paslon sebelum memulai sesi memilih.");

        panelJudul.add(lblJudul);
        panelJudul.add(lblSub);
        konten.add(panelJudul, BorderLayout.NORTH);

        if (daftarKandidat.isEmpty()) {
            Theme.PanelBulat kosong = new Theme.PanelBulat(16, Color.WHITE, Theme.WARNA_GARIS);
            kosong.setLayout(new GridBagLayout());
            kosong.add(Theme.subjudul("Belum ada pasangan calon yang terdaftar pada pemilihan ini."));
            konten.add(kosong, BorderLayout.CENTER);
            return konten;
        }

        int kolom = Math.min(3, daftarKandidat.size());
        ScrollableGrid gridKartu = new ScrollableGrid(kolom, 22, 22);
        gridKartu.setBackground(Theme.WARNA_LATAR);
        gridKartu.setBorder(BorderFactory.createEmptyBorder(4, 2, 8, 2));

        for (Kandidat k : daftarKandidat) {
            gridKartu.add(buatKartuKandidat(k));
        }

        JScrollPane scroll = new JScrollPane(gridKartu);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Theme.WARNA_LATAR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        konten.add(scroll, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartuKandidat(Kandidat kandidat) {
        Theme.PanelBulat kartu = new Theme.PanelBulat(16, Color.WHITE, Theme.WARNA_GARIS);
        kartu.setLayout(new BorderLayout(0, 12));
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        Theme.FotoKandidatBox foto = new Theme.FotoKandidatBox(kandidat, 280, 165, 12);

        JPanel tengah = new JPanel(new BorderLayout(0, 6));
        tengah.setOpaque(false);

        JLabel lblNama = Theme.label(kandidat.getNamaKetua(), new Font("SansSerif", Font.BOLD, 16), Theme.WARNA_TEKS);

        String teksVisi = (kandidat.getVisi() == null || kandidat.getVisi().isEmpty())
                ? "Visi belum diisi." : kandidat.getVisi();
        JLabel lblVisi = new JLabel("<html><body style='width:245px;line-height:1.25;'>"
                + escapeHtml(teksVisi) + "</body></html>");
        lblVisi.setFont(Theme.FONT_DESC);
        lblVisi.setForeground(Theme.ABU);
        lblVisi.setVerticalAlignment(SwingConstants.TOP);

        tengah.add(lblNama, BorderLayout.NORTH);
        tengah.add(lblVisi, BorderLayout.CENTER);

        Theme.TombolBulat btnDetail = new Theme.TombolBulat(
                "Lihat Visi, Misi & Rekap Kerja", Color.WHITE, new Color(241, 245, 249),
                Theme.NAVY, Theme.WARNA_GARIS, 10);
        btnDetail.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDetail.setPreferredSize(new Dimension(100, 38));
        btnDetail.addActionListener(e -> tampilkanDetailKandidat(kandidat));

        kartu.add(foto, BorderLayout.NORTH);
        kartu.add(tengah, BorderLayout.CENTER);
        kartu.add(btnDetail, BorderLayout.SOUTH);
        return kartu;
    }

    private void tampilkanDetailKandidat(Kandidat kandidat) {
        containerDetail.removeAll();

        // BorderLayout agar ukuran kartu kiri tetap stabil dan tidak gerak/mengecil saat dirender ulang
        JPanel pembungkus = new JPanel(new BorderLayout(22, 0));
        pembungkus.setBackground(Theme.WARNA_LATAR);
        pembungkus.setBorder(BorderFactory.createEmptyBorder(26, 60, 28, 60));

        // Kolom kiri (lebar terkunci 300px)
        Theme.PanelBulat kartuKiri = new Theme.PanelBulat(16, Color.WHITE, Theme.WARNA_GARIS);
        kartuKiri.setLayout(new BorderLayout(0, 14));
        kartuKiri.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        kartuKiri.setPreferredSize(new Dimension(300, 420));
        kartuKiri.setMinimumSize(new Dimension(300, 380));

        Theme.FotoKandidatBox foto = new Theme.FotoKandidatBox(kandidat, 268, 220, 12);

        JPanel infoKandidat = new JPanel(new GridLayout(2, 1, 0, 4));
        infoKandidat.setOpaque(false);

        JLabel lblNama = Theme.label(kandidat.getNamaKetua(), new Font("SansSerif", Font.BOLD, 17), Theme.WARNA_TEKS);
        lblNama.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel lblJabatan = Theme.desc("Calon Ketua HMIF");
        lblJabatan.setHorizontalAlignment(SwingConstants.CENTER);

        infoKandidat.add(lblNama);
        infoKandidat.add(lblJabatan);

        Theme.TombolBulat btnKembaliDaftar = new Theme.TombolBulat(
                "\u2190  Kembali ke daftar paslon", Theme.BIRU, Theme.BIRU_HOVER, Color.WHITE, Theme.BIRU, 10);
        btnKembaliDaftar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnKembaliDaftar.setPreferredSize(new Dimension(260, 40));
        btnKembaliDaftar.addActionListener(e -> cardLayout.show(panelUtama, "DAFTAR"));

        JPanel bawahKiri = new JPanel(new BorderLayout(0, 14));
        bawahKiri.setOpaque(false);
        bawahKiri.add(infoKandidat, BorderLayout.NORTH);
        bawahKiri.add(btnKembaliDaftar, BorderLayout.SOUTH);

        kartuKiri.add(foto, BorderLayout.CENTER);
        kartuKiri.add(bawahKiri, BorderLayout.SOUTH);

        // Kolom kanan: Visi, Misi, dan Rekap Kerja Pengurus HMIF
        Theme.PanelBulat kartuKanan = new Theme.PanelBulat(16, Color.WHITE, Theme.WARNA_GARIS);
        kartuKanan.setLayout(new BorderLayout());
        kartuKanan.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel isiDetail = new JPanel();
        isiDetail.setLayout(new BoxLayout(isiDetail, BoxLayout.Y_AXIS));
        isiDetail.setBackground(Color.WHITE);

        isiDetail.add(buatBagianDetail("Visi", kandidat.getVisi(), false));
        isiDetail.add(buatGarisPemisah());
        isiDetail.add(buatBagianDetail("Misi", kandidat.getMisi(), true));
        isiDetail.add(buatGarisPemisah());
        isiDetail.add(buatBagianDetail("Rekap Kerja Selama Pengurus HMIF", kandidat.getRekapKerjaNyata(), true));
        isiDetail.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(isiDetail);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        kartuKanan.add(scroll, BorderLayout.CENTER);

        pembungkus.add(kartuKiri, BorderLayout.WEST);
        pembungkus.add(kartuKanan, BorderLayout.CENTER);

        containerDetail.add(pembungkus, BorderLayout.CENTER);
        cardLayout.show(panelUtama, "DETAIL");
        containerDetail.revalidate();
        containerDetail.repaint();
    }

    private Component buatGarisPemisah() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        wrap.setBorder(BorderFactory.createEmptyBorder(10, 0, 12, 0));
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.WARNA_GARIS);
        wrap.add(sep, BorderLayout.CENTER);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrap;
    }

    private JPanel buatBagianDetail(String judul, String isi, boolean daftarBaris) {
        JPanel seksi = new JPanel(new BorderLayout(0, 8));
        seksi.setOpaque(false);
        seksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJudul = Theme.label(judul, new Font("SansSerif", Font.BOLD, 16), Theme.WARNA_TEKS);
        seksi.add(lblJudul, BorderLayout.NORTH);

        String bersih = (isi == null || isi.trim().isEmpty()) ? "-" : isi.trim();
        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 6));
        daftar.setOpaque(false);
        if (daftarBaris && bersih.contains("\n")) {
            for (String baris : bersih.split("\\r?\\n")) {
                if (!baris.trim().isEmpty()) {
                    JLabel lblBaris = new JLabel("<html><body style='width:420px;line-height:1.35;'>\u2022  "
                            + escapeHtml(baris.trim()) + "</body></html>");
                    lblBaris.setFont(Theme.FONT_SUBJUDUL);
                    lblBaris.setForeground(Theme.ABU);
                    daftar.add(lblBaris);
                }
            }
        } else {
            JLabel lblTeks = new JLabel("<html><body style='width:420px;line-height:1.35;'>"
                    + escapeHtml(bersih) + "</body></html>");
            lblTeks.setFont(Theme.FONT_SUBJUDUL);
            lblTeks.setForeground(Theme.ABU);
            daftar.add(lblTeks);
        }
        seksi.add(daftar, BorderLayout.CENTER);
        seksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, seksi.getPreferredSize().height + 24));
        return seksi;
    }

    private static String escapeHtml(String teks) {
        return teks.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setBackground(Theme.WARNA_LATAR);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 22, 24));

        btnMulai = new Theme.TombolBulat(
                "Mulai memilih", Theme.KUNING, Theme.KUNING_HOVER, Theme.NAVY, Theme.KUNING, 10);
        btnMulai.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnMulai.setPreferredSize(new Dimension(190, 42));
        btnMulai.setEnabled(!daftarKandidat.isEmpty());
        btnMulai.addActionListener(e -> {
            if (aksiMulai != null) {
                aksiMulai.run();
            }
        });

        JPanel bungkusTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        bungkusTombol.setOpaque(false);
        bungkusTombol.add(btnMulai);

        lblInfo = Theme.desc("Waktu memilih " + formatDurasi(durasiDetik));
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);

        footer.add(bungkusTombol, BorderLayout.CENTER);
        footer.add(lblInfo, BorderLayout.SOUTH);
        return footer;
    }

    private String formatDurasi(int detik) {
        int menit = detik / 60;
        int sisa = detik % 60;
        if (sisa == 0) {
            return menit + " menit";
        }
        if (menit == 0) {
            return sisa + " detik";
        }
        return menit + " menit " + sisa + " detik";
    }

    private static class ScrollableGrid extends JPanel implements Scrollable {
        ScrollableGrid(int cols, int hgap, int vgap) {
            super(new GridLayout(0, cols, hgap, vgap));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
