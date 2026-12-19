import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class HasilGrafikPanel extends JPanel {

    private static final Color[] WARNA_BATANG = {
        Theme.BIRU,
        Theme.KUNING,
        new Color(14, 116, 144),
        new Color(79, 70, 229),
        new Color(22, 163, 74)
    };
    private static final Color GARIS_GRID = new Color(226, 232, 240);

    private final VotingService votingService;
    private final int idPemilihan;
    private List<Kandidat> daftarKandidat;
    private String judulGrafik = "Grafik Perolehan Suara";

    public HasilGrafikPanel(VotingService votingService, int idPemilihan) {
        this.votingService = votingService;
        this.idPemilihan = idPemilihan;
        this.daftarKandidat = new ArrayList<>();
        initPanel();
        perbaruiData();
    }

    public HasilGrafikPanel(List<Kandidat> daftarKandidat) {
        this.votingService = null;
        this.idPemilihan = 0;
        this.daftarKandidat = (daftarKandidat != null) ? new ArrayList<>(daftarKandidat) : new ArrayList<>();
        initPanel();
    }

    private void initPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 280));
        setMinimumSize(new Dimension(280, 220));
    }

    public void setJudulGrafik(String judulGrafik) {
        if (judulGrafik != null && !judulGrafik.trim().isEmpty()) {
            this.judulGrafik = judulGrafik.trim();
            repaint();
        }
    }

    public final void perbaruiData() {
        if (votingService != null) {
            List<Kandidat> sumber = votingService.getKandidatPemilihan(idPemilihan);
            List<Kandidat> salinan = new ArrayList<>();
            for (Kandidat k : sumber) {
                int suara = votingService.hitungSuaraPerKandidat(k.getIdKandidat());
                salinan.add(new Kandidat(
                        k.getIdKandidat(),
                        k.getIdPemilihan(),
                        k.getNomorUrut(),
                        k.getNamaKetua(),
                        k.getVisi(),
                        k.getMisi(),
                        k.getRekapKerjaNyata(),
                        k.getFotoPath(),
                        suara));
            }
            this.daftarKandidat = salinan;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Kartu putih membulat
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16));
        g2.setColor(Theme.WARNA_GARIS);
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, 16, 16));

        int padX = 24;
        int padTop = 18;

        // Judul grafik
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(Theme.NAVY);
        FontMetrics fmJudul = g2.getFontMetrics();
        g2.drawString(judulGrafik, padX, padTop + fmJudul.getAscent());

        if (daftarKandidat == null || daftarKandidat.isEmpty()) {
            g2.setFont(Theme.FONT_DESC);
            g2.setColor(Theme.ABU);
            String kosong = "Belum ada data pasangan calon.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(kosong, (w - fm.stringWidth(kosong)) / 2, h / 2);
            g2.dispose();
            return;
        }

        // Area plot grafik batang
        int plotLeft = padX + 10;
        int plotRight = w - padX - 10;
        int plotTop = padTop + 44;
        int plotBottom = h - 42;
        int plotW = Math.max(80, plotRight - plotLeft);
        int plotH = Math.max(60, plotBottom - plotTop);

        int maxSuara = 0;
        for (Kandidat k : daftarKandidat) {
            maxSuara = Math.max(maxSuara, k.getJumlahSuara());
        }
        int skalaMax = Math.max(1, maxSuara);

        // Garis dasar & grid tipis
        Stroke strokeAsli = g2.getStroke();
        Stroke strokePutus = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 4f}, 0f);
        int langkahGrid = 3;
        for (int i = 1; i <= langkahGrid; i++) {
            int y = plotBottom - (int) Math.round(plotH * (i / (double) langkahGrid));
            g2.setColor(GARIS_GRID);
            g2.setStroke(strokePutus);
            g2.drawLine(plotLeft, y, plotRight, y);
        }
        g2.setStroke(strokeAsli);
        g2.setColor(new Color(148, 163, 184));
        g2.drawLine(plotLeft, plotBottom, plotRight, plotBottom);

        // Batang per paslon: hanya batang, label Paslon XX, dan jumlah di atas batang
        int jumlahPaslon = daftarKandidat.size();
        int lebarSlot = plotW / jumlahPaslon;
        int lebarBatang = Math.max(28, Math.min(72, (int) (lebarSlot * 0.52)));

        for (int i = 0; i < jumlahPaslon; i++) {
            Kandidat k = daftarKandidat.get(i);
            int suara = Math.max(0, k.getJumlahSuara());
            int tinggiBatang = (maxSuara == 0) ? 0
                    : (int) Math.round((suara / (double) skalaMax) * (plotH - 22));
            if (suara > 0 && tinggiBatang < 10) {
                tinggiBatang = 10;
            }

            int xTengah = plotLeft + (i * lebarSlot) + (lebarSlot / 2);
            int xBatang = xTengah - (lebarBatang / 2);
            int yBatang = plotBottom - tinggiBatang;

            Color warna = WARNA_BATANG[i % WARNA_BATANG.length];
            g2.setColor(warna);
            if (tinggiBatang > 0) {
                g2.fill(new RoundRectangle2D.Double(xBatang, yBatang, lebarBatang, tinggiBatang + 4, 10, 10));
                g2.fillRect(xBatang, Math.max(yBatang, plotBottom - 4), lebarBatang, Math.min(4, tinggiBatang));
            } else {
                g2.fillRoundRect(xBatang, plotBottom - 3, lebarBatang, 3, 3, 3);
            }

            // Jumlah suara (angka saja, bukan persen) di atas masing-masing batang
            String teksJumlah = String.valueOf(suara);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(Theme.NAVY);
            FontMetrics fmNilai = g2.getFontMetrics();
            int yNilai = Math.max(plotTop + fmNilai.getAscent(), yBatang - 7);
            g2.drawString(teksJumlah, xTengah - fmNilai.stringWidth(teksJumlah) / 2, yNilai);

            // Label Paslon di bawah batang
            String labelPaslon = String.format("Paslon %02d", k.getNomorUrut());
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(Theme.NAVY);
            FontMetrics fmPaslon = g2.getFontMetrics();
            g2.drawString(labelPaslon, xTengah - fmPaslon.stringWidth(labelPaslon) / 2, plotBottom + 22);
        }

        g2.dispose();
    }
}
