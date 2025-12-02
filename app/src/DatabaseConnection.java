import java.sql.*;

public class DatabaseConnection {
    static String url = "jdbc:postgresql://localhost:5433/Health and Fitness Club";
    static String user = "postgres";
    static String password = "admin";
    
    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected successfully");
        } 
        catch (ClassNotFoundException e) {
            e.printStackTrace();
        } 
        catch (SQLException e) {
            System.out.println("Connection failed");
            e.printStackTrace();
        }
        return connection;
    }
    
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } 
            catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
