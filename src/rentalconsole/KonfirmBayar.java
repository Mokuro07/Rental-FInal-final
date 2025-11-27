package rentalconsole;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class KonfirmBayar extends javax.swing.JFrame {

    // Pastikan 2 variabel ini ada di bawah class
    private int idUser;       
    private double totalTagihan; 

    // --- CONSTRUCTOR KOSONG (Untuk Testing/Run File ini saja) ---
    public KonfirmBayar() {
        initComponents();
        setLocationRelativeTo(null);
        // Data dummy biar gak error pas di-Run
        this.totalTagihan = 50000; 
        tampilkanQR();
    }

    // --- CONSTRUCTOR UTAMA (Yang dipanggil dari Sewa.java) ---
    // Update bagian ini agar menerima (int idUser, double totalTagihan)
    public KonfirmBayar(int idUser, double totalTagihan) {
        initComponents();
        setLocationRelativeTo(null);
        
        this.idUser = idUser;             // Terima & Simpan ID
        this.totalTagihan = totalTagihan; // Terima & Simpan Harga
        
        tampilkanQR(); // Munculkan QR
    }

    // ... sisa kode lainnya ...


    
    // Method Logic QR
    private void tampilkanQR() {
        // format link sesuai kebutuhan DANA
        String dataQR = "https://link.dana.id/minta?full_url=https://qr.dana.id/v1/281012012022021636858827" + (int) totalTagihan;
        BufferedImage qrImage = generateQR(dataQR, 300, 300);
        if (qrImage != null) {
            Image scaled = qrImage.getScaledInstance(qrLabel.getWidth(), qrLabel.getHeight(), Image.SCALE_SMOOTH);
            qrLabel.setIcon(new ImageIcon(scaled));
        } else {
            qrLabel.setText("QR gagal dibuat");
        }
    }
    
    private BufferedImage generateQR(String text, int width, int height) {
        try {
            com.google.zxing.qrcode.QRCodeWriter qrWriter = new com.google.zxing.qrcode.QRCodeWriter();
            com.google.zxing.common.BitMatrix matrix = qrWriter.encode(text, com.google.zxing.BarcodeFormat.QR_CODE, width, height);
            return com.google.zxing.client.j2se.MatrixToImageWriter.toBufferedImage(matrix);
        } catch (com.google.zxing.WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
    // Contoh di dalam event tombol konfirmasi pembayaran selesai



    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        qrLabel = new javax.swing.JLabel();
        KembaliBtn = new javax.swing.JButton();
        KembaliBtn1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        qrLabel.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        qrLabel.setText("jLabel1");

        KembaliBtn.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        KembaliBtn.setText("Kembali");
        KembaliBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                KembaliBtnActionPerformed(evt);
            }
        });

        KembaliBtn1.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        KembaliBtn1.setText("Selesai");
        KembaliBtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                KembaliBtn1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(qrLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 308, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(KembaliBtn1)
                .addGap(18, 18, 18)
                .addComponent(KembaliBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(132, 132, 132)
                .addComponent(qrLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(KembaliBtn)
                    .addComponent(KembaliBtn1))
                .addContainerGap(110, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void KembaliBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_KembaliBtnActionPerformed
            this.dispose(); // Tutup jendela bayar
        
        new Sewa(this.idUser).setVisible(true);
    }//GEN-LAST:event_KembaliBtnActionPerformed

    private void KembaliBtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_KembaliBtn1ActionPerformed
                this.dispose(); // Tutup jendela bayar
        
        new Struk(this.idUser).setVisible(true);
    }//GEN-LAST:event_KembaliBtn1ActionPerformed
    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new KonfirmBayar().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton KembaliBtn;
    private javax.swing.JButton KembaliBtn1;
    private javax.swing.JLabel qrLabel;
    // End of variables declaration//GEN-END:variables
}
