package rentalconsole;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectorDB {

    // HAPUS variable static mysqlconfig agar tidak bentrok
    
    public static Connection configDB() throws SQLException {
        try {
            String url  = "jdbc:mysql://localhost:3306/rental";
            String user = "root";
            String pass = "";

            // Register Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Selalu return koneksi baru
            return DriverManager.getConnection(url, user, pass);
            
        } catch (ClassNotFoundException e) {
            System.err.println("Driver tidak ditemukan: " + e.getMessage());
            return null;
        }
    }
}