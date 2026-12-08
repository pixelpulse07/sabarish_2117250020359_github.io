import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Set these as environment variables, or edit the defaults for LOCAL use only.
    // Never commit your real MySQL password to GitHub.
    private static final String URL  = System.getenv().getOrDefault("DNS_DB_URL",
            "jdbc:mysql://localhost:3306/dns_simulator");
    private static final String USER = System.getenv().getOrDefault("DNS_DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DNS_DB_PASS", "your_password_here");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
