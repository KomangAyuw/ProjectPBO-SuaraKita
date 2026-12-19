import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class AnggotaHomeFrame extends JPanel {
    private static final Color LATAR_PENTING = new Color(250, 246, 238);
    private static final Color AKSEN_PENTING = new Color(180, 125, 62);
    private static final Color TEKS_PENTING = new Color(105, 74, 38);
    private static final Color HIJAU_STATUS = new Color(22, 163, 74);
    private static final Color LATAR_NOMOR = new Color(241, 245, 249);
    private static final Color GARIS_NOMOR = new Color(203, 213, 225);

    private final Anggota anggota;
    private final PemilihanService pemilihanService;
    private final int idPemilihan;

    private final JLabel lblPemilihanNilai = new JLabel();
    private final JLabel lblStatusHakPilih = new JLabel();
    private final Theme.PillLabel pillTimerSesi = new Theme.PillLabel("", Theme.PILL_BIRU_MUDA, Theme.BIRU, 12);
    private final Theme.TombolBulat btnProfil = new Theme.TombolBulat(
            "Mulai Sesi Pemilihan", Theme.BIRU, Theme.BIRU_HOVER, Color.WHITE, Theme.BIRU, 10);
    private final Theme.TombolBulat btnHasil = new Theme.TombolBulat(
            "Lihat Hasil Pemilihan", Color.WHITE, new Color(241, 245, 249), Theme.NAVY, Theme.WARNA_GARIS, 10);
    private JButton btnKeluar;

    private Timer timerSesi;
    private long batasWaktuSesiNanos;
    private Runnable aksiWaktuHabis;
    private Runnable aksiKeluar;
    private boolean waktuHabisDiproses = false;

    public AnggotaHomeFrame(Anggota anggota, PemilihanService pemilihanService, int idPemilihan) {
        this.pemilihanService = pemilihanService;
        this.idPemilihan = idPemilihan;
        this.anggota = anggota;

        Pemilihan pemilihan = pemilihanService.cariPemilihan(idPemilihan);
        String namaPemilihan = (pemilihan != null) ? pemilihan.getNamaPemilihan() : "Pemilihan";
        String jadwal = (pemilihan != null) ? pemilihan.getRingkasanJadwal() : "-";
        int durasiDetik = (pemilihan != null) ? pemilihan.getDurasiMemilih() : 120;
        String durasiTeks = formatDurasi(durasiDetik);

        pillTimerSesi.setVisible(false);
        btnKeluar = Theme.buatTombolKeluar(() -> {
            hentikanTimerSesi();
            if (aksiKeluar != null) {
                aksiKeluar.run();
            }
        });
        btnKeluar.setEnabled(false);

        setLayout(new BorderLayout());
        setBackground(Theme.WARNA_LATAR);
        add(Theme.buatBanner(
                namaPemilihan,
                anggota.getNama() + " \u00B7 " + anggota.getNra(),
                pillTimerSesi,
                btnKeluar), BorderLayout.NORTH);

        // Area tengah dengan kartu putih utama
        JPanel pembungkusTengah = new JPanel(new GridBagLayout());
        pembungkusTengah.setBackground(Theme.WARNA_LATAR);
        pembungkusTengah.setBorder(BorderFactory.createEmptyBorder(28, 44, 32, 44));

        Theme.PanelBulat kartuUtama = new Theme.PanelBulat(18, Color.WHITE, Theme.WARNA_GARIS);
        kartuUtama.setLayout(new GridBagLayout());
        kartuUtama.setBorder(BorderFactory.createEmptyBorder(34, 36, 34, 36));

        GridBagConstraints col = new GridBagConstraints();
        col.gridy = 0;
        col.fill = GridBagConstraints.BOTH;
        col.weighty = 1.0;

        col.gridx = 0;
        col.weightx = 0.52;
        col.insets = new Insets(0, 0, 0, 28);
        kartuUtama.add(buatKolomKiri(jadwal, durasiTeks), col);

        col.gridx = 1;
        col.weightx = 0.48;
        col.insets = new Insets(0, 0, 0, 0);
        kartuUtama.add(buatKolomKanan(durasiTeks), col);

        GridBagConstraints gbcRoot = new GridBagConstraints();
        gbcRoot.fill = GridBagConstraints.BOTH;
        gbcRoot.weightx = 1.0;
        gbcRoot.weighty = 1.0;
        pembungkusTengah.add(kartuUtama, gbcRoot);

        add(pembungkusTengah, BorderLayout.CENTER);

        btnProfil.setEnabled(false);
        btnHasil.setVisible(false);
        btnHasil.setEnabled(false);
        perbaruiStatus();
    }

    private JPanel buatKolomKiri(String jadwal, String durasiTeks) {
        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel lblSapaan = Theme.label("Selamat datang, " + anggota.getNama(),
                new Font("SansSerif", Font.BOLD, 24), Theme.NAVY);
        JLabel lblNra = Theme.desc("NRA: " + anggota.getNra());
        lblStatusHakPilih.setFont(Theme.FONT_DESC);
        lblStatusHakPilih.setForeground(Theme.ABU);

        JPanel blokJudul = new JPanel(new GridLayout(0, 1, 0, 4));
        blokJudul.setOpaque(false);
        blokJudul.add(lblSapaan);
        blokJudul.add(lblNra);
        blokJudul.add(lblStatusHakPilih);

        JPanel barisStatusPem = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisStatusPem.setOpaque(false);
        JLabel lblJudulStatusPem = Theme.label("Status pemilihan:", new Font("SansSerif", Font.BOLD, 13), Theme.WARNA_TEKS);
        lblPemilihanNilai.setFont(new Font("SansSerif", Font.BOLD, 13));
        barisStatusPem.add(lblJudulStatusPem);
        barisStatusPem.add(Box.createHorizontalStrut(6));
        barisStatusPem.add(lblPemilihanNilai);

        JLabel lblJadwal = Theme.desc(jadwal);
        JPanel blokStatus = new JPanel(new GridLayout(0, 1, 0, 4));
        blokStatus.setOpaque(false);
        blokStatus.add(barisStatusPem);
        blokStatus.add(lblJadwal);

        PanelPenting kotakPenting = new PanelPenting(
                "<html><body style='width:265px;line-height:1.35;'><b>Penting:</b> Ketika Anda menekan tombol di bawah, "
                        + "Anda akan masuk ke sesi pemungutan suara dengan batas waktu " + durasiTeks
                        + " berjalan mundur (termasuk untuk membaca visi-misi paslon dan memilih).</body></html>");

        btnProfil.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnProfil.setPreferredSize(new Dimension(200, 44));
        btnHasil.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnHasil.setPreferredSize(new Dimension(200, 40));

        JPanel blokTombol = new JPanel(new GridLayout(0, 1, 0, 10));
        blokTombol.setOpaque(false);
        blokTombol.add(btnProfil);
        blokTombol.add(btnHasil);

        g.gridy = 0;
        g.insets = new Insets(0, 0, 18, 0);
        kiri.add(blokJudul, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 18, 0);
        kiri.add(blokStatus, g);

        g.gridy = 2;
        g.insets = new Insets(0, 0, 22, 0);
        kiri.add(kotakPenting, g);

        g.gridy = 3;
        g.insets = new Insets(0, 0, 0, 0);
        kiri.add(blokTombol, g);

        g.gridy = 4;
        g.weighty = 1.0;
        g.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        kiri.add(spacer, g);

        return kiri;
    }

    private JPanel buatKolomKanan(String durasiTeks) {
        Theme.PanelBulat kartuTataCara = new Theme.PanelBulat(14, Color.WHITE, Theme.WARNA_GARIS);
        kartuTataCara.setLayout(new BorderLayout(0, 16));
        kartuTataCara.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel lblJudulTata = Theme.label("Tata Cara Pemilihan",
                new Font("SansSerif", Font.BOLD, 16), Theme.WARNA_TEKS);
        kartuTataCara.add(lblJudulTata, BorderLayout.NORTH);

        String[] langkah = {
                "Klik tombol 'Mulai Sesi Pemilihan' untuk masuk bilik suara.",
                "Waktu berjalan mundur " + durasiTeks + " dimulai saat sesi dibuka.",
                "Pelajari visi, misi, dan kontribusi pasangan calon secara singkat.",
                "Tentukan pilihan Anda pada pasangan calon yang tersedia.",
                "Klik 'Ya, kirim suara' sebelum waktu habis untuk menyelesaikan."
        };

        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 12));
        daftar.setOpaque(false);
        for (int i = 0; i < langkah.length; i++) {
            daftar.add(buatBarisLangkah(i + 1, langkah[i]));
        }
        kartuTataCara.add(daftar, BorderLayout.CENTER);
        return kartuTataCara;
    }

    private JPanel buatBarisLangkah(int nomor, String teks) {
        JPanel baris = new JPanel(new GridBagLayout());
        baris.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.NORTHWEST;

        g.gridx = 0;
        g.weightx = 0;
        g.insets = new Insets(2, 0, 0, 14);
        baris.add(new NomorBulat(nomor), g);

        JLabel lblTeks = new JLabel("<html><body style='width:225px;line-height:1.35;'>"
                + teks + "</body></html>");
        lblTeks.setFont(Theme.FONT_DESC);
        lblTeks.setForeground(Theme.WARNA_TEKS);

        g.gridx = 1;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 0, 0, 0);
        baris.add(lblTeks, g);
        return baris;
    }

    private String formatDurasi(int detik) {
        if (detik % 60 == 0) {
            return (detik / 60) + " menit";
        }
        return detik + " detik";
    }

    public void setBatasWaktuSesi(long batasWaktuNanos, Runnable aksiWaktuHabis) {
        hentikanTimerSesi();
        this.batasWaktuSesiNanos = batasWaktuNanos;
        this.aksiWaktuHabis = aksiWaktuHabis;
        this.waktuHabisDiproses = false;
        if (batasWaktuNanos <= 0 || anggota.isSudahMemilih() || !anggota.dapatMemilih()) {
            pillTimerSesi.setVisible(false);
            return;
        }
        pillTimerSesi.setVisible(true);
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
        pillTimerSesi.setText("");
        pillTimerSesi.setVisible(false);
    }

    private void perbaruiTimerSesi() {
        if (waktuHabisDiproses || batasWaktuSesiNanos <= 0) {
            return;
        }
        if (anggota.isSudahMemilih()) {
            hentikanTimerSesi();
            return;
        }
        long nanos = batasWaktuSesiNanos - System.nanoTime();
        long sisa = nanos <= 0 ? 0 : (nanos + 999999999L) / 1000000000L;
        pillTimerSesi.setText(String.format("Sisa waktu %02d:%02d", sisa / 60, sisa % 60));
        if (sisa <= 60) {
            pillTimerSesi.setWarnaLatar(Theme.PILL_KUNING_MUDA);
            pillTimerSesi.setForeground(Theme.TEKS_KUNING_TUA);
        } else {
            pillTimerSesi.setWarnaLatar(Theme.PILL_BIRU_MUDA);
            pillTimerSesi.setForeground(Theme.BIRU);
        }
        if (sisa == 0 && isShowing()) {
            waktuHabisDiproses = true;
            hentikanTimerSesi();
            if (aksiWaktuHabis != null) {
                aksiWaktuHabis.run();
            }
        }
    }

    public final void perbaruiStatus() {
        Pemilihan.Status st = pemilihanService.getStatus(idPemilihan);
        Color warna = (st == Pemilihan.Status.DIBUKA) ? HIJAU_STATUS
                : (st == Pemilihan.Status.BELUM_DIMULAI ? new Color(180, 83, 9) : Theme.MERAH);
        String teksSt = (st != null) ? st.name() : "-";
        lblPemilihanNilai.setText(teksSt);
        lblPemilihanNilai.setForeground(warna);

        lblStatusHakPilih.setText(anggota.isSudahMemilih()
                ? "Status hak pilih: Sudah digunakan"
                : (anggota.isBerhakMemilih() ? "Status hak pilih: Aktif" : "Status hak pilih: Tidak aktif"));
        if (anggota.isSudahMemilih()) {
            hentikanTimerSesi();
        }
    }

    public void setAksiProfil(Runnable aksi) {
        btnProfil.setEnabled(aksi != null);
        for (java.awt.event.ActionListener l : btnProfil.getActionListeners()) btnProfil.removeActionListener(l);
        if (aksi != null) btnProfil.addActionListener(e -> aksi.run());
    }

    public void setAksiHasil(boolean hasilDirilis, Runnable aksi) {
        boolean tampil = hasilDirilis && aksi != null;
        btnHasil.setVisible(tampil);
        btnHasil.setEnabled(tampil);
        for (java.awt.event.ActionListener l : btnHasil.getActionListeners()) btnHasil.removeActionListener(l);
        if (tampil) btnHasil.addActionListener(e -> aksi.run());
    }

    public void setAksiKeluar(Runnable aksi) {
        this.aksiKeluar = aksi;
        btnKeluar.setEnabled(aksi != null);
    }

    private static class PanelPenting extends JPanel {
        PanelPenting(String htmlTeks) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 16));

            JLabel lbl = new JLabel(htmlTeks);
            lbl.setFont(Theme.FONT_DESC);
            lbl.setForeground(TEKS_PENTING);
            add(lbl, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 10, 10);
            g2.setColor(LATAR_PENTING);
            g2.fill(round);

            // Garis aksen kiri
            g2.setClip(round);
            g2.setColor(AKSEN_PENTING);
            g2.fillRect(0, 0, 4, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class NomorBulat extends JComponent {
        private final String teks;

        NomorBulat(int nomor) {
            this.teks = String.valueOf(nomor);
            setPreferredSize(new Dimension(26, 26));
            setMinimumSize(new Dimension(26, 26));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LATAR_NOMOR);
            g2.fillOval(0, 0, 25, 25);
            g2.setColor(GARIS_NOMOR);
            g2.drawOval(0, 0, 25, 25);

            g2.setColor(Theme.ABU);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, (26 - fm.stringWidth(teks)) / 2,
                    ((26 - fm.getHeight()) / 2) + fm.getAscent());
            g2.dispose();
        }
    }
}
