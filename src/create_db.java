import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class create_db {
    private static final String url =
    "jdbc:mysql://localhost:3306/CarRentalDB"
  + "?useSSL=false"
  + "&serverTimezone=UTC"
  + "&allowPublicKeyRetrieval=true";


    private static final String USER = "root";
    private static final String PASS = "Balaji@123"; // change to your password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, USER, PASS);
    }
}
