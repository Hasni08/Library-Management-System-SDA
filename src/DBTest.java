import java.sql.*;

public class DBTest {
    public static void main(String[] args) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:sqlserver://DESKTOP-ABDULLA\\SQLEXPRESS;databaseName=LibraryDB;encrypt=true;trustServerCertificate=true;",
                "sa",
                "Admin123"
            );
            System.out.println("Connected to database!");
            con.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
