/* ---------------------------------------------------------------------------
 *  Application 4 — Transaction de virement  (TP 3.4 du support, PDF p. 86 et 92)
 *
 *  Démontre, chiffres à l'appui :
 *    1. un virement valide      -> commit, les deux soldes bougent, le total non ;
 *    2. un virement impossible  -> rollback, AUCUN solde ne bouge ;
 *    3. le piège de l'auto-commit : les deux UPDATE partent séparément et
 *       l'argent disparaît. C'est exactement ce qu'on évite avec une transaction.
 *    4. l'historique est écrit dans LA MÊME transaction.
 *
 *  Lancement : java -cp .:mysql-connector-j.jar applications.App03_04Virement
 *  La table operation est laissée dans son état initial en fin d'exécution.
 * ------------------------------------------------------------------------- */
package applications;

import java.math.BigDecimal;
import java.sql.*;

public class App03_04Virement {

    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_scolaire"
          + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";

    public static void main(String[] args) throws SQLException {
        System.out.println("=== Application 4 : transactions et virement ===");
        reinitialiser();

        System.out.println("\n--- 1. Virement de 10 000 F de CPT-A vers CPT-B (fonds suffisants) ---");
        afficherComptes();
        BigDecimal totalAvant = total();
        virer("CPT-A", "CPT-B", new BigDecimal("10000.00"));
        afficherComptes();
        System.out.println("  total avant : " + totalAvant + " F   total après : " + total() + " F");

        System.out.println("\n--- 2. Virement de 999 999 F de CPT-A vers CPT-B (fonds insuffisants) ---");
        try {
            virer("CPT-A", "CPT-B", new BigDecimal("999999.00"));
            System.out.println("  ANORMAL : le virement aurait dû échouer");
        } catch (SQLException e) {
            System.out.println("  REFUSÉ — SQLState " + e.getSQLState());
            System.out.println("  cause : " + e.getMessage());
        }
        afficherComptes();
        System.out.println("  total après le refus : " + total() + " F  (inchangé : c'est l'ATOMICITÉ)");

        System.out.println("\n--- 3. Le piège : les mêmes UPDATE SANS transaction (auto-commit) ---");
        reinitialiser();
        System.out.println("  Avant : " + soldes() + " total = " + total() + " F");
        executerSansTransaction("CPT-B", "CPT-X", new BigDecimal("5000.00"));
        System.out.println("  Après : " + soldes() + " total = " + total() + " F");
        System.out.println("  >>> 5 000 F ont DISPARU du total : le débit a été validé"
                + " immédiatement, le crédit a échoué.");
        System.out.println("  >>> Avec la transaction du point 1, le rollback aurait annulé le débit.");

        System.out.println("\n--- 4. L'historique est écrit dans la même transaction ---");
        reinitialiser();
        System.out.println("  opérations avant : " + nombreOperations());
        virer("CPT-A", "CPT-C", new BigDecimal("2000.00"));
        System.out.println("  opérations après un virement réussi : " + nombreOperations());
        try {
            virer("CPT-C", "CPT-A", new BigDecimal("500000.00"));
        } catch (SQLException e) {
            System.out.println("  virement refusé (" + e.getSQLState() + ")");
        }
        System.out.println("  opérations après un virement refusé : " + nombreOperations()
                + "  (aucune ligne d'historique ajoutée pour un échec)");

        reinitialiser();
        System.out.println("\nÉtat remis à zéro. Fin.");
    }

    /* ------------------------------------------------------------------ */

    /**
     * Le cœur du TP 3.4 : setAutoCommit(false) ... commit ... catch rollback ...
     * finally setAutoCommit(true).
     */
    static void virer(String source, String destination, BigDecimal montant) throws SQLException {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""))) {
            cnx.setAutoCommit(false);
            try (PreparedStatement debit = cnx.prepareStatement(
                        "UPDATE compte SET solde = solde - ? WHERE numero = ?");
                 PreparedStatement credit = cnx.prepareStatement(
                        "UPDATE compte SET solde = solde + ? WHERE numero = ?");
                 PreparedStatement trace = cnx.prepareStatement(
                        "INSERT INTO operation(source, destination, montant) VALUES (?,?,?)")) {

                debit.setBigDecimal(1, montant);
                debit.setString(2, source);
                if (debit.executeUpdate() != 1) throw new SQLException("Compte source introuvable");

                credit.setBigDecimal(1, montant);
                credit.setString(2, destination);
                if (credit.executeUpdate() != 1) throw new SQLException("Compte destinataire introuvable");

                trace.setString(1, source);
                trace.setString(2, destination);
                trace.setBigDecimal(3, montant);
                trace.executeUpdate();

                cnx.commit();
                System.out.println("  COMMIT : " + montant + " F de " + source + " vers " + destination);
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            } finally {
                cnx.setAutoCommit(true);
            }
        }
    }

    /**
     * La version FAUTIVE, volontairement : chaque executeUpdate est validé
     * immédiatement par l'auto-commit. Si le second échoue, le premier reste.
     */
    static void executerSansTransaction(String source, String destination, BigDecimal montant) {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             PreparedStatement debit = cnx.prepareStatement(
                     "UPDATE compte SET solde = solde - ? WHERE numero = ?");
             PreparedStatement credit = cnx.prepareStatement(
                     "UPDATE compte SET solde = solde + ? WHERE numero = ?")) {

            debit.setBigDecimal(1, montant);
            debit.setString(2, source);
            int lignesDebit = debit.executeUpdate();      // validé tout de suite !
            if (lignesDebit != 1) throw new SQLException("Compte source introuvable");
            System.out.println("  débit de " + montant + " F exécuté et VALIDÉ sur " + source);

            credit.setBigDecimal(1, montant);
            credit.setString(2, destination);
            int lignesCredit = credit.executeUpdate();
            if (lignesCredit != 1) {
                // Aucune exception : on constate simplement que 0 ligne a été touchée.
                System.out.println("  crédit impossible : le compte " + destination
                        + " n'existe pas (0 ligne mise à jour)");
                System.out.println("  mais le débit, lui, est déjà enregistré et définitif.");
            }
        } catch (SQLException e) {
            System.out.println("  erreur : " + e.getMessage());
        }
    }

    /* ---------------------------- affichage ---------------------------- */

    private static void afficherComptes() throws SQLException {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement(
                     "SELECT numero, titulaire, solde FROM compte ORDER BY numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("  %-6s %-8s %12s F%n", rs.getString("numero"),
                        rs.getString("titulaire"), rs.getBigDecimal("solde"));
            }
        }
    }

    private static String soldes() throws SQLException {
        StringBuilder sb = new StringBuilder();
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement(
                     "SELECT numero, solde FROM compte ORDER BY numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append(rs.getString("numero")).append('=')
                  .append(rs.getBigDecimal("solde")).append(" F  ");
            }
        }
        return sb.toString();
    }

    private static BigDecimal total() throws SQLException {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement("SELECT SUM(solde) FROM compte");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    private static int nombreOperations() throws SQLException {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM operation");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void reinitialiser() throws SQLException {
        try (Connection cnx = DriverManager.getConnection(URL, USER,
                System.getProperty("db.password", ""));
             Statement st = cnx.createStatement()) {
            st.executeUpdate("DELETE FROM operation");
            st.executeUpdate("UPDATE compte SET solde = 50000.00 WHERE numero = 'CPT-A'");
            st.executeUpdate("UPDATE compte SET solde = 20000.00 WHERE numero = 'CPT-B'");
            st.executeUpdate("UPDATE compte SET solde = 0.00 WHERE numero = 'CPT-C'");
        }
    }
}
