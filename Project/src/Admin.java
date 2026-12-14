public class Admin extends Pengguna {

    private String username;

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

    @Override
    public boolean validasiFormatKredensial() {
        return username != null && !username.trim().isEmpty()
            && getPasswordHash() != null && !getPasswordHash().trim().isEmpty();
    }

    @Override
    public void bukaHalamanUtama() {
        System.out.println("Membuka dashboard admin: " + getNama());
    }

    @Override
    public String getHakAkses() {
        return "Mengelola data anggota dan kandidat, mengatur pemilihan, "
            + "merilis hasil, dan mengunduh laporan.";
    }

    public boolean dapatMemilih() {
        return false;
    }
}
