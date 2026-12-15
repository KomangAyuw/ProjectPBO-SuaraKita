import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class VotingService implements PenghitungSuara {

    private PemilihanService pemilihanService;
    private List<Kandidat> daftarKandidat;
    private List<Suara> daftarSuara;
    private int idSuaraBerikutnya = 1;

    public VotingService(PemilihanService pemilihanService) {
        this(pemilihanService, new ArrayList<>(), new ArrayList<>());
    }

    public VotingService(PemilihanService pemilihanService,
                         List<Kandidat> daftarKandidat, List<Suara> daftarSuara) {
        if (pemilihanService != null) {
            this.pemilihanService = pemilihanService;
        } else {
            System.out.println("PemilihanService tidak boleh null!");
            this.pemilihanService = new PemilihanService();
        }
        this.daftarKandidat = (daftarKandidat != null) ? daftarKandidat : new ArrayList<>();
        this.daftarSuara = (daftarSuara != null) ? daftarSuara : new ArrayList<>();
        for (Suara s : this.daftarSuara) {
            idSuaraBerikutnya = Math.max(idSuaraBerikutnya, s.getIdSuara() + 1);
        }
    }

    public List<Kandidat> getDaftarKandidat() {
        return daftarKandidat;
    }

    public boolean tambahKandidat(Kandidat kandidat) {
        if (kandidat == null) {
            System.out.println("Data kandidat tidak boleh null!");
            return false;
        }
        if (pemilihanService.cariPemilihan(kandidat.getIdPemilihan()) == null) {
            System.out.println("Pemilihan untuk kandidat ini tidak ditemukan!");
            return false;
        }
        if (pemilihanService.getStatus(kandidat.getIdPemilihan()) != Pemilihan.Status.BELUM_DIMULAI) {
            System.out.println("Kandidat tidak dapat ditambah setelah pemilihan dimulai!");
            return false;
        }
        for (Kandidat k : daftarKandidat) {
            if (k.getIdKandidat() == kandidat.getIdKandidat()) {
                System.out.println("ID kandidat sudah dipakai!");
                return false;
            }
            if (k.getIdPemilihan() == kandidat.getIdPemilihan()
                    && k.getNomorUrut() == kandidat.getNomorUrut()) {
                System.out.println("Nomor urut sudah dipakai pada pemilihan ini!");
                return false;
            }
        }
        daftarKandidat.add(kandidat);
        return true;
    }

    public Kandidat cariKandidat(int idKandidat) {
        for (Kandidat k : daftarKandidat) {
            if (k.getIdKandidat() == idKandidat) {
                return k;
            }
        }
        return null;
    }

    public List<Kandidat> getKandidatPemilihan(int idPemilihan) {
        List<Kandidat> hasil = new ArrayList<>();
        for (Kandidat k : daftarKandidat) {
            if (k.getIdPemilihan() == idPemilihan) {
                hasil.add(k);
            }
        }
        hasil.sort(Comparator.comparingInt(Kandidat::getNomorUrut));
        return hasil;
    }

    // Di Modul 4 bagian ini dibungkus transaksi JDBC (INSERT suara + UPDATE hak_pilih).
    public boolean simpanSuara(Anggota anggota, int idPemilihan, int idKandidat) {
        if (anggota == null) {
            System.out.println("Data anggota tidak boleh null!");
            return false;
        }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) {
            System.out.println("Suara ditolak: pemilihan sedang tidak dibuka.");
            return false;
        }
        if (!anggota.dapatMemilih()) {
            System.out.println("Suara ditolak: anggota tidak berhak memilih atau sudah memilih.");
            return false;
        }
        Kandidat kandidat = cariKandidat(idKandidat);
        if (kandidat == null || kandidat.getIdPemilihan() != idPemilihan) {
            System.out.println("Suara ditolak: kandidat tidak ada pada pemilihan ini.");
            return false;
        }

        Suara suara = new Suara(idPemilihan, idKandidat);
        if (!suara.isValid() || !anggota.tandaiSudahMemilih()) {
            System.out.println("Suara ditolak: data suara tidak valid.");
            return false;
        }

        suara.setIdSuara(idSuaraBerikutnya++);   // tidak ada data pemilih di Suara, jadi ID suara digenerate di sini
        daftarSuara.add(suara);
        kandidat.tambahSuara();
        return true;
    }

    @Override
    public int hitungTotalSuara(int idPemilihan) {
        int total = 0;
        for (Suara s : daftarSuara) {
            if (s.getIdPemilihan() == idPemilihan) {
                total++;
            }
        }
        return total;
    }

    @Override
    public int hitungSuaraPerKandidat(int idKandidat) {
        int total = 0;
        for (Suara s : daftarSuara) {
            if (s.getIdKandidat() == idKandidat) {
                total++;
            }
        }
        return total;
    }

    // Admin: boleh setelah pemilihan ditutup. Anggota: hanya setelah hasil dirilis.
    public boolean bolehLihatHasil(Pengguna pengguna, int idPemilihan) {
        Pemilihan pemilihan = pemilihanService.cariPemilihan(idPemilihan);
        if (pengguna == null || pemilihan == null) {
            return false;
        }
        if (pengguna instanceof Admin) {
            return pemilihanService.getStatus(idPemilihan) == Pemilihan.Status.DITUTUP;
        }
        return pemilihan.isHasilDirilis();
    }

    public List<Kandidat> getHasil(Pengguna pengguna, int idPemilihan) {
        if (!bolehLihatHasil(pengguna, idPemilihan)) {
            System.out.println("Hasil belum dapat dilihat.");
            return new ArrayList<>();
        }
        List<Kandidat> hasil = getKandidatPemilihan(idPemilihan);
        for (Kandidat k : hasil) {
            k.setJumlahSuara(hitungSuaraPerKandidat(k.getIdKandidat()));
        }
        return hasil;
    }

    public Kandidat tentukanPemenang(int idPemilihan) {
        Pemilihan pemilihan = pemilihanService.cariPemilihan(idPemilihan);
        if (pemilihan == null) {
            return null;
        }
        return pemilihan.tentukanPemenang(getKandidatPemilihan(idPemilihan));
    }
}