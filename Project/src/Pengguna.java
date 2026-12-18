public abstract class Pengguna {

    private int idPengguna;
    private String nama;
    private String role;

    public Pengguna() {}

    public Pengguna(String nama, String role) {
        setNama(nama);
        setRole(role);
    }

    public Pengguna(int idPengguna, String nama, String role) {
        this(nama, role);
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

    //ini abstract methodnyaw
    public abstract boolean validasiFormatKredensial();
    public abstract void bukaHalamanUtama();
    public abstract String getHakAkses();

    @Override
    public String toString() {
        return "Pengguna{" +
                "idPengguna=" + idPengguna +
                ", nama='" + nama + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
