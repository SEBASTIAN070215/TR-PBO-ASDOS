package restoran.model;

import java.time.LocalDateTime;

public class Transaksi {
    private int id;
    private int reservasiId;
    private LocalDateTime tanggalBayar;
    private String statusBayar; // BELUM_BAYAR, LUNAS, REFUND
    private double totalBayar;

    public Transaksi() {}

    public Transaksi(int id, int reservasiId, LocalDateTime tanggalBayar, String statusBayar, double totalBayar) {
        this.id = id;
        this.reservasiId = reservasiId;
        this.tanggalBayar = tanggalBayar;
        this.statusBayar = statusBayar;
        this.totalBayar = totalBayar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservasiId() { return reservasiId; }
    public void setReservasiId(int reservasiId) { this.reservasiId = reservasiId; }

    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }

    public double getTotalBayar() { return totalBayar; }
    public void setTotalBayar(double totalBayar) { this.totalBayar = totalBayar; }
}