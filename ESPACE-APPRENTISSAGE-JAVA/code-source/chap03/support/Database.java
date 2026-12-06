import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private static final String URL =
        "jdbc:mysql://localhost:3306/gestion_scolaire"
    + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";

    private Database() {}

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        p.setProperty("user", System.getProperty("db.user", "root"));
        p.setProperty("password", System.getProperty("db.password", ""));
        return DriverManager.getConnection(URL, p);  // Ouverture de la connexion
    }
}
