/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package inventaris;

import conn.conn;
import java.awt.Cursor;
import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;


import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author injeolmi
 */
public class Inventaris extends javax.swing.JInternalFrame {
    
    

    /**
     * Creates new form Inventaris
     */
   
    // Menyimpan username pengguna yang sedang login
    private String usernameAktif;

    // Constructor default, dipakai jika dibuka tanpa login
    public Inventaris() {
        this("admin");
    }

    // Constructor yang menerima username dari FormLogin
    public Inventaris(String username) {
        initComponents();

        this.usernameAktif = (username == null || username.trim().isEmpty())
                ? "admin"
                : username;

        jLabel9.setText("Pengguna: " + this.usernameAktif);

        setTitle("Data Inventaris Barang");

        buatTabel();
        tampilData();
        resetForm();

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> editData());
        jButton3.addActionListener(e -> hapusData());
        searchbtn.addActionListener(e -> cariData());
        searchtxt.addActionListener(e -> cariData());

        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihData();
            }
        });
    }

    
    // MODEL TABEL
private DefaultTableModel model;

private void cariData() {

    String keyword = searchtxt.getText().trim();

    model.setRowCount(0);

    String sql = "SELECT * FROM barang WHERE "
            + "kode_barang LIKE ? OR "
            + "nama_barang LIKE ? OR "
            + "kategori LIKE ? "
            + "ORDER BY id DESC";

    try (Connection cn = conn.getConnection();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        String cari = "%" + keyword + "%";

        ps.setString(1, cari);
        ps.setString(2, cari);
        ps.setString(3, cari);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            model.addRow(new Object[]{
                rs.getInt("id"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("kategori"),
                rs.getInt("stok"),
                rs.getBigDecimal("harga"),
                rs.getDate("tanggal_masuk")
            });

        }

        rs.close();

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Data barang tidak ditemukan!"
            );
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Pencarian gagal: " + e.getMessage()
        );
    }
}


private void buatTabel() {

    model = new DefaultTableModel(
        new Object[]{
            "ID",
            "Kode Barang",
            "Nama Barang",
            "Kategori",
            "Stok",
            "Harga",
            "Tanggal Masuk"
        }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    jTable1.setModel(model);

    // Sembunyikan kolom ID
    jTable1.getColumnModel().getColumn(0).setMinWidth(0);
    jTable1.getColumnModel().getColumn(0).setMaxWidth(0);
    jTable1.getColumnModel().getColumn(0).setWidth(0);
}


// TAMPILKAN DATA
private void tampilData() {

    model.setRowCount(0);

    String sql = "SELECT * FROM barang ORDER BY id DESC";

    try (Connection cn = conn.getConnection();
         PreparedStatement ps = cn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            model.addRow(new Object[]{
                rs.getInt("id"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("kategori"),
                rs.getInt("stok"),
                rs.getBigDecimal("harga"),
                rs.getDate("tanggal_masuk")
            });
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Gagal menampilkan data: " + e.getMessage()
        );
    }
}


// VALIDASI INPUT
private boolean validasi() {

    if (kodetxt.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Kode barang wajib diisi!");
        kodetxt.requestFocus();
        return false;
    }

    if (namatxt.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nama barang wajib diisi!");
        namatxt.requestFocus();
        return false;
    }

    if (stoktxt.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Stok wajib diisi!");
        stoktxt.requestFocus();
        return false;
    }

    if (hargatxt.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Harga wajib diisi!");
        hargatxt.requestFocus();
        return false;
    }

    try {
        int stok = Integer.parseInt(stoktxt.getText().trim());

        if (stok < 0) {
            throw new NumberFormatException();
        }

        double harga = Double.parseDouble(
            hargatxt.getText().trim()
        );

        if (harga < 0) {
            throw new NumberFormatException();
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
            this,
            "Stok harus bilangan bulat dan harga harus angka positif!"
        );
        return false;
    }

    if (jDateChooser1.getDate() == null) {
        JOptionPane.showMessageDialog(
            this,
            "Tanggal masuk wajib dipilih!"
        );
        return false;
    }

    return true;
}


// SIMPAN DATA
private void simpanData() {

    if (!validasi()) return;

    String sql = "INSERT INTO barang "
        + "(kode_barang, nama_barang, kategori, stok, harga, tanggal_masuk) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    try (Connection cn = conn.getConnection();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setString(1, kodetxt.getText().trim());
        ps.setString(2, namatxt.getText().trim());
        ps.setString(3, kategoricb.getSelectedItem().toString());
        ps.setInt(4, Integer.parseInt(stoktxt.getText().trim()));
        ps.setDouble(5, Double.parseDouble(hargatxt.getText().trim()));

        java.sql.Date tanggal = new java.sql.Date(
            jDateChooser1.getDate().getTime()
        );

        ps.setDate(6, tanggal);

        ps.executeUpdate();

        JOptionPane.showMessageDialog(
            this,
            "Data barang berhasil disimpan!"
        );

        tampilData();
        resetForm();

    } catch (SQLException e) {

        if (e.getErrorCode() == 1062) {
            JOptionPane.showMessageDialog(
                this,
                "Kode barang sudah terdaftar!"
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan data: " + e.getMessage()
            );
        }
    }
}


// PILIH DATA DARI TABEL
private void pilihData() {

    int baris = jTable1.getSelectedRow();

    if (baris == -1) return;

    kodetxt.setText(
        model.getValueAt(baris, 1).toString()
    );

    namatxt.setText(
        model.getValueAt(baris, 2).toString()
    );

    kategoricb.setSelectedItem(
        model.getValueAt(baris, 3).toString()
    );

    stoktxt.setText(
        model.getValueAt(baris, 4).toString()
    );

    hargatxt.setText(
        model.getValueAt(baris, 5).toString()
    );

    Object tanggal = model.getValueAt(baris, 6);

    if (tanggal != null) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd")
                .parse(tanggal.toString());

            jDateChooser1.setDate(date);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal tidak valid!"
            );
        }
    }
}


// EDIT DATA
private void editData() {

    int baris = jTable1.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Pilih data yang ingin diedit!"
        );
        return;
    }

    if (!validasi()) return;

    int id = Integer.parseInt(
        model.getValueAt(baris, 0).toString()
    );

    String sql = "UPDATE barang SET "
        + "kode_barang=?, nama_barang=?, kategori=?, "
        + "stok=?, harga=?, tanggal_masuk=? "
        + "WHERE id=?";

    try (Connection cn = conn.getConnection();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setString(1, kodetxt.getText().trim());
        ps.setString(2, namatxt.getText().trim());
        ps.setString(3, kategoricb.getSelectedItem().toString());
        ps.setInt(4, Integer.parseInt(stoktxt.getText().trim()));
        ps.setDouble(5, Double.parseDouble(hargatxt.getText().trim()));

        ps.setDate(6, new java.sql.Date(
            jDateChooser1.getDate().getTime()
        ));

        ps.setInt(7, id);

        ps.executeUpdate();

        JOptionPane.showMessageDialog(
            this,
            "Data berhasil diperbarui!"
        );

        tampilData();
        resetForm();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Gagal mengedit data: " + e.getMessage()
        );
    }
}


// HAPUS DATA
private void hapusData() {

    int baris = jTable1.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Pilih data yang ingin dihapus!"
        );
        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Yakin ingin menghapus data ini?",
        "Konfirmasi Hapus",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi != JOptionPane.YES_OPTION) return;

    int id = Integer.parseInt(
        model.getValueAt(baris, 0).toString()
    );

    String sql = "DELETE FROM barang WHERE id=?";

    try (Connection cn = conn.getConnection();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setInt(1, id);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(
            this,
            "Data berhasil dihapus!"
        );

        tampilData();
        resetForm();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Gagal menghapus data: " + e.getMessage()
        );
    }
}


// RESET FORM
private void resetForm() {

    kodetxt.setText("");
    namatxt.setText("");
    stoktxt.setText("");
    hargatxt.setText("");

    kategoricb.setSelectedIndex(0);

    jDateChooser1.setDate(null);

    jTable1.clearSelection();

    kodetxt.requestFocus();
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        kodetxt = new javax.swing.JTextField();
        namatxt = new javax.swing.JTextField();
        stoktxt = new javax.swing.JTextField();
        hargatxt = new javax.swing.JTextField();
        kategoricb = new javax.swing.JComboBox<>();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        searchtxt = new javax.swing.JTextField();
        searchbtn = new javax.swing.JButton();
        reportbtn = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        jLabel1.setText("Kode");

        jLabel2.setText("Nama");

        jLabel3.setText("Kategori");

        jLabel4.setText("Stok");

        jLabel5.setText("Harga");

        jLabel6.setText("Tanggal Masuk");

        kategoricb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PAKAIAN & ACCECORIS", "ATK", "MAKANAN & MINUMAN", "ELEKTRONIK", "KOSMETIK" }));
        kategoricb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kategoricbActionPerformed(evt);
            }
        });

        jButton1.setText("SIMPAN");

        jButton2.setText("EDIT");

        jButton3.setText("HAPUS");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Kode", "Nama", "Kategori", "Stok", "Harga", "Tanggal Masuk"
            }
        ));
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(5).setResizable(false);
        }

        searchtxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchtxtActionPerformed(evt);
            }
        });

        searchbtn.setText("🔍");

        reportbtn.setText("REPORT");
        reportbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                reportbtnActionPerformed(evt);
            }
        });

        jButton4.setText("Logout");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel9.setText("jLabel9");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel6)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel8)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel5)))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(hargatxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(46, 46, 46)
                                        .addComponent(kodetxt))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(48, 48, 48)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(namatxt, javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(kategoricb, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(stoktxt, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel9)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(jButton4)))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3))
                    .addComponent(reportbtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 496, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(searchtxt)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchtxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchbtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton4)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(kodetxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(namatxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(kategoricb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(stoktxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(hargatxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(reportbtn))
        );

        jLabel7.setText("Copyright ©️ Eko Hendrawan 2026");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(308, 308, 308)
                .addComponent(jLabel7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addGap(0, 10, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void kategoricbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kategoricbActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_kategoricbActionPerformed

    private void searchtxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchtxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchtxtActionPerformed

    private void reportbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reportbtnActionPerformed
        cetakLaporanPdf();
    }//GEN-LAST:event_reportbtnActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Apakah kamu yakin ingin logout?",
        "Konfirmasi Logout",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {
        login halamanLogin = new login();
        halamanLogin.setVisible(true);

        java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parentWindow != null) {
            parentWindow.dispose();
        } else {
            this.dispose();
        }
    }
    }//GEN-LAST:event_jButton4ActionPerformed

    
private void cetakLaporanPdf() {
    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    reportbtn.setEnabled(false);

    try (
        Connection cn = conn.getConnection();
        InputStream reportStream =
            getClass().getResourceAsStream("/report/LaporanInventaris.jrxml")
    ) {
        if (cn == null) {
            JOptionPane.showMessageDialog(this,
                "Koneksi ke database gagal!");
            return;
        }

        if (reportStream == null) {
            JOptionPane.showMessageDialog(this,
                "Template LaporanInventaris.jrxml tidak ditemukan!");
            return;
        }

        JasperReport jasperReport =
            JasperCompileManager.compileReport(reportStream);

        JasperPrint jasperPrint =
            JasperFillManager.fillReport(
                jasperReport, new HashMap<>(), cn
            );

        // Tampilkan preview laporan
        JasperViewer viewer = new JasperViewer(jasperPrint, false);
        viewer.setTitle("Preview Laporan Inventaris");
        viewer.setLocationRelativeTo(null);
        viewer.setVisible(true);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Gagal menampilkan laporan: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    } finally {
        reportbtn.setEnabled(true);
        setCursor(Cursor.getDefaultCursor());
    }
}



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField hargatxt;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JComboBox<String> kategoricb;
    private javax.swing.JTextField kodetxt;
    private javax.swing.JTextField namatxt;
    private javax.swing.JButton reportbtn;
    private javax.swing.JButton searchbtn;
    private javax.swing.JTextField searchtxt;
    private javax.swing.JTextField stoktxt;
    // End of variables declaration//GEN-END:variables
}
