import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

/** Petit programme de contrôle : le code du support compile ET fonctionne. */
public class VerifSupport {
    public static void main(String[] args) throws Exception {
        int ok = 0, ko = 0;
        EtudiantDAO dao = new EtudiantDAOJdbc();

        List<Etudiant> tous = dao.trouverTous();
        if (tous.size() == 3) { ok++; System.out.println("[OK] trouverTous() -> 3 étudiants"); }
        else { ko++; System.out.println("[KO] trouverTous() -> " + tous.size()); }

        Etudiant e = dao.trouverParId(tous.get(0).getId());
        if (e != null && e.getMatricule() != null) { ok++; System.out.println("[OK] trouverParId() -> " + e.getMatricule()); }
        else { ko++; System.out.println("[KO] trouverParId()"); }

        if (!dao.rechercherParNom("A").isEmpty()) { ok++; System.out.println("[OK] rechercherParNom()"); }
        else { ko++; System.out.println("[KO] rechercherParNom()"); }

        Etudiant n = new Etudiant();
        n.setMatricule("SUP-01"); n.setNom("SUPPORT"); n.setPrenom("Test");
        n.setEmail("t@t.t"); n.setMoyenne(11.5); n.setFiliereId(2);
        dao.ajouter(n);
        if (n.getId() > 0) { ok++; System.out.println("[OK] ajouter() -> id " + n.getId()); }
        else { ko++; System.out.println("[KO] ajouter()"); }

        n.setMoyenne(12.25);
        dao.modifier(n);
        if (dao.trouverParId(n.getId()).getMoyenne() == 12.25) { ok++; System.out.println("[OK] modifier()"); }
        else { ko++; System.out.println("[KO] modifier()"); }

        dao.supprimer(n.getId());
        if (dao.trouverParId(n.getId()) == null) { ok++; System.out.println("[OK] supprimer()"); }
        else { ko++; System.out.println("[KO] supprimer()"); }

        BigDecimal avant = total();
        new VirementService().virer("CPT-A", "CPT-B", new BigDecimal("500.00"));
        BigDecimal apres = total();
        if (avant.compareTo(apres) == 0) { ok++; System.out.println("[OK] VirementService.virer() -> total inchangé (" + apres + " F)"); }
        else { ko++; System.out.println("[KO] virement : " + avant + " -> " + apres); }

        try {
            new VirementService().virer("CPT-C", "CPT-A", new BigDecimal("999999.00"));
            ko++; System.out.println("[KO] le virement impossible n'a pas échoué");
        } catch (SQLException ex) {
            ok++; System.out.println("[OK] virement impossible refusé (SQLState " + ex.getSQLState() + ")");
        }

        new VirementService().virer("CPT-B", "CPT-A", new BigDecimal("500.00"));
        System.out.println("\nRESULTAT : " + ok + " OK / " + ko + " ECHEC");
        if (ko > 0) System.exit(1);
    }

    private static BigDecimal total() throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT SUM(solde) FROM compte");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }
}
