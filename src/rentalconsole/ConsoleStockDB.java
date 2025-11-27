package rentalconsole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ConsoleStockDB {

    // ====================== GET SISA STOK ======================
    public static int getSisaStok(String jenis, String kategori) {
        int stok = 0;
        String sql = "SELECT stok FROM rental_konsol WHERE jenis_konsol=? AND kategori=?";

        // Syntax try(...) ini otomatis menutup koneksi (con) & statement (ps)
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);
            ps.setString(2, kategori);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stok = rs.getInt("stok");
                }
            }
        } catch (Exception e) {
            System.out.println("Error getSisaStok (" + jenis + "): " + e.getMessage());
        }
        return stok;
    }

    // ====================== GET ID KONSOL ======================
    public static int getIdKonsol(String jenis, String kategori) {
        String sql = "SELECT id_konsol FROM rental_konsol WHERE jenis_konsol=? AND kategori=?";
        
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);
            ps.setString(2, kategori);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_konsol");
                }
            }
        } catch (Exception e) {
            System.out.println("Error getIdKonsol: " + e.getMessage());
        }
        return -1; // Return -1 jika tidak ditemukan
    }

    // ====================== KURANGI STOK ========================
    public static boolean kurangiStok(String jenis, String kategori, int jumlah) {
        // Query aman: stok tidak akan minus
        String sql = "UPDATE rental_konsol SET stok = stok - ? " +
                     "WHERE jenis_konsol=? AND kategori=? AND stok >= ?";

        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jumlah);
            ps.setString(2, jenis);
            ps.setString(3, kategori);
            ps.setInt(4, jumlah); // Pastikan stok cukup (>= jumlah)

            int updated = ps.executeUpdate();
            return updated > 0; // Return true jika ada baris yang berubah

        } catch (Exception e) {
            System.out.println("Error kurangiStok: " + e.getMessage());
            return false;
        }
    }
}