package restoran.model;

public class Meja {
    private int id, nomorMeja, kapasitas;
    private String area;            // INDOOR / OUTDOOR / VIP
    private double biayaTambahan;

    public Meja(int id, int nomorMeja, int kapasitas, String area, double biayaTambahan) {
        this.id = id; this.nomorMeja = nomorMeja; this.kapasitas = kapasitas;
        this.area = area; this.biayaTambahan = biayaTambahan;
    }
    public int getId() { return id; }
    public int getNomorMeja() { return nomorMeja; }
    public int getKapasitas() { return kapasitas; }
    public String getArea() { return area; }
    public double getBiayaTambahan() { return biayaTambahan; }
    @Override public String toString() { return "Meja " + nomorMeja + " (" + kapasitas + " kursi, " + area + ")"; }
}
