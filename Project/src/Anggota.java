
import java.time.LocalDateTime;

public class Anggota extends Pengguna {

    private String nra;
    private KodeAkses kodeAkses;
    private boolean berhakMemilih;
    private boolean sudahMemilih;
    private int jumlahPercobaan;

    public Anggota() {
        super();
        setRole("ANGGOTA");
        this.berhakMemilih = false;
        this.sudahMemilih = false;
        this.jumlahPercobaan = 0;
    }

    public Anggota(String nra, String nama) {
        this();
        setNra(nra);
        setNama(nama);
        this.berhakMemilih = true;
    }

    public Anggota(String nra, String nama, boolean berhakMemilih) {
        this();
        setNra(nra);
        setNama(nama);
        this.berhakMemilih = berhakMemilih;
    }

    public Anggota(int idPengguna, String nra, String nama,
                   boolean berhakMemilih, boolean sudahMemilih) {
        this(nra, nama, berhakMemilih);
        setIdPengguna(idPengguna);
        this.sudahMemilih = sudahMemilih;
    }

    public String getNra() {
        return nra;
    }

    public void setNra(String nra) {
        if (nra != null && !nra.trim().isEmpty()) {
            this.nra = nra.trim().toUpperCase();
        } else {
            throw new IllegalArgumentException("NRA tidak boleh kosong!");
        }
    }

    public KodeAkses getKodeAkses() {
        return kodeAkses;
    }

    public String getKodeLogin() {
        return (kodeAkses != null && kodeAkses.isAktif())
                ? kodeAkses.getKode() : null;
    }

    public boolean isKodeAktif() {
        return kodeAkses != null && kodeAkses.isAktif();
    }

    public LocalDateTime getWaktuKodeDibuat() {
        return (kodeAkses != null)
                ? kodeAkses.getWaktuDibuat() : null;
    }

    public LocalDateTime getWaktuKodeDigunakan() {
        return (kodeAkses != null)
                ? kodeAkses.getWaktuDigunakan() : null;
    }

    public boolean terimaKodeAkses(KodeAkses kodeAksesBaru) {
        if (kodeAksesBaru == null) {
            return false;
        }

        if (!dapatMemilih()) {
            return false;
        }

        if (!nra.equalsIgnoreCase(kodeAksesBaru.getNraAnggota())) {
            return false;
        }

        if (isKodeAktif()) {
            return false;
        }

        if (kodeAksesBaru.getStatus() != KodeAkses.Status.AKTIF) {
            return false;
        }

        this.kodeAkses = kodeAksesBaru;
        return true;
    }

    public boolean cocokkanKode(String inputKode) {
        return kodeAkses != null && kodeAkses.cocokkan(inputKode);
    }

    public boolean gunakanKodeAkses(String inputKode) {
        if (!cocokkanKode(inputKode)) {
            return false;
        }

        return kodeAkses.tandaiDigunakan();
    }

    public boolean hanguskanKode() {
        return kodeAkses != null && kodeAkses.hanguskan();
    }

    public boolean isBerhakMemilih() {
        return berhakMemilih;
    }

    public void setBerhakMemilih(boolean berhakMemilih) {
        this.berhakMemilih = berhakMemilih;
    }

    public boolean isSudahMemilih() {
        return sudahMemilih;
    }

    public int getJumlahPercobaan() {
        return jumlahPercobaan;
    }

    public void tambahPercobaan() {
        this.jumlahPercobaan++;
    }

    public boolean dapatMemilih() {
        return berhakMemilih && !sudahMemilih;
    }

    public boolean tandaiSudahMemilih() {
        if (!dapatMemilih() || kodeAkses == null) {
            return false;
        }

        if (kodeAkses.isAktif()) {
            kodeAkses.tandaiDigunakan();
        }

        if (kodeAkses.getStatus() != KodeAkses.Status.DIGUNAKAN) {
            return false;
        }

        this.sudahMemilih = true;
        return true;
    }

    @Override
    public boolean validasiFormatKredensial() {
        return nra != null && !nra.trim().isEmpty() && isKodeAktif();
    }

    @Override
    public void bukaHalamanUtama() {
        System.out.println("Membuka halaman utama anggota: "
                + getNama() + " (NRA: " + nra + ")");
    }

    @Override
    public String getHakAkses() {
        return "Login menggunakan NRA dan kode akses dari admin, "
                + "melihat profil kandidat, memilih jika memenuhi syarat, "
                + "dan melihat hasil yang telah dirilis.";
    }

    @Override
    public String toString() {
        return "Anggota{" +
                "idPengguna=" + getIdPengguna() +
                ", nra='" + nra + '\'' +
                ", nama='" + getNama() + '\'' +
                ", berhakMemilih=" + berhakMemilih +
                ", sudahMemilih=" + sudahMemilih +
                ", kodeAktif=" + isKodeAktif() +
                '}';
    }
}
