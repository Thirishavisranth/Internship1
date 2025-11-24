import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestSQLServerConnection {
    public static void main(String[] args) {
        String url = "jdbc:sqlserver://localhost:1433;databaseName=HBS_PROJECT;encrypt=true";
        String user = "sa";
        String password = "my_password"; // your actual password

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            Connection conn = DriverManager.getConnection(url, user, password);
            if (conn != null) {
                System.out.println("✅ Connection successful!");
                conn.close();
            }
        } catch (ClassNotFoundException e) {
            System.out.println("❌ SQL Server JDBC Driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Connection failed:");
            e.printStackTrace();
        }
    }
}
