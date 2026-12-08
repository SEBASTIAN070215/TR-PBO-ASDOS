package restoran.model;

public class Menu {
    protected int id;
    protected String nama;
    protected String kategori; // MAKANAN, MINUMAN, PAKET
    protected double harga;
    protected int stok;
    protected double diskonPersen;

    public Menu() {}

    // Constructor 4 parameter untuk subclass Makanan, Minuman, PaketMenu
    public Menu(int id, String nama, double harga, int stok) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    // Constructor lengkap untuk DAO & CRUD Admin
    public Menu(int id, String nama, String kategori, double harga, int stok, double diskonPersen) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.diskonPersen = diskonPersen;
    }

    public double hitungHarga(int jumlah) {
        return harga * jumlah;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public double getDiskonPersen() { return diskonPersen; }
    public void setDiskonPersen(double diskonPersen) { this.diskonPersen = diskonPersen; }
}