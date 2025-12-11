import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class create_db {
    private static final String URL = "jdbc:mysql://localhost:3306/carrental?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "Balaji@123"; // change to your password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
