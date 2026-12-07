package restoran.controller;

import restoran.model.User;
import restoran.util.DBConnection;
import restoran.util.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 * Controller Admin:
 * 1. Lihat dan ubah jadwal reservasi (Read dan Update)
 * 2. Lihat rekap transaksi member (Read)
 * 3. Hapus akun admin lain (Delete)
 */
public class AdminTransaksiController {

    // ===== 1. JADWAL RESERVASI =====

    // READ: ambil semua jadwal reservasi. Satu baris = satu array String.
    public ArrayList<String[]> getJadwalReservasi() {
        ArrayList<String[]> hasil = new ArrayList<String[]>();

        String sql = "SELECT r.id, u.nama, m.nomor_meja, s.nama_sesi, r.tanggal, r.status, r.total_harga "
                + "FROM reservasi r "
                + "JOIN users u ON u.id = r.id_member "
                + "JOIN meja m ON m.id = r.id_meja "
                + "JOIN sesi_waktu s ON s.id = r.id_sesi "
                + "ORDER BY r.tanggal DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = new String[7];
                baris[0] = rs.getString("id");
                baris[1] = rs.getString("nama");
                baris[2] = rs.getString("nomor_meja");
                baris[3] = rs.getString("nama_sesi");
                baris[4] = rs.getString("tanggal");
                baris[5] = rs.getString("status");
                baris[6] = rs.getString("total_harga");
                hasil.add(baris);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil jadwal: " + e.getMessage());
        }

        return hasil;
    }

    // UPDATE: ubah meja, sesi, dan tanggal sebuah reservasi.
    // tanggal ditulis dengan format yyyy-MM-dd, contoh 2026-12-25
    // Hasil: "OK" kalau berhasil, selain itu berisi pesan gagal.
    public String updateJadwal(int idReservasi, int idMeja, int idSesi, String tanggal) {
        String sqlCek = "SELECT COUNT(*) FROM reservasi "
                + "WHERE id_meja = ? AND id_sesi = ? AND tanggal = ? "
                + "AND status = 'AKTIF' AND id <> ?";
        String sqlUbah = "UPDATE reservasi SET id_meja = ?, id_sesi = ?, tanggal = ? "
                + "WHERE id = ? AND status = 'AKTIF'";

        try {
            Connection conn = DBConnection.getConnection();

            // Cek dulu apakah meja sudah dipesan orang lain di sesi dan tanggal yang sama
            PreparedStatement psCek = conn.prepareStatement(sqlCek);
            psCek.setInt(1, idMeja);
            psCek.setInt(2, idSesi);
            psCek.setString(3, tanggal);
            psCek.setInt(4, idReservasi);
            ResultSet rs = psCek.executeQuery();
            rs.next();
            int jumlah = rs.getInt(1);
            rs.close();
            psCek.close();

            if (jumlah > 0) {
                conn.close();
                return "Meja sudah dipesan pada sesi dan tanggal tersebut";
            }

            // Kalau aman, ubah jadwalnya
            PreparedStatement psUbah = conn.prepareStatement(sqlUbah);
            psUbah.setInt(1, idMeja);
            psUbah.setInt(2, idSesi);
            psUbah.setString(3, tanggal);
            psUbah.setInt(4, idReservasi);
            int baris = psUbah.executeUpdate();
            psUbah.close();
            conn.close();

            if (baris == 0) {
                return "Reservasi tidak ditemukan atau sudah tidak aktif";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah jadwal: " + e.getMessage();
        }
    }

    // ===== 2. REKAP TRANSAKSI =====

    // READ: ambil semua transaksi dari semua member.
    public ArrayList<String[]> getRekapTransaksi() {
        ArrayList<String[]> hasil = new ArrayList<String[]>();

        String sql = "SELECT t.id, t.id_reservasi, u.nama, m.nomor_meja, t.tanggal_bayar, t.total, t.status "
                + "FROM transaksi t "
                + "JOIN reservasi r ON r.id = t.id_reservasi "
                + "JOIN users u ON u.id = r.id_member "
                + "JOIN meja m ON m.id = r.id_meja "
                + "ORDER BY t.tanggal_bayar DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = new String[7];
                baris[0] = rs.getString("id");
                baris[1] = rs.getString("id_reservasi");
                baris[2] = rs.getString("nama");
                baris[3] = rs.getString("nomor_meja");
                baris[4] = rs.getString("tanggal_bayar");
                baris[5] = rs.getString("total");
                baris[6] = rs.getString("status");
                hasil.add(baris);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil transaksi: " + e.getMessage());
        }

        return hasil;
    }

    // ===== 3. HAPUS ADMIN =====

    // DELETE: hapus akun admin lain.
    // Admin yang sedang login tidak boleh menghapus akunnya sendiri.
    // Hasil: "OK" kalau berhasil, selain itu berisi pesan gagal.
    public String deleteAdmin(int idAdmin) {
        User userLogin = Session.getUser();

        // Validasi: id yang dihapus tidak boleh sama dengan id yang sedang login
        if (userLogin != null) {
            if (userLogin.getId() == idAdmin) {
                return "Tidak bisa menghapus akun sendiri yang sedang login";
            }
        }

        String sql = "DELETE FROM users WHERE id = ? AND role = 'ADMIN'";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idAdmin);
            int baris = ps.executeUpdate();
            ps.close();
            conn.close();

            if (baris == 0) {
                return "Akun admin tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal menghapus admin: " + e.getMessage();
        }
    }
}
