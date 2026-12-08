package restoran.model;

import java.time.LocalDate;

public class Reservasi {
    private int id;
    private int userId;
    private String namaMember; // hasil JOIN users
    private int mejaId;
    private String infoMeja;   // hasil JOIN meja (misal: "Meja 2 - INDOOR")
    private int sesiId;
    private String namaSesi;   // hasil JOIN sesi_waktu
    private LocalDate tanggal;
    private String status;     // AKTIF, SELESAI, BATAL
    private double total;

    public Reservasi() {}

    public Reservasi(int id, int userId, int mejaId, int sesiId, LocalDate tanggal, String status, double total) {
        this.id = id;
        this.userId = userId;
        this.mejaId = mejaId;
        this.sesiId = sesiId;
        this.tanggal = tanggal;
        this.status = status;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getNamaMember() { return namaMember; }
    public void setNamaMember(String namaMember) { this.namaMember = namaMember; }

    public int getMejaId() { return mejaId; }
    public void setMejaId(int mejaId) { this.mejaId = mejaId; }

    public String getInfoMeja() { return infoMeja; }
    public void setInfoMeja(String infoMeja) { this.infoMeja = infoMeja; }

    public int getSesiId() { return sesiId; }
    public void setSesiId(int sesiId) { this.sesiId = sesiId; }

    public String getNamaSesi() { return namaSesi; }
    public void setNamaSesi(String namaSesi) { this.namaSesi = namaSesi; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}