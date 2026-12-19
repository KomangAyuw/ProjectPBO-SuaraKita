import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class VotingService implements PenghitungSuara {

    private PemilihanService pemilihanService;
    private List<Kandidat> daftarKandidat;
    private List<Suara> daftarSuara;
    private int idSuaraBerikutnya = 1;
    private String pesanTerakhir = "";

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

    public String getPesanTerakhir() {
        return pesanTerakhir;
    }

    private void catatPesan(String pesan) {
        this.pesanTerakhir = pesan;
        System.out.println(pesan);
    }

    public boolean tambahKandidat(Kandidat kandidat) {
        if (kandidat == null) {
            catatPesan("Data kandidat tidak boleh null!");
            return false;
        }
        Pemilihan pemilihan = pemilihanService.cariPemilihan(kandidat.getIdPemilihan());
        if (pemilihan == null) {
            catatPesan("Pemilihan untuk kandidat ini tidak ditemukan!");
            return false;
        }
        if (pemilihan.isHasilDirilis()) {
            catatPesan("Kandidat tidak dapat ditambah karena hasil sudah dirilis!");
            return false;
        }
        if (hitungTotalSuara(kandidat.getIdPemilihan()) > 0) {
            catatPesan("Kandidat tidak dapat ditambah karena sudah ada suara yang masuk!");
            return false;
        }
        if (kandidat.getIdKandidat() <= 0) {
            int nextId = 1;
            for (Kandidat k : daftarKandidat) {
                nextId = Math.max(nextId, k.getIdKandidat() + 1);
            }
            kandidat.setIdKandidat(nextId);
        }
        for (Kandidat k : daftarKandidat) {
            if (k.getIdKandidat() == kandidat.getIdKandidat()) {
                catatPesan("ID kandidat sudah dipakai!");
                return false;
            }
            if (k.getIdPemilihan() == kandidat.getIdPemilihan()
                    && k.getNomorUrut() == kandidat.getNomorUrut()) {
                catatPesan("Nomor urut sudah dipakai pada pemilihan ini!");
                return false;
            }
        }
        daftarKandidat.add(kandidat);
        catatPesan("Kandidat berhasil ditambahkan: " + kandidat);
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
            catatPesan("Data anggota tidak boleh null!");
            return false;
        }
        if (!pemilihanService.isPemilihanDibuka(idPemilihan)) {
            catatPesan("Suara ditolak: pemilihan sedang tidak dibuka.");
            return false;
        }
        if (!anggota.dapatMemilih()) {
            catatPesan("Suara ditolak: anggota tidak berhak memilih atau sudah memilih.");
            return false;
        }
        Kandidat kandidat = cariKandidat(idKandidat);
        if (kandidat == null || kandidat.getIdPemilihan() != idPemilihan) {
            catatPesan("Suara ditolak: kandidat tidak ada pada pemilihan ini.");
            return false;
        }

        Suara suara = new Suara(idPemilihan, idKandidat);
        if (!suara.isValid() || !anggota.tandaiSudahMemilih()) {
            catatPesan("Suara ditolak: data suara atau kode akses tidak valid.");
            return false;
        }

        suara.setIdSuara(idSuaraBerikutnya++);   // tidak ada data pemilih di Suara, jadi ID suara digenerate di sini
        daftarSuara.add(suara);
        kandidat.tambahSuara();
        catatPesan("Suara berhasil disimpan.");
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
            catatPesan("Hasil belum dapat dilihat.");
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
