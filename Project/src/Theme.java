import java.awt.*;
import javax.swing.*;

public class Theme {
    static Color NAVY = new Color(13, 31, 107);
    static Color BIRU = new Color(24, 59, 181);
    static Color KUNING = new Color(245, 197, 24);
    static Color WARNA_LATAR = new Color(230, 246, 251);
    static Color WARNA_GARIS = new Color(220, 226, 238);
    static Color WARNA_TEKS = new Color(15, 23, 42);
    static Color ABU = new Color(100, 116, 139);
    static Color AREA_FOTO = new Color(235, 240, 250);

    static Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 24);
    static Font FONT_SUBJUDUL = new Font("SansSerif", Font.PLAIN, 13);
    static Font FONT_NAMA = new Font("SansSerif", Font.BOLD, 15);
    static Font FONT_DESC = new Font("SansSerif", Font.PLAIN, 12);
    static Font FONT_BADGE = new Font("SansSerif", Font.BOLD, 13);
    static Font FONT_TOMBOL = new Font("SansSerif", Font.BOLD, 14);

    static JLabel judul(String teks) {
        return label(teks, FONT_JUDUL, NAVY);
    }

    static JLabel subjudul(String teks) {
        return label(teks, FONT_SUBJUDUL, ABU);
    }

    static JLabel nama(String teks) {
        return label(teks, FONT_NAMA, WARNA_TEKS);
    }

    static JLabel desc(String teks) {
        return label(teks, FONT_DESC, ABU);
    }

    static JLabel badge(String teks) {
        JLabel l = label(teks, FONT_BADGE, Color.WHITE);
        l.setOpaque(true);
        l.setBackground(NAVY);
        return l;
    }

    static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }
}
