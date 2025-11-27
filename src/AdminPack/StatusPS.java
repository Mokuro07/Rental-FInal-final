package AdminPack;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import rentalconsole.ConnectorDB; // Panggil koneksi

public class StatusPS extends javax.swing.JFrame {

    private DefaultTableModel model;

    public StatusPS() {
        initComponents();
        setLocationRelativeTo(null);
        
        // Setup Tabel
        String[] judul = {"ID", "Kategori (Kelas)", "Sisa Stok", "Status"};
        model = new DefaultTableModel(judul, 0);
        jTable1.setModel(model);
        
        loadData(); // Tampilkan Data
    }
    
    // --- 1. MENAMPILKAN DATA DARI DB ---
    private void loadData() {
        model.setRowCount(0); // Reset tabel
        try {
            Connection conn = ConnectorDB.configDB();
            // Ambil data PS5 saja
            String sql = "SELECT * FROM rental_konsol WHERE jenis_konsol = 'PS5'";
            java.sql.Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while(rs.next()) {
                int stok = rs.getInt("stok");
                String status = (stok > 0) ? "Tersedia" : "Habis";
                
                String[] data = {
                    rs.getString("id_konsol"),
                    rs.getString("kategori"), // Reguler / VIP
                    String.valueOf(stok),
                    status
                };
                model.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Load Data: " + e.getMessage());
        }
    }

    // --- 2. LOGIKA EDIT STOK ---
    // Copy paste ini ke event tombol Edit (jButton1ActionPerformed)
    private void editStok() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang mau diedit dulu!");
            return;
        }
        
        String idKonsol = model.getValueAt(baris, 0).toString();
        String kategori = model.getValueAt(baris, 1).toString();
        String stokLama = model.getValueAt(baris, 2).toString();
        
        // Tampilkan Input Dialog untuk stok baru
        String stokBaruStr = JOptionPane.showInputDialog(this, 
                "Update Stok untuk " + kategori + ":", stokLama);
        
        if (stokBaruStr != null && !stokBaruStr.isEmpty()) {
            try {
                int stokBaru = Integer.parseInt(stokBaruStr);
                
                // Update ke Database
                Connection conn = ConnectorDB.configDB();
                String sql = "UPDATE rental_konsol SET stok = ? WHERE id_konsol = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, stokBaru);
                ps.setString(2, idKonsol);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Stok Berhasil Diupdate!");
                loadData(); // Refresh tabel admin
                
                // KARENA DATABASE SUDAH DIUPDATE,
                // DASHBOARD PENGGUNA OTOMATIS AKAN MENAMPILKAN DATA BARU
                // SAAT MEREKA MEMBUKA DASHBOARD / REFRESH.
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Harap masukkan angka yang benar!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error Update: " + e.getMessage());
            }
        }
    }
    // Jangan lupa tambahkan tombol KEMBALI di desain (misal klik gambar background atau tambah tombol baru)
    // agar bisa balik ke StatusUnit.java
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rSMaterialButtonRectangleBeanInfo1 = new rojerusan.RSMaterialButtonRectangleBeanInfo();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(850, 600));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID_Konsol", "Kelas", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 300, 490, 250));

        jButton1.setText("Edit");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 500, 80, 30));

        btnKembali.setText("Kembali");
        btnKembali.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKembaliActionPerformed(evt);
            }
        });
        getContentPane().add(btnKembali, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 500, 80, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/AdminPack/BG/StatusPSA.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 844, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
            editStok();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
   this.dispose(); 
    
    // 2. Buka kembali jendela Login
    new StatusUnit().setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_btnKembaliActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(StatusPS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StatusPS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StatusPS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StatusPS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StatusPS().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private rojerusan.RSMaterialButtonRectangleBeanInfo rSMaterialButtonRectangleBeanInfo1;
    // End of variables declaration//GEN-END:variables
}
