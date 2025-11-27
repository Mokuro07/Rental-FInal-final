package AdminPack;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import rentalconsole.ConnectorDB;
// Panggil koneksi

public class StatusPS extends javax.swing.JFrame {

    private DefaultTableModel model;

public StatusPS() {
        initComponents();
        setLocationRelativeTo(null);
        
        // Setup Tabel
        String[] judul = {"ID_Console", "Kelas", "Nama Unit", "Status", "Jam Booking", "Durasi", "ID_SEWA", "ID_REAL"};
        model = new DefaultTableModel(judul, 0);
        jTable1.setModel(model);
        
        // Sembunyikan Kolom Rahasia
        TableColumn colSewa = jTable1.getColumnModel().getColumn(6);
        colSewa.setMinWidth(0); colSewa.setMaxWidth(0); colSewa.setWidth(0); colSewa.setPreferredWidth(0);
        
        TableColumn colReal = jTable1.getColumnModel().getColumn(7);
        colReal.setMinWidth(0); colReal.setMaxWidth(0); colReal.setWidth(0); colReal.setPreferredWidth(0);
        
        loadDataPerUnit(); 
        
        // Actions
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
               dispose();
               new StatusUnit().setVisible(true);
            }
        });
        
        btnTambahReguler.addActionListener(e -> tambahStok("REGULER"));
        btnTambahVIP.addActionListener(e -> tambahStok("VIP"));
        btnHapusUnit.addActionListener(e -> hapusStok());
        btnResetBooking.addActionListener(e -> actionResetBooking());
        btnClear.addActionListener(e -> clearHariIni());
    }
    
// --- LOAD DATA MASTER UNIT ---
    private void loadDataPerUnit() {
        model.setRowCount(0);
        try {
            Connection conn = ConnectorDB.configDB();
            
            // Ambil semua unit PS5 yang AKTIF (Tidak rusak/dihapus)
            String sqlUnit = "SELECT d.id_detail, d.nomor_unit, r.kategori, r.id_konsol " + 
                             "FROM detail_unit d " +
                             "JOIN rental_konsol r ON d.id_konsol = r.id_konsol " +
                             "WHERE r.jenis_konsol = 'PS5' AND d.status_fisik = 'AKTIF' " +
                             "ORDER BY r.kategori DESC, d.nomor_unit ASC"; 

            java.sql.Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sqlUnit);
            
            while(rs.next()) {
                String idDetailReal = rs.getString("id_detail"); 
                int nomorUnit       = rs.getInt("nomor_unit");
                String kategori     = rs.getString("kategori");
                int idKonsol        = rs.getInt("id_konsol");
                
                String customID = idKonsol + "-" + String.format("%02d", nomorUnit);
                String namaUnit = "PS5 - " + String.format("%02d", nomorUnit);
                
                // Default Status (Sebelum dicek bookingan)
                String status = "Tersedia";
                String jam = "-";
                String durasi = "-";
                String idSewa = "0";
                
                Object[] data = {customID, kategori, namaUnit, status, jam, durasi, idSewa, idDetailReal};
                model.addRow(data);
            }
            
            // Panggil fungsi untuk menempelkan data sewa ke unit
            updateInfoBooking();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Load: " + e.getMessage());
        }
    }

private void updateInfoBooking() {
        try {
            Connection conn = ConnectorDB.configDB();
            String sql = "SELECT s.id_konsol, s.id_sewa, TIME_FORMAT(s.tanggal_sewa, '%H:%i') as jam_mulai, s.durasi_jam " +
                         "FROM sewa s JOIN rental_konsol r ON s.id_konsol = r.id_konsol " +
                         "WHERE r.jenis_konsol = 'PS5' AND DATE(s.tanggal_sewa) = CURDATE() " +
                         "AND s.status_transaksi = 'AKTIF' " +
                         "ORDER BY s.tanggal_sewa ASC";
                         // (Ganti 'PS5' jadi 'XBOX' atau 'NITENDO' sesuai file masing-masing)
            
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            LocalTime sekarang = LocalTime.now();
            
            while(rs.next()) {
                int idKonsolBooking = rs.getInt("id_konsol");
                String jamMulaiStr = rs.getString("jam_mulai");
                int durasi = rs.getInt("durasi_jam");
                String idSewaDB = rs.getString("id_sewa");
                
                // --- LOGIKA JAM PINTAR ---
                LocalTime jamMulai = LocalTime.parse(jamMulaiStr, DateTimeFormatter.ofPattern("HH:mm"));
                // Tambah durasi
                LocalTime jamSelesai = jamMulai.plusHours(durasi);
                
                boolean isTimeUp = false;

                // Cek apakah jam selesai melewati tengah malam? (Contoh: Mulai 23:00, Selesai 01:00)
                if (jamSelesai.isBefore(jamMulai)) {
                    // Jika jam selesai lebih kecil dari jam mulai (01:00 < 23:00), berarti pindah hari (Besok).
                    // Karena Dashboard ini cuma nampilin data HARI INI, maka otomatis BELUM HABIS.
                    isTimeUp = false; 
                } else {
                    // Kasus normal (masih di hari yang sama)
                    // Cek apakah sekarang sudah lewat jam selesai?
                    isTimeUp = sekarang.isAfter(jamSelesai);
                }
                // -------------------------
                
                for(int i=0; i<model.getRowCount(); i++) {
                    String status = model.getValueAt(i, 3).toString();
                    String idTampil = model.getValueAt(i, 0).toString(); 
                    
                    boolean match = idTampil.startsWith(idKonsolBooking + "-");
                    
                    if (match && status.equals("Tersedia")) {
                        String statusTeks = isTimeUp ? "WAKTU HABIS!" : "Terpakai";
                        
                        model.setValueAt(statusTeks, i, 3);
                        model.setValueAt(jamMulaiStr, i, 4);
                        model.setValueAt(durasi + " Jam", i, 5);
                        model.setValueAt(idSewaDB, i, 6);
                        break; 
                    }
                }
            }
        } catch (Exception e) {}
    }

// --- RESET BOOKING (UBAH STATUS JADI SELESAI) ---
private void actionResetBooking() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih unit yang ingin di-reset!");
            return;
        }
        
        String status = model.getValueAt(baris, 3).toString();
        String idSewa = model.getValueAt(baris, 6).toString();
        
        if (status.equals("Tersedia") || idSewa.equals("0")) {
            JOptionPane.showMessageDialog(this, "Unit ini sedang kosong.");
            return;
        }
        
        // POPUP KONFIRMASI
        int jawab = JOptionPane.showConfirmDialog(this, "Selesaikan sewa untuk unit ini?\nStatus akan kembali menjadi 'Tersedia'.", "Konfirmasi Reset", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return; // Kalo No/Cancel, berhenti
        
        try {
            Connection conn = ConnectorDB.configDB();
            String sql = "UPDATE sewa SET status_transaksi = 'SELESAI' WHERE id_sewa = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSewa);
            ps.executeUpdate();
            loadDataPerUnit();
        } catch (Exception e) {}
    }
    
private void hapusBookingDatabase(String idSewa) {
        try {
            Connection conn = ConnectorDB.configDB();
            String sql = "DELETE FROM sewa WHERE id_sewa = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSewa);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Booking berhasil dihapus!");
            loadDataPerUnit();
        } catch (Exception e) {}
    }
    
private void tambahStok(String kategori) {
        int jawab = JOptionPane.showConfirmDialog(this, "Yakin ingin menambah 1 Unit " + kategori + "?", "Konfirmasi Tambah", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = ConnectorDB.configDB();
            // Otomatis cari ID PS5
            String sqlGetID = "SELECT id_konsol FROM rental_konsol WHERE jenis_konsol = 'PS5' AND kategori = ?";
            PreparedStatement psGetID = conn.prepareStatement(sqlGetID);
            psGetID.setString(1, kategori);
            ResultSet rsID = psGetID.executeQuery();
            
            int idMaster = 0;
            if (rsID.next()) idMaster = rsID.getInt("id_konsol");
            else { JOptionPane.showMessageDialog(this, "Kategori Error!"); return; }

            // Cek Slot Kosong
            String sqlCekSlot = "SELECT id_detail, nomor_unit FROM detail_unit WHERE id_konsol = ? AND status_fisik = 'RUSAK/HAPUS' ORDER BY nomor_unit ASC LIMIT 1";
            PreparedStatement psCekSlot = conn.prepareStatement(sqlCekSlot);
            psCekSlot.setInt(1, idMaster);
            ResultSet rsSlot = psCekSlot.executeQuery();
            
            if (rsSlot.next()) {
                String idDetailTarget = rsSlot.getString("id_detail");
                String sqlReuse = "UPDATE detail_unit SET status_fisik = 'AKTIF' WHERE id_detail = ?";
                PreparedStatement psReuse = conn.prepareStatement(sqlReuse);
                psReuse.setString(1, idDetailTarget);
                psReuse.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil! Unit lama diaktifkan kembali.");
            } else {
                String sqlMax = "SELECT MAX(nomor_unit) as last FROM detail_unit WHERE id_konsol=?";
                PreparedStatement psMax = conn.prepareStatement(sqlMax);
                psMax.setInt(1, idMaster);
                ResultSet rsMax = psMax.executeQuery();
                int unitTarget = rsMax.next() ? rsMax.getInt("last") + 1 : 1;
                
                String sqlIns = "INSERT INTO detail_unit (id_konsol, nomor_unit, status_fisik) VALUES (?, ?, 'AKTIF')";
                PreparedStatement psIns = conn.prepareStatement(sqlIns);
                psIns.setInt(1, idMaster);
                psIns.setInt(2, unitTarget);
                psIns.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil! Unit baru ditambahkan.");
            }
            
            String sqlUp = "UPDATE rental_konsol SET stok = stok + 1 WHERE id_konsol = ?";
            PreparedStatement psUp = conn.prepareStatement(sqlUp);
            psUp.setInt(1, idMaster);
            psUp.executeUpdate();
            loadDataPerUnit();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }
    
// --- 3. HAPUS STOK (DENGAN KONFIRMASI) ---
    private void hapusStok() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) { JOptionPane.showMessageDialog(this, "Pilih unit dulu!"); return; }
        
        String namaUnit = model.getValueAt(baris, 2).toString();
        
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus Permanen " + namaUnit + "?\nUnit akan hilang dari daftar.", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = ConnectorDB.configDB();
            String detailID = model.getValueAt(baris, 7).toString(); 
            String kategori = model.getValueAt(baris, 1).toString();

            String sqlDel = "UPDATE detail_unit SET status_fisik = 'RUSAK/HAPUS' WHERE id_detail = ?";
            PreparedStatement ps = conn.prepareStatement(sqlDel);
            ps.setString(1, detailID);
            ps.executeUpdate();
            
            String sqlMaster = "UPDATE rental_konsol SET stok = stok - 1 WHERE jenis_konsol = 'PS5' AND kategori = ?";
            PreparedStatement ps2 = conn.prepareStatement(sqlMaster);
            ps2.setString(1, kategori);
            ps2.executeUpdate();
            loadDataPerUnit();
        } catch (Exception e) {}
    }
    
private void clearHariIni() {
        int jawab = JOptionPane.showConfirmDialog(this, "Reset SEMUA booking PS5 hari ini menjadi selesai?", "Warning", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = ConnectorDB.configDB();
            String sql = "UPDATE sewa SET status_transaksi='SELESAI' WHERE id_konsol IN (SELECT id_konsol FROM rental_konsol WHERE jenis_konsol = 'PS5') AND DATE(tanggal_sewa) = CURDATE() AND status_transaksi='AKTIF'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.executeUpdate();
            loadDataPerUnit();
        } catch (Exception e) {}
    }
    // Jangan lupa tambahkan tombol KEMBALI di desain (misal klik gambar background atau tambah tombol baru)
    // agar bisa balik ke StatusUnit.java
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rSMaterialButtonRectangleBeanInfo1 = new rojerusan.RSMaterialButtonRectangleBeanInfo();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnResetBooking = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();
        btnTambahReguler = new javax.swing.JButton();
        btnTambahVIP = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnHapusUnit = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(850, 600));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID_Konsol", "Kelas", "Nama Unit", "Status", "Jam Booking", "Durasi"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 300, 490, 250));

        btnResetBooking.setText("Reset Booking");
        btnResetBooking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetBookingActionPerformed(evt);
            }
        });
        getContentPane().add(btnResetBooking, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 530, 190, 30));

        btnKembali.setText("Kembali");
        btnKembali.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKembaliActionPerformed(evt);
            }
        });
        getContentPane().add(btnKembali, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 490, 80, 30));

        btnTambahReguler.setText("Tambah Reguler");
        btnTambahReguler.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahRegulerActionPerformed(evt);
            }
        });
        getContentPane().add(btnTambahReguler, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 250, 130, 30));

        btnTambahVIP.setText("Tambah VIP");
        btnTambahVIP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahVIPActionPerformed(evt);
            }
        });
        getContentPane().add(btnTambahVIP, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 250, 130, 30));

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        getContentPane().add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 490, 80, 30));

        btnHapusUnit.setText("Hapus Unit");
        btnHapusUnit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusUnitActionPerformed(evt);
            }
        });
        getContentPane().add(btnHapusUnit, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 250, 100, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/AdminPack/BG/StatusPSA.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 844, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnResetBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetBookingActionPerformed

    }//GEN-LAST:event_btnResetBookingActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
   this.dispose(); 
    
    // 2. Buka kembali jendela Login
    new StatusUnit().setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_btnKembaliActionPerformed

    private void btnTambahRegulerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahRegulerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahRegulerActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnHapusUnitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusUnitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusUnitActionPerformed

    private void btnTambahVIPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahVIPActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahVIPActionPerformed

    /**
     * @param args the command line arguments
     */
public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new StatusPS().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnHapusUnit;
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton btnResetBooking;
    private javax.swing.JButton btnTambahReguler;
    private javax.swing.JButton btnTambahVIP;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private rojerusan.RSMaterialButtonRectangleBeanInfo rSMaterialButtonRectangleBeanInfo1;
    // End of variables declaration//GEN-END:variables
}
