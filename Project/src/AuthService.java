import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private List<Pengguna> daftarPengguna;
    private Pengguna penggunaAktif;
    private final Set<String> blacklistPimdang1;
    private final List<KodeAkses> riwayatKodeAkses;
    private String pesanTerakhir;

    public AuthService() {
        this.daftarPengguna = new ArrayList<>();
        this.blacklistPimdang1 = new HashSet<>();
        this.riwayatKodeAkses = new ArrayList<>();
        this.pesanTerakhir = "";
    }

    public AuthService(List<Pengguna> daftarPengguna) {
        this();
        setDaftarPengguna(daftarPengguna);
    }

    public List<Pengguna> getDaftarPengguna() {
        return daftarPengguna;
    }

    public void setDaftarPengguna(List<Pengguna> daftarPengguna) {
        if (daftarPengguna != null) {
            this.daftarPengguna = daftarPengguna;
        } catatPesan("Daftar pengguna tidak boleh null!");
    }

    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    public String getPesanTerakhir() {
        return pesanTerakhir;
    }

    public List<KodeAkses> getRiwayatKodeAkses() {
        return Collections.unmodifiableList(riwayatKodeAkses);
    }

    private void catatPesan(String pesan) {
        this.pesanTerakhir = pesan;
        System.out.println(pesan);
    }

    public boolean tambahPengguna(Pengguna pengguna) {
        if (pengguna == null) {
            catatPesan("Data pengguna tidak boleh null!");
            return false;
        }
        if (pengguna instanceof Admin) {
            Admin baru = (Admin) pengguna;
            if (baru.getUsername() == null || cariAdminByUsername(baru.getUsername()) != null) {
                catatPesan("Username admin tidak valid atau sudah terdaftar.");
                return false;
            }
        } else if (pengguna instanceof Anggota) {
            Anggota baru = (Anggota) pengguna;
            if (baru.getNra() == null || cariAnggotaByNra(baru.getNra()) != null) {
                catatPesan("NRA anggota tidak valid atau sudah terdaftar.");
                return false;
            }
        }
        daftarPengguna.add(pengguna);
        return true;
    }

    public Admin cariAdminByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String target = username.trim();

        for (Pengguna p : daftarPengguna) {
            if (p instanceof Admin) {
                Admin admin = (Admin) p;
                if (admin.getUsername() != null && admin.getUsername().equalsIgnoreCase(target)) {
                    return admin;
                }
            }
        }
        return null;
    }

    public Anggota cariAnggotaByNra(String nra) {
        if (nra == null || nra.trim().isEmpty()) {
            return null;
        }
        String target = nra.trim();

        for (Pengguna p : daftarPengguna) {
            if (p instanceof Anggota) {
                Anggota anggota = (Anggota) p;
                if (anggota.getNra() != null && anggota.getNra().equalsIgnoreCase(target)) {
                    return anggota;
                }
            }
        }
        return null;
    }

    public List<Anggota> getDaftarAnggota() {
        List<Anggota> hasil = new ArrayList<>();
        for (Pengguna p : daftarPengguna) {
            if (p instanceof Anggota) {
                hasil.add((Anggota) p);
            }
        }
        return hasil;
    }

    public void tambahBlacklistPimdang1(String nra) {
        if (nra != null && !nra.trim().isEmpty()) {
            blacklistPimdang1.add(nra.trim().toUpperCase());
        }
    }

    public void hapusBlacklistPimdang1(String nra) {
        if (nra != null && !nra.trim().isEmpty()) {
            blacklistPimdang1.remove(nra.trim().toUpperCase());
        }
    }

    public Set<String> getBlacklistPimdang1() {
        return Collections.unmodifiableSet(blacklistPimdang1);
    }

    public boolean isMasukBlacklistPimdang1(Anggota anggota) {
        if (anggota == null || anggota.getNra() == null) {
            return true;
        }
        String nraUpper = anggota.getNra().trim().toUpperCase();
        return blacklistPimdang1.contains(nraUpper) || nraUpper.contains("PIMDANG 1");
    }

    public boolean cekBlacklistPimdang1(Anggota anggota) {
        if (anggota == null) {
            return true;
        }
        return isMasukBlacklistPimdang1(anggota) || !anggota.isBerhakMemilih();
    }

    public boolean bolehMemilih(Anggota anggota) {
        if (anggota == null) {
            return false;
        }
        return !cekBlacklistPimdang1(anggota) && anggota.dapatMemilih();
    }

        public KodeAkses generateKodeAkses(Admin admin, String nra) {
        if (admin == null) {
            catatPesan("Hanya admin yang dapat meng-generate kode akses anggota!");
            return null;
        }
        if (nra == null || nra.trim().isEmpty()) {
            catatPesan("NRA anggota wajib diisi!");
            return null;
        }
        Anggota anggota = cariAnggotaByNra(nra);
        if (anggota == null) {
            catatPesan("Anggota dengan NRA '" + nra.trim() + "' tidak ditemukan.");
            return null;
        }
        if (isMasukBlacklistPimdang1(anggota)) {
            catatPesan("Gagal generate kode: NRA " + anggota.getNra()
                    + " masuk temporary blacklist Pimdang 1.");
            return null;
        }
        if (!anggota.isBerhakMemilih()) {
            catatPesan("Gagal generate kode: anggota dengan NRA " + anggota.getNra()
                    + " tidak memiliki hak pilih.");
            return null;
        }
        if (anggota.isSudahMemilih()) {
            catatPesan("Gagal generate kode: anggota dengan NRA " + anggota.getNra()
                    + " sudah memberikan suara.");
            return null;
        }

        KodeAkses kodeAkses = admin.terbitkanKodeAkses(anggota);
        if (kodeAkses != null) {
            riwayatKodeAkses.add(kodeAkses);
            catatPesan("Kode akses berhasil dibuat untuk NRA " + anggota.getNra()
                    + " (" + anggota.getNama() + "): " + kodeAkses.getKode());
        }
        return kodeAkses;
    }

    public String generateKodeLogin(Admin admin, String nra) {
        KodeAkses kodeAkses = generateKodeAkses(admin, nra);
        return (kodeAkses != null) ? kodeAkses.getKode() : null;
    }

    public String generateKodeLogin(String nra) {
        if (!(penggunaAktif instanceof Admin)) {
            catatPesan("Akses ditolak: login sebagai admin terlebih dahulu untuk generate kode.");
            return null;
        }
        return generateKodeLogin((Admin) penggunaAktif, nra);
    }

    public KodeAkses cariKodeAksesAktif(String nra) {
        Anggota anggota = cariAnggotaByNra(nra);
        if (anggota != null && anggota.isKodeAktif()) {
            return anggota.getKodeAkses();
        }
        return null;
    }

    public Admin loginAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            catatPesan("Username dan password admin wajib diisi!");
            return null;
        }

        Admin admin = cariAdminByUsername(username);
        if (admin != null && admin.validasiFormatKredensial() && admin.cocokkanPassword(password)) {
            this.penggunaAktif = admin;
            catatPesan("Login admin berhasil: " + admin.getNama());
            return admin;
        }

        catatPesan("Login admin gagal: username atau password salah.");
        return null;
    }

    public Anggota loginAnggota(String nra, String kode) {
        if (nra == null || nra.trim().isEmpty()
                || kode == null || kode.trim().isEmpty()) {
            catatPesan("NRA dan kode akses anggota wajib diisi!");
            return null;
        }

        Anggota anggota = cariAnggotaByNra(nra);
        if (anggota == null) {
            catatPesan("Login anggota gagal: NRA '" + nra.trim() + "' tidak terdaftar.");
            return null;
        }
        if (isMasukBlacklistPimdang1(anggota)) {
            catatPesan("Akses ditolak: NRA " + anggota.getNra()
                    + " masuk daftar temporary blacklist Pimdang 1.");
            return null;
        }
        if (!anggota.isBerhakMemilih()) {
            catatPesan("Akses ditolak: NRA " + anggota.getNra() + " tidak memiliki hak pilih.");
            return null;
        }
        if (anggota.isSudahMemilih()) {
            catatPesan("Akses ditolak: NRA " + anggota.getNra() + " sudah menggunakan hak pilihnya.");
            return null;
        }
        if (!anggota.isKodeAktif()) {
            catatPesan("Login gagal: kode akses belum dibuat oleh admin, sudah hangus, atau kadaluarsa. "
                    + "Silakan melapor ke admin dengan menyebutkan NRA Anda.");
            return null;
        }
        if (!anggota.cocokkanKode(kode)) {
            catatPesan("Login anggota gagal: kode akses tidak sesuai.");
            return null;
        }

        this.penggunaAktif = anggota;
        catatPesan("Login anggota berhasil: " + anggota.getNama() + " (" + anggota.getNra() + ")");
        return anggota;
    }

    public Pengguna login(String identitas, String kredensial) {
        if (cariAdminByUsername(identitas) != null) {
            return loginAdmin(identitas, kredensial);
        }
        return loginAnggota(identitas, kredensial);
    }
    
    public void logout() {
        this.penggunaAktif = null;
    }
}
