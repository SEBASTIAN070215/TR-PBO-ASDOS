package restoran;

import restoran.util.DBConnection;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Tes koneksi database dulu
        try (var c = DBConnection.getConnection()) {
            System.out.println("Koneksi database berhasil");
        } catch (Exception e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
        }
        // TODO: buka LoginFrame
        // SwingUtilities.invokeLater(() -> new restoran.gui.LoginFrame().setVisible(true));
    }
}
