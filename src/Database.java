import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    // update these to match your setup
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Balaji@123"; // <-- use your actual password
    private static final String DB_NAME = "CarRentalDB";   // <-- use the DB name you created (carrental or CarRentalDB)
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/" + DB_NAME + "?serverTimezone=UTC&useSSL=false";

    public static Connection getConnection() throws SQLException {
        // debug: show runtime classpath used by the JVM
        System.out.println("Database.getConnection() -> Runtime classpath: " + System.getProperty("java.class.path"));

        // try to load driver explicitly (helps when debugging classpath issues)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Database.getConnection() -> Driver class loaded.");
        } catch (ClassNotFoundException e) {
            System.out.println("Database.getConnection() -> Driver class NOT found: " + e.getMessage());
            // continue: DriverManager.getConnection will fail if driver not present
        }

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
