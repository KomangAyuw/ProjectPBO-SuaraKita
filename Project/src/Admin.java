public class Admin extends Pengguna {

    private String username;
    private String passwordHash;

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(String username, String nama, String passwordHash) {
        this();
        setUsername(username);
        setNama(nama);
        setPasswordHash(passwordHash);
    }

    public Admin(int idPengguna, String username, String nama, String passwordHash) {
        this(username, nama, passwordHash);
        setIdPengguna(idPengguna);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username.trim();
        } else {
            System.out.println("Username tidak boleh kosong!");
        }
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash != null && !passwordHash.trim().isEmpty()) {
            this.passwordHash = passwordHash;
        } else {
            System.out.println("Password tidak boleh kosong!");
        }
    }

    public boolean cocokkanPassword(String inputPassword) {
        return passwordHash != null && inputPassword != null && passwordHash.equals(inputPassword);
    }

    public static String generateKodeAcak(int panjang) {
        return KodeAkses.generateKodeAcak(panjang);
    }

    public KodeAkses terbitkanKodeAkses(Anggota anggota) {
        if (anggota == null) {
            System.out.println("Data anggota tidak ditemukan.");
            return null;
        }
        if (!anggota.dapatMemilih()) {
            System.out.println("Anggota tidak memenuhi syarat atau sudah memilih.");
            return null;
        }
        if (anggota.isKodeAktif()) {
            anggota.hanguskanKode();
        }
        KodeAkses kodeAkses = new KodeAkses(anggota.getNra(), username);
        if (!anggota.terimaKodeAkses(kodeAkses)) {
            return null;
        }
        return kodeAkses;
    }

    public String generateKodeUntukAnggota(Anggota anggota) {
        KodeAkses kodeAkses = terbitkanKodeAkses(anggota);
        return (kodeAkses != null) ? kodeAkses.getKode() : null;
    }

    @Override
    public boolean validasiFormatKredensial() {
        return username != null && !username.trim().isEmpty()
            && passwordHash != null && !passwordHash.trim().isEmpty();
    }

    @Override
    public void bukaHalamanUtama() {
        System.out.println("Membuka dashboard admin: " + getNama());
    }

    @Override
    public String getHakAkses() {
        return "Mengelola data anggota dan kandidat, meng-generate kode akses anggota, "
                + "mengatur pemilihan, merilis hasil, dan mengunduh laporan.";
    }

    public boolean dapatMemilih() {
        return false;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "idPengguna=" + getIdPengguna() +
                ", username='" + username + '\'' +
                ", nama='" + getNama() + '\'' +
                '}';
    }
}
