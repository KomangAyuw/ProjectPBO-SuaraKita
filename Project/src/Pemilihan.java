import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Pemilihan {

    public enum Mode {
        OTOMATIS, MANUAL;

        public static Mode dariDb(String teks) {
            return valueOf(teks.trim().toUpperCase());
        }

        public String keDb() {
            return name().toLowerCase();
        }
    }

    public enum Status {
        BELUM_DIMULAI, DIBUKA, DITUTUP;

        public static Status dariDb(String teks) {
            return valueOf(teks.trim().toUpperCase());
        }

        public String keDb() {
            return name().toLowerCase();
        }
    }

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int idPemilihan;
    private String namaPemilihan;
    private String periode;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private int durasiMemilih;
    private Status status;
    private Mode modeStatus;
    private boolean hasilDirilis;
    private LocalDateTime waktuRilis;
    private int maksPercobaan;

    public Pemilihan() {
        this.modeStatus = Mode.OTOMATIS;
        this.status = Status.BELUM_DIMULAI;
        this.durasiMemilih = 300;       // 5 menit
        this.maksPercobaan = 3;
        this.hasilDirilis = false;
    }

    public Pemilihan(String namaPemilihan, String periode,
                     LocalDateTime waktuMulai, LocalDateTime waktuSelesai, int durasiMemilih) {
        this();
        setNamaPemilihan(namaPemilihan);
        setPeriode(periode);
        aturJadwal(waktuMulai, waktuSelesai);
        setDurasiMemilih(durasiMemilih);
    }

    // Untuk data dari database.
    public Pemilihan(int idPemilihan, String namaPemilihan, String periode,
                     LocalDateTime waktuMulai, LocalDateTime waktuSelesai, int durasiMemilih,
                     Status status, Mode modeStatus, boolean hasilDirilis, LocalDateTime waktuRilis) {
        this();
        setIdPemilihan(idPemilihan);
        setNamaPemilihan(namaPemilihan);
        setPeriode(periode);
        this.waktuMulai = waktuMulai;
        this.waktuSelesai = waktuSelesai;
        setDurasiMemilih(durasiMemilih);
        setStatus(status);
        setModeStatus(modeStatus);
        this.hasilDirilis = hasilDirilis;
        this.waktuRilis = waktuRilis;
    }

    public int getIdPemilihan() {
        return idPemilihan;
    }

    public void setIdPemilihan(int idPemilihan) {
        if (idPemilihan >= 0) {
            this.idPemilihan = idPemilihan;
        } else {
            System.out.println("ID pemilihan tidak boleh negatif!");
        }
    }

    public String getNamaPemilihan() {
        return namaPemilihan;
    }

    public void setNamaPemilihan(String namaPemilihan) {
        if (namaPemilihan != null && !namaPemilihan.trim().isEmpty()) {
            this.namaPemilihan = namaPemilihan.trim();
        } else {
            System.out.println("Nama pemilihan tidak boleh kosong!");
        }
    }

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        if (periode != null && !periode.trim().isEmpty()) {
            this.periode = periode.trim();
        } else {
            System.out.println("Periode tidak boleh kosong!");
        }
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    // Cara mengubah jadwal: dua waktu divalidasi bersamaan (chk_jadwal: selesai > mulai).
    public boolean aturJadwal(LocalDateTime mulai, LocalDateTime selesai) {
        if (mulai == null || selesai == null) {
            System.out.println("Waktu mulai dan waktu selesai wajib diisi!");
            return false;
        }
        if (!selesai.isAfter(mulai)) {
            System.out.println("Waktu selesai harus setelah waktu mulai!");
            return false;
        }
        this.waktuMulai = mulai;
        this.waktuSelesai = selesai;
        return true;
    }

    public int getDurasiMemilih() {
        return durasiMemilih;
    }

    public void setDurasiMemilih(int durasiMemilih) {
        if (durasiMemilih > 0) {
            this.durasiMemilih = durasiMemilih;
        } else {
            System.out.println("Durasi memilih harus lebih dari 0 detik!");
        }
    }

    public Status getStatusTersimpan() {
        return status;
    }

    public void setStatus(Status status) {
        if (status != null) {
            this.status = status;
        } else {
            System.out.println("Status pemilihan tidak boleh kosong!");
        }
    }

    public Mode getModeStatus() {
        return modeStatus;
    }

    public void setModeStatus(Mode modeStatus) {
        if (modeStatus != null) {
            this.modeStatus = modeStatus;
        } else {
            System.out.println("Mode status tidak boleh kosong!");
        }
    }

    public boolean isHasilDirilis() {
        return hasilDirilis;
    }

    public LocalDateTime getWaktuRilis() {
        return waktuRilis;
    }

    public int getMaksPercobaan() {
        return maksPercobaan;
    }

    public void setMaksPercobaan(int maksPercobaan) {
        if (maksPercobaan > 0) {
            this.maksPercobaan = maksPercobaan;
        } else {
            System.out.println("Batas percobaan harus lebih dari 0!");
        }
    }

    // ---------- kontrol manual oleh admin ----------

    public void bukaManual() {
        this.modeStatus = Mode.MANUAL;
        this.status = Status.DIBUKA;
    }

    public void tutupManual() {
        this.modeStatus = Mode.MANUAL;
        this.status = Status.DITUTUP;
    }

    public void kembaliKeJadwal(LocalDateTime sekarang) {
        this.modeStatus = Mode.OTOMATIS;
        sinkronkanStatus(sekarang);
    }

    // ---------- status dan aturan ----------

    // 'sekarang' diberikan dari luar agar bisa memakai jam server database (SELECT NOW()).
    public Status getStatus(LocalDateTime sekarang) {
        if (modeStatus == Mode.MANUAL) {
            return status;
        }
        if (sekarang == null || waktuMulai == null || waktuSelesai == null) {
            return Status.BELUM_DIMULAI;
        }
        if (sekarang.isBefore(waktuMulai)) {
            return Status.BELUM_DIMULAI;
        }
        if (sekarang.isBefore(waktuSelesai)) {
            return Status.DIBUKA;
        }
        return Status.DITUTUP;
    }

    public void sinkronkanStatus(LocalDateTime sekarang) {
        this.status = getStatus(sekarang);
    }

    public boolean isDibuka(LocalDateTime sekarang) {
        return getStatus(sekarang) == Status.DIBUKA;
    }

    public boolean rilisHasil(LocalDateTime sekarang) {
        if (sekarang == null) {
            System.out.println("Waktu rilis tidak boleh kosong!");
            return false;
        }
        if (hasilDirilis) {
            System.out.println("Hasil sudah dirilis!");
            return false;
        }
        if (getStatus(sekarang) != Status.DITUTUP) {
            System.out.println("Hasil hanya dapat dirilis setelah pemilihan ditutup!");
            return false;
        }
        this.hasilDirilis = true;
        this.waktuRilis = sekarang;
        return true;
    }

    public boolean bolehMemilih(Anggota anggota, LocalDateTime sekarang) {
        return anggota != null && anggota.dapatMemilih() && isDibuka(sekarang);
    }

    public int sisaPercobaan(int jumlahPercobaan) {
        return Math.max(0, maksPercobaan - jumlahPercobaan);
    }

    // ---------- rekap hasil ----------

    public int hitungTotalSuara(List<Kandidat> daftar) {
        int total = 0;
        if (daftar != null) {
            for (Kandidat k : daftar) {
                total += k.getJumlahSuara();
            }
        }
        return total;
    }

    // Mengembalikan null jika daftar kosong atau suara tertinggi seri.
    public Kandidat tentukanPemenang(List<Kandidat> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return null;
        }
        Kandidat terbanyak = daftar.get(0);
        boolean seri = false;
        for (int i = 1; i < daftar.size(); i++) {
            Kandidat k = daftar.get(i);
            if (k.getJumlahSuara() > terbanyak.getJumlahSuara()) {
                terbanyak = k;
                seri = false;
            } else if (k.getJumlahSuara() == terbanyak.getJumlahSuara()) {
                seri = true;
            }
        }
        return seri ? null : terbanyak;
    }

    public double hitungPersentase(int jumlahSuara, int totalSuara) {
        if (totalSuara <= 0) {
            return 0.0;
        }
        return jumlahSuara * 100.0 / totalSuara;
    }

    public String getRingkasanJadwal() {
        String mulai = (waktuMulai == null) ? "-" : waktuMulai.format(FORMAT_WAKTU);
        String selesai = (waktuSelesai == null) ? "-" : waktuSelesai.format(FORMAT_WAKTU);
        return String.format("Mulai: %s | Selesai: %s", mulai, selesai);
    }

    @Override
    public String toString() {
        return "Pemilihan{" +
                "idPemilihan=" + idPemilihan +
                ", nama='" + namaPemilihan + '\'' +
                ", periode='" + periode + '\'' +
                ", mode=" + modeStatus +
                ", " + getRingkasanJadwal() +
                ", hasilDirilis=" + hasilDirilis +
                '}';
    }
}