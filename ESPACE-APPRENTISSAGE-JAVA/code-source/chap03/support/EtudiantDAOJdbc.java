import java.sql.*;  // API JDBC
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAOJdbc implements EtudiantDAO {  // Classe publique

    private static final String SELECT =
        "SELECT id, matricule, nom, prenom, email, moyenne, filiere_id FROM etudiant";

    private Etudiant mapper(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setEmail(rs.getString("email"));
        e.setMoyenne(rs.getDouble("moyenne"));
        e.setFiliereId(rs.getInt("filiere_id"));
        return e;
    }

    @Override
    public List<Etudiant> trouverTous() {
        List<Etudiant> liste = new ArrayList<>();
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY nom");
        ResultSet rs = ps.executeQuery()) {  // Exécution de la lecture
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException ex) {  // Gestion de l'erreur
            throw new DaoException("Lecture des étudiants impossible", ex);
        }
        return liste;
    }

    @Override
    public Etudiant trouverParId(int id) {
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {  // Exécution de la lecture
                return rs.next() ? mapper(rs) : null;
            }
        } catch (SQLException ex) {  // Gestion de l'erreur
            throw new DaoException("Étudiant introuvable", ex);
        }
    }

    @Override
    public List<Etudiant> rechercherParNom(String motif) {
        List<Etudiant> liste = new ArrayList<>();
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(
            SELECT + " WHERE nom LIKE ? OR prenom LIKE ?")) {
            ps.setString(1, "%" + motif + "%");
            ps.setString(2, "%" + motif + "%");
            try (ResultSet rs = ps.executeQuery()) {  // Exécution de la lecture
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException ex) {  // Gestion de l'erreur
            throw new DaoException("Recherche impossible", ex);
        }
        return liste;
    }

    @Override
    public void ajouter(Etudiant e) {
        String sql = "INSERT INTO etudiant(matricule, nom, prenom, email, moyenne,"
        + " filiere_id) VALUES (?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(sql,
            Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setDouble(5, e.getMoyenne());
            ps.setInt(6, e.getFiliereId());
            ps.executeUpdate();  // Exécution de la mise à jour
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) e.setId(k.getInt(1));
            }
        } catch (SQLException ex) {  // Gestion de l'erreur
            throw new DaoException("Ajout impossible", ex);
        }
    }

    @Override
    public void modifier(Etudiant e) {
        String sql = "UPDATE etudiant SET matricule=?, nom=?, prenom=?, email=?,"
        + " moyenne=?, filiere_id=? WHERE id=?";
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setDouble(5, e.getMoyenne());
            ps.setInt(6, e.getFiliereId());
            ps.setInt(7, e.getId());
            ps.executeUpdate();  // Exécution de la mise à jour
        } catch (SQLException ex) {
            throw new DaoException("Modification impossible", ex);
        }
    }

    @Override
    public void supprimer(int id) {
        try (Connection c = Database.getConnection();  // Ouverture de la connexion
        PreparedStatement ps = c.prepareStatement(
            "DELETE FROM etudiant WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();  // Exécution de la mise à jour
        } catch (SQLException ex) {
            throw new DaoException("Suppression impossible", ex);
        }
    }
}
