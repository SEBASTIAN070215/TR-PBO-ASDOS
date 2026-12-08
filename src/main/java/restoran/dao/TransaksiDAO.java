package restoran.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import restoran.model.Transaksi;
import restoran.util.DBConnection;

public class TransaksiDAO {

    public List<Transaksi> getAll() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("tanggal_bayar");
                list.add(new Transaksi(
                    rs.getInt("id"),
                    rs.getInt("reservasi_id"),
                    ts != null ? ts.toLocalDateTime() : null,
                    rs.getString("status_bayar"),
                    rs.getDouble("total_bayar")
                ));
            }
        }
        return list;
    }

    public boolean tandaiLunasByReservasiId(int reservasiId) throws SQLException {
        String sql = "UPDATE transaksi SET status_bayar='LUNAS', tanggal_bayar=NOW() WHERE reservasi_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservasiId);
            return ps.executeUpdate() > 0;
        }
    }

    public double getTotalPendapatanLunas() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_bayar), 0) FROM transaksi WHERE status_bayar='LUNAS'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0;
    }
    public List<Transaksi> getByUserId(int userId) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.* FROM transaksi t " +
                     "JOIN reservasi r ON t.reservasi_id = r.id " +
                     "WHERE r.user_id = ? AND t.status_bayar = 'LUNAS' ORDER BY t.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("tanggal_bayar");
                    list.add(new Transaksi(
                        rs.getInt("id"),
                        rs.getInt("reservasi_id"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("status_bayar"),
                        rs.getDouble("total_bayar")
                    ));
                }
            }
        }
        return list;
    }
}