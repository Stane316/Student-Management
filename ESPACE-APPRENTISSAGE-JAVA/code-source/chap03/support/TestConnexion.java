import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnexion {  // Classe publique
    private static final String URL =
        "jdbc:mysql://localhost:3306/gestion_scolaire"
    + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void main(String[] args) {  // Point d'entrée du programme
        try (Connection cnx = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connexion réussie : " + cnx.getMetaData().getURL());
        } catch (SQLException e) {  // Gestion de l'erreur
            System.err.println("Échec : " + e.getMessage()
            + " (code " + e.getErrorCode() + ")");
        }
    }
}
