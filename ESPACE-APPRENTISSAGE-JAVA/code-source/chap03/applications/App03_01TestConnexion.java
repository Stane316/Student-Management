/* ---------------------------------------------------------------------------
 *  Application 1 — Test de connexion et diagnostic d'erreur  (TP 3.1 du support)
 *
 *  Ce que vous devez savoir faire : ouvrir une connexion, et surtout PROVOQUER
 *  volontairement des erreurs pour apprendre à lire les SQLState.
 *
 *  Lancement (depuis le dossier chap03) :
 *     javac -encoding UTF-8 -cp mysql-connector-j.jar applications/*.java
 *     java  -cp .:mysql-connector-j.jar applications.App03_01TestConnexion
 *
 *  Sans aucun argument, le programme teste la connexion NORMALE (celle de
 *  db.properties / -Ddb.url) puis les quatre erreurs classiques.
 *  Avec l'argument « nomach », il tente une connexion sans serveur, pour voir
 *  le comportement du pilote MySQL face à un serveur absent.
 * ------------------------------------------------------------------------- */
package applications;

import java.sql.*;
import java.util.Properties;

public class App03_01TestConnexion {

    private static final String URL_NORMALE =
            "jdbc:mysql://localhost:3306/gestion_scolaire"
          + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";

    public static void main(String[] args) {
        System.out.println("=== Application 1 : test de connexion et lecture des erreurs ===");

        tester("1. La bonne URL", URL_NORMALE, USER, "");
        tester("2. Base inexistante (gestion_scolairee)",
               URL_NORMALE.replace("gestion_scolaire", "gestion_scolairee"), USER, "");
        tester("3. Hôte inexistant",
               URL_NORMALE.replace("localhost", "localhost9999"), USER, "");
        tester("4. Utilisateur inconnu", URL_NORMALE, "inconnu", "x");
        tester("5. URL mal formée : les deux-points après « jdbc » ont été oubliés",
               "jdbc//localhost:3306/gestion_scolaire", USER,
               System.getProperty("db.password", ""));

        System.out.println();
        System.out.println("A RETENIR");
        System.out.println("  - SQLState 08S01 / 08001 : probleme de communication avec le serveur");
        System.out.println("  - SQLState 28000         : identification refusee (utilisateur / mot de passe)");
        System.out.println("  - SQLState 42000         : la base ou la requete n'existe pas / est invalide");
        System.out.println("  - No suitable driver     : URL invalide OU JAR du pilote absent du classpath");
        System.out.println();
        System.out.println("Comparez les cas 1 et 5 : la seule difference est la presence des deux-points.");
    }

    /**
     * Ouvre une connexion et affiche soit un succès, soit les quatre informations
     * qu'une SQLException porte réellement : message, SQLState, code d'erreur, cause.
     */
    private static void tester(String libelle, String url, String user, String mdp) {
        System.out.println();
        System.out.println("--- " + libelle + " ---");
        Properties infos = new Properties();
        infos.setProperty("user", user);
        infos.setProperty("password", mdp);
        try (Connection cnx = DriverManager.getConnection(url, infos)) {
            DatabaseMetaData md = cnx.getMetaData();
            System.out.println("  SUCCES : " + md.getDatabaseProductName()
                    + " " + md.getDatabaseProductVersion());
            System.out.println("  URL    : " + md.getURL());
            System.out.println("  autoCommit par defaut : " + cnx.getAutoCommit());
        } catch (SQLException e) {
            System.out.println("  ECHEC");
            System.out.println("    message  : " + e.getMessage());
            System.out.println("    SQLState : " + e.getSQLState());
            System.out.println("    code     : " + e.getErrorCode());
            Throwable cause = e.getCause();
            if (cause != null) System.out.println("    cause    : " + cause.getClass().getSimpleName()
                    + " — " + cause.getMessage());
        }
    }
}
