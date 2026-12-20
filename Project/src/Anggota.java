public class Anggota extends Pengguna {

    private String nra;
    private boolean berhakMemilih;
    private boolean sudahMemilih;

    public Anggota() {
        super();
        setRole("ANGGOTA");
        this.berhakMemilih = false;
        this.sudahMemilih = false;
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

    public boolean isBerhakMemilih() {
        return berhakMemilih;
    }

    public boolean isSudahMemilih() {
        return sudahMemilih;
    }

    public boolean dapatMemilih() {
        return berhakMemilih && !sudahMemilih;
    }

    @Override
    public boolean validasiFormatKredensial() {
        return nra != null && !nra.trim().isEmpty();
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
                '}';
    }
}
