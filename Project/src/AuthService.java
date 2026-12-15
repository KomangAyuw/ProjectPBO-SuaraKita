import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private List<Pengguna> daftarPengguna;
    private Pengguna penggunaAktif;

    public AuthService() {
        this.daftarPengguna = new ArrayList<>();
    }

    public AuthService(List<Pengguna> daftarPengguna) {
        if (daftarPengguna != null) {
            this.daftarPengguna = daftarPengguna;
        } else {
            this.daftarPengguna = new ArrayList<>();
        }
    }

    public List<Pengguna> getDaftarPengguna() {
        return daftarPengguna;
    }

    public void setDaftarPengguna(List<Pengguna> daftarPengguna) {
        if (daftarPengguna != null) {
            this.daftarPengguna = daftarPengguna;
        } else {
            System.out.println("Daftar pengguna tidak boleh null!");
        }
    }

    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    public void tambahPengguna(Pengguna pengguna) {
        if (pengguna != null) {
            daftarPengguna.add(pengguna);
        } else {
            System.out.println("Data pengguna tidak boleh null!");
        }
    }

    public Admin loginAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            System.out.println("Username dan password admin wajib diisi!");
            return null;
        }

        for (Pengguna p : daftarPengguna) {
            if (p instanceof Admin) {
                Admin admin = (Admin) p;
                if (admin.validasiFormatKredensial()
                        && admin.getUsername().equalsIgnoreCase(username.trim())
                        && admin.cocokkanPassword(password)) {
                    this.penggunaAktif = admin;
                    return admin;
                }
            }
        }

        System.out.println("Login admin gagal: username atau password salah.");
        return null;
    }

    public Anggota loginAnggota(String nim, String nra) {
        if (nim == null || nim.trim().isEmpty()
                || nra == null || nra.trim().isEmpty()) {
            System.out.println("NIM dan NRA anggota wajib diisi!");
            return null;
        }

        for (Pengguna p : daftarPengguna) {
            if (p instanceof Anggota) {
                Anggota anggota = (Anggota) p;
                if (anggota.validasiFormatKredensial()
                        && anggota.getNim().equalsIgnoreCase(nim.trim())
                        && anggota.getNra().equalsIgnoreCase(nra.trim())) {
                    if (cekBlacklistPimdang1(anggota)) {
                        System.out.println("Akses ditolak: akun masuk daftar temporary blacklist Pimdang 1.");
                        return null;
                    }
                    this.penggunaAktif = anggota;
                    return anggota;
                }
            }
        }

        System.out.println("Login anggota gagal: NIM atau NRA tidak ditemukan.");
        return null;
    }

    public Pengguna login(String identitas, String kredensial) {
        Admin admin = loginAdmin(identitas, kredensial);
        if (admin != null) {
            return admin;
        }
        return loginAnggota(identitas, kredensial);
    }

    public boolean cekBlacklistPimdang1(Anggota anggota) {
        if (anggota == null) {
            return true;
        }
        String nra = anggota.getNra();
        if (nra != null && nra.toUpperCase().contains("PIMDANG 1")) {
            return true;
        }
        return !anggota.isBerhakMemilih();
    }

    public boolean bolehMemilih(Anggota anggota) {
        if (anggota == null) {
            return false;
        }
        return !cekBlacklistPimdang1(anggota) && anggota.dapatMemilih();
    }

    public void logout() {
        this.penggunaAktif = null;
    }
}
