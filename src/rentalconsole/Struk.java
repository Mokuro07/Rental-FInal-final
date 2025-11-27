package rentalconsole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat; // Import untuk format tanggal/jam
import javax.swing.JOptionPane;

public class Struk extends javax.swing.JFrame {

    private int idUser;

    // --- CONSTRUCTOR DEFAULT (Hapus atau biarkan kosong) ---
    public Struk() {
        initComponents();
    }

// --- CONSTRUCTOR UTAMA ---
    public Struk(int idUser) {
        initComponents();
        this.idUser = idUser;
        setLocationRelativeTo(null);
        
        // Buat panel transparan
        jPanel2.setBackground(new java.awt.Color(255, 255, 255, 220)); 
        
        loadDataTransaksi();
    }

private void loadDataTransaksi() {
        try {
            Connection con = ConnectorDB.configDB();
            
            // QUERY UPDATE: Tambahkan 's.tanggal_sewa'
            String sql = "SELECT p.username, r.jenis_konsol, r.kategori, s.durasi_jam, s.total_harga, s.tanggal_sewa " +
                         "FROM sewa s " +
                         "JOIN penyewa p ON s.id_penyewa = p.id_penyewa " +
                         "JOIN rental_konsol r ON s.id_konsol = r.id_konsol " +
                         "WHERE s.id_penyewa = ? " +
                         "ORDER BY s.id_sewa DESC LIMIT 1";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, this.idUser);
            
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // 1. Set Data Text Biasa
                Usn.setText(rs.getString("username"));
                JenisKonsol.setText(rs.getString("jenis_konsol"));
                Kelas.setText(rs.getString("kategori"));
                Durasi.setText(rs.getInt("durasi_jam") + " Jam");
                
                // 2. Format Rupiah
                double total = rs.getDouble("total_harga");
                totalTagihan.setText("Rp " + (int)total);
                
                // 3. AMBIL & FORMAT TANGGAL + JAM
                // Ambil data mentah dari database (Format: YYYY-MM-DD HH:MM:SS)
                java.sql.Timestamp timestamp = rs.getTimestamp("tanggal_sewa");
                
                // Format Tanggal (Contoh: 27 November 2023)
                SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
                // Format Jam (Contoh: 14:00)
                SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm");
                
                // Tampilkan ke Label
                Tanggal.setText(dateFmt.format(timestamp));
                Jam.setText(timeFmt.format(timestamp) + " WIB");
                
            } else {
                JOptionPane.showMessageDialog(this, "Data transaksi tidak ditemukan!");
            }
            
            rs.close();
            ps.close();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load struk: " + e.getMessage());
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        Usn = new javax.swing.JLabel();
        Durasi = new javax.swing.JLabel();
        JenisKonsol = new javax.swing.JLabel();
        Kelas = new javax.swing.JLabel();
        totalTagihan = new javax.swing.JLabel();
        btnSelesai = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        Tanggal = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        Jam = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel1.setText("Username");

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel3.setText("Jenis Konsol");

        jLabel4.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel4.setText("Durasi");

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel5.setText("Kelas");

        jLabel6.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel6.setText("Total Harga");

        Usn.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Usn.setText("ResultUSN");

        Durasi.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Durasi.setText("ResultUSN");

        JenisKonsol.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        JenisKonsol.setText("ResultUSN");

        Kelas.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Kelas.setText("ResultUSN");

        totalTagihan.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        totalTagihan.setText("ResultUSN");

        btnSelesai.setBackground(new java.awt.Color(153, 0, 0));
        btnSelesai.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btnSelesai.setForeground(new java.awt.Color(255, 255, 255));
        btnSelesai.setText("Beranda");
        btnSelesai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelesaiActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel7.setText("Tanggal");

        Tanggal.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Tanggal.setText("ResultUSN");

        jLabel8.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel8.setText("Jam");

        Jam.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Jam.setText("ResultUSN");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(78, 78, 78)
                .addComponent(btnSelesai)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(totalTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(Usn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel7)
                            .addComponent(jLabel8)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Kelas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Durasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(JenisKonsol, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)
                                .addGap(13, 13, 13))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(Tanggal)
                                    .addComponent(Jam))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(Usn))
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(JenisKonsol))
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(Durasi))
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(Tanggal))
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(Jam))
                .addGap(34, 34, 34)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(Kelas))
                .addGap(33, 33, 33)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(totalTagihan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 58, Short.MAX_VALUE)
                .addComponent(btnSelesai)
                .addGap(31, 31, 31))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, 260, 490));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/rentalconsole/BG/iPhone SE - 4.png"))); // NOI18N
        jLabel2.setText("jLabel2");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 320, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 10, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSelesaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaiActionPerformed
    this.dispose(); // Tutup jendela bayar
        
     new Dashboard(this.idUser).setVisible(true);
    }//GEN-LAST:event_btnSelesaiActionPerformed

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
            java.util.logging.Logger.getLogger(Struk.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Struk.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Struk.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Struk.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Struk().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Durasi;
    private javax.swing.JLabel Jam;
    private javax.swing.JLabel JenisKonsol;
    private javax.swing.JLabel Kelas;
    private javax.swing.JLabel Tanggal;
    private javax.swing.JLabel Usn;
    private javax.swing.JButton btnSelesai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel totalTagihan;
    // End of variables declaration//GEN-END:variables
}
