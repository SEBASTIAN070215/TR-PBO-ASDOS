package restoran.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import restoran.model.Menu;
import restoran.util.DBConnection;

public class MenuDAO {

    public List<Menu> getAll() throws SQLException {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM menu ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Menu> searchByName(String keyword) throws SQLException {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM menu WHERE nama LIKE ? ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean insert(Menu m) throws SQLException {
        String sql = "INSERT INTO menu (nama, kategori, harga, stok, diskon_persen) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.setDouble(5, m.getDiskonPersen());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Menu m) throws SQLException {
        String sql = "UPDATE menu SET nama=?, kategori=?, harga=?, stok=?, diskon_persen=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.setDouble(5, m.getDiskonPersen());
            ps.setInt(6, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM menu WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Menu mapRow(ResultSet rs) throws SQLException {
        return new Menu(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("kategori"),
            rs.getDouble("harga"),
            rs.getInt("stok"),
            rs.getDouble("diskon_persen")
        );
    }
}