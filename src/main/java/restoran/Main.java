package restoran;

import javax.swing.SwingUtilities;
import restoran.gui.LoginFrame;
import restoran.util.DBConnection;

public class Main {
    public static void main(String[] args) {
        // Tes koneksi database dulu
        try (var c = DBConnection.getConnection()) {
            System.out.println("Koneksi database berhasil");
        } catch (Exception e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}