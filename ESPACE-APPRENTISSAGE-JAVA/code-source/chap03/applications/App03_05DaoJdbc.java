/* ---------------------------------------------------------------------------
 *  Application 5 — Le patron DAO, de zéro, en une classe autonome  (PDF p. 87-89)
 *
 *  On montre la chaîne complète :
 *      interface EtudiantDao  ->  implémentation JdbcEtudiantDao  ->  mapper()
 *  puis un « client » qui utilise le DAO sans jamais voir une ligne de SQL :
 *  la méthode main ci-dessous ne contient AUCUN mot-clé SQL.
 *
 *  Lancement : java -cp .:mysql-connector-j.jar applications.App03_05DaoJdbc
 * ------------------------------------------------------------------------- */
package applications;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class App03_05DaoJdbc {

    /* ================= 1. Le modèle métier ================= */
    static class Etudiant {
        private int id;
        private String matricule;
        private String nom;
        private String prenom;
        private BigDecimal moyenne;
        private int filiereId;

        Etudiant(String matricule, String nom, String prenom, BigDecimal moyenne, int filiereId) {
            this.matricule = matricule;
            this.nom = nom;
            this.prenom = prenom;
            this.moyenne = moyenne;
            this.filiereId = filiereId;
        }

        Etudiant() { }

        int getId() { return id; }
        void setId(int v) { id = v; }
        String getMatricule() { return matricule; }
        void setMatricule(String v) { matricule = v; }
        String getNom() { return nom; }
        void setNom(String v) { nom = v; }
        String getPrenom() { return prenom; }
        void setPrenom(String v) { prenom = v; }
        BigDecimal getMoyenne() { return moyenne; }
        void setMoyenne(BigDecimal v) { moyenne = v; }
        int getFiliereId() { return filiereId; }
        void setFiliereId(int v) { filiereId = v; }

        String getMention() {
            double m = moyenne.doubleValue();
            if (m < 10) return "Ajourné";
            if (m < 12) return "Passable";
            if (m < 14) return "Assez bien";
            if (m < 16) return "Bien";
            return "Très bien";
        }
    }

    /* ================= 2. Le contrat (l'interface) ================= */
    interface EtudiantDao {
        List<Etudiant> trouverTous();
        Etudiant trouverParId(int id);
        List<Etudiant> rechercherParNom(String motif);
        int ajouter(Etudiant e);
        boolean modifier(Etudiant e);
        boolean supprimer(int id);
    }

    /* ================= 3. L'implémentation JDBC ================= */
    static class JdbcEtudiantDao implements EtudiantDao {

        private static final String SELECT =
                "SELECT id, matricule, nom, prenom, moyenne, filiere_id FROM etudiant";

        private Connection ouvrir() throws SQLException {
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/gestion_scolaire"
                    + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                    "root", System.getProperty("db.password", ""));
        }

        /** Traduction ligne SQL -> objet Java. Un seul endroit, donc zéro duplication. */
        private Etudiant mapper(ResultSet rs) throws SQLException {
            Etudiant e = new Etudiant();
            e.setId(rs.getInt("id"));
            e.setMatricule(rs.getString("matricule"));
            e.setNom(rs.getString("nom"));
            e.setPrenom(rs.getString("prenom"));
            e.setMoyenne(rs.getBigDecimal("moyenne"));
            e.setFiliereId(rs.getInt("filiere_id"));
            return e;
        }

        @Override
        public List<Etudiant> trouverTous() {
            List<Etudiant> liste = new ArrayList<>();
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(SELECT + " ORDER BY nom");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            } catch (SQLException e) {
                throw new DaoException("Lecture impossible", e);
            }
            return liste;
        }

        @Override
        public Etudiant trouverParId(int id) {
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(SELECT + " WHERE id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapper(rs) : null;
                }
            } catch (SQLException e) {
                throw new DaoException("Étudiant " + id + " illisible", e);
            }
        }

        @Override
        public List<Etudiant> rechercherParNom(String motif) {
            List<Etudiant> liste = new ArrayList<>();
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(
                         SELECT + " WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom")) {
                ps.setString(1, "%" + motif + "%");
                ps.setString(2, "%" + motif + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(mapper(rs));
                }
            } catch (SQLException e) {
                throw new DaoException("Recherche impossible", e);
            }
            return liste;
        }

        @Override
        public int ajouter(Etudiant e) {
            String sql = "INSERT INTO etudiant(matricule, nom, prenom, moyenne, filiere_id)"
                    + " VALUES (?,?,?,?,?)";
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, e.getMatricule());
                ps.setString(2, e.getNom());
                ps.setString(3, e.getPrenom());
                ps.setBigDecimal(4, e.getMoyenne());
                ps.setInt(5, e.getFiliereId());
                ps.executeUpdate();
                try (ResultSet cles = ps.getGeneratedKeys()) {
                    if (cles.next()) e.setId(cles.getInt(1));
                }
                return e.getId();
            } catch (SQLException ex) {
                throw new DaoException("Ajout impossible (" + e.getMatricule() + ")", ex);
            }
        }

        @Override
        public boolean modifier(Etudiant e) {
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(
                         "UPDATE etudiant SET moyenne = ? WHERE id = ?")) {
                ps.setBigDecimal(1, e.getMoyenne());
                ps.setInt(2, e.getId());
                return ps.executeUpdate() == 1;
            } catch (SQLException ex) {
                throw new DaoException("Modification impossible", ex);
            }
        }

        @Override
        public boolean supprimer(int id) {
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement("DELETE FROM etudiant WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() == 1;
            } catch (SQLException ex) {
                throw new DaoException("Suppression impossible", ex);
            }
        }
    }

    /** Exception métier : RuntimeException, pour ne pas polluer les signatures. */
    static class DaoException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        DaoException(String message, Throwable cause) { super(message, cause); }
    }

    /* ================= 4. Le client : AUCUN SQL ================= */
    public static void main(String[] args) {
        System.out.println("=== Application 5 : patron DAO ===");
        EtudiantDao dao = new JdbcEtudiantDao();

        System.out.println("\n--- a) Lecture initiale ---");
        for (Etudiant e : dao.trouverTous()) afficher(e);

        System.out.println("\n--- b) Ajout ---");
        int id = dao.ajouter(new Etudiant("DAO-001", "KPOGNON", "Sylvie",
                new BigDecimal("17.50"), 3));
        System.out.println("  ajouté avec l'id " + id);
        afficher(dao.trouverParId(id));

        System.out.println("\n--- c) Modification (moyenne 17.50 -> 18.25) ---");
        Etudiant insere = dao.trouverParId(id);
        insere.setMoyenne(new BigDecimal("18.25"));
        System.out.println("  modifié : " + dao.modifier(insere));
        afficher(dao.trouverParId(id));

        System.out.println("\n--- d) Recherche du motif « KP » (nom ou prénom) ---");
        for (Etudiant e : dao.rechercherParNom("KP")) afficher(e);

        System.out.println("\n--- e) Un id inconnu renvoie null, pas une exception ---");
        System.out.println("  trouverParId(999999) = " + dao.trouverParId(999999));

        System.out.println("\n--- f) Suppression ---");
        System.out.println("  supprimé : " + dao.supprimer(id));
        System.out.println("  trouverParId(" + id + ") = " + dao.trouverParId(id));

        System.out.println("\nLe main ci-dessus ne contient AUCUN mot-clé SQL :"
                + " c'est tout l'intérêt du patron DAO.");
    }

    private static void afficher(Etudiant e) {
        if (e == null) { System.out.println("  (null)"); return; }
        System.out.printf("  %-4d %-10s %-12s %-10s %6s  %s%n",
                e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(),
                e.getMoyenne(), e.getMention());
    }
}
