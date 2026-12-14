public class Kandidat {

    private int idKandidat;
    private int idPemilihan;
    private int nomorUrut;
    private String namaKetua;
    private String namaWakil;
    private String visi;
    private String misi;
    private String rekapKerjaNyata;
    private String fotoPath;
    private int jumlahSuara;

    public Kandidat() {}

    public Kandidat(int nomorUrut, String namaKetua, String namaWakil,
                    String visi, String misi, String rekapKerjaNyata) {
        setNomorUrut(nomorUrut);
        setNamaKetua(namaKetua);
        setNamaWakil(namaWakil);
        setVisi(visi);
        setMisi(misi);
        setRekapKerjaNyata(rekapKerjaNyata);
        this.jumlahSuara = 0;
    }

    public Kandidat(int idKandidat, int idPemilihan, int nomorUrut,
                    String namaKetua, String namaWakil, String visi,
                    String misi, String rekapKerjaNyata, String fotoPath, int jumlahSuara) {
        this(nomorUrut, namaKetua, namaWakil, visi, misi, rekapKerjaNyata);
        setIdKandidat(idKandidat);
        setIdPemilihan(idPemilihan);
        setFotoPath(fotoPath);
        setJumlahSuara(jumlahSuara);
    }

    public int getIdKandidat() {
        return idKandidat;
    }

    public void setIdKandidat(int idKandidat) {
        if (idKandidat >= 0) {
            this.idKandidat = idKandidat;
        } else {
            System.out.println("ID kandidat tidak boleh negatif!");
        }
    }

    public int getIdPemilihan() {
        return idPemilihan;
    }

    public void setIdPemilihan(int idPemilihan) {
        if (idPemilihan >= 0) {
            this.idPemilihan = idPemilihan;
        } else {
            System.out.println("ID pemilihan tidak boleh negatif!");
        }
    }

    public int getNomorUrut() {
        return nomorUrut;
    }

    public void setNomorUrut(int nomorUrut) {
        if (nomorUrut > 0) {
            this.nomorUrut = nomorUrut;
        } else {
            System.out.println("Nomor urut kandidat harus lebih dari 0!");
        }
    }

    public String getNamaKetua() {
        return namaKetua;
    }

    public void setNamaKetua(String namaKetua) {
        if (namaKetua != null && !namaKetua.trim().isEmpty()) {
            this.namaKetua = namaKetua.trim();
        } else {
            System.out.println("Nama ketua calon tidak boleh kosong!");
        }
    }

    public String getNamaWakil() {
        return namaWakil;
    }

    public void setNamaWakil(String namaWakil) {
        if (namaWakil != null && !namaWakil.trim().isEmpty()) {
            this.namaWakil = namaWakil.trim();
        } else {
            System.out.println("Nama wakil calon tidak boleh kosong!");
        }
    }

    public String getVisi() {
        return visi;
    }

    public void setVisi(String visi) {
        this.visi = (visi == null) ? "" : visi.trim();
    }

    public String getMisi() {
        return misi;
    }

    public void setMisi(String misi) {
        this.misi = (misi == null) ? "" : misi.trim();
    }

    public String getRekapKerjaNyata() {
        return rekapKerjaNyata;
    }

    public void setRekapKerjaNyata(String rekapKerjaNyata) {
        this.rekapKerjaNyata = (rekapKerjaNyata == null) ? "" : rekapKerjaNyata.trim();
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = (fotoPath == null) ? "" : fotoPath.trim();
    }

    public int getJumlahSuara() {
        return jumlahSuara;
    }

    public void setJumlahSuara(int jumlahSuara) {
        if (jumlahSuara >= 0) {
            this.jumlahSuara = jumlahSuara;
        } else {
            System.out.println("Jumlah suara tidak boleh negatif!");
        }
    }

    public String getNamaPasangan() {
        return namaKetua + " & " + namaWakil;
    }

    public void tambahSuara() {
        this.jumlahSuara++;
    }

    public String getRingkasanProfil() {
        return String.format(
                "Paslon %02d: %s%nVisi: %s%nMisi: %s%nRekap Kerja Nyata: %s",
                nomorUrut, getNamaPasangan(), visi, misi, rekapKerjaNyata
        );
    }

    @Override
    public String toString() {
        return String.format("Paslon %02d - %s", nomorUrut, getNamaPasangan());
    }
}
