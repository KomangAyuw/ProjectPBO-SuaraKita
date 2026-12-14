public class Anggota extends Pengguna {

    private boolean berhakMemilih;
    private boolean sudahMemilih;

    public Anggota() {
        super();
        setRole("ANGGOTA");
        this.berhakMemilih = false;
        this.sudahMemilih = false;
    }

    public Anggota(String nim, String nra, String nama) {
        this();
        setNim(nim);
        setNra(nra);
        setNama(nama);
    }

    public Anggota(int idPengguna, String nim, String nra, String nama,
                   boolean berhakMemilih, boolean sudahMemilih) {
        this(nim, nra, nama);
        setIdPengguna(idPengguna);
        this.berhakMemilih = berhakMemilih;
        this.sudahMemilih = sudahMemilih;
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

    public boolean dapatMemilih() {
        return berhakMemilih && !sudahMemilih;
    }

    // Dipanggil setelah suara berhasil disimpan; hanya mengubah status objek.
    public boolean tandaiSudahMemilih() {
        if (!dapatMemilih()) {
            return false;
        }
        this.sudahMemilih = true;
        return true;
    }

    @Override
    public void bukaHalamanUtama() {
        System.out.println("Membuka halaman utama anggota: " + getNama());
    }

    @Override
    public String getHakAkses() {
        return "Melihat profil kandidat, memilih jika memenuhi syarat, "
            + "dan melihat hasil yang telah dirilis.";
    }
}
