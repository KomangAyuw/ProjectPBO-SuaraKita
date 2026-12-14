public abstract class Pengguna {

    private int idPengguna;
    private String nim;
    private String nra;
    private String nama;
    private String passwordHash;
    private String role;

    public Pengguna() {}

    public Pengguna(String nim, String nra, String nama, String passwordHash, String role) {
        setNim(nim);
        setNra(nra);
        setNama(nama);
        setPasswordHash(passwordHash);
        setRole(role);
    }

    public Pengguna(int idPengguna, String nim, String nra, String nama, String passwordHash, String role) {
        this(nim, nra, nama, passwordHash, role);
        setIdPengguna(idPengguna);
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        if (idPengguna >= 0) {
            this.idPengguna = idPengguna;
        } else {
            System.out.println("ID pengguna tidak boleh negatif!");
        }
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim != null && !nim.trim().isEmpty()) {
            this.nim = nim.trim();
        } else {
            System.out.println("NIM tidak boleh kosong!");
        }
    }

    public String getNra() {
        return nra;
    }

    public void setNra(String nra) {
        if (nra != null && !nra.trim().isEmpty()) {
            this.nra = nra.trim();
        } else {
            System.out.println("NRA tidak boleh kosong!");
        }
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama.trim();
        } else {
            System.out.println("Nama tidak boleh kosong!");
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role != null && !role.trim().isEmpty()) {
            this.role = role.trim().toUpperCase();
        } else {
            System.out.println("Role tidak boleh kosong!");
        }
    }

    public boolean validasiFormatKredensial() {
        return nim != null && !nim.trim().isEmpty()
            && nra != null && !nra.trim().isEmpty();
    }

    public boolean cocokkanPassword(String inputPassword) {
        return passwordHash != null && inputPassword != null && passwordHash.equals(inputPassword);
    }

    public abstract void bukaHalamanUtama();
    public abstract String getHakAkses();

    @Override
    public String toString() {
        return "Pengguna{" +
                "idPengguna=" + idPengguna +
                ", nim='" + nim + '\'' +
                ", nra='" + nra + '\'' +
                ", nama='" + nama + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
