package restoran.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import restoran.model.Meja;
import restoran.util.DBConnection;

public class MejaDAO {

    public List<Meja> getAll() throws SQLException {
        List<Meja> list = new ArrayList<>();
        String sql = "SELECT * FROM meja ORDER BY nomor_meja ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean insert(Meja m) throws SQLException {
        String sql = "INSERT INTO meja (nomor_meja, kapasitas, area, biaya_tambahan) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getNomorMeja());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, m.getArea());
            ps.setDouble(4, m.getBiayaTambahan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Meja m) throws SQLException {
        String sql = "UPDATE meja SET nomor_meja=?, kapasitas=?, area=?, biaya_tambahan=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getNomorMeja());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, m.getArea());
            ps.setDouble(4, m.getBiayaTambahan());
            ps.setInt(5, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM meja WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Meja mapRow(ResultSet rs) throws SQLException {
        return new Meja(
            rs.getInt("id"),
            rs.getInt("nomor_meja"),
            rs.getInt("kapasitas"),
            rs.getString("area"),
            rs.getDouble("biaya_tambahan")
        );
    }
}