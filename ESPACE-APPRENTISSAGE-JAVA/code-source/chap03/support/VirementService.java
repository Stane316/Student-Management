import java.math.BigDecimal;
import java.sql.*;  // API JDBC

public class VirementService {

    public void virer(String source, String destination, BigDecimal montant)
    throws SQLException {
        try (Connection cnx = Database.getConnection()) {  // Ouverture de la connexion
            cnx.setAutoCommit(false);
            try (PreparedStatement debit = cnx.prepareStatement(
                "UPDATE compte SET solde = solde - ? WHERE numero = ?");
            PreparedStatement credit = cnx.prepareStatement(
                "UPDATE compte SET solde = solde + ? WHERE numero = ?")) {

                debit.setBigDecimal(1, montant);
                debit.setString(2, source);
                if (debit.executeUpdate() != 1)
                throw new SQLException("Compte source introuvable");

                credit.setBigDecimal(1, montant);
                credit.setString(2, destination);
                if (credit.executeUpdate() != 1)
                throw new SQLException("Compte destinataire introuvable");

                cnx.commit();                     // tout est validé
            } catch (SQLException e) {  // Gestion de l'erreur
                cnx.rollback();                   // tout est annulé
                throw e;
            } finally {
                cnx.setAutoCommit(true);
            }
        }
    }
}
