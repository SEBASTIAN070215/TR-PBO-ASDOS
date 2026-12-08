package restoran.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import restoran.model.DetailReservasi;
import restoran.model.Reservasi;
import restoran.util.DBConnection;

public class ReservasiDAO {

    // Cek apakah meja sudah dipesan (status AKTIF) pada tanggal & sesi tertentu
    public boolean isMejaTerpakai(int mejaId, LocalDate tanggal, int sesiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservasi WHERE meja_id=? AND tanggal=? AND sesi_id=? AND status='AKTIF'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mejaId);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setInt(3, sesiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Simpan reservasi, detail menu, potong stok, dan otomatis buat record transaksi
    public int buatReservasiLengkap(Reservasi r, List<DetailReservasi> details) throws SQLException {
        String sqlRes = "INSERT INTO reservasi (user_id, meja_id, sesi_id, tanggal, status, total) VALUES (?, ?, ?, ?, 'AKTIF', ?)";
        String sqlDet = "INSERT INTO detail_reservasi (reservasi_id, menu_id, jumlah, subtotal) VALUES (?, ?, ?, ?)";
        String sqlStok = "UPDATE menu SET stok = stok - ? WHERE id = ? AND stok >= ?";
        String sqlTrx = "INSERT INTO transaksi (reservasi_id, status_bayar, total_bayar) VALUES (?, 'BELUM_BAYAR', ?)";

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            int reservasiId;
            try (PreparedStatement ps = conn.prepareStatement(sqlRes, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, r.getUserId());
                ps.setInt(2, r.getMejaId());
                ps.setInt(3, r.getSesiId());
                ps.setDate(4, Date.valueOf(r.getTanggal()));
                ps.setDouble(5, r.getTotal());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Gagal mendapatkan ID reservasi.");
                    reservasiId = keys.getInt(1);
                }
            }

            try (PreparedStatement psDet = conn.prepareStatement(sqlDet);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                for (DetailReservasi d : details) {
                    psDet.setInt(1, reservasiId);
                    psDet.setInt(2, d.getMenuId());
                    psDet.setInt(3, d.getJumlah());
                    psDet.setDouble(4, d.getSubtotal());
                    psDet.addBatch();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setInt(2, d.getMenuId());
                    psStok.setInt(3, d.getJumlah());
                    if (psStok.executeUpdate() == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk menu: " + d.getNamaMenu());
                    }
                }
                psDet.executeBatch();
            }

            try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                psTrx.setInt(1, reservasiId);
                psTrx.setDouble(2, r.getTotal());
                psTrx.executeUpdate();
            }

            conn.commit();
            return reservasiId;
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public List<Reservasi> getAll(String filterStatus) throws SQLException {
        List<Reservasi> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, u.nama AS nama_member, m.nomor_meja, m.area, s.nama_sesi " +
            "FROM reservasi r " +
            "JOIN users u ON r.user_id = u.id " +
            "JOIN meja m ON r.meja_id = m.id " +
            "JOIN sesi_waktu s ON r.sesi_id = s.id "
        );
        boolean hasFilter = filterStatus != null && !filterStatus.equalsIgnoreCase("Semua Status");
        if (hasFilter) {
            sql.append("WHERE r.status = ? ");
        }
        sql.append("ORDER BY r.id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasFilter) {
                ps.setString(1, filterStatus.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Reservasi> getByUserId(int userId) throws SQLException {
        List<Reservasi> list = new ArrayList<>();
        String sql = "SELECT r.*, u.nama AS nama_member, m.nomor_meja, m.area, s.nama_sesi " +
                     "FROM reservasi r " +
                     "JOIN users u ON r.user_id = u.id " +
                     "JOIN meja m ON r.meja_id = m.id " +
                     "JOIN sesi_waktu s ON r.sesi_id = s.id " +
                     "WHERE r.user_id = ? ORDER BY r.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateStatus(int reservasiId, String statusBaru) throws SQLException {
        String sql = "UPDATE reservasi SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru.toUpperCase());
            ps.setInt(2, reservasiId);
            return ps.executeUpdate() > 0;
        }
    }

    private Reservasi mapRow(ResultSet rs) throws SQLException {
        Reservasi r = new Reservasi(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("meja_id"),
            rs.getInt("sesi_id"),
            rs.getDate("tanggal").toLocalDate(),
            rs.getString("status"),
            rs.getDouble("total")
        );
        r.setNamaMember(rs.getString("nama_member"));
        r.setInfoMeja("Meja " + rs.getInt("nomor_meja") + " - " + rs.getString("area"));
        r.setNamaSesi(rs.getString("nama_sesi"));
        return r;
    }
    
    public List<DetailReservasi> getDetailsByReservasiId(int reservasiId) throws SQLException {
        List<DetailReservasi> list = new ArrayList<>();
        String sql = "SELECT d.*, m.nama AS nama_menu FROM detail_reservasi d " +
                     "JOIN menu m ON d.menu_id = m.id WHERE d.reservasi_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservasiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailReservasi d = new DetailReservasi(
                        rs.getInt("menu_id"),
                        rs.getString("nama_menu"),
                        rs.getInt("jumlah"),
                        rs.getDouble("subtotal")
                    );
                    d.setId(rs.getInt("id"));
                    d.setReservasiId(reservasiId);
                    list.add(d);
                }
            }
        }
        return list;
    }

    public boolean batalkanReservasi(int reservasiId) throws SQLException {
        String sqlCek = "SELECT status FROM reservasi WHERE id = ?";
        String sqlBatal = "UPDATE reservasi SET status = 'BATAL' WHERE id = ?";
        String sqlDetail = "SELECT menu_id, jumlah FROM detail_reservasi WHERE reservasi_id = ?";
        String sqlRestok = "UPDATE menu SET stok = stok + ? WHERE id = ?";

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                ps.setInt(1, reservasiId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !"AKTIF".equalsIgnoreCase(rs.getString("status"))) {
                        conn.rollback();
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlBatal)) {
                ps.setInt(1, reservasiId);
                ps.executeUpdate();
            }
            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                 PreparedStatement psRestok = conn.prepareStatement(sqlRestok)) {
                psDet.setInt(1, reservasiId);
                try (ResultSet rs = psDet.executeQuery()) {
                    while (rs.next()) {
                        psRestok.setInt(1, rs.getInt("jumlah"));
                        psRestok.setInt(2, rs.getInt("menu_id"));
                        psRestok.addBatch();
                    }
                }
                psRestok.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
}