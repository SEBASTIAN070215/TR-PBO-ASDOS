package restoran.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import restoran.dao.MejaDAO;
import restoran.dao.MenuDAO;
import restoran.dao.ReservasiDAO;
import restoran.dao.TransaksiDAO;
import restoran.model.Meja;
import restoran.model.Menu;
import restoran.model.Reservasi;
import restoran.model.Transaksi;
import restoran.model.User;
import restoran.service.AuthService;
import restoran.util.Session;

public class AdminDashboardFrame extends javax.swing.JFrame {

    private final MenuDAO menuDAO = new MenuDAO();
    private final MejaDAO mejaDAO = new MejaDAO();
    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private int selectedMenuId = -1;
    private int selectedMejaId = -1;

    public AdminDashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Panel Admin - Reservasi Restoran");

        User u = Session.getUser();
        if (u != null) {
            lblNamaAdmin.setText("Halo, " + u.getNama());
        }

        setupTableListeners();
        btnCariMenu.addActionListener(e -> cariMenu());
        cmbFilterStatus.addActionListener(e -> loadDataReservasi());

        loadDataMenu("");
        loadDataMeja();
        loadDataReservasi();
        loadDataTransaksi();
    }

    private void setupTableListeners() {
        // Klik baris tabel Menu -> isi form
        tblMenu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMenu.getSelectedRow();
                if (row >= 0) {
                    selectedMenuId = Integer.parseInt(tblMenu.getValueAt(row, 0).toString());
                    txtNamaMenu.setText(tblMenu.getValueAt(row, 1).toString());
                    cmbJenisMenu.setSelectedItem(tblMenu.getValueAt(row, 2).toString());
                    txtHargaMenu.setText(tblMenu.getValueAt(row, 3).toString());
                    txtStokMenu.setText(tblMenu.getValueAt(row, 4).toString());
                }
            }
        });

        // Klik baris tabel Meja -> isi form
        tblMeja.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMeja.getSelectedRow();
                if (row >= 0) {
                    selectedMejaId = Integer.parseInt(tblMeja.getValueAt(row, 0).toString());
                    txtNamaMenu1.setText(tblMeja.getValueAt(row, 1).toString());
                    txtKapasitasMeja.setText(tblMeja.getValueAt(row, 2).toString());
                    cmbAreaMeja.setSelectedItem(tblMeja.getValueAt(row, 3).toString().trim());
                    txtBiayaMeja.setText(tblMeja.getValueAt(row, 4).toString());
                }
            }
        });
    }

    // ==================== LOGIKA TAB MENU ====================
    private void loadDataMenu(String keyword) {
        try {
            DefaultTableModel model = (DefaultTableModel) tblMenu.getModel();
            model.setRowCount(0);
            List<Menu> list = keyword.isBlank() ? menuDAO.getAll() : menuDAO.searchByName(keyword);
            for (Menu m : list) {
                model.addRow(new Object[]{
                    m.getId(), m.getNama(), m.getKategori(), m.getHarga(), m.getStok()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data menu: " + ex.getMessage());
        }
    }

    private void cariMenu() {
        loadDataMenu(txtCariMenu.getText().trim());
    }

    private void resetFormMenu() {
        selectedMenuId = -1;
        txtNamaMenu.setText("");
        cmbJenisMenu.setSelectedIndex(0);
        txtHargaMenu.setText("");
        txtStokMenu.setText("");
        tblMenu.clearSelection();
    }

    // ==================== LOGIKA TAB MEJA ====================
    private void loadDataMeja() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblMeja.getModel();
            model.setRowCount(0);
            for (Meja m : mejaDAO.getAll()) {
                model.addRow(new Object[]{
                    m.getId(), m.getNomorMeja(), m.getKapasitas(), m.getArea(), m.getBiayaTambahan()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data meja: " + ex.getMessage());
        }
    }

    private void resetFormMeja() {
        selectedMejaId = -1;
        txtNamaMenu1.setText("");
        txtKapasitasMeja.setText("");
        cmbAreaMeja.setSelectedIndex(0);
        txtBiayaMeja.setText("");
        tblMeja.clearSelection();
    }

    // ==================== LOGIKA TAB RESERVASI & TRANSAKSI ====================
    private void loadDataReservasi() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblReservasi.getModel();
            model.setRowCount(0);
            String filter = cmbFilterStatus.getSelectedItem() != null
                    ? cmbFilterStatus.getSelectedItem().toString().trim()
                    : "Semua Status";
            for (Reservasi r : reservasiDAO.getAll(filter)) {
                model.addRow(new Object[]{
                    r.getId(), r.getNamaMember(), r.getTanggal(),
                    r.getNamaSesi(), r.getInfoMeja(), r.getStatus(), r.getTotal()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat reservasi: " + ex.getMessage());
        }
    }

    private void loadDataTransaksi() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblTransaksi.getModel();
            model.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Transaksi t : transaksiDAO.getAll()) {
                model.addRow(new Object[]{
                    t.getId(),
                    t.getReservasiId(),
                    t.getTanggalBayar() != null ? t.getTanggalBayar().format(fmt) : "-",
                    t.getStatusBayar(),
                    t.getTotalBayar()
                });
            }
            double totalPendapatan = transaksiDAO.getTotalPendapatanLunas();
            lblTotalPendapatan.setText(String.format("Rp %,.0f", totalPendapatan));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLayeredPane1 = new javax.swing.JLayeredPane();
        jLabel2 = new javax.swing.JLabel();
        lblNamaAdmin = new javax.swing.JLabel();
        lblJudul = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabAdmin = new javax.swing.JTabbedPane();
        pnlMenu = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtNamaMenu = new javax.swing.JTextField();
        txtHargaMenu = new javax.swing.JTextField();
        txtStokMenu = new javax.swing.JTextField();
        cmbJenisMenu = new javax.swing.JComboBox<>();
        btnHapusMenu = new javax.swing.JButton();
        btnTambahMenu = new javax.swing.JButton();
        btnResetMenu = new javax.swing.JButton();
        btnUbahMenu = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtCariMenu = new javax.swing.JTextField();
        btnCariMenu = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMenu = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        cmbAreaMeja = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        txtNomorMeja = new javax.swing.JLabel();
        btnHapusMeja = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        btnTambahMeja = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        btnResetMeja = new javax.swing.JButton();
        btnUbahMeja = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        txtNamaMenu1 = new javax.swing.JTextField();
        txtKapasitasMeja = new javax.swing.JTextField();
        txtBiayaMeja = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblMeja = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblReservasi = new javax.swing.JTable();
        btnMuatUlang = new javax.swing.JButton();
        btnSelesaikanReservasi = new javax.swing.JButton();
        btnBatalkanReservasi = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblTransaksi = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        lblTotalPendapatan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLayeredPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Reservasi Restoran");

        lblNamaAdmin.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNamaAdmin.setText("Halo,");

        lblJudul.setText("Panel Admin");

        btnLogout.setBackground(new java.awt.Color(255, 153, 0));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setText("Keluar");
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnLogoutMouseClicked(evt);
            }
        });

        jLayeredPane1.setLayer(jLabel2, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(lblNamaAdmin, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(lblJudul, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(btnLogout, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout jLayeredPane1Layout = new javax.swing.GroupLayout(jLayeredPane1);
        jLayeredPane1.setLayout(jLayeredPane1Layout);
        jLayeredPane1Layout.setHorizontalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblNamaAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addGap(10, 10, 10))
        );
        jLayeredPane1Layout.setVerticalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(lblNamaAdmin)
                    .addComponent(lblJudul)
                    .addComponent(btnLogout))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Data Menu");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Nama Menu");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Jenis");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Stok");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Harga (Rp)");

        cmbJenisMenu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MAKANAN", "MINUMAN", "PAKET" }));

        btnHapusMenu.setBackground(new java.awt.Color(255, 51, 51));
        btnHapusMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapusMenu.setText("Hapus");
        btnHapusMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnHapusMenuMouseClicked(evt);
            }
        });
        btnHapusMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusMenuActionPerformed(evt);
            }
        });

        btnTambahMenu.setBackground(new java.awt.Color(51, 204, 255));
        btnTambahMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambahMenu.setText("Tambah");
        btnTambahMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnTambahMenuMouseClicked(evt);
            }
        });
        btnTambahMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahMenuActionPerformed(evt);
            }
        });

        btnResetMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnResetMenu.setText("Reset");
        btnResetMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnResetMenuMouseClicked(evt);
            }
        });
        btnResetMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetMenuActionPerformed(evt);
            }
        });

        btnUbahMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUbahMenu.setText("Ubah");
        btnUbahMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnUbahMenuMouseClicked(evt);
            }
        });
        btnUbahMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahMenuActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Daftar Menu");

        btnCariMenu.setText("Cari");

        tblMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Menu", "Jenis", "Harga", "Stok"
            }
        ));
        jScrollPane1.setViewportView(tblMenu);

        javax.swing.GroupLayout pnlMenuLayout = new javax.swing.GroupLayout(pnlMenu);
        pnlMenu.setLayout(pnlMenuLayout);
        pnlMenuLayout.setHorizontalGroup(
            pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlMenuLayout.createSequentialGroup()
                        .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel3)
                                .addComponent(jLabel4)
                                .addComponent(jLabel7)
                                .addComponent(jLabel1)
                                .addComponent(jLabel5)
                                .addComponent(txtNamaMenu)
                                .addComponent(cmbJenisMenu, 0, 128, Short.MAX_VALUE)
                                .addComponent(txtHargaMenu)
                                .addComponent(txtStokMenu))
                            .addComponent(btnTambahMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnHapusMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(134, 134, 134))
                    .addGroup(pnlMenuLayout.createSequentialGroup()
                        .addComponent(btnUbahMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                        .addComponent(btnResetMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMenuLayout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(64, 64, 64)
                        .addComponent(txtCariMenu)
                        .addGap(34, 34, 34)
                        .addComponent(btnCariMenu)
                        .addGap(23, 23, 23))
                    .addGroup(pnlMenuLayout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())))
        );
        pnlMenuLayout.setVerticalGroup(
            pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(2, 2, 2)
                .addComponent(txtNamaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbJenisMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtHargaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStokMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnTambahMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnHapusMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUbahMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMenuLayout.createSequentialGroup()
                .addContainerGap(91, Short.MAX_VALUE)
                .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtCariMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCariMenu)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 403, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabAdmin.addTab("Menu", pnlMenu);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Data Meja");

        cmbAreaMeja.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "INDOOR", "OUTDOOR", "VIP" }));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Daftar Meja");

        txtNomorMeja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtNomorMeja.setText("Nomor Meja");

        btnHapusMeja.setBackground(new java.awt.Color(255, 51, 51));
        btnHapusMeja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapusMeja.setText("Hapus");
        btnHapusMeja.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnHapusMejaMouseClicked(evt);
            }
        });
        btnHapusMeja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusMejaActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Kapasitas (Orang)");

        btnTambahMeja.setBackground(new java.awt.Color(51, 204, 255));
        btnTambahMeja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambahMeja.setText("Tambah");
        btnTambahMeja.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnTambahMejaMouseClicked(evt);
            }
        });
        btnTambahMeja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahMejaActionPerformed(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setText("Biaya Tambahan (Rp)");

        btnResetMeja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnResetMeja.setText("Reset");
        btnResetMeja.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnResetMejaMouseClicked(evt);
            }
        });
        btnResetMeja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetMejaActionPerformed(evt);
            }
        });

        btnUbahMeja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUbahMeja.setText("Ubah");
        btnUbahMeja.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnUbahMejaMouseClicked(evt);
            }
        });
        btnUbahMeja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahMejaActionPerformed(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("Area");

        tblMeja.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "No. Meja", "Kapasitas", "Area", "Biaya Tambahan"
            }
        ));
        jScrollPane3.setViewportView(tblMeja);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTambahMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnUbahMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnResetMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(cmbAreaMeja, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtNomorMeja, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtNamaMenu1, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtKapasitasMeja, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtBiayaMeja, javax.swing.GroupLayout.Alignment.LEADING)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 564, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNomorMeja)
                        .addGap(6, 6, 6)
                        .addComponent(txtNamaMenu1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtKapasitasMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbAreaMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBiayaMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTambahMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnHapusMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnUbahMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnResetMeja, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 388, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(93, Short.MAX_VALUE))
        );

        tabAdmin.addTab("Meja", jPanel2);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Data Reservasi");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Aktif", "Selesai", "Batal" }));

        tblReservasi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Member", "Tanggal", "Sesi", "Meja", "Status", "Total"
            }
        ));
        jScrollPane2.setViewportView(tblReservasi);

        btnMuatUlang.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMuatUlang.setText("Muat Ulang");
        btnMuatUlang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnMuatUlangMouseClicked(evt);
            }
        });
        btnMuatUlang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatUlangActionPerformed(evt);
            }
        });

        btnSelesaikanReservasi.setBackground(new java.awt.Color(102, 255, 102));
        btnSelesaikanReservasi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSelesaikanReservasi.setText("Tandai Selesai");
        btnSelesaikanReservasi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSelesaikanReservasiMouseClicked(evt);
            }
        });
        btnSelesaikanReservasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelesaikanReservasiActionPerformed(evt);
            }
        });

        btnBatalkanReservasi.setBackground(new java.awt.Color(255, 51, 51));
        btnBatalkanReservasi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBatalkanReservasi.setText("Batalkan");
        btnBatalkanReservasi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBatalkanReservasiMouseClicked(evt);
            }
        });

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "ID Reservasi", "Tanggal Bayar", "Status", "Total"
            }
        ));
        jScrollPane4.setViewportView(tblTransaksi);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setText("Data Transaksi");

        jLabel15.setText("Total Pendapatan (LUNAS) : ");

        lblTotalPendapatan.setText("-");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 804, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnMuatUlang)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnSelesaikanReservasi)
                                .addGap(18, 18, 18)
                                .addComponent(btnBatalkanReservasi))
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 804, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(16, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel15)
                        .addGap(18, 18, 18)
                        .addComponent(lblTotalPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(59, 59, 59))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMuatUlang)
                    .addComponent(btnSelesaikanReservasi)
                    .addComponent(btnBatalkanReservasi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(jLabel15)
                    .addComponent(lblTotalPendapatan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        tabAdmin.addTab("Reservasi & Transaksi", jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLayeredPane1)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabAdmin)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLayeredPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabAdmin)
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

    private void btnTambahMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahMenuActionPerformed
        try {
            String nama = txtNamaMenu.getText().trim();
            String jenis = cmbJenisMenu.getSelectedItem().toString();
            double harga = Double.parseDouble(txtHargaMenu.getText().trim());
            int stok = Integer.parseInt(txtStokMenu.getText().trim());

            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama menu wajib diisi!");
                return;
            }

            Menu m = new Menu(0, nama, jenis, harga, stok, 0);
            if (menuDAO.insert(m)) {
                JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan!");
                resetFormMenu();
                loadDataMenu("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah menu: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnTambahMenuActionPerformed

    private void btnUbahMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahMenuActionPerformed
        if (selectedMenuId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris menu pada tabel terlebih dahulu!");
            return;
        }
        try {
            String nama = txtNamaMenu.getText().trim();
            String jenis = cmbJenisMenu.getSelectedItem().toString();
            double harga = Double.parseDouble(txtHargaMenu.getText().trim());
            int stok = Integer.parseInt(txtStokMenu.getText().trim());

            Menu m = new Menu(selectedMenuId, nama, jenis, harga, stok, 0);
            if (menuDAO.update(m)) {
                JOptionPane.showMessageDialog(this, "Menu berhasil diperbarui!");
                resetFormMenu();
                loadDataMenu("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah menu: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUbahMenuActionPerformed

    private void btnHapusMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusMenuActionPerformed
        if (selectedMenuId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris menu yang ingin dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (menuDAO.delete(selectedMenuId)) {
                    JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!");
                    resetFormMenu();
                    loadDataMenu("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus menu: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnHapusMenuActionPerformed

    private void btnResetMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetMenuActionPerformed
        resetFormMenu();
    }//GEN-LAST:event_btnResetMenuActionPerformed

    private void btnTambahMejaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahMejaActionPerformed
        try {
            int nomor = Integer.parseInt(txtNamaMenu1.getText().trim());
            int kapasitas = Integer.parseInt(txtKapasitasMeja.getText().trim());
            String area = cmbAreaMeja.getSelectedItem().toString().trim();
            double biaya = txtBiayaMeja.getText().isBlank() ? 0 : Double.parseDouble(txtBiayaMeja.getText().trim());

            Meja m = new Meja(0, nomor, kapasitas, area, biaya);
            if (mejaDAO.insert(m)) {
                JOptionPane.showMessageDialog(this, "Meja berhasil ditambahkan!");
                resetFormMeja();
                loadDataMeja();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nomor meja, kapasitas, dan biaya harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah meja: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnTambahMejaActionPerformed

    private void btnUbahMejaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahMejaActionPerformed
        if (selectedMejaId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris meja pada tabel terlebih dahulu!");
            return;
        }
        try {
            int nomor = Integer.parseInt(txtNamaMenu1.getText().trim());
            int kapasitas = Integer.parseInt(txtKapasitasMeja.getText().trim());
            String area = cmbAreaMeja.getSelectedItem().toString().trim();
            double biaya = txtBiayaMeja.getText().isBlank() ? 0 : Double.parseDouble(txtBiayaMeja.getText().trim());

            Meja m = new Meja(selectedMejaId, nomor, kapasitas, area, biaya);
            if (mejaDAO.update(m)) {
                JOptionPane.showMessageDialog(this, "Data meja berhasil diperbarui!");
                resetFormMeja();
                loadDataMeja();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nomor meja, kapasitas, dan biaya harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah meja: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUbahMejaActionPerformed

    private void btnHapusMejaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusMejaActionPerformed
        if (selectedMejaId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris meja yang ingin dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus meja ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (mejaDAO.delete(selectedMejaId)) {
                    JOptionPane.showMessageDialog(this, "Meja berhasil dihapus!");
                    resetFormMeja();
                    loadDataMeja();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus meja: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnHapusMejaActionPerformed

    private void btnResetMejaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetMejaActionPerformed
        resetFormMeja();
    }//GEN-LAST:event_btnResetMejaActionPerformed

    private void btnMuatUlangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatUlangActionPerformed
        loadDataReservasi();
        loadDataTransaksi();
    }//GEN-LAST:event_btnMuatUlangActionPerformed

    private void btnSelesaikanReservasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaikanReservasiActionPerformed
        int row = tblReservasi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris reservasi terlebih dahulu!");
            return;
        }
        int id = Integer.parseInt(tblReservasi.getValueAt(row, 0).toString());
        try {
            reservasiDAO.updateStatus(id, "SELESAI");
            transaksiDAO.tandaiLunasByReservasiId(id);
            JOptionPane.showMessageDialog(this, "Reservasi #" + id + " ditandai SELESAI & LUNAS!");
            loadDataReservasi();
            loadDataTransaksi();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyelesaikan reservasi: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnSelesaikanReservasiActionPerformed

    private void btnBatalkanReservasiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBatalkanReservasiMouseClicked
        int row = tblReservasi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris reservasi yang ingin dibatalkan!");
            return;
        }
        int id = Integer.parseInt(tblReservasi.getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Batalkan reservasi #" + id + " dan kembalikan stok menu?",
                "Konfirmasi Batal", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (reservasiDAO.batalkanReservasi(id)) {
                    JOptionPane.showMessageDialog(this, "Reservasi dibatalkan & stok menu dikembalikan.");
                    loadDataReservasi();
                    loadDataMenu("");
                } else {
                    JOptionPane.showMessageDialog(this, "Hanya reservasi berstatus AKTIF yang dapat dibatalkan.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membatalkan reservasi: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnBatalkanReservasiMouseClicked

    private void btnTambahMenuMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnHapusMenuMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnUbahMenuMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnResetMenuMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnTambahMejaMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnHapusMejaMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnUbahMejaMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnResetMejaMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnMuatUlangMouseClicked(java.awt.event.MouseEvent evt) {}
    private void btnSelesaikanReservasiMouseClicked(java.awt.event.MouseEvent evt) {}

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(AdminDashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatalkanReservasi;
    private javax.swing.JButton btnCariMenu;
    private javax.swing.JButton btnHapusMeja;
    private javax.swing.JButton btnHapusMenu;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMuatUlang;
    private javax.swing.JButton btnResetMeja;
    private javax.swing.JButton btnResetMenu;
    private javax.swing.JButton btnSelesaikanReservasi;
    private javax.swing.JButton btnTambahMeja;
    private javax.swing.JButton btnTambahMenu;
    private javax.swing.JButton btnUbahMeja;
    private javax.swing.JButton btnUbahMenu;
    private javax.swing.JComboBox<String> cmbAreaMeja;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbJenisMenu;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLayeredPane jLayeredPane1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNamaAdmin;
    private javax.swing.JLabel lblTotalPendapatan;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JTabbedPane tabAdmin;
    private javax.swing.JTable tblMeja;
    private javax.swing.JTable tblMenu;
    private javax.swing.JTable tblReservasi;
    private javax.swing.JTable tblTransaksi;
    private javax.swing.JTextField txtBiayaMeja;
    private javax.swing.JTextField txtCariMenu;
    private javax.swing.JTextField txtHargaMenu;
    private javax.swing.JTextField txtKapasitasMeja;
    private javax.swing.JTextField txtNamaMenu;
    private javax.swing.JTextField txtNamaMenu1;
    private javax.swing.JLabel txtNomorMeja;
    private javax.swing.JTextField txtStokMenu;
    // End of variables declaration//GEN-END:variables
}