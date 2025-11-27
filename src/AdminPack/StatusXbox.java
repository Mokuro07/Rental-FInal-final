package AdminPack;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import rentalconsole.ConnectorDB; // Pastikan import ini ada

public class StatusXbox extends javax.swing.JFrame {

    private DefaultTableModel model;

    public StatusXbox() {
        initComponents();
        setLocationRelativeTo(null);
        
        // 1. Setup Kolom Tabel
        String[] judul = {"ID", "Kategori (Kelas)", "Sisa Stok", "Status"};
        model = new DefaultTableModel(judul, 0);
        jTable2.setModel(model); // Perhatikan: jTable2 (sesuai file design Anda)
        
        // 2. Load Data
        loadData();
        
        // 3. Tombol Kembali (Klik Background/Label tertentu)
        // Asumsi jLabel1 adalah background atau tombol back
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
               dispose();
               new StatusUnit().setVisible(true);
            }
        });
        
        // 4. Tambahkan Action Listener ke Tombol Edit (jika belum ada di design)
        // Jika di design sudah ada eventnya, kode di bawah ini tidak perlu, 
        // cukup copy isi method 'editStok' ke 'jButton1ActionPerformed'
        // jButton1.addActionListener(evt -> editStok());
    }

    // --- LOAD DATA XBOX ---
    private void loadData() {
        model.setRowCount(0);
        try {
            Connection conn = ConnectorDB.configDB();
            // Filter khusus XBOX
            String sql = "SELECT * FROM rental_konsol WHERE jenis_konsol = 'XBOX'";
            java.sql.Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while(rs.next()) {
                int stok = rs.getInt("stok");
                String status = (stok > 0) ? "Tersedia" : "Habis";
                
                String[] data = {
                    rs.getString("id_konsol"),
                    rs.getString("kategori"), 
                    String.valueOf(stok),
                    status
                };
                model.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Load Data: " + e.getMessage());
        }
    }

    // --- EDIT STOK ---
    private void editStok() {
        int baris = jTable2.getSelectedRow(); // jTable2
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang mau diedit dulu!");
            return;
        }
        
        String idKonsol = model.getValueAt(baris, 0).toString();
        String kategori = model.getValueAt(baris, 1).toString();
        String stokLama = model.getValueAt(baris, 2).toString();
        
        String stokBaru = JOptionPane.showInputDialog(this, 
                "Update Stok XBOX " + kategori + ":", stokLama);
        
        if (stokBaru != null && !stokBaru.isEmpty()) {
            try {
                Connection conn = ConnectorDB.configDB();
                String sql = "UPDATE rental_konsol SET stok = ? WHERE id_konsol = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                
                ps.setInt(1, Integer.parseInt(stokBaru));
                ps.setString(2, idKonsol);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Stok Berhasil Diupdate!");
                loadData(); // Refresh Tabel
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error Update: " + e.getMessage());
            }
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(jTable2);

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

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/AdminPack/BG/StatusXbox (1).png"))); // NOI18N
        jLabel1.setText("jLabel1");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 850, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        editStok();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
   this.dispose(); 
    
//kembali ke status unit
    new BerandaAdmin().setVisible(true);        // TODO add your handling code here:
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
            java.util.logging.Logger.getLogger(StatusXbox.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StatusXbox.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StatusXbox.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StatusXbox.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StatusXbox().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable2;
    // End of variables declaration//GEN-END:variables
}
