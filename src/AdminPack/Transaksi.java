/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package AdminPack;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat; 
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn; 
import rentalconsole.ConnectorDB;
/**
 *
 * @author sigit
 */
public class Transaksi extends javax.swing.JFrame {
private DefaultTableModel model;

public Transaksi() {
        initComponents();
        setLocationRelativeTo(null);
        
        // 1. SETUP MODEL TABEL
        // Kolom "ID" (index 0) ditaruh paling depan untuk keperluan sistem (Hapus Data)
        String[] judul = {"ID", "Username", "Jenis Konsol", "Durasi", "Kelas", "Jam", "Tanggal", "Total Harga"};
        model = new DefaultTableModel(judul, 0);
        jTable1.setModel(model);
        
        // 2. SEMBUNYIKAN KOLOM ID (Supaya tampilan rapi sesuai desain)
        // Kita set lebar kolom ke-0 (ID) menjadi 0 pixel
        TableColumn colID = jTable1.getColumnModel().getColumn(0);
        colID.setMinWidth(0);
        colID.setMaxWidth(0);
        colID.setWidth(0);
        colID.setPreferredWidth(0);
        
        // 3. LOAD DATA & NAVIGASI
        loadDataTransaksi();
        initNavigation();
    }
    
private void loadDataTransaksi() {
        model.setRowCount(0); // Bersihkan data lama
        
        try {
            Connection conn = ConnectorDB.configDB();
            
            // QUERY FIX: Menggunakan ORDER BY s.id_sewa DESC
            // Agar data yang BARU DIINPUT selalu muncul di paling ATAS
            String sql = "SELECT s.id_sewa, p.username, r.jenis_konsol, s.durasi_jam, r.kategori, s.total_harga, s.tanggal_sewa " +
                         "FROM sewa s " +
                         "JOIN penyewa p ON s.id_penyewa = p.id_penyewa " +
                         "JOIN rental_konsol r ON s.id_konsol = r.id_konsol " +
                         "ORDER BY s.id_sewa DESC"; 

            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            // Siapkan Formatter Waktu
            SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy"); // Cth: 27 Nov 2023
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm");       // Cth: 17:00
            
            while (rs.next()) {
                String idSewa   = rs.getString("id_sewa");
                String username = rs.getString("username");
                String konsol   = rs.getString("jenis_konsol");
                String durasi   = rs.getString("durasi_jam") + " Jam";
                String kelas    = rs.getString("kategori");
                
                // --- PROSES PEMECAHAN WAKTU ---
                java.sql.Timestamp ts = rs.getTimestamp("tanggal_sewa");
                String tanggal = "";
                String jam = "";
                
                if (ts != null) {
                    tanggal = dateFmt.format(ts);
                    jam     = timeFmt.format(ts);
                }
                
                // Format Rupiah
                double hargaVal = rs.getDouble("total_harga");
                String harga    = "Rp " + (int)hargaVal;
                
                // Masukkan ke Tabel
                Object[] data = {idSewa, username, konsol, durasi, kelas, jam, tanggal, harga};
                model.addRow(data);
            }
            rs.close();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Load Data: " + e.getMessage());
        }
    }

private void hapusData() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang mau dihapus dulu!");
            return;
        }
        
        // Konfirmasi
        int jawab = JOptionPane.showConfirmDialog(this, "Yakin hapus transaksi ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try {
                // Ambil ID dari kolom 0 (Meskipun tersembunyi, datanya tetap ada di Model)
                String idSewa = model.getValueAt(baris, 0).toString();
                
                Connection conn = ConnectorDB.configDB();
                String sql = "DELETE FROM sewa WHERE id_sewa = ?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idSewa);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                loadDataTransaksi(); // Refresh tabel
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage());
            }
        }
    }

private void initNavigation() {
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new BerandaAdmin().setVisible(true);
            }
        });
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnHapus = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Username", "Jenis Konsol", "Durasi", "Kelas", "Jam", "Tanggal", "Total Harga"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 650, 510));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/AdminPack/BG/image 8.png"))); // NOI18N
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel2.setFont(new java.awt.Font("Montserrat", 1, 24)); // NOI18N
        jLabel2.setText("Transaksi");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, -1, -1));

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        jPanel1.add(btnHapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 10, 100, 30));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/AdminPack/BG/History Transaksi-Admin.png"))); // NOI18N
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 600));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
hapusData();
    }//GEN-LAST:event_btnHapusActionPerformed

    /**
     * @param args the command line arguments
     */
public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Transaksi().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
