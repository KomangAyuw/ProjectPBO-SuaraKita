public class Suara {

    private int idSuara;
    private int idPemilihan;
    private int idKandidat;

    public Suara() {}

    public Suara(int idPemilihan, int idKandidat) {
        setIdPemilihan(idPemilihan);
        setIdKandidat(idKandidat);
    }

    public Suara(int idSuara, int idPemilihan, int idKandidat) {
        this(idPemilihan, idKandidat);
        setIdSuara(idSuara);
    }

    public int getIdSuara() {
        return idSuara;
    }

    public void setIdSuara(int idSuara) {
        if (idSuara >= 0) {
            this.idSuara = idSuara;
        } else {
            System.out.println("ID suara tidak boleh negatif!");
        }
    }

    public int getIdPemilihan() {
        return idPemilihan;
    }

    public void setIdPemilihan(int idPemilihan) {
        if (idPemilihan > 0) {
            this.idPemilihan = idPemilihan;
        } else {
            System.out.println("ID pemilihan pada suara harus lebih dari 0!");
        }
    }

    public int getIdKandidat() {
        return idKandidat;
    }

    public void setIdKandidat(int idKandidat) {
        if (idKandidat > 0) {
            this.idKandidat = idKandidat;
        } else {
            System.out.println("ID kandidat pada suara harus lebih dari 0!");
        }
    }

    public boolean isValid() {
        return idPemilihan > 0 && idKandidat > 0;
    }

    // Sengaja tidak ada data pemilih (memang tidak ada di class ini).
    @Override
    public String toString() {
        return "Suara{" +
                "idSuara=" + idSuara +
                ", idPemilihan=" + idPemilihan +
                ", idKandidat=" + idKandidat +
                '}';
    }
}