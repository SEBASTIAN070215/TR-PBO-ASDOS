package restoran.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import restoran.dao.MejaDAO;
import restoran.dao.MenuDAO;
import restoran.dao.ReservasiDAO;
import restoran.dao.SesiDAO;
import restoran.dao.TransaksiDAO;
import restoran.dao.UserDAO;
import restoran.model.DetailReservasi;
import restoran.model.Meja;
import restoran.model.Reservasi;
import restoran.model.SesiWaktu;
import restoran.model.Transaksi;
import restoran.model.User;
import restoran.service.AuthService;
import restoran.util.PasswordUtil;
import restoran.util.Session;

public class MemberDashboardFrame extends javax.swing.JFrame {

    private final MenuDAO menuDAO = new MenuDAO();
    private final MejaDAO mejaDAO = new MejaDAO();
    private final SesiDAO sesiDAO = new SesiDAO();
    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final UserDAO userDAO = new UserDAO();

    private List<restoran.model.Menu> daftarMenuDb = new ArrayList<>();
    private List<Meja> daftarMejaDb = new ArrayList<>();
    private List<SesiWaktu> daftarSesiDb = new ArrayList<>();
    private final List<DetailReservasi> keranjangPesanan = new ArrayList<>();

    public MemberDashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Dashboard Member - Reservasi Restoran");

        txtTanggal.setText(LocalDate.now().plusDays(1).toString());
        muatDataMaster();
        muatProfilMember();
        muatReservasiAktifMember();
        muatRiwayatMember();
        pasangListener();
    }

    private void pasangListener() {
        cmbMeja.addActionListener(e -> updateInfoMejaDanRingkasan());
        btnTambahPesanan.addActionListener(e -> tambahItemKeKeranjang());

        tblReservasiAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkanDetailReservasiTerpilih();
            }
        });
    }

    private void muatDataMaster() {
        try {
            // Muat Sesi
            daftarSesiDb = sesiDAO.getAll();
            DefaultComboBoxModel<String> modelSesi = new DefaultComboBoxModel<>();
            for (SesiWaktu s : daftarSesiDb) {
                modelSesi.addElement(s.toString());
            }
            cmbSesi.setModel(modelSesi);

            // Muat Meja
            daftarMejaDb = mejaDAO.getAll();
            DefaultComboBoxModel<String> modelMeja = new DefaultComboBoxModel<>();
            for (Meja m : daftarMejaDb) {
                modelMeja.addElement(m.toString());
            }
            cmbMeja.setModel(modelMeja);

            // Muat Tabel Menu Pilihan
            daftarMenuDb = menuDAO.getAll();
            DefaultTableModel modelMenu = (DefaultTableModel) tblMenuPilihan.getModel();
            modelMenu.setRowCount(0);
            for (restoran.model.Menu m : daftarMenuDb) {
                modelMenu.addRow(new Object[]{
                    m.getNama(), m.getKategori(), m.getHarga(), m.getStok()
                });
            }
            updateInfoMejaDanRingkasan();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data master: " + ex.getMessage());
        }
    }

    private Meja getMejaTerpilih() {
        int idx = cmbMeja.getSelectedIndex();
        if (idx >= 0 && idx < daftarMejaDb.size()) {
            return daftarMejaDb.get(idx);
        }
        return null;
    }

    private SesiWaktu getSesiTerpilih() {
        int idx = cmbSesi.getSelectedIndex();
        if (idx >= 0 && idx < daftarSesiDb.size()) {
            return daftarSesiDb.get(idx);
        }
        return null;
    }

    private void updateInfoMejaDanRingkasan() {
        Meja meja = getMejaTerpilih();
        double biayaMeja = 0;
        if (meja != null) {
            lblInfoMeja.setText("Kapasitas " + meja.getKapasitas() + " orang");
            biayaMeja = meja.getBiayaTambahan();
        }

        double subtotalMenu = 0;
        for (DetailReservasi d : keranjangPesanan) {
            subtotalMenu += d.getSubtotal();
        }
        double servicePajak = (subtotalMenu + biayaMeja) * 0.10;
        double grandTotal = subtotalMenu + biayaMeja + servicePajak;

        lblSubtotalMenu.setText(String.format("Rp %,.0f", subtotalMenu));
        lblBiayaReservasi.setText(String.format("Rp %,.0f", biayaMeja));
        lblServicePajak.setText(String.format("Rp %,.0f", servicePajak));
        lblTotal.setText(String.format("Rp %,.0f", grandTotal));
    }

    private void refreshTabelKeranjang() {
        DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
        model.setRowCount(0);
        for (DetailReservasi d : keranjangPesanan) {
            model.addRow(new Object[]{d.getNamaMenu(), d.getJumlah(), d.getSubtotal()});
        }
        updateInfoMejaDanRingkasan();
    }

    private void tambahItemKeKeranjang() {
        int row = tblMenuPilihan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu pada tabel terlebih dahulu!");
            return;
        }
        restoran.model.Menu menu = daftarMenuDb.get(row);
        int jumlah = (Integer) spnJumlah.getValue();

        if (jumlah > menu.getStok()) {
            JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + menu.getStok());
            return;
        }

        for (DetailReservasi d : keranjangPesanan) {
            if (d.getMenuId() == menu.getId()) {
                if (d.getJumlah() + jumlah > menu.getStok()) {
                    JOptionPane.showMessageDialog(this, "Total pesanan melebihi stok tersedia!");
                    return;
                }
                d.setJumlah(d.getJumlah() + jumlah);
                d.setSubtotal(d.getJumlah() * menu.getHarga());
                refreshTabelKeranjang();
                return;
            }
        }

        keranjangPesanan.add(new DetailReservasi(menu.getId(), menu.getNama(), jumlah, jumlah * menu.getHarga()));
        refreshTabelKeranjang();
    }

    private void muatReservasiAktifMember() {
        User u = Session.getUser();
        if (u == null) return;
        try {
            DefaultTableModel model = (DefaultTableModel) tblReservasiAktif.getModel();
            model.setRowCount(0);
            for (Reservasi r : reservasiDAO.getByUserId(u.getId())) {
                if ("AKTIF".equalsIgnoreCase(r.getStatus())) {
                    model.addRow(new Object[]{
                        r.getId(), r.getTanggal(), r.getNamaSesi(),
                        r.getInfoMeja(), r.getTotal(), r.getStatus()
                    });
                }
            }
            ((DefaultTableModel) tblDetailPesanan.getModel()).setRowCount(0);
            lblTotalTagihan.setText("Rp 0");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat reservasi aktif: " + ex.getMessage());
        }
    }

    private void tampilkanDetailReservasiTerpilih() {
        int row = tblReservasiAktif.getSelectedRow();
        if (row < 0) return;
        int reservasiId = Integer.parseInt(tblReservasiAktif.getValueAt(row, 0).toString());
        double totalTagihan = Double.parseDouble(tblReservasiAktif.getValueAt(row, 4).toString());
        lblTotalTagihan.setText(String.format("Rp %,.0f", totalTagihan));

        try {
            DefaultTableModel model = (DefaultTableModel) tblDetailPesanan.getModel();
            model.setRowCount(0);
            for (DetailReservasi d : reservasiDAO.getDetailsByReservasiId(reservasiId)) {
                model.addRow(new Object[]{d.getNamaMenu(), d.getJumlah(), d.getSubtotal()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail pesanan: " + ex.getMessage());
        }
    }

    private void muatRiwayatMember() {
        User u = Session.getUser();
        if (u == null) return;
        try {
            DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
            model.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            List<Transaksi> list = transaksiDAO.getByUserId(u.getId());
            double totalBelanja = 0;

            for (Transaksi t : list) {
                totalBelanja += t.getTotalBayar();
                model.addRow(new Object[]{
                    "TRX-" + t.getId(),
                    t.getTanggalBayar() != null ? t.getTanggalBayar().format(fmt) : "-",
                    "Online / Kasir",
                    t.getTotalBayar(),
                    t.getStatusBayar()
                });
            }
            lblJumlahTransaksi.setText(String.valueOf(list.size()));
            tblTotalBelanja.setText(String.format("Rp %,.0f", totalBelanja));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat transaksi: " + ex.getMessage());
        }
    }

    private void muatProfilMember() {
        User u = Session.getUser();
        if (u == null) return;
        lblNamaMember.setText("Halo, " + u.getNama());
        txtNama.setText(u.getNama());
        txtUsername.setText(u.getUsername());
        txtUsername.setEditable(false);
        txtEmail.setText(u.getEmail() != null ? u.getEmail() : "-");
        txtNoHp.setText(u.getNoHp() != null ? u.getNoHp() : "-");
        lblTglGabung.setText("Member Aktif");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jLayeredPane1 = new javax.swing.JLayeredPane();
        lblJudul = new javax.swing.JLabel();
        lblNamaMember = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabMember = new javax.swing.JTabbedPane();
        pnlReservasi = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        txtTanggal = new javax.swing.JTextField();
        cmbSesi = new javax.swing.JComboBox<>();
        jLabel20 = new javax.swing.JLabel();
        cmbMeja = new javax.swing.JComboBox<>();
        lblInfoMeja = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        subtotal = new javax.swing.JLabel();
        baiya = new javax.swing.JLabel();
        ServicePajak = new javax.swing.JLabel();
        total = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblServicePajak = new javax.swing.JLabel();
        lblBiayaReservasi = new javax.swing.JLabel();
        lblSubtotalMenu = new javax.swing.JLabel();
        btnBuatReservasi = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblMenuPilihan = new javax.swing.JTable();
        jLabel23 = new javax.swing.JLabel();
        spnJumlah = new javax.swing.JSpinner();
        btnTambahPesanan = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblPesanan = new javax.swing.JTable();
        btnHapusPesanan = new javax.swing.JButton();
        pnlPesanan = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblReservasiAktif = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblDetailPesanan = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        lblTotalTagihan = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbMetodeBayar = new javax.swing.JComboBox<>();
        btnBayar = new javax.swing.JButton();
        btnBatalkan = new javax.swing.JButton();
        pnlRiwayat = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        btnLihatStruk = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        lblJumlahTransaksi = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        tblTotalBelanja = new javax.swing.JLabel();
        pnlProfil = new javax.swing.JPanel();
        lblProfil = new javax.swing.JLabel();
        nama = new javax.swing.JLabel();
        user = new javax.swing.JLabel();
        nohp = new javax.swing.JLabel();
        email = new javax.swing.JLabel();
        allamat = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtNoHp = new javax.swing.JTextField();
        txtAlamat = new javax.swing.JTextField();
        btnSimpanProfil = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblTglGabung = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtPasswordLama = new javax.swing.JPasswordField();
        txtPasswordBaru = new javax.swing.JPasswordField();
        txtKonfirmasi = new javax.swing.JPasswordField();
        btnUbahPassword = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLayeredPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJudul.setText("Reservasi Restoran");

        lblNamaMember.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNamaMember.setText("Halo,");

        btnLogout.setBackground(new java.awt.Color(255, 153, 0));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setText("Keluar");
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnLogoutMouseClicked(evt);
            }
        });

        jLayeredPane1.setLayer(lblJudul, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(lblNamaMember, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(btnLogout, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout jLayeredPane1Layout = new javax.swing.GroupLayout(jLayeredPane1);
        jLayeredPane1.setLayout(jLayeredPane1Layout);
        jLayeredPane1Layout.setHorizontalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblNamaMember, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addGap(11, 11, 11))
        );
        jLayeredPane1Layout.setVerticalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudul)
                    .addComponent(lblNamaMember)
                    .addComponent(btnLogout))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel17.setText("1. Jadwal & Meja");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel18.setText("Tanggal (yyyy-MM-dd)");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Sesi Waktu");

        cmbSesi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Siang (11:00 - 14:00)", "Malam (18:00 - 21:00)" }));

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setText("Meja");

        cmbMeja.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Meja 2 - INDOOR", "Meja 5 - INDOOR" }));

        lblInfoMeja.setText("Kapasitas - orang");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel21.setText("3. Ringkasan");

        subtotal.setText("Subtotal Menu");

        baiya.setText("Biaya Reservasi");

        ServicePajak.setText("Service & Pajak");

        total.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        total.setText("Total");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotal.setText("Rp 0");

        lblServicePajak.setText("Rp 0");

        lblBiayaReservasi.setText("Rp 0");

        lblSubtotalMenu.setText("Rp 0");

        btnBuatReservasi.setBackground(new java.awt.Color(255, 204, 0));
        btnBuatReservasi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBuatReservasi.setText("Buat Reservasi");
        btnBuatReservasi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBuatReservasiMouseClicked(evt);
            }
        });
        btnBuatReservasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuatReservasiActionPerformed(evt);
            }
        });

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setText("2. Pilih Menu");

        tblMenuPilihan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nama Menu", "Jenis", "Harga", "Stok"
            }
        ));
        jScrollPane4.setViewportView(tblMenuPilihan);

        jLabel23.setText("Jumlah");

        spnJumlah.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));

        btnTambahPesanan.setBackground(new java.awt.Color(255, 204, 0));
        btnTambahPesanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambahPesanan.setText("Tambah ke Pesanan");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel24.setText("4. Pesanan Kamu");

        tblPesanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Menu", "Jumlah", "Subtotal"
            }
        ));
        jScrollPane5.setViewportView(tblPesanan);

        btnHapusPesanan.setBackground(new java.awt.Color(255, 51, 51));
        btnHapusPesanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapusPesanan.setText("Hapus Item");
        btnHapusPesanan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnHapusPesananMouseClicked(evt);
            }
        });
        btnHapusPesanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusPesananActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlReservasiLayout = new javax.swing.GroupLayout(pnlReservasi);
        pnlReservasi.setLayout(pnlReservasiLayout);
        pnlReservasiLayout.setHorizontalGroup(
            pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReservasiLayout.createSequentialGroup()
                .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblInfoMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel18)
                                .addComponent(jLabel19)
                                .addComponent(jLabel20)
                                .addComponent(txtTanggal)
                                .addComponent(cmbSesi, 0, 175, Short.MAX_VALUE)
                                .addComponent(cmbMeja, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel21)
                            .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlReservasiLayout.createSequentialGroup()
                                    .addComponent(total, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlReservasiLayout.createSequentialGroup()
                                    .addComponent(subtotal)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblSubtotalMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlReservasiLayout.createSequentialGroup()
                                    .addComponent(baiya, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                                    .addComponent(lblBiayaReservasi, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlReservasiLayout.createSequentialGroup()
                                    .addComponent(ServicePajak)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblServicePajak, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(btnBuatReservasi))))
                .addGap(35, 35, 35)
                .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(spnJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTambahPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel24)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 436, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );
        pnlReservasiLayout.setVerticalGroup(
            pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReservasiLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addComponent(jLabel17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblInfoMeja)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addGap(0, 12, Short.MAX_VALUE)
                        .addComponent(jLabel22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel23)
                            .addComponent(spnJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnTambahPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)))
                .addGap(18, 18, 18)
                .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(jLabel21))
                .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlReservasiLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(subtotal)
                            .addComponent(lblSubtotalMenu))
                        .addGap(14, 14, 14)
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblBiayaReservasi)
                            .addComponent(baiya))
                        .addGap(14, 14, 14)
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ServicePajak)
                            .addComponent(lblServicePajak))
                        .addGap(14, 14, 14)
                        .addGroup(pnlReservasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(total)
                            .addComponent(lblTotal))
                        .addGap(18, 18, 18)
                        .addComponent(btnBuatReservasi, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35))
        );

        tabMember.addTab("Buat Reservasi", pnlReservasi);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Reservasi Aktif");

        tblReservasiAktif.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Tanggal", "Sesi", "Meja", "Total", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblReservasiAktif);

        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(204, 102, 0));
        btnRefresh.setText("Muat Ulang");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Detail Pesanan");

        tblDetailPesanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Menu", "Jumlah", "Subtotal"
            }
        ));
        jScrollPane2.setViewportView(tblDetailPesanan);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setText("Pembayaran");

        jLabel12.setText("Total Tagihan");

        lblTotalTagihan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalTagihan.setText("Rp 0");

        jLabel13.setText("Metode Pembayaran");

        cmbMetodeBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Transfer Bank", "E-Wallet", "Tunai" }));

        btnBayar.setBackground(new java.awt.Color(153, 255, 153));
        btnBayar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBayar.setText("Bayar");
        btnBayar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBayarMouseClicked(evt);
            }
        });

        btnBatalkan.setBackground(new java.awt.Color(255, 102, 102));
        btnBatalkan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBatalkan.setText("Batal");
        btnBatalkan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBatalkanMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout pnlPesananLayout = new javax.swing.GroupLayout(pnlPesanan);
        pnlPesanan.setLayout(pnlPesananLayout);
        pnlPesananLayout.setHorizontalGroup(
            pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPesananLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPesananLayout.createSequentialGroup()
                        .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(pnlPesananLayout.createSequentialGroup()
                                .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 367, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(35, 35, 35)
                                .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(pnlPesananLayout.createSequentialGroup()
                                            .addComponent(jLabel12)
                                            .addGap(45, 45, 45)
                                            .addComponent(lblTotalTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jLabel13)
                                        .addComponent(cmbMetodeBayar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(pnlPesananLayout.createSequentialGroup()
                                        .addComponent(btnBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnBatalkan, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 63, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(pnlPesananLayout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(181, 181, 181))))
        );
        pnlPesananLayout.setVerticalGroup(
            pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPesananLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPesananLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlPesananLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(lblTotalTagihan))
                        .addGap(18, 18, 18)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbMetodeBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(pnlPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnBatalkan, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(120, Short.MAX_VALUE))
        );

        tabMember.addTab("Pesanan Saya", pnlPesanan);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setText("Riwayat Transaksi");

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No Transaksi", "Tanggal", "Metode", "Total", "Status"
            }
        ));
        jScrollPane3.setViewportView(tblRiwayat);

        btnLihatStruk.setBackground(new java.awt.Color(255, 153, 51));
        btnLihatStruk.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLihatStruk.setText("Lihat Struk");
        btnLihatStruk.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnLihatStrukMouseClicked(evt);
            }
        });

        jLabel15.setText("Jumlah Transaksi:");

        lblJumlahTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblJumlahTransaksi.setText("-");

        jLabel16.setText("Total Belanja (Selesai):");

        tblTotalBelanja.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        tblTotalBelanja.setText("-");

        javax.swing.GroupLayout pnlRiwayatLayout = new javax.swing.GroupLayout(pnlRiwayat);
        pnlRiwayat.setLayout(pnlRiwayatLayout);
        pnlRiwayatLayout.setHorizontalGroup(
            pnlRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRiwayatLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlRiwayatLayout.createSequentialGroup()
                .addComponent(jScrollPane3)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlRiwayatLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblJumlahTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tblTotalBelanja, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 100, Short.MAX_VALUE)
                .addComponent(btnLihatStruk, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );
        pnlRiwayatLayout.setVerticalGroup(
            pnlRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRiwayatLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLihatStruk, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15)
                    .addComponent(lblJumlahTransaksi)
                    .addComponent(jLabel16)
                    .addComponent(tblTotalBelanja))
                .addContainerGap(231, Short.MAX_VALUE))
        );

        tabMember.addTab("Riwayat Transaksi", pnlRiwayat);

        lblProfil.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblProfil.setText("Profil Member");

        nama.setText("Nama Lengkap");

        user.setText("Username");

        nohp.setText("No. HP");

        email.setText("Email");

        allamat.setText("Alamat");

        btnSimpanProfil.setBackground(new java.awt.Color(255, 204, 0));
        btnSimpanProfil.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimpanProfil.setText("Simpan Perubahan");
        btnSimpanProfil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanProfilActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Info Akun");

        jLabel2.setText("Role : Member");

        jLabel3.setText("Bergabung sejak:");

        lblTglGabung.setText("-");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Ubah Password");

        jLabel5.setText("Password Lama");

        jLabel6.setText("Password Baru");

        jLabel7.setText("Konfirmasi Password");

        btnUbahPassword.setBackground(new java.awt.Color(255, 204, 0));
        btnUbahPassword.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUbahPassword.setText("Ubah Password");
        btnUbahPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahPasswordActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlProfilLayout = new javax.swing.GroupLayout(pnlProfil);
        pnlProfil.setLayout(pnlProfilLayout);
        pnlProfilLayout.setHorizontalGroup(
            pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlProfilLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblProfil)
                    .addComponent(nama)
                    .addComponent(user)
                    .addComponent(email)
                    .addComponent(nohp)
                    .addComponent(allamat)
                    .addComponent(txtNama, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                    .addComponent(txtUsername)
                    .addComponent(txtEmail)
                    .addComponent(txtNoHp)
                    .addComponent(txtAlamat)
                    .addComponent(btnSimpanProfil))
                .addGap(85, 85, 85)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addGroup(pnlProfilLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTglGabung, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(txtPasswordLama, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                    .addComponent(txtPasswordBaru)
                    .addComponent(txtKonfirmasi)
                    .addComponent(btnUbahPassword))
                .addContainerGap(175, Short.MAX_VALUE))
        );
        pnlProfilLayout.setVerticalGroup(
            pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlProfilLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProfil)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nama)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(lblTglGabung))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(user)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(email)
                    .addComponent(txtPasswordLama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nohp)
                    .addComponent(txtPasswordBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(allamat)
                    .addComponent(txtKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlProfilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanProfil, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbahPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(120, Short.MAX_VALUE))
        );

        tabMember.addTab("Profil", pnlProfil);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLayeredPane1)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabMember)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLayeredPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMember)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnLogoutMouseClicked
        Session.logout();
        AuthService.logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutMouseClicked

    private void btnBuatReservasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuatReservasiActionPerformed
        User u = Session.getUser();
        if (u == null) return;

        Meja meja = getMejaTerpilih();
        SesiWaktu sesi = getSesiTerpilih();
        if (meja == null || sesi == null) {
            JOptionPane.showMessageDialog(this, "Pilih sesi waktu dan meja terlebih dahulu!");
            return;
        }
        if (keranjangPesanan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal 1 menu ke pesanan!");
            return;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
            if (tanggal.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Tanggal reservasi tidak boleh di masa lalu!");
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-15)!");
            return;
        }

        try {
            if (reservasiDAO.isMejaTerpakai(meja.getId(), tanggal, sesi.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Maaf, " + meja.toString() + " sudah dipesan pada tanggal dan sesi tersebut!",
                        "Jadwal Bentrok", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double subtotalMenu = keranjangPesanan.stream().mapToDouble(DetailReservasi::getSubtotal).sum();
            double grandTotal = (subtotalMenu + meja.getBiayaTambahan()) * 1.10;

            Reservasi r = new Reservasi(0, u.getId(), meja.getId(), sesi.getId(), tanggal, "AKTIF", grandTotal);
            int idBaru = reservasiDAO.buatReservasiLengkap(r, keranjangPesanan);

            JOptionPane.showMessageDialog(this,
                    "Reservasi berhasil dibuat dengan Kode #" + idBaru + "!\nSilakan lakukan pembayaran di tab 'Pesanan Saya'.",
                    "Reservasi Berhasil", JOptionPane.INFORMATION_MESSAGE);

            keranjangPesanan.clear();
            refreshTabelKeranjang();
            muatDataMaster();
            muatReservasiAktifMember();
            tabMember.setSelectedIndex(1);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat reservasi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBuatReservasiActionPerformed

    private void btnHapusPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusPesananActionPerformed
        int row = tblPesanan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item di tabel Pesanan Kamu yang ingin dihapus!");
            return;
        }
        keranjangPesanan.remove(row);
        refreshTabelKeranjang();
    }//GEN-LAST:event_btnHapusPesananActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatReservasiAktifMember();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnBayarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBayarMouseClicked
        int row = tblReservasiAktif.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi yang ingin dibayar pada tabel di atas!");
            return;
        }
        int reservasiId = Integer.parseInt(tblReservasiAktif.getValueAt(row, 0).toString());
        String metode = cmbMetodeBayar.getSelectedItem().toString().trim();

        try {
            reservasiDAO.updateStatus(reservasiId, "SELESAI");
            transaksiDAO.tandaiLunasByReservasiId(reservasiId);
            JOptionPane.showMessageDialog(this,
                    "Pembayaran via " + metode + " untuk Reservasi #" + reservasiId + " berhasil (LUNAS)!",
                    "Pembayaran Sukses", JOptionPane.INFORMATION_MESSAGE);
            muatReservasiAktifMember();
            muatRiwayatMember();
            tabMember.setSelectedIndex(2);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pembayaran: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnBayarMouseClicked

    private void btnBatalkanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBatalkanMouseClicked
        int row = tblReservasiAktif.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi yang ingin dibatalkan!");
            return;
        }
        int reservasiId = Integer.parseInt(tblReservasiAktif.getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin membatalkan reservasi #" + reservasiId + "?",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (reservasiDAO.batalkanReservasi(reservasiId)) {
                    JOptionPane.showMessageDialog(this, "Reservasi berhasil dibatalkan.");
                    muatReservasiAktifMember();
                    muatDataMaster();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membatalkan: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnBatalkanMouseClicked

    private void btnLihatStrukMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnLihatStrukMouseClicked
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi pada tabel riwayat terlebih dahulu!");
            return;
        }
        String noTrx = tblRiwayat.getValueAt(row, 0).toString();
        String tgl = tblRiwayat.getValueAt(row, 1).toString();
        String totalStr = tblRiwayat.getValueAt(row, 3).toString();
        String status = tblRiwayat.getValueAt(row, 4).toString();

        JOptionPane.showMessageDialog(this,
                "=== STRUK RESERVASI RESTORAN ===\n" +
                "No. Transaksi : " + noTrx + "\n" +
                "Pelanggan     : " + Session.getUser().getNama() + "\n" +
                "Waktu Bayar   : " + tgl + "\n" +
                "Total Bayar   : Rp " + totalStr + "\n" +
                "Status        : " + status + "\n" +
                "Terima kasih atas kunjungan Anda!",
                "Struk Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLihatStrukMouseClicked

    private void btnSimpanProfilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanProfilActionPerformed
        User u = Session.getUser();
        if (u == null) return;
        String namaBaru = txtNama.getText().trim();
        String emailBaru = txtEmail.getText().trim();
        String noHpBaru = txtNoHp.getText().trim();

        if (namaBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong!");
            return;
        }
        try {
            if (userDAO.updateProfil(u.getId(), namaBaru, emailBaru, noHpBaru)) {
                u.setNama(namaBaru);
                u.setEmail(emailBaru);
                u.setNoHp(noHpBaru);
                lblNamaMember.setText("Halo, " + namaBaru);
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui profil: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnSimpanProfilActionPerformed

    private void btnUbahPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahPasswordActionPerformed
        User u = Session.getUser();
        if (u == null) return;
        String passLama = new String(txtPasswordLama.getPassword());
        String passBaru = new String(txtPasswordBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        if (!PasswordUtil.verify(passLama, u.getPasswordHash())) {
            JOptionPane.showMessageDialog(this, "Password lama salah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (passBaru.length() < 4 || !passBaru.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 4 karakter dan harus cocok dengan konfirmasi!");
            return;
        }
        try {
            String hashBaru = PasswordUtil.hash(passBaru);
            if (userDAO.updatePassword(u.getId(), hashBaru)) {
                u.setPasswordHash(hashBaru);
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasi.setText("");
                JOptionPane.showMessageDialog(this, "Password berhasil diubah!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah password: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUbahPasswordActionPerformed

    private void btnBuatReservasiMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnHapusPesananMouseClicked(java.awt.event.MouseEvent evt) {}

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(MemberDashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new MemberDashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel ServicePajak;
    private javax.swing.JLabel allamat;
    private javax.swing.JLabel baiya;
    private javax.swing.JButton btnBatalkan;
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnBuatReservasi;
    private javax.swing.JButton btnHapusPesanan;
    private javax.swing.JButton btnLihatStruk;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpanProfil;
    private javax.swing.JButton btnTambahPesanan;
    private javax.swing.JButton btnUbahPassword;
    private javax.swing.JComboBox<String> cmbMeja;
    private javax.swing.JComboBox<String> cmbMetodeBayar;
    private javax.swing.JComboBox<String> cmbSesi;
    private javax.swing.JLabel email;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLayeredPane jLayeredPane1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblBiayaReservasi;
    private javax.swing.JLabel lblInfoMeja;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlahTransaksi;
    private javax.swing.JLabel lblNamaMember;
    private javax.swing.JLabel lblProfil;
    private javax.swing.JLabel lblServicePajak;
    private javax.swing.JLabel lblSubtotalMenu;
    private javax.swing.JLabel lblTglGabung;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalTagihan;
    private javax.swing.JLabel nama;
    private javax.swing.JLabel nohp;
    private javax.swing.JPanel pnlPesanan;
    private javax.swing.JPanel pnlProfil;
    private javax.swing.JPanel pnlReservasi;
    private javax.swing.JPanel pnlRiwayat;
    private javax.swing.JSpinner spnJumlah;
    private javax.swing.JLabel subtotal;
    private javax.swing.JTabbedPane tabMember;
    private javax.swing.JTable tblDetailPesanan;
    private javax.swing.JTable tblMenuPilihan;
    private javax.swing.JTable tblPesanan;
    private javax.swing.JTable tblReservasiAktif;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JLabel tblTotalBelanja;
    private javax.swing.JLabel total;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPasswordField txtKonfirmasi;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JPasswordField txtPasswordBaru;
    private javax.swing.JPasswordField txtPasswordLama;
    private javax.swing.JTextField txtTanggal;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel user;
    // End of variables declaration//GEN-END:variables
}