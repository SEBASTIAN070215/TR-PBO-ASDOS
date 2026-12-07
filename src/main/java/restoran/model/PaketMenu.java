package restoran.model;

public class PaketMenu extends Menu {
    private double diskonPersen;

    public PaketMenu(int id, String nama, double harga, int stok, double diskonPersen) {
        super(id, nama, harga, stok);
        this.diskonPersen = diskonPersen;
    }

    public double getDiskonPersen() { return diskonPersen; }

    @Override
    public double hitungHarga(int jumlah) {
        return harga * jumlah * (1 - diskonPersen / 100);
    }
}
