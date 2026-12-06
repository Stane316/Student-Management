/* ---------------------------------------------------------------------------
 *  Application 2 — L'injection SQL, reproduite puis neutralisée  (PDF p. 84-85)
 *
 *  Le support affirme : « un utilisateur qui saisit ' OR '1'='1 obtient une
 *  requête toujours vraie et contourne l'authentification ». Cette application
 *  le rejoue sur DEUX tables :
 *      - une table de démonstration créée LOCALEMENT (aucune installation),
 *      - la table filiere de votre base, en lecture seule.
 *
 *  Lancement :
 *     java -cp .:mysql-connector-j.jar applications.App03_02Injection
 * ------------------------------------------------------------------------- */
package applications;

import java.sql.*;

public class App03_02Injection {

    private static final String LOGIN_ATTAQUANT = "admin";
    private static final String MDP_ATTAQUANT   = "' OR '1'='1";

    public static void main(String[] args) throws SQLException {
        System.out.println("=== Application 2 : injection SQL ===");
        System.out.println("L'attaquant saisit : login = " + LOGIN_ATTAQUANT
                + " | mot de passe = " + MDP_ATTAQUANT);

        creerTableDemo();

        System.out.println("\n--- 1. Statement : la saisie devient du CODE SQL ---");
        String sqlVulnerable = "SELECT COUNT(*) FROM demo_utilisateur"
                + " WHERE login = '" + LOGIN_ATTAQUANT + "' AND mdp = '" + MDP_ATTAQUANT + "'";
        System.out.println("Requête réellement envoyée au serveur :");
        System.out.println("   " + sqlVulnerable);
        try (Connection cnx = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                "root", System.getProperty("db.password", ""));
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sqlVulnerable)) {
            rs.next();
            int n = rs.getInt(1);
            System.out.println(n > 0
                    ? "   >>> " + n + " ligne(s) renvoyée(s) : la faille est RÉELLE"
                    : "   >>> aucune ligne : surprenant, vérifiez les données de la table");
        }

        System.out.println("\n--- 2. PreparedStatement : la saisie reste une DONNÉE ---");
        String sqlSur = "SELECT COUNT(*) FROM demo_utilisateur WHERE login = ? AND mdp = ?";
        System.out.println("   " + sqlSur + "   (les valeurs ne font pas partie du SQL)");
        try (Connection cnx = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                "root", System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement(sqlSur)) {
            ps.setString(1, LOGIN_ATTAQUANT);
            ps.setString(2, MDP_ATTAQUANT);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println(rs.getInt(1) == 0
                        ? "   >>> 0 ligne : la comparaison est LITTÉRALE, la faille est fermée"
                        : "   >>> faille inattendue !");
            }
        }

        System.out.println("\n--- 3. Le bon mot de passe passe-t-il encore ? ---");
        try (Connection cnx = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                "root", System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement(sqlSur)) {
            ps.setString(1, "admin");
            ps.setString(2, "Admin@123");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println(rs.getInt(1) == 1
                        ? "   >>> oui : 1 ligne, la sécurité n'a rien cassé"
                        : "   >>> non : vérifiez la table de démonstration");
            }
        }

        System.out.println("\n--- 4. Trois variantes d'attaque à essayer vous-même ---");
        System.out.println("   \"' OR '1'='1' --\"");
        System.out.println("   \"x' UNION SELECT id, login, mdp FROM demo_utilisateur --\"");
        System.out.println("   \"' OR 1=1 #\"     (le # est le commentaire MySQL/MariaDB)");

        System.out.println("\n--- 5. Et en lecture, sur une vraie table ? ---");
        try (Connection cnx = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                "root", System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement(
                     "SELECT libelle FROM filiere WHERE libelle = ?")) {
            ps.setString(1, "' OR '1'='1");
            try (ResultSet rs = ps.executeQuery()) {
                int n = 0;
                while (rs.next()) n++;
                System.out.println("   filiere.libelle comparé à la chaîne littérale"
                        + " \"' OR '1'='1\" -> " + n + " ligne(s)");
                System.out.println("   (0 attendu : le paramètre est cherché littéralement)");
            }
        }
    }

    /** Table de démonstration : créée puis remplie si elle n'existe pas. */
    private static void creerTableDemo() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
        try (Connection cnx = DriverManager.getConnection(url, "root",
                System.getProperty("db.password", ""));
             Statement st = cnx.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS demo_utilisateur ("
                    + " id INT AUTO_INCREMENT PRIMARY KEY,"
                    + " login VARCHAR(50) NOT NULL UNIQUE,"
                    + " mdp VARCHAR(50) NOT NULL)");
            st.executeUpdate("INSERT IGNORE INTO demo_utilisateur(login, mdp) VALUES"
                    + " ('admin', 'Admin@123'), ('prof', 'Cours2026')");
            System.out.println("[préparation] table demo_utilisateur prête (2 comptes)");
        }
    }
}
