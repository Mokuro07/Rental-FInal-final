package rentalconsole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ConsoleStockDB {

    // Helper untuk mendapatkan Tanggal Hari Ini (Format: YYYY-MM-DD)
    // Supaya kita bisa cek apakah unit sedang dipinjam HARI INI
    private static java.sql.Date getTodayDate() {
        return new java.sql.Date(System.currentTimeMillis());
    }

// ====================== GET SISA STOK REAL-TIME (UPDATE) ======================
    public static int getSisaStok(String jenis, String kategori) {
        int totalAset = 0;
        int sedangDisewa = 0;
        
        // 1. Ambil Total Aset Fisik
        String sqlTotal = "SELECT stok FROM rental_konsol WHERE jenis_konsol=? AND kategori=?";
        
        // 2. Hitung yang sedang disewa HARI INI dan Statusnya MASIH AKTIF
        // UPDATE: Tambahkan 'AND s.status_transaksi = 'AKTIF''
        String sqlSewa = "SELECT COUNT(*) AS terpakai FROM sewa s " +
                         "JOIN rental_konsol r ON s.id_konsol = r.id_konsol " +
                         "WHERE r.jenis_konsol=? AND r.kategori=? " +
                         "AND DATE(s.tanggal_sewa) = CURDATE() " +
                         "AND s.status_transaksi = 'AKTIF'"; // <--- INI KUNCINYA

        try (Connection con = ConnectorDB.configDB()) {
            
            // A. Cek Total Aset
            try (PreparedStatement ps = con.prepareStatement(sqlTotal)) {
                ps.setString(1, jenis);
                ps.setString(2, kategori);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalAset = rs.getInt("stok");
                    }
                }
            }

            // B. Cek Yang Sedang Dipakai (Hanya yang AKTIF)
            try (PreparedStatement ps2 = con.prepareStatement(sqlSewa)) {
                ps2.setString(1, jenis);
                ps2.setString(2, kategori);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        sedangDisewa = rs2.getInt("terpakai");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error Cek Stok: " + e.getMessage());
        }

        // 3. Stok Real-time
        int sisa = totalAset - sedangDisewa;
        return (sisa < 0) ? 0 : sisa;
    }
    
    // ====================== GET ID KONSOL ======================
    public static int getIdKonsol(String jenis, String kategori) {
        int id = -1;
        // Query cari ID berdasarkan jenis dan kategori
        String sql = "SELECT id_konsol FROM rental_konsol WHERE jenis_konsol=? AND kategori=?";
        
        try (java.sql.Connection con = ConnectorDB.configDB();
             java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);
            ps.setString(2, kategori);

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    id = rs.getInt("id_konsol");
                }
            }
        } catch (Exception e) {
            System.out.println("Error getIdKonsol: " + e.getMessage());
        }
        return id; // Return ID, atau -1 kalau gagal
    }

    // ... (Method getIdKonsol dan kurangiStok biarkan tetap sama) ...
    // Tapi method kurangiStok() sebenarnya jadi opsional jika kamu pakai sistem hitung real-time ini.
    // Karena stok di tabel rental_konsol lebih baik dijadikan "Total Aset" yang statis.
}