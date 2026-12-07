package restoran.controller;

import restoran.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Controller Admin Master:
 * 1. CRUD data Menu (Create, Read, Update, Delete)
 * 2. Pengaturan 3 Sesi Waktu operasional
 * 3. Pengaturan Harga paket/tambahan
 * 4. Pengaturan Meja (kapasitas maksimal 20 meja)
 */
public class AdminMasterController {

    public static final int MAX_SESI = 3;
    public static final int MAX_MEJA = 20;

    // ===== 1. CRUD MENU =====

    // READ: ambil semua data menu.
    // Kolom: [0]=id, [1]=nama, [2]=jenis, [3]=harga, [4]=stok, [5]=diskon_persen
    public ArrayList<String[]> getAllMenu() {
        ArrayList<String[]> hasil = new ArrayList<String[]>();
        String sql = "SELECT id, nama, jenis, harga, stok, diskon_persen FROM menu ORDER BY id ASC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                hasil.add(ambilBarisMenu(rs));
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data menu: " + e.getMessage());
        }

        return hasil;
    }

    // READ: ambil data menu berdasarkan jenis (MAKANAN, MINUMAN, atau PAKET).
    public ArrayList<String[]> getMenuByJenis(String jenis) {
        ArrayList<String[]> hasil = new ArrayList<String[]>();
        if (!isJenisMenuValid(jenis)) {
            return hasil;
        }

        String sql = "SELECT id, nama, jenis, harga, stok, diskon_persen FROM menu WHERE jenis = ? ORDER BY id ASC";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, jenis.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                hasil.add(ambilBarisMenu(rs));
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data menu: " + e.getMessage());
        }

        return hasil;
    }

    // READ: ambil satu data menu berdasarkan id.
    public String[] getMenuById(int id) {
        if (id <= 0) {
            return null;
        }

        String[] data = null;
        String sql = "SELECT id, nama, jenis, harga, stok, diskon_persen FROM menu WHERE id = ?";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                data = ambilBarisMenu(rs);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil detail menu: " + e.getMessage());
        }

        return data;
    }

    // CREATE: tambah menu baru.
    // Hasil: "OK" kalau berhasil, selain itu berisi pesan gagal.
    public String insertMenu(String nama, String jenis, double harga, int stok, double diskonPersen) {
        String pesanValidasi = cekInputMenu(nama, jenis, harga, stok, diskonPersen);
        if (pesanValidasi != null) {
            return pesanValidasi;
        }

        String sql = "INSERT INTO menu (nama, jenis, harga, stok, diskon_persen) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama.trim());
            ps.setString(2, jenis.trim().toUpperCase());
            ps.setDouble(3, harga);
            ps.setInt(4, stok);
            ps.setDouble(5, diskonPersen);
            ps.executeUpdate();

            ps.close();
            conn.close();
            return "OK";
        } catch (Exception e) {
            return "Gagal menambah menu: " + e.getMessage();
        }
    }

    // UPDATE: ubah data menu berdasarkan id.
    public String updateMenu(int id, String nama, String jenis, double harga, int stok, double diskonPersen) {
        if (id <= 0) {
            return "ID menu tidak valid";
        }
        String pesanValidasi = cekInputMenu(nama, jenis, harga, stok, diskonPersen);
        if (pesanValidasi != null) {
            return pesanValidasi;
        }

        String sql = "UPDATE menu SET nama = ?, jenis = ?, harga = ?, stok = ?, diskon_persen = ? WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama.trim());
            ps.setString(2, jenis.trim().toUpperCase());
            ps.setDouble(3, harga);
            ps.setInt(4, stok);
            ps.setDouble(5, diskonPersen);
            ps.setInt(6, id);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Menu tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah menu: " + e.getMessage();
        }
    }

    // DELETE: hapus menu berdasarkan id.
    public String deleteMenu(int id) {
        if (id <= 0) {
            return "ID menu tidak valid";
        }

        String sql = "DELETE FROM menu WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Menu tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Menu tidak dapat dihapus (mungkin masih dipakai di reservasi): " + e.getMessage();
        }
    }

    // ===== 2. PENGATURAN 3 SESI WAKTU OPERASIONAL =====

    // READ: ambil semua sesi waktu operasional.
    // Kolom: [0]=id, [1]=nama_sesi, [2]=jam_mulai, [3]=jam_selesai
    public ArrayList<String[]> getAllSesi() {
        ArrayList<String[]> hasil = new ArrayList<String[]>();
        String sql = "SELECT id, nama_sesi, jam_mulai, jam_selesai FROM sesi_waktu ORDER BY jam_mulai ASC, id ASC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = new String[4];
                baris[0] = rs.getString("id");
                baris[1] = rs.getString("nama_sesi");
                baris[2] = rs.getString("jam_mulai");
                baris[3] = rs.getString("jam_selesai");
                hasil.add(baris);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data sesi waktu: " + e.getMessage());
        }

        return hasil;
    }

    // CREATE: tambah sesi waktu operasional (maksimal 3 sesi).
    // Format jam contoh: "11:00" atau "11:00:00"
    public String insertSesi(String namaSesi, String jamMulai, String jamSelesai) {
        if (namaSesi == null || namaSesi.trim().isEmpty()) {
            return "Nama sesi tidak boleh kosong";
        }

        LocalTime mulai = ubahKeJam(jamMulai);
        LocalTime selesai = ubahKeJam(jamSelesai);
        if (mulai == null || selesai == null) {
            return "Format jam salah, gunakan format HH:mm atau HH:mm:ss";
        }
        if (!mulai.isBefore(selesai)) {
            return "Jam mulai harus lebih awal dari jam selesai";
        }

        String sqlCekJumlah = "SELECT COUNT(*) FROM sesi_waktu";
        String sqlCekBentrok = "SELECT COUNT(*) FROM sesi_waktu WHERE jam_mulai < ? AND jam_selesai > ?";
        String sqlInsert = "INSERT INTO sesi_waktu (nama_sesi, jam_mulai, jam_selesai) VALUES (?, ?, ?)";

        try {
            Connection conn = DBConnection.getConnection();

            // Cek batas maksimal 3 sesi waktu
            PreparedStatement psJumlah = conn.prepareStatement(sqlCekJumlah);
            ResultSet rsJumlah = psJumlah.executeQuery();
            rsJumlah.next();
            int jumlahSesi = rsJumlah.getInt(1);
            rsJumlah.close();
            psJumlah.close();

            if (jumlahSesi >= MAX_SESI) {
                conn.close();
                return "Maksimal hanya boleh ada " + MAX_SESI + " sesi waktu operasional";
            }

            // Cek apakah jam sesi bertabrakan dengan sesi lain
            PreparedStatement psBentrok = conn.prepareStatement(sqlCekBentrok);
            psBentrok.setTime(1, Time.valueOf(selesai));
            psBentrok.setTime(2, Time.valueOf(mulai));
            ResultSet rsBentrok = psBentrok.executeQuery();
            rsBentrok.next();
            int bentrok = rsBentrok.getInt(1);
            rsBentrok.close();
            psBentrok.close();

            if (bentrok > 0) {
                conn.close();
                return "Jam sesi bertabrakan dengan sesi waktu lain";
            }

            PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
            psInsert.setString(1, namaSesi.trim());
            psInsert.setTime(2, Time.valueOf(mulai));
            psInsert.setTime(3, Time.valueOf(selesai));
            psInsert.executeUpdate();

            psInsert.close();
            conn.close();
            return "OK";
        } catch (Exception e) {
            return "Gagal menambah sesi waktu: " + e.getMessage();
        }
    }

    // UPDATE: ubah pengaturan sesi waktu operasional berdasarkan id.
    public String updateSesi(int id, String namaSesi, String jamMulai, String jamSelesai) {
        if (id <= 0) {
            return "ID sesi tidak valid";
        }
        if (namaSesi == null || namaSesi.trim().isEmpty()) {
            return "Nama sesi tidak boleh kosong";
        }

        LocalTime mulai = ubahKeJam(jamMulai);
        LocalTime selesai = ubahKeJam(jamSelesai);
        if (mulai == null || selesai == null) {
            return "Format jam salah, gunakan format HH:mm atau HH:mm:ss";
        }
        if (!mulai.isBefore(selesai)) {
            return "Jam mulai harus lebih awal dari jam selesai";
        }

        String sqlCekBentrok = "SELECT COUNT(*) FROM sesi_waktu WHERE jam_mulai < ? AND jam_selesai > ? AND id <> ?";
        String sqlUpdate = "UPDATE sesi_waktu SET nama_sesi = ?, jam_mulai = ?, jam_selesai = ? WHERE id = ?";

        try {
            Connection conn = DBConnection.getConnection();

            PreparedStatement psBentrok = conn.prepareStatement(sqlCekBentrok);
            psBentrok.setTime(1, Time.valueOf(selesai));
            psBentrok.setTime(2, Time.valueOf(mulai));
            psBentrok.setInt(3, id);
            ResultSet rsBentrok = psBentrok.executeQuery();
            rsBentrok.next();
            int bentrok = rsBentrok.getInt(1);
            rsBentrok.close();
            psBentrok.close();

            if (bentrok > 0) {
                conn.close();
                return "Jam sesi bertabrakan dengan sesi waktu lain";
            }

            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setString(1, namaSesi.trim());
            psUpdate.setTime(2, Time.valueOf(mulai));
            psUpdate.setTime(3, Time.valueOf(selesai));
            psUpdate.setInt(4, id);
            int baris = psUpdate.executeUpdate();

            psUpdate.close();
            conn.close();

            if (baris == 0) {
                return "Sesi waktu tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah sesi waktu: " + e.getMessage();
        }
    }

    // DELETE: hapus sesi waktu berdasarkan id.
    public String deleteSesi(int id) {
        if (id <= 0) {
            return "ID sesi tidak valid";
        }

        String sql = "DELETE FROM sesi_waktu WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Sesi waktu tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Sesi waktu tidak dapat dihapus (mungkin masih dipakai di reservasi): " + e.getMessage();
        }
    }

    // ===== 3. PENGATURAN HARGA PAKET & BIAYA TAMBAHAN =====

    // READ: ambil pengaturan harga global (id = 1).
    // Kolom: [0]=id, [1]=biaya_reservasi, [2]=service_persen, [3]=pajak_persen
    public String[] getPengaturanHarga() {
        String[] data = new String[]{"1", "0", "0", "10"};
        String sql = "SELECT id, biaya_reservasi, service_persen, pajak_persen FROM pengaturan_harga WHERE id = 1";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                data[0] = rs.getString("id");
                data[1] = rs.getString("biaya_reservasi");
                data[2] = rs.getString("service_persen");
                data[3] = rs.getString("pajak_persen");
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil pengaturan harga: " + e.getMessage());
        }

        return data;
    }

    // UPDATE: simpan biaya reservasi, service (%), dan pajak (%) di tabel pengaturan_harga.
    public String updatePengaturanHarga(double biayaReservasi, double servicePersen, double pajakPersen) {
        if (biayaReservasi < 0) {
            return "Biaya reservasi tidak boleh negatif";
        }
        if (servicePersen < 0 || servicePersen > 100) {
            return "Service persen harus antara 0 sampai 100";
        }
        if (pajakPersen < 0 || pajakPersen > 100) {
            return "Pajak persen harus antara 0 sampai 100";
        }

        String sqlUpdate = "UPDATE pengaturan_harga SET biaya_reservasi = ?, service_persen = ?, pajak_persen = ? WHERE id = 1";
        String sqlInsert = "INSERT INTO pengaturan_harga (id, biaya_reservasi, service_persen, pajak_persen) VALUES (1, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getConnection();

            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setDouble(1, biayaReservasi);
            psUpdate.setDouble(2, servicePersen);
            psUpdate.setDouble(3, pajakPersen);
            int baris = psUpdate.executeUpdate();
            psUpdate.close();

            // Jika baris id=1 belum ada, buat baru
            if (baris == 0) {
                PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
                psInsert.setDouble(1, biayaReservasi);
                psInsert.setDouble(2, servicePersen);
                psInsert.setDouble(3, pajakPersen);
                psInsert.executeUpdate();
                psInsert.close();
            }

            conn.close();
            return "OK";
        } catch (Exception e) {
            return "Gagal menyimpan pengaturan harga: " + e.getMessage();
        }
    }

    // UPDATE: atur harga dan diskon khusus menu jenis PAKET.
    public String updateHargaPaket(int idMenu, double harga, double diskonPersen) {
        if (idMenu <= 0) {
            return "ID menu paket tidak valid";
        }
        if (harga < 0) {
            return "Harga paket tidak boleh negatif";
        }
        if (diskonPersen < 0 || diskonPersen > 100) {
            return "Diskon paket harus antara 0 sampai 100";
        }

        String sql = "UPDATE menu SET harga = ?, diskon_persen = ? WHERE id = ? AND jenis = 'PAKET'";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, harga);
            ps.setDouble(2, diskonPersen);
            ps.setInt(3, idMenu);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Menu paket tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah harga paket: " + e.getMessage();
        }
    }

    // UPDATE: atur biaya tambahan meja (misalnya meja VIP atau OUTDOOR).
    public String updateBiayaTambahanMeja(int idMeja, double biayaTambahan) {
        if (idMeja <= 0) {
            return "ID meja tidak valid";
        }
        if (biayaTambahan < 0) {
            return "Biaya tambahan tidak boleh negatif";
        }

        String sql = "UPDATE meja SET biaya_tambahan = ? WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, biayaTambahan);
            ps.setInt(2, idMeja);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Meja tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah biaya tambahan meja: " + e.getMessage();
        }
    }

    // ===== 4. PENGATURAN MEJA (KAPASITAS MAKSIMAL 20 MEJA) =====

    // READ: ambil semua data meja.
    // Kolom: [0]=id, [1]=nomor_meja, [2]=kapasitas, [3]=area, [4]=biaya_tambahan
    public ArrayList<String[]> getAllMeja() {
        ArrayList<String[]> hasil = new ArrayList<String[]>();
        String sql = "SELECT id, nomor_meja, kapasitas, area, biaya_tambahan FROM meja ORDER BY nomor_meja ASC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = new String[5];
                baris[0] = rs.getString("id");
                baris[1] = rs.getString("nomor_meja");
                baris[2] = rs.getString("kapasitas");
                baris[3] = rs.getString("area");
                baris[4] = rs.getString("biaya_tambahan");
                hasil.add(baris);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data meja: " + e.getMessage());
        }

        return hasil;
    }

    // READ: hitung total meja yang sudah terdaftar (maksimal 20).
    public int getJumlahMeja() {
        int jumlah = 0;
        String sql = "SELECT COUNT(*) FROM meja";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                jumlah = rs.getInt(1);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal menghitung jumlah meja: " + e.getMessage());
        }

        return jumlah;
    }

    // CREATE: tambah meja baru (maksimal 20 meja).
    public String insertMeja(int nomorMeja, int kapasitas, String area, double biayaTambahan) {
        String pesanValidasi = cekInputMeja(nomorMeja, kapasitas, area, biayaTambahan);
        if (pesanValidasi != null) {
            return pesanValidasi;
        }

        String sqlCekJumlah = "SELECT COUNT(*) FROM meja";
        String sqlCekNomor = "SELECT COUNT(*) FROM meja WHERE nomor_meja = ?";
        String sqlInsert = "INSERT INTO meja (nomor_meja, kapasitas, area, biaya_tambahan) VALUES (?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getConnection();

            // Cek kapasitas maksimal 20 meja
            PreparedStatement psJumlah = conn.prepareStatement(sqlCekJumlah);
            ResultSet rsJumlah = psJumlah.executeQuery();
            rsJumlah.next();
            int jumlahMeja = rsJumlah.getInt(1);
            rsJumlah.close();
            psJumlah.close();

            if (jumlahMeja >= MAX_MEJA) {
                conn.close();
                return "Kapasitas maksimal " + MAX_MEJA + " meja sudah tercapai";
            }

            // Cek nomor meja tidak boleh kembar
            PreparedStatement psNomor = conn.prepareStatement(sqlCekNomor);
            psNomor.setInt(1, nomorMeja);
            ResultSet rsNomor = psNomor.executeQuery();
            rsNomor.next();
            int duplikat = rsNomor.getInt(1);
            rsNomor.close();
            psNomor.close();

            if (duplikat > 0) {
                conn.close();
                return "Nomor meja " + nomorMeja + " sudah terdaftar";
            }

            PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
            psInsert.setInt(1, nomorMeja);
            psInsert.setInt(2, kapasitas);
            psInsert.setString(3, area.trim().toUpperCase());
            psInsert.setDouble(4, biayaTambahan);
            psInsert.executeUpdate();

            psInsert.close();
            conn.close();
            return "OK";
        } catch (Exception e) {
            return "Gagal menambah meja: " + e.getMessage();
        }
    }

    // UPDATE: ubah data meja berdasarkan id.
    public String updateMeja(int id, int nomorMeja, int kapasitas, String area, double biayaTambahan) {
        if (id <= 0) {
            return "ID meja tidak valid";
        }
        String pesanValidasi = cekInputMeja(nomorMeja, kapasitas, area, biayaTambahan);
        if (pesanValidasi != null) {
            return pesanValidasi;
        }

        String sqlCekNomor = "SELECT COUNT(*) FROM meja WHERE nomor_meja = ? AND id <> ?";
        String sqlUpdate = "UPDATE meja SET nomor_meja = ?, kapasitas = ?, area = ?, biaya_tambahan = ? WHERE id = ?";

        try {
            Connection conn = DBConnection.getConnection();

            PreparedStatement psNomor = conn.prepareStatement(sqlCekNomor);
            psNomor.setInt(1, nomorMeja);
            psNomor.setInt(2, id);
            ResultSet rsNomor = psNomor.executeQuery();
            rsNomor.next();
            int duplikat = rsNomor.getInt(1);
            rsNomor.close();
            psNomor.close();

            if (duplikat > 0) {
                conn.close();
                return "Nomor meja " + nomorMeja + " sudah dipakai meja lain";
            }

            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, nomorMeja);
            psUpdate.setInt(2, kapasitas);
            psUpdate.setString(3, area.trim().toUpperCase());
            psUpdate.setDouble(4, biayaTambahan);
            psUpdate.setInt(5, id);
            int baris = psUpdate.executeUpdate();

            psUpdate.close();
            conn.close();

            if (baris == 0) {
                return "Meja tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Gagal mengubah meja: " + e.getMessage();
        }
    }

    // DELETE: hapus meja berdasarkan id.
    public String deleteMeja(int id) {
        if (id <= 0) {
            return "ID meja tidak valid";
        }

        String sql = "DELETE FROM meja WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int baris = ps.executeUpdate();

            ps.close();
            conn.close();

            if (baris == 0) {
                return "Meja tidak ditemukan";
            }
            return "OK";
        } catch (Exception e) {
            return "Meja tidak dapat dihapus (mungkin masih dipakai di reservasi): " + e.getMessage();
        }
    }

    // ===== FUNGSI BANTUAN SEDERHANA =====

    private String[] ambilBarisMenu(ResultSet rs) throws Exception {
        String[] baris = new String[6];
        baris[0] = rs.getString("id");
        baris[1] = rs.getString("nama");
        baris[2] = rs.getString("jenis");
        baris[3] = rs.getString("harga");
        baris[4] = rs.getString("stok");
        baris[5] = rs.getString("diskon_persen");
        return baris;
    }

    private String cekInputMenu(String nama, String jenis, double harga, int stok, double diskonPersen) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama menu tidak boleh kosong";
        }
        if (!isJenisMenuValid(jenis)) {
            return "Jenis menu harus MAKANAN, MINUMAN, atau PAKET";
        }
        if (harga < 0) {
            return "Harga menu tidak boleh negatif";
        }
        if (stok < 0) {
            return "Stok menu tidak boleh negatif";
        }
        if (diskonPersen < 0 || diskonPersen > 100) {
            return "Diskon menu harus antara 0 sampai 100";
        }
        return null;
    }

    private String cekInputMeja(int nomorMeja, int kapasitas, String area, double biayaTambahan) {
        if (nomorMeja <= 0) {
            return "Nomor meja harus lebih dari 0";
        }
        if (kapasitas <= 0) {
            return "Kapasitas kursi meja harus lebih dari 0";
        }
        if (!isAreaMejaValid(area)) {
            return "Area meja harus INDOOR, OUTDOOR, atau VIP";
        }
        if (biayaTambahan < 0) {
            return "Biaya tambahan meja tidak boleh negatif";
        }
        return null;
    }

    private boolean isJenisMenuValid(String jenis) {
        if (jenis == null) {
            return false;
        }
        String j = jenis.trim().toUpperCase();
        return j.equals("MAKANAN") || j.equals("MINUMAN") || j.equals("PAKET");
    }

    private boolean isAreaMejaValid(String area) {
        if (area == null) {
            return false;
        }
        String a = area.trim().toUpperCase();
        return a.equals("INDOOR") || a.equals("OUTDOOR") || a.equals("VIP");
    }

    private LocalTime ubahKeJam(String jam) {
        if (jam == null || jam.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(jam.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
