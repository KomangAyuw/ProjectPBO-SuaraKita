import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class CSVImporter {
    private CSVImporter() {}

    public record Baris(String nra, String nama, String masalah) {}
    public record Hasil(List<Baris> baris, List<Anggota> valid) {}

    public static Hasil baca(Path file) throws IOException {
        String teks = Files.readString(file).replaceFirst("^\uFEFF", "")
                .replace("\r\n", "\n").replace('\r', '\n').stripLeading();
        String awal = teks.lines().findFirst().orElse("");
        char pemisah = awal.contains(";") ? ';' : ',';
        List<List<String>> isi = urai(teks, pemisah);
        if (isi.isEmpty()) throw new IOException("File CSV kosong.");
        List<String> header = isi.get(0).stream()
                .map(s -> s.trim().toLowerCase(Locale.ROOT).replace('_', ' '))
                .map(s -> s.equals("nama lengkap") ? "nama" : s).toList();
        int n = header.indexOf("nra");
        int m = header.indexOf("nama");
        if (n < 0 || m < 0 || header.lastIndexOf("nra") != n || header.lastIndexOf("nama") != m)
            throw new IOException("Gunakan satu kolom NRA dan pilih salah satu kolom Nama atau Nama Lengkap.");
        Set<String> unik = new HashSet<>();
        List<Baris> baris = new ArrayList<>();
        List<Anggota> valid = new ArrayList<>();
        for (int i = 1; i < isi.size(); i++) {
            List<String> data = isi.get(i);
            String nra = n < data.size() ? data.get(n).trim().toUpperCase(Locale.ROOT) : "";
            String nama = m < data.size() ? data.get(m).trim() : "";
            String masalah = "";
            if (data.size() != header.size()) masalah = "Jumlah kolom berbeda";
            else if (nra.isBlank() || nama.isBlank()) masalah = "Data kosong";
            else if (nra.length() > 30 || nama.length() > 100) masalah = "Data terlalu panjang";
            else if (!unik.add(nra)) masalah = "NRA duplikat di file";
            else valid.add(new Anggota(nra, nama));
            baris.add(new Baris(nra, nama, masalah));
        }
        return new Hasil(List.copyOf(baris), List.copyOf(valid));
    }

    // Kolom dalam tanda kutip dapat memuat pemisah, baris baru, dan kutip ganda.
    private static List<List<String>> urai(String teks, char pemisah) throws IOException {
        List<List<String>> hasil = new ArrayList<>();
        List<String> baris = new ArrayList<>();
        StringBuilder nilai = new StringBuilder();
        boolean kutip = false, ditutup = false;
        for (int i = 0; i <= teks.length(); i++) {
            char c = i == teks.length() ? '\n' : teks.charAt(i);
            if (kutip) {
                if (c != '"') nilai.append(c);
                else if (i + 1 < teks.length() && teks.charAt(i + 1) == '"') {
                    nilai.append('"');
                    i++;
                } else {
                    kutip = false;
                    ditutup = true;
                }
            } else if (c == pemisah || c == '\n') {
                baris.add(nilai.toString());
                nilai.setLength(0);
                ditutup = false;
                if (c == '\n') {
                    if (baris.size() > 1 || !baris.get(0).isBlank()) hasil.add(baris);
                    baris = new ArrayList<>();
                }
            } else if (ditutup) {
                if (!Character.isWhitespace(c)) throw new IOException("Karakter setelah tanda kutip tidak valid.");
            } else if (c == '"' && nilai.toString().isBlank()) {
                nilai.setLength(0);
                kutip = true;
            } else if (c == '"') throw new IOException("Tanda kutip tidak valid.");
            else nilai.append(c);
        }
        if (kutip) throw new IOException("Tanda kutip CSV belum ditutup.");
        return hasil;
    }
}
