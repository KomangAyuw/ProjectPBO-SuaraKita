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

    public void setPasswordHash(String passwordHash) {
        if (passwordHash != null && !passwordHash.trim().isEmpty()) {
            this.passwordHash = passwordHash;
        } else {
            System.out.println("Password tidak boleh kosong!");
        }
    }

    public boolean cocokkanPassword(String inputPassword) {
        return HashUtil.cocok(inputPassword, passwordHash);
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
                + "mengatur pemilihan, dan merilis hasil.";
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
