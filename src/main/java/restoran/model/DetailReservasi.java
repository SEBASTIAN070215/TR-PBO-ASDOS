package restoran.model;

public class DetailReservasi {
    private int id;
    private int reservasiId;
    private int menuId;
    private String namaMenu;
    private int jumlah;
    private double subtotal;

    public DetailReservasi() {}

    public DetailReservasi(int menuId, String namaMenu, int jumlah, double subtotal) {
        this.menuId = menuId;
        this.namaMenu = namaMenu;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservasiId() { return reservasiId; }
    public void setReservasiId(int reservasiId) { this.reservasiId = reservasiId; }

    public int getMenuId() { return menuId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }

    public String getNamaMenu() { return namaMenu; }
    public void setNamaMenu(String namaMenu) { this.namaMenu = namaMenu; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}