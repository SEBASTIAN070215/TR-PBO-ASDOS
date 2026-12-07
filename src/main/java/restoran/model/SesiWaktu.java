package restoran.model;

import java.time.LocalTime;

public class SesiWaktu {
    private int id;
    private String namaSesi;
    private LocalTime jamMulai, jamSelesai;

    public SesiWaktu(int id, String namaSesi, LocalTime jamMulai, LocalTime jamSelesai) {
        this.id = id; this.namaSesi = namaSesi;
        this.jamMulai = jamMulai; this.jamSelesai = jamSelesai;
    }
    public int getId() { return id; }
    public String getNamaSesi() { return namaSesi; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    @Override public String toString() { return namaSesi + " (" + jamMulai + "-" + jamSelesai + ")"; }
}
