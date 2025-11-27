package rentalconsole;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import java.util.Calendar;
import java.util.Date;

public class Sewa extends javax.swing.JFrame {

    private int idUser;
    private double currentTotalHarga = 0; // Menyimpan harga sementara

// --- CONSTRUCTOR UTAMA ---
    public Sewa(int idUser) {
        this.idUser = idUser;
        initComponents();
        initCustom();
    }
    
    // Constructor default
    public Sewa() {
        initComponents();
        initCustom();
    }

private void initCustom() {
        setLocationRelativeTo(null);

        // 1. SETUP MODEL COMBOBOX
        PilihKonsol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Jenis Konsol", "PS5", "XBOX", "NITENDO" }));
        PilihKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Kelas", "REGULER", "VIP" }));
        Durasi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));

        // 2. ISI COMBOBOX JAM (08:00 - 00:00)
        javax.swing.DefaultComboBoxModel<String> modelJam = new javax.swing.DefaultComboBoxModel<>();
        modelJam.addElement("Pilih Jam");
        
        // Loop dari jam 8 pagi sampai 24 (Dimana 24 = 00:00)
        for (int i = 8; i <= 24; i++) {
            if (i == 24) {
                modelJam.addElement("00:00"); // Ubah 24 jadi 00:00
            } else {
                String jam = String.format("%02d:00", i);
                modelJam.addElement(jam);
            }
        }
        PilihJam.setModel(modelJam);
        
        // 3. LISTENER UPDATE HARGA OTOMATIS
        ActionListener updateHargaListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hitungDanTampilHarga();
            }
        };

        PilihKonsol.addActionListener(updateHargaListener);
        PilihKelas.addActionListener(updateHargaListener);
        Durasi.addActionListener(updateHargaListener);
        
        // 4. TOMBOL PESAN
        pesanbtn.addActionListener(evt -> prosesPesan());
    }

// ================== LOGIKA HITUNG HARGA ==================
    private void hitungDanTampilHarga() {
        try {
            String konsol = PilihKonsol.getSelectedItem().toString();
            String kelas  = PilihKelas.getSelectedItem().toString();
            String durasiStr = Durasi.getSelectedItem().toString();

            double hargaPerJam = 0;

            if (konsol.equals("PS5")) {
                if (kelas.equals("REGULER")) hargaPerJam = 10000;
                else if (kelas.equals("VIP")) hargaPerJam = 15000;
            } else if (konsol.equals("XBOX")) {
                if (kelas.equals("REGULER")) hargaPerJam = 7000;
                else if (kelas.equals("VIP")) hargaPerJam = 10000;
            } else if (konsol.equals("NITENDO")) {
                if (kelas.equals("REGULER")) hargaPerJam = 5000;
                else if (kelas.equals("VIP")) hargaPerJam = 8000;
            }

            int durasi = 0;
            try {
                durasi = Integer.parseInt(durasiStr);
            } catch (NumberFormatException e) { durasi = 0; }

            currentTotalHarga = hargaPerJam * durasi;
            totalTagihan.setText("" + (int)currentTotalHarga);
            
        } catch (Exception e) {}
    }

// ================== LOGIKA PROSES PESAN ==================
    private void prosesPesan() {
        String konsol = PilihKonsol.getSelectedItem().toString();
        String kelas  = PilihKelas.getSelectedItem().toString();
        String jam    = PilihJam.getSelectedItem().toString();
        java.util.Date tanggal = PilihTanggal.getDate();

        if (currentTotalHarga == 0 || tanggal == null || konsol.equals("Jenis Konsol") || jam.equals("Pilih Jam")) {
            JOptionPane.showMessageDialog(this, "Mohon lengkapi data pesanan (Termasuk Jam)!");
            return;
        }
        
        // Cek Stok Real-time (Sesuai Logic Hari Ini)
        int sisaStok = ConsoleStockDB.getSisaStok(konsol, kelas);
        if (sisaStok <= 0) {
            JOptionPane.showMessageDialog(this, "Stok " + konsol + " " + kelas + " untuk hari ini HABIS!");
            return;
        }

        int idKonsol = ConsoleStockDB.getIdKonsol(konsol, kelas);
        int durasi = Integer.parseInt(Durasi.getSelectedItem().toString());

        if (simpanTransaksi(idKonsol, tanggal, durasi, currentTotalHarga)) {
            this.dispose();
            new KonfirmBayar(this.idUser, currentTotalHarga).setVisible(true);
        }
    }

// ================== SIMPAN KE DATABASE ==================
    private boolean simpanTransaksi(int idKonsol, java.util.Date tgl, int durasi, double total) {
        String sql = "INSERT INTO sewa (id_penyewa, id_admin, id_konsol, tanggal_sewa, durasi_jam, total_harga) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            // --- LOGIKA GABUNGKAN TANGGAL + JAM ---
            String jamDipilih = PilihJam.getSelectedItem().toString();
            int jamInt = 0;
            
            // Jika pilih 00:00, jamInt jadi 0
            if (!jamDipilih.equals("00:00")) {
                jamInt = Integer.parseInt(jamDipilih.substring(0, 2));
            }
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(tgl);                       
            cal.set(Calendar.HOUR_OF_DAY, jamInt);  
            cal.set(Calendar.MINUTE, 0);            
            cal.set(Calendar.SECOND, 0);            
            cal.set(Calendar.MILLISECOND, 0);       
            
            ps.setInt(1, this.idUser);
            ps.setInt(2, 1); 
            ps.setInt(3, idKonsol);
            ps.setTimestamp(4, new java.sql.Timestamp(cal.getTimeInMillis())); 
            ps.setInt(5, durasi);
            ps.setDouble(6, total); 
            
            ps.executeUpdate();
            return true;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Simpan: " + e.getMessage());
            return false;
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        PilihKonsol = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        Durasi = new javax.swing.JComboBox<>();
        PilihKelas = new javax.swing.JComboBox<>();
        PilihTanggal = new com.toedter.calendar.JDateChooser();
        jLabel5 = new javax.swing.JLabel();
        totalTagihan = new javax.swing.JLabel();
        PilihJam = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        pesanbtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jLabel1.setText("Jenis Konsol");

        PilihKonsol.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        PilihKonsol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Jenis Konsol", "PS5", "XBOX", "NITENDO" }));

        jLabel2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jLabel2.setText("Tanggal & Jam");

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jLabel3.setText("Durasi");

        Durasi.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Durasi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));

        PilihKelas.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        PilihKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Kelas anda", "Reguler", "VIP" }));
        PilihKelas.addActionListener(this::PilihKelasActionPerformed);

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel5.setText("Total:");

        totalTagihan.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N

        PilihJam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        PilihJam.addActionListener(this::PilihJamActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(totalTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel2)
                    .addComponent(jLabel1)
                    .addComponent(PilihKonsol, 0, 227, Short.MAX_VALUE)
                    .addComponent(jLabel3)
                    .addComponent(Durasi, 0, 227, Short.MAX_VALUE)
                    .addComponent(PilihKelas, 0, 227, Short.MAX_VALUE)
                    .addComponent(PilihTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(PilihJam, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PilihKonsol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PilihTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(PilihJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Durasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PilihKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(totalTagihan)
                    .addComponent(jLabel5))
                .addGap(25, 25, 25))
        );

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("SEVA STATION THE BEST");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        jLabel22.setFont(new java.awt.Font("Montserrat", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/rentalconsole/BG/Group 7.png"))); // NOI18N
        jLabel22.setText("Selamat Datang :)");
        jPanel2.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 6, 320, 160));

        pesanbtn.setBackground(new java.awt.Color(116, 183, 241));
        pesanbtn.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        pesanbtn.setForeground(new java.awt.Color(255, 255, 255));
        pesanbtn.setText("Pesan");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(104, 104, 104)
                        .addComponent(pesanbtn)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pesanbtn)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void PilihKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PilihKelasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_PilihKelasActionPerformed

    private void PilihJamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PilihJamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_PilihJamActionPerformed

public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Sewa(1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> Durasi;
    private javax.swing.JComboBox<String> PilihJam;
    private javax.swing.JComboBox<String> PilihKelas;
    private javax.swing.JComboBox<String> PilihKonsol;
    private com.toedter.calendar.JDateChooser PilihTanggal;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton pesanbtn;
    private javax.swing.JLabel totalTagihan;
    // End of variables declaration//GEN-END:variables
}
