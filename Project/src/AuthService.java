import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class AuthService {
    private final PemilihanService jadwal;
    private final int id;
    private Pengguna penggunaAktif;
    private int idKode;
    private long batas;
    private String pesanTerakhir = "";

    public AuthService(PemilihanService jadwal, int id) {
        this.jadwal = jadwal;
        this.id = id;
    }

    public Pengguna getPenggunaAktif() { return penggunaAktif; }

    AuthService pindahPemilihan(int idBaru) {
        AuthService baru = new AuthService(jadwal, idBaru);
        if (penggunaAktif instanceof Admin) baru.penggunaAktif = penggunaAktif;
        logout();
        if (baru.penggunaAktif != null) jadwal.masukAdmin(baru);
        return baru;
    }
    public String getPesanTerakhir() { return pesanTerakhir; }
    public long batasSesi() { return batas; }
    int idKodeSesi() { return idKode; }

    boolean untukPemilihan(PemilihanService service, int pemilihan) {
        return jadwal == service && id == pemilihan;
    }

    public void wajibAdmin() {
        if (!(penggunaAktif instanceof Admin)) throw new IllegalStateException("Login admin diperlukan.");
    }

    public Admin loginAdmin(String username, String password) {
        logout();
        Admin admin = KoneksiDatabase.jalankan(db -> new AdminDAO(db).cariByUsername(username).orElse(null));
        if (admin == null || !admin.cocokkanPassword(password)) return null;
        jadwal.perbaruiStatusPemilihan(id);
        penggunaAktif = admin;
        jadwal.masukAdmin(this);
        return admin;
    }

    public Anggota cariAnggotaByNra(String nra) {
        return KoneksiDatabase.jalankan(db -> new AnggotaDAO(db).cariByNra(id, nra).orElse(null));
    }

    public List<Anggota> getDaftarAnggota() {
        wajibAdmin();
        return KoneksiDatabase.jalankan(db -> new AnggotaDAO(db).cari(id, ""));
    }

    public Map<Integer,String> statusKode() {
        wajibAdmin();
        return KoneksiDatabase.jalankan(db -> new KodeAksesDAO(db).statusTerakhir(id));
    }

    private void cekPengelolaan() {
        wajibAdmin();
        jadwal.perbaruiStatusPemilihan(id);
        if (jadwal.getStatus(id) == Pemilihan.Status.DITUTUP)
            throw new IllegalStateException("Pemilihan sudah ditutup.");
    }

    public void simpanAnggota(Anggota lama, String nra, String nama, boolean berhak) {
        cekPengelolaan();
        KoneksiDatabase.jalankan(db -> {
            AnggotaDAO dao = new AnggotaDAO(db);
            HakPilihDAO hak = new HakPilihDAO(db);
            int anggota;
            if (lama == null) {
                anggota = dao.tambah(nra, nama);
                hak.daftarAnggota(anggota, id);
            } else {
                anggota = lama.getIdPengguna();
                if (!dao.perbarui(new Anggota(anggota,nra,nama,berhak,false)))
                    throw new SQLException("Anggota tidak ditemukan.");
                if (!lama.getNra().equalsIgnoreCase(nra)) new KodeAksesDAO(db).hanguskan(anggota,id);
            }
            if (!hak.aturHak(anggota,id,berhak,berhak ? null : "Diblokir oleh admin"))
                throw new SQLException("Hak pilih tidak dapat diubah.");
            return null;
        });
    }

    public void hapus(Anggota a) {
        cekPengelolaan();
        KoneksiDatabase.jalankan(db -> {
            new AnggotaDAO(db).hapusDariPemilihan(a.getIdPengguna(), id);
            return null;
        });
    }

    public int impor(List<Anggota> data) {
        cekPengelolaan();
        return KoneksiDatabase.jalankan(db -> {
            AnggotaDAO dao = new AnggotaDAO(db);
            int sebelum = dao.cari(id, "").size();
            dao.impor(id, data);
            return dao.cari(id, "").size() - sebelum;
        });
    }

    public KodeAkses generateKodeAkses(Admin admin, String nra) {
        wajibAdmin();
        if (admin != penggunaAktif) throw new IllegalStateException("Sesi admin tidak sesuai.");
        jadwal.perbaruiStatusPemilihan(id);
        if (jadwal.getStatus(id) == Pemilihan.Status.DITUTUP || jadwal.cariPemilihan(id).isHasilDirilis()) {
            pesanTerakhir = "Pemilihan sudah ditutup. Kode tidak dapat diterbitkan.";
            return null;
        }
        Anggota a = cariAnggotaByNra(nra);
        if (a == null || !a.dapatMemilih()) {
            pesanTerakhir = "Anggota tidak terdaftar, diblokir, atau sudah memilih.";
            return null;
        }
        KodeAkses kode = new KodeAkses(a.getNra(), admin.getUsername());
        String hash = HashUtil.hash(kode.getKode());
        KoneksiDatabase.jalankan(db -> new KodeAksesDAO(db)
                .terbitkan(a.getIdPengguna(),id,admin.getIdPengguna(),hash));
        return kode;
    }

    public Anggota loginAnggota(String nra, String input) {
        logout();
        jadwal.perbaruiStatusPemilihan(id);
        if (!jadwal.isPemilihanDibuka(id)) {
            pesanTerakhir = "Pemilihan tidak dibuka.";
            return null;
        }
        pesanTerakhir = "NRA, kode, atau hak pilih tidak valid.";
        Anggota a = cariAnggotaByNra(nra);
        if (a == null || !a.dapatMemilih()) return null;
        int anggota = a.getIdPengguna();
        String kode = input.trim().toUpperCase(Locale.ROOT);
        var aktif = KoneksiDatabase.jalankan(db -> new KodeAksesDAO(db).cariAktif(anggota,id).orElse(null));
        if (aktif == null) return null;
        String hash = KoneksiDatabase.jalankan(db -> new KodeAksesDAO(db)
                .hashAktif(aktif.id(),anggota,id).orElse(null));
        if (!HashUtil.cocok(kode,hash)) return null;
        Pemilihan p = jadwal.cariPemilihan(id);
        LocalDateTime sekarang = LocalDateTime.now();
        LocalDateTime akhir = sekarang.plusSeconds(p.getDurasiMemilih());
        if (aktif.kadaluarsa().isBefore(akhir)) akhir = aktif.kadaluarsa();
        if (p.getModeStatus() == Pemilihan.Mode.OTOMATIS && p.getWaktuSelesai().isBefore(akhir))
            akhir = p.getWaktuSelesai();
        if (!akhir.isAfter(sekarang)) return null;
        batas = System.nanoTime() + Duration.between(sekarang, akhir).toNanos();
        idKode = aktif.id();
        penggunaAktif = a;
        return a;
    }

    int kodeSesi(Anggota a, int pemilihan) {
        if (a == null || a != penggunaAktif || pemilihan != id || System.nanoTime() >= batas
                || !jadwal.isPemilihanDibuka(id)) throw new IllegalStateException("Sesi tidak berlaku.");
        return idKode;
    }

    public void logout() {
        jadwal.keluar(this);
        penggunaAktif = null;
        idKode = 0;
        batas = 0;
    }
}
