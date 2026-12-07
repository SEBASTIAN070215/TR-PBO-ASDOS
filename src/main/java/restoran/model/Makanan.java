package restoran.model;

public class Makanan extends Menu {
    public Makanan(int id, String nama, double harga, int stok) {
        super(id, nama, harga, stok);
    }

    @Override
    public double hitungHarga(int jumlah) { return harga * jumlah; }
}
