import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import io.github.cdimascio.dotenv.Dotenv;
public class DBConnection {
    // Load environment variables
    private static final Dotenv dotenv =
            Dotenv.configure().ignoreIfMissing().load();
    // Read database configuration
    private static final String URL =
            dotenv.get("DB_URL", System.getenv("DB_URL"));
    private static final String USER =
            dotenv.get("DB_USER", System.getenv("DB_USER"));
    private static final String PASSWORD =
            dotenv.get("DB_PASSWORD", System.getenv("DB_PASSWORD"));
    // Connect to MySQL database
    public static Connection getConnection() throws SQLException {
        if (URL == null || USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                "Database configuration is missing!"
            );
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}