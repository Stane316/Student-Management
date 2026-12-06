/* ---------------------------------------------------------------------------
 *  Application 3 — CRUD complet en console  (TP 3.2 du support)
 *
 *  Menu : 1) lister  2) ajouter  3) modifier la moyenne  4) supprimer
 *         5) rechercher par nom  6) compter  0) quitter
 *
 *  TOUTES les requêtes utilisent PreparedStatement. La classe est autonome :
 *  elle n'a besoin ni du programme intégrateur, ni d'une bibliothèque.
 *
 *  Lancement :  java -cp .:mysql-connector-j.jar applications.App03_03CrudConsole
 *  Sans clavier (test automatique) :
 *               echo "1" | java ... pour lister puis quitter
 * ------------------------------------------------------------------------- */
package applications;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;

public class App03_03CrudConsole {

    private static String url;
    private static String user;
    private static String mdp;

    public static void main(String[] args) throws IOException {
        chargerConfiguration();
        System.out.println("=== Application 3 : CRUD en console (TP 3.2) ===");
        Scanner clavier = new Scanner(System.in);
        boolean continuer = true;
        while (continuer) {
            System.out.println();
            System.out.println("  1) Lister les étudiants     4) Supprimer un étudiant");
            System.out.println("  2) Ajouter un étudiant      5) Rechercher par nom");
            System.out.println("  3) Modifier la moyenne      6) Compter les étudiants");
            System.out.println("  0) Quitter");
            System.out.print("Votre choix : ");
            String choix = clavier.hasNextLine() ? clavier.nextLine().trim() : "0";
            try {
                switch (choix) {
                    case "1": lister(); break;
                    case "2": ajouter(clavier); break;
                    case "3": modifierMoyenne(clavier); break;
                    case "4": supprimer(clavier); break;
                    case "5": rechercher(clavier); break;
                    case "6": compter(); break;
                    case "0": continuer = false; break;
                    default: System.out.println("Choix inconnu.");
                }
            } catch (SQLException e) {
                // On affiche les quatre informations utiles, pas seulement le message.
                System.out.println("[ERREUR SQL] " + e.getMessage());
                System.out.println("             SQLState = " + e.getSQLState()
                        + " | code = " + e.getErrorCode());
            }
        }
        System.out.println("Au revoir.");
    }

    /* ------------------------- configuration ------------------------- */

    private static void chargerConfiguration() throws IOException {
        Properties p = new Properties();
        InputStream in = null;
        try {
            in = new FileInputStream("db.properties");
            p.load(in);
        } catch (IOException e) {
            System.out.println("[info] db.properties absent : valeurs par défaut utilisées");
        } finally {
            if (in != null) in.close();
        }
        url  = System.getProperty("db.url", p.getProperty("db.url",
                "jdbc:mysql://localhost:3306/gestion_scolaire"
                + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8"));
        user = System.getProperty("db.user", p.getProperty("db.user", "root"));
        mdp  = System.getProperty("db.password", p.getProperty("db.password", ""));
    }

    private static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, user, mdp);
    }

    /* --------------------------- opérations --------------------------- */

    private static void lister() throws SQLException {
        String sql = "SELECT id, matricule, nom, prenom, moyenne FROM etudiant ORDER BY nom";
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-4s %-10s %-14s %-12s %8s%n",
                    "id", "matricule", "nom", "prénom", "moyenne");
            int n = 0;
            while (rs.next()) {
                System.out.printf("%-4d %-10s %-14s %-12s %8s%n",
                        rs.getInt("id"), rs.getString("matricule"),
                        rs.getString("nom"), rs.getString("prenom"),
                        rs.getBigDecimal("moyenne"));
                n++;
            }
            System.out.println(n + " étudiant(s).");
        }
    }

    private static void ajouter(Scanner clavier) throws SQLException {
        System.out.print("Matricule : ");  String matricule = clavier.nextLine().trim();
        System.out.print("Nom       : ");  String nom = clavier.nextLine().trim();
        System.out.print("Prénom    : ");  String prenom = clavier.nextLine().trim();
        System.out.print("Moyenne   : ");  BigDecimal moyenne = lireDecimal(clavier.nextLine());
        System.out.print("Filière (1 à 3) : "); int filiere = Integer.parseInt(clavier.nextLine().trim());

        String sql = "INSERT INTO etudiant(matricule, nom, prenom, moyenne, filiere_id)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, matricule);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setBigDecimal(4, moyenne);
            ps.setInt(5, filiere);
            int lignes = ps.executeUpdate();
            System.out.println(lignes + " ligne insérée.");
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) System.out.println("Identifiant attribué : " + cles.getInt(1));
            }
        }
    }

    private static void modifierMoyenne(Scanner clavier) throws SQLException {
        System.out.print("Matricule : "); String matricule = clavier.nextLine().trim();
        System.out.print("Nouvelle moyenne : "); BigDecimal moyenne = lireDecimal(clavier.nextLine());
        String sql = "UPDATE etudiant SET moyenne = ? WHERE matricule = ?";
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setBigDecimal(1, moyenne);
            ps.setString(2, matricule);
            int lignes = ps.executeUpdate();
            // 0 ligne = le matricule n'existe pas : AUCUNE erreur n'est levée.
            System.out.println(lignes == 0
                    ? "Aucun étudiant avec ce matricule : rien n'a été modifié."
                    : lignes + " ligne mise à jour.");
        }
    }

    private static void supprimer(Scanner clavier) throws SQLException {
        System.out.print("Matricule à supprimer : ");
        String matricule = clavier.nextLine().trim();
        String sql = "DELETE FROM etudiant WHERE matricule = ?";
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, matricule);
            System.out.println(ps.executeUpdate() + " ligne supprimée.");
        }
    }

    private static void rechercher(Scanner clavier) throws SQLException {
        System.out.print("Motif : ");
        String motif = "%" + clavier.nextLine().trim() + "%";
        String sql = "SELECT matricule, nom, prenom, moyenne FROM etudiant"
                + " WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom";
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            try (ResultSet rs = ps.executeQuery()) {
                int n = 0;
                while (rs.next()) {
                    System.out.println("  " + rs.getString("matricule") + " — "
                            + rs.getString("nom") + " " + rs.getString("prenom")
                            + " (" + rs.getBigDecimal("moyenne") + ")");
                    n++;
                }
                System.out.println(n + " résultat(s).");
            }
        }
    }

    private static void compter() throws SQLException {
        try (Connection cnx = ouvrir();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM etudiant");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            System.out.println("La table contient " + rs.getInt(1) + " étudiant(s).");
        }
    }

    /** Accepte la virgule décimale française : « 14,5 » autant que « 14.5 ». */
    private static BigDecimal lireDecimal(String saisie) {
        return new BigDecimal(saisie.trim().replace(',', '.'));
    }
}
