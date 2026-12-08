package restoran.model;

public class Meja {
    private int id;
    private int nomorMeja;
    private int kapasitas;
    private String area; // INDOOR, OUTDOOR, VIP
    private double biayaTambahan;

    public Meja() {}

    public Meja(int id, int nomorMeja, int kapasitas, String area, double biayaTambahan) {
        this.id = id;
        this.nomorMeja = nomorMeja;
        this.kapasitas = kapasitas;
        this.area = area;
        this.biayaTambahan = biayaTambahan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNomorMeja() { return nomorMeja; }
    public void setNomorMeja(int nomorMeja) { this.nomorMeja = nomorMeja; }

    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public double getBiayaTambahan() { return biayaTambahan; }
    public void setBiayaTambahan(double biayaTambahan) { this.biayaTambahan = biayaTambahan; }

    @Override
    public String toString() {
        return "Meja " + nomorMeja + " - " + area;
    }
}