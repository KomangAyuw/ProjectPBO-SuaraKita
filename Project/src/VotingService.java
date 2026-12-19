import java.util.List;

public class VotingService implements PenghitungSuara {
    private final PemilihanService jadwal;
    private final AuthService auth;
    private final int id;
    private String pesanTerakhir = "";

    public VotingService(PemilihanService jadwal, AuthService auth, int id) {
        this.jadwal = jadwal;
        this.auth = auth;
        this.id = id;
    }

    public String getPesanTerakhir() { return pesanTerakhir; }

    public List<Kandidat> getKandidatPemilihan(int pemilihan) {
        return KoneksiDatabase.jalankan(db -> new KandidatDAO(db).daftarKandidat(pemilihan));
    }

    public boolean tambahKandidat(Kandidat k) {
        auth.wajibAdmin();
        k.setIdKandidat(KoneksiDatabase.jalankan(db -> new KandidatDAO(db).tambah(k)));
        return true;
    }

    public void ubahKandidat(Kandidat k) {
        auth.wajibAdmin();
        if (!KoneksiDatabase.jalankan(db -> new KandidatDAO(db).perbarui(k)))
            throw new IllegalStateException("Kandidat tidak dapat diubah.");
    }

    public void hapusKandidat(Kandidat k) {
        auth.wajibAdmin();
        if (!KoneksiDatabase.jalankan(db -> new KandidatDAO(db).hapus(id, k.getIdKandidat())))
            throw new IllegalStateException("Kandidat tidak dapat dihapus.");
    }

    public boolean simpanSuara(Anggota a, int pemilihan, int kandidat) {
        try {
            KoneksiDatabase.jalankan(db -> {
                int kode = auth.kodeSesi(a, pemilihan);
                new SuaraDAO(db).simpan(a.getIdPengguna(),pemilihan,kode,kandidat);
                return null;
            });
            auth.logout();
            return true;
        } catch (IllegalStateException e) {
            pesanTerakhir = e.getMessage();
            return false;
        }
    }

    public HakPilihDAO.Partisipasi partisipasi() {
        return KoneksiDatabase.jalankan(db -> new HakPilihDAO(db).partisipasi(id).orElseThrow());
    }

    public int hitungTotalSuara(int pemilihan) {
        return KoneksiDatabase.jalankan(db -> new SuaraDAO(db).quickCount(pemilihan))
                .stream().mapToInt(SuaraDAO.Hasil::totalSuara).sum();
    }

    public int hitungSuaraPerKandidat(int kandidat) {
        return KoneksiDatabase.jalankan(db -> new SuaraDAO(db).quickCount(id)).stream()
                .filter(h -> h.idKandidat() == kandidat).mapToInt(SuaraDAO.Hasil::totalSuara).sum();
    }

    public List<Kandidat> rekap(int pemilihan) {
        List<SuaraDAO.Hasil> hasil = KoneksiDatabase.jalankan(db -> {
            boolean resmi = new PemilihanDAO(db).cari(pemilihan).orElseThrow().isHasilDirilis();
            var dao = new SuaraDAO(db);
            return resmi ? dao.hasilResmi(pemilihan) : dao.quickCount(pemilihan);
        });
        return hasil.stream().map(h -> new Kandidat(h.idKandidat(), pemilihan, h.nomorUrut(),
                h.namaKetua(), "", "", "", "", h.totalSuara())).toList();
    }

    public boolean bolehLihatHasil(Pengguna pengguna, int pemilihan) {
        return pengguna instanceof Admin || jadwal.hasilDirilis(pemilihan);
    }

    public List<Kandidat> getHasil(Pengguna pengguna, int pemilihan) {
        return bolehLihatHasil(pengguna,pemilihan) ? rekap(pemilihan) : List.of();
    }
}
