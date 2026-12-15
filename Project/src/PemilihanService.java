import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PemilihanService implements PenjadwalPemilihan {

    private List<Pemilihan> daftarPemilihan;

    public PemilihanService() {
        this.daftarPemilihan = new ArrayList<>();
    }

    public PemilihanService(List<Pemilihan> daftarPemilihan) {
        if (daftarPemilihan != null) {
            this.daftarPemilihan = daftarPemilihan;
        } else {
            this.daftarPemilihan = new ArrayList<>();
        }
    }

    public List<Pemilihan> getDaftarPemilihan() {
        return daftarPemilihan;
    }

    public void setDaftarPemilihan(List<Pemilihan> daftarPemilihan) {
        if (daftarPemilihan != null) {
            this.daftarPemilihan = daftarPemilihan;
        } else {
            System.out.println("Daftar pemilihan tidak boleh null!");
        }
    }

    // Jam acuan status. Di Modul 4 ganti dengan jam server database (SELECT NOW()).
    protected LocalDateTime waktuSekarang() {
        return LocalDateTime.now();
    }

    public boolean tambahPemilihan(Pemilihan pemilihan) {
        if (pemilihan == null) {
            System.out.println("Data pemilihan tidak boleh null!");
            return false;
        }
        if (cariPemilihan(pemilihan.getIdPemilihan()) != null) {
            System.out.println("ID pemilihan sudah dipakai!");
            return false;
        }
        pemilihan.sinkronkanStatus(waktuSekarang());
        daftarPemilihan.add(pemilihan);
        return true;
    }

    public Pemilihan cariPemilihan(int idPemilihan) {
        for (Pemilihan p : daftarPemilihan) {
            if (p.getIdPemilihan() == idPemilihan) {
                return p;
            }
        }
        return null;
    }

    public Pemilihan.Status getStatus(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        return (p == null) ? null : p.getStatus(waktuSekarang());
    }

    @Override
    public void aturJadwal(int idPemilihan, LocalDateTime waktuMulai, LocalDateTime waktuSelesai) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return;
        }
        if (p.isHasilDirilis()) {
            System.out.println("Jadwal tidak dapat diubah karena hasil sudah dirilis!");
            return;
        }
        if (p.aturJadwal(waktuMulai, waktuSelesai)) {
            p.sinkronkanStatus(waktuSekarang());
        }
    }

    @Override
    public void bukaPemilihan(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return;
        }
        if (p.isHasilDirilis()) {
            System.out.println("Pemilihan yang hasilnya sudah dirilis tidak dapat dibuka kembali!");
            return;
        }
        p.bukaManual();
    }

    @Override
    public void tutupPemilihan(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return;
        }
        p.tutupManual();
    }

    @Override
    public void perbaruiStatusPemilihan(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return;
        }
        p.sinkronkanStatus(waktuSekarang());
    }

    // Dipanggil berkala oleh PenjadwalThread (Modul 4).
    public void perbaruiSemuaStatus() {
        LocalDateTime sekarang = waktuSekarang();
        for (Pemilihan p : daftarPemilihan) {
            p.sinkronkanStatus(sekarang);
        }
    }

    @Override
    public boolean isPemilihanDibuka(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        return p != null && p.isDibuka(waktuSekarang());
    }

    public void kembaliKeJadwal(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return;
        }
        p.kembaliKeJadwal(waktuSekarang());
    }

    public boolean rilisHasil(int idPemilihan) {
        Pemilihan p = cariPemilihan(idPemilihan);
        if (p == null) {
            System.out.println("Pemilihan tidak ditemukan!");
            return false;
        }
        return p.rilisHasil(waktuSekarang());
    }
}