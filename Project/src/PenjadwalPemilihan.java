import java.time.LocalDateTime;

public interface PenjadwalPemilihan {

    void aturJadwal(int idPemilihan,
                    LocalDateTime waktuMulai,
                    LocalDateTime waktuSelesai);

    void bukaPemilihan(int idPemilihan);

    void tutupPemilihan(int idPemilihan);

    void perbaruiStatusPemilihan(int idPemilihan);

    boolean isPemilihanDibuka(int idPemilihan);
}