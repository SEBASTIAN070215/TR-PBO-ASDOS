package restoran.model;

public class Minuman extends Menu {
    public Minuman(int id, String nama, double harga, int stok) {
        super(id, nama, harga, stok);
    }

    @Override
    public double hitungHarga(int jumlah) { return harga * jumlah; }
}
