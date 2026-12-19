import java.security.SecureRandom; // Menghasilkan karakter acak dengan tingkat keamanan lebih tinggi dibanding Random
import java.time.LocalDateTime; // Mencatat waktu pembuatan, penggunaan, dan kadaluarsa kode akses

public class KodeAkses {

    public enum Status {
        AKTIF,
        DIGUNAKAN,
        HANGUS,
        KADALUARSA
    }

    private static final String KARAKTER_KODE = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789";
    public static final int PANJANG_DEFAULT = 6;
    public static final int MASA_BERLAKU_MENIT_DEFAULT = 5;

    private static final SecureRandom RANDOM = new SecureRandom();

    private String kode;
    private String nraAnggota;
    private String dibuatOlehAdmin;
    private LocalDateTime waktuDibuat;
    private LocalDateTime waktuKadaluarsa;
    private LocalDateTime waktuDigunakan;
    private Status status;

    public KodeAkses(String nraAnggota, String dibuatOlehAdmin) {
        this(generateKodeAcak(), nraAnggota, dibuatOlehAdmin, LocalDateTime.now(), MASA_BERLAKU_MENIT_DEFAULT);
    }

    public KodeAkses(String nraAnggota, String dibuatOlehAdmin, int masaBerlakuMenit) {
        this(generateKodeAcak(), nraAnggota, dibuatOlehAdmin, LocalDateTime.now(), masaBerlakuMenit);
    }

    public KodeAkses(String kode, String nraAnggota, String dibuatOlehAdmin, LocalDateTime waktuDibuat) {
        this(kode, nraAnggota, dibuatOlehAdmin, waktuDibuat, MASA_BERLAKU_MENIT_DEFAULT);
    }

    public KodeAkses(String kode, String nraAnggota, String dibuatOlehAdmin,
                     LocalDateTime waktuDibuat, int masaBerlakuMenit) {
        setKode(kode);
        setNraAnggota(nraAnggota);
        setDibuatOlehAdmin(dibuatOlehAdmin);

        this.waktuDibuat = (waktuDibuat != null) ? waktuDibuat : LocalDateTime.now();
        int menit = (masaBerlakuMenit > 0) ? masaBerlakuMenit : MASA_BERLAKU_MENIT_DEFAULT;
        this.waktuKadaluarsa = this.waktuDibuat.plusMinutes(menit);
        this.waktuDigunakan = null;
        this.status = Status.AKTIF;
    }

    public static String generateKodeAcak() {
        return generateKodeAcak(PANJANG_DEFAULT);
    }

    public static String generateKodeAcak(int panjang) {
        int panjangValid = (panjang > 0) ? panjang : PANJANG_DEFAULT;
        StringBuilder sb = new StringBuilder(panjangValid);
        for (int i = 0; i < panjangValid; i++) {
            int idx = RANDOM.nextInt(KARAKTER_KODE.length());
            sb.append(KARAKTER_KODE.charAt(idx));
        }
        return sb.toString();
    }

    public String getKode() {
        return kode;
    }

    public final void setKode(String kode) {
        if (kode != null && !kode.trim().isEmpty()) {
            this.kode = kode.trim().toUpperCase();
        } else {
            throw new IllegalArgumentException("Kode akses tidak boleh kosong!");
        }
    }

    public String getNraAnggota() {
        return nraAnggota;
    }

    public final void setNraAnggota(String nraAnggota) {
        if (nraAnggota != null && !nraAnggota.trim().isEmpty()) {
            this.nraAnggota = nraAnggota.trim().toUpperCase();
        } else {
            throw new IllegalArgumentException("NRA anggota pada kode akses tidak boleh kosong!");
        }
    }

    public String getDibuatOlehAdmin() {
        return dibuatOlehAdmin;
    }

    public final void setDibuatOlehAdmin(String dibuatOlehAdmin) {
        this.dibuatOlehAdmin =
                (dibuatOlehAdmin == null || dibuatOlehAdmin.trim().isEmpty())
                ? "admin" : dibuatOlehAdmin.trim();
    }

    public LocalDateTime getWaktuDibuat() {
        return waktuDibuat;
    }

    public LocalDateTime getWaktuKadaluarsa() {
        return waktuKadaluarsa;
    }

    public void setWaktuKadaluarsa(LocalDateTime waktuKadaluarsa) {
        this.waktuKadaluarsa = waktuKadaluarsa;
    }

    public LocalDateTime getWaktuDigunakan() {
        return waktuDigunakan;
    }

    public Status getStatus() {
        return getStatus(LocalDateTime.now());
    }

    public Status getStatus(LocalDateTime sekarang) {
        if (status == Status.AKTIF && waktuKadaluarsa != null && sekarang != null
                && !sekarang.isBefore(waktuKadaluarsa)) {
            this.status = Status.KADALUARSA;
        }
        return status;
    }

    public boolean isKadaluarsa() {
        return getStatus() == Status.KADALUARSA;
    }

    public boolean isAktif() {
        return isAktif(LocalDateTime.now());
    }

    public boolean isAktif(LocalDateTime sekarang) {
        return getStatus(sekarang) == Status.AKTIF;
    }

    public boolean cocokkan(String inputKode) {
        return cocokkan(inputKode, LocalDateTime.now());
    }

    public boolean cocokkan(String inputKode, LocalDateTime sekarang) {
        return isAktif(sekarang)
                && inputKode != null
                && this.kode.equalsIgnoreCase(inputKode.trim());
    }

    public boolean tandaiDigunakan() {
        if (!isAktif()) {
            return false;
        }
        this.status = Status.DIGUNAKAN;
        this.waktuDigunakan = LocalDateTime.now();
        return true;
    }

    public boolean hanguskan() {
        if (getStatus() != Status.AKTIF) {
            return false;
        }
        this.status = Status.HANGUS;
        return true;
    }

    @Override
    public String toString() {
        return "KodeAkses{" +
                "kode='" + kode + '\'' +
                ", nraAnggota='" + nraAnggota + '\'' +
                ", dibuatOlehAdmin='" + dibuatOlehAdmin + '\'' +
                ", status=" + getStatus() +
                ", waktuDibuat=" + waktuDibuat +
                ", waktuKadaluarsa=" + waktuKadaluarsa +
                ", waktuDigunakan=" + waktuDigunakan +
                '}';
    }
}
