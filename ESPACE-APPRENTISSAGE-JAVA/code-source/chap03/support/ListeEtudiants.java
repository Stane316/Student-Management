import java.sql.*;  // API JDBC

public class ListeEtudiants {
    public static void main(String[] args) {  // Point d'entrée du programme
        String sql = "SELECT id, matricule, nom, prenom, moyenne FROM etudiant "
        + "ORDER BY nom";
        try (Connection cnx = Database.getConnection();  // Ouverture de la connexion
        Statement st = cnx.createStatement();
        ResultSet rs = st.executeQuery(sql)) {  // Exécution de la lecture

            while (rs.next()) {                      // avance le curseur
                int id = rs.getInt("id");
                String matricule = rs.getString("matricule");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                double moyenne = rs.getDouble("moyenne");
                System.out.printf("%d | %s | %s %s | %.2f%n",
                    id, matricule, nom, prenom, moyenne);
            }
        } catch (SQLException e) {  // Gestion de l'erreur
            e.printStackTrace();
        }
    }
}
