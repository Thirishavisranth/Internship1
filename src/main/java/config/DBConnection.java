package config;
import java.sql.Connection;
import java.sql.DriverManager;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
public class DBConnection {
    private static final Logger logger = LogManager.getLogger(DBConnection.class);
    static String url = "jdbc:sqlserver://192.168.3.125:1433;database=SQLTraining";
    static String user = "DzTrainee";
    static String password = "Sql!2025";
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            logger.info("SQL Server driver loaded successfully!");
        } catch (ClassNotFoundException e) {
            logger.error("SQL Server Driver not found!", e);
        }
    }
    public static Connection getConnection() throws Exception {
        Connection conn = DriverManager.getConnection(url, user, password);
        logger.info("Connected to SQL Server successfully!");
        
        return conn;
    }
    public static void main(String[] args) throws Exception
    {
        getConnection();
    }
}


