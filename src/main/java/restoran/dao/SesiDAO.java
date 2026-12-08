package restoran.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import restoran.model.SesiWaktu;
import restoran.util.DBConnection;

public class SesiDAO {

    public List<SesiWaktu> getAll() throws SQLException {
        List<SesiWaktu> list = new ArrayList<>();
        String sql = "SELECT * FROM sesi_waktu ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new SesiWaktu(
                    rs.getInt("id"),
                    rs.getString("nama_sesi"),
                    rs.getTime("jam_mulai").toLocalTime(),
                    rs.getTime("jam_selesai").toLocalTime()
                ));
            }
        }
        return list;
    }
}