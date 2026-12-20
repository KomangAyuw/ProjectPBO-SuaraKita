import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pemilihan {

    public enum Mode {
        OTOMATIS, MANUAL;

        public static Mode dariDb(String teks) {
            return valueOf(teks.trim().toUpperCase());
        }
    }

    public enum Status {
        BELUM_DIMULAI, DIBUKA, DITUTUP;

        public static Status dariDb(String teks) {
            return valueOf(teks.trim().toUpperCase());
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

    public Pemilihan() {
        this.modeStatus = Mode.OTOMATIS;
        this.status = Status.BELUM_DIMULAI;
        this.durasiMemilih = 120;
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
                     Status status, Mode modeStatus, boolean hasilDirilis) {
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