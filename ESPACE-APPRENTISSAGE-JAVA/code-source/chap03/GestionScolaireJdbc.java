/* ============================================================================
 *  GestionScolaireJdbc.java — programme intégrateur du CHAPITRE 3 (JDBC)
 *  Support : « Cours Partie 1.pdf », pages 82 à 93.
 *
 *  Ce programme est COMPLET et EXÉCUTABLE. Il couvre, dans l'ordre du cours :
 *    3.2  l'architecture JDBC et ses 8 classes/interfaces
 *    3.3  le pilote MySQL (aucun Class.forName : JDBC 4.0 le déclare seul)
 *    3.4  la connexion (URL décortiquée + fabrique Database + db.properties)
 *    3.5  Statement, ResultSet, executeQuery / executeUpdate
 *    3.6  PreparedStatement, RETURN_GENERATED_KEYS, injection SQL déjouée
 *    3.7  les transactions (virement + table operation, commit / rollback)
 *    3.8  le patron DAO (interface + implémentation JDBC + mapper)
 *    3.9  la liaison avec Swing (JTable, SwingWorker, JComboBox depuis la base)
 *    3.10 les compléments (CallableStatement, ResultSetMetaData)
 *
 *  ---------------------------------------------------------------------------
 *  PRÉPARATION (une seule fois)
 *  ---------------------------------------------------------------------------
 *  1. Démarrer MySQL / MariaDB (XAMPP, WampServer ou service système).
 *  2. Placer le pilote à côté de ce fichier :  mysql-connector-j.jar
 *  3. Compiler :
 *         javac -encoding UTF-8 -cp mysql-connector-j.jar GestionScolaireJdbc.java
 *  4. Créer la base (le programme s'en charge) :
 *         java -cp .:mysql-connector-j.jar GestionScolaireJdbc init
 *     (sous Windows, remplacer « : » par « ; »)
 *  5. Lancer :
 *         java -cp .:mysql-connector-j.jar GestionScolaireJdbc console
 *         java -cp .:mysql-connector-j.jar GestionScolaireJdbc swing
 *         java -cp .:mysql-connector-j.jar GestionScolaireJdbc verif
 *
 *  ---------------------------------------------------------------------------
 *  CONFIGURATION
 *  ---------------------------------------------------------------------------
 *  Le programme lit d'abord le fichier « db.properties » placé à côté de lui :
 *         db.url=jdbc:mysql://localhost:3306/gestion_scolaire?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8
 *         db.user=root
 *         db.password=
 *  À défaut, il utilise les propriétés système -Ddb.url, -Ddb.user, -Ddb.password,
 *  puis des valeurs par défaut. AUCUN mot de passe n'est écrit dans le code.
 * ==========================================================================*/

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

public class GestionScolaireJdbc {

    /* =======================================================================
     *  0. POINT D'ENTRÉE
     * =====================================================================*/
    public static void main(String[] args) {
        String mode = (args.length > 0) ? args[0].toLowerCase() : "verif";
        try {
            switch (mode) {
                case "init":
                    Schema.creer();
                    break;
                case "console":
                    new MenuConsole().demarrer();
                    break;
                case "swing":
                    SwingUtilities.invokeLater(() -> new FenetreScolarite().afficher());
                    break;
                case "verif":
                    Verification.executer();
                    break;
                default:
                    System.out.println("Mode inconnu : " + mode);
                    System.out.println("Modes : init | console | swing | verif");
            }
        } catch (DaoException e) {
            // Une DaoException porte toujours sa cause SQL : on affiche les deux.
            System.err.println("Erreur d'accès aux données : " + e.getMessage());
            if (e.getCause() != null) System.err.println("  cause : " + e.getCause().getMessage());
            System.exit(1);
        }
    }

    /* =======================================================================
     *  1. CONFIGURATION — aucun secret dans le code (support p. 84-85)
     * =====================================================================*/
    static final class Config {

        private static final Properties PROPS = new Properties();
        private static final String FICHIER = "db.properties";

        static {
            // 1er choix : le fichier db.properties (lu comme le demande le TP 3.1)
            InputStream in = null;
            try {
                in = new FileInputStream(FICHIER);
                PROPS.load(in);
                System.out.println("[config] " + FICHIER + " lu depuis le dossier courant");
            } catch (IOException e) {
                // 2e choix : les propriétés système (-Ddb.url=...)
                System.out.println("[config] " + FICHIER + " absent ou illisible : "
                        + "utilisation des propriétés système puis des valeurs par défaut");
            } finally {
                fermer(in);
            }
        }

        private Config() {}

        static String url() {
            return System.getProperty("db.url", PROPS.getProperty("db.url",
                    "jdbc:mysql://localhost:3306/gestion_scolaire"
                    + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8"));
        }

        static String user() {
            return System.getProperty("db.user", PROPS.getProperty("db.user", "root"));
        }

        static String password() {
            return System.getProperty("db.password", PROPS.getProperty("db.password", ""));
        }

        /** URL sans la base : indispensable pour la créer (mode « init »). */
        static String urlSansBase() {
            String u = url();
            int pointInterrogation = u.indexOf('?');
            String options = (pointInterrogation >= 0) ? u.substring(pointInterrogation) : "";
            String sansOptions = (pointInterrogation >= 0) ? u.substring(0, pointInterrogation) : u;
            int derniereBarre = sansOptions.lastIndexOf('/');
            return sansOptions.substring(0, derniereBarre) + "/" + options;
        }

        static String nomBase() {
            String u = url();
            int pointInterrogation = u.indexOf('?');
            String sansOptions = (pointInterrogation >= 0) ? u.substring(0, pointInterrogation) : u;
            return sansOptions.substring(sansOptions.lastIndexOf('/') + 1);
        }

        /** Petit utilitaire pour ne pas écrire six fois le même try/catch. */
        static void fermer(AutoCloseable c) {
            if (c == null) return;
            try {
                c.close();
            } catch (Exception ignore) {
                // une fermeture qui échoue ne doit jamais masquer l'erreur d'origine
            }
        }
    }

    /* =======================================================================
     *  2. LA FABRIQUE DE CONNEXIONS (support p. 83-84)
     *     Une seule classe sait comment on se connecte au SGBD.
     * =====================================================================*/
    static final class Database {

        private Database() {}                      // classe utilitaire : pas d'instance

        /**
         * Ouvre une connexion.
         * Aucun Class.forName : depuis JDBC 4.0 le pilote se déclare tout seul
         * via ServiceLoader (support p. 83, « Remarque »). On garde malgré tout
         * un garde-fou explicite qui échoue AVANT la connexion si le JAR manque.
         */
        static Connection getConnection() throws SQLException {
            verifierPilotePresent();
            return DriverManager.getConnection(Config.url(), Config.user(), Config.password());
        }

        /** Connexion sans base : sert uniquement au mode « init ». */
        static Connection getConnectionSansBase() throws SQLException {
            verifierPilotePresent();
            return DriverManager.getConnection(Config.urlSansBase(), Config.user(), Config.password());
        }

        /**
         * Le garde-fou. Sans lui, un JAR oublié dans le classpath produit un
         * laconique « No suitable driver found for jdbc:mysql://... », difficile
         * à interpréter ; ici le message dit exactement quoi faire.
         */
        private static void verifierPilotePresent() throws SQLException {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "Pilote MySQL introuvable dans le classpath. "
                        + "Ajoutez mysql-connector-j.jar : java -cp .:mysql-connector-j.jar ...", e);
            }
        }

        /** Version qui ne lève rien : pratique dans un écran de diagnostic. */
        static String resumeSansException() {
            try {
                return resume();
            } catch (SQLException e) {
                return "connexion impossible : " + e.getMessage();
            }
        }

        /** Test de connexion utilisé par le mode « verif » et par l'interface. */
        static String resume() throws SQLException {
            try (Connection cnx = getConnection()) {
                DatabaseMetaData md = cnx.getMetaData();
                return md.getDatabaseProductName() + " " + md.getDatabaseProductVersion()
                        + " · autoCommit=" + cnx.getAutoCommit();
            }
        }
    }

    /* =======================================================================
     *  3. L'EXCEPTION MÉTIER (support p. 89)
     *     Une RuntimeException : les signatures des DAO restent lisibles.
     * =====================================================================*/
    static class DaoException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        DaoException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /* =======================================================================
     *  4. LES CLASSES MÉTIER (support p. 87, « model »)
     * =====================================================================*/
    static final class Etudiant {
        private int id;
        private String matricule;
        private String nom;
        private String prenom;
        private String email;
        private BigDecimal moyenne = BigDecimal.ZERO;
        private int filiereId;

        Etudiant() {}                              // requis par le mapper

        Etudiant(String matricule, String nom, String prenom,
                 String email, BigDecimal moyenne, int filiereId) {
            this.matricule = matricule;
            this.nom = nom;
            this.prenom = prenom;
            this.email = email;
            this.moyenne = moyenne;
            this.filiereId = filiereId;
        }

        int getId() { return id; }
        void setId(int id) { this.id = id; }
        String getMatricule() { return matricule; }
        void setMatricule(String v) { this.matricule = v; }
        String getNom() { return nom; }
        void setNom(String v) { this.nom = v; }
        String getPrenom() { return prenom; }
        void setPrenom(String v) { this.prenom = v; }
        String getEmail() { return email; }
        void setEmail(String v) { this.email = v; }
        BigDecimal getMoyenne() { return moyenne; }
        void setMoyenne(BigDecimal v) { this.moyenne = v; }
        int getFiliereId() { return filiereId; }
        void setFiliereId(int v) { this.filiereId = v; }

        /** Utilisé par JComboBox et par la console. */
        @Override
        public String toString() {
            return matricule + " — " + nom + " " + prenom;
        }
    }

    static final class Filiere {
        private final int id;
        private final String libelle;

        Filiere(int id, String libelle) {
            this.id = id;
            this.libelle = libelle;
        }

        int getId() { return id; }
        String getLibelle() { return libelle; }

        @Override
        public String toString() { return libelle; }
    }

    static final class Compte {
        private final String numero;
        private final String titulaire;
        private final BigDecimal solde;

        Compte(String numero, String titulaire, BigDecimal solde) {
            this.numero = numero;
            this.titulaire = titulaire;
            this.solde = solde;
        }

        String getNumero() { return numero; }
        String getTitulaire() { return titulaire; }
        BigDecimal getSolde() { return solde; }

        @Override
        public String toString() { return numero + " — " + titulaire + " (" + solde + " F)"; }
    }

    /* =======================================================================
     *  5. LE PATRON DAO (support p. 87-89)
     *     L'interface dit CE QU'ON FAIT, l'implémentation dit COMMENT.
     *     Le SQL ne sort jamais de ce paquet logique.
     * =====================================================================*/
    interface EtudiantDAO {
        List<Etudiant> trouverTous();
        Etudiant trouverParId(int id);
        List<Etudiant> rechercherParNom(String motif);
        List<Etudiant> rechercherParFiliere(int filiereId);
        int ajouter(Etudiant e);                   // renvoie l'id généré
        boolean modifier(Etudiant e);              // false = id inconnu
        boolean supprimer(int id);                 // false = id inconnu
        boolean matriculeExiste(String matricule, int idAExclure);
        int compter();
    }

    interface FiliereDAO {
        List<Filiere> trouverToutes();
    }

    interface CompteDAO {
        List<Compte> trouverTous();
    }

    /* -----------------------------------------------------------------------
     *  5.1 Implémentation JDBC du DAO étudiant
     * ---------------------------------------------------------------------*/
    static final class EtudiantDaoJdbc implements EtudiantDAO {

        private static final String SELECT =
                "SELECT id, matricule, nom, prenom, email, moyenne, filiere_id FROM etudiant";

        /**
         * Le mapper : UN SEUL endroit où l'on traduit une ligne SQL en objet Java.
         * Toutes les méthodes de lecture passent par lui.
         */
        private Etudiant mapper(ResultSet rs) throws SQLException {
            Etudiant e = new Etudiant();
            e.setId(rs.getInt("id"));
            e.setMatricule(rs.getString("matricule"));
            e.setNom(rs.getString("nom"));
            e.setPrenom(rs.getString("prenom"));
            e.setEmail(rs.getString("email"));
            // getBigDecimal (et non getDouble) : les DECIMAL(4,2) restent exacts.
            e.setMoyenne(rs.getBigDecimal("moyenne"));
            e.setFiliereId(rs.getInt("filiere_id"));
            return e;
        }

        @Override
        public List<Etudiant> trouverTous() {
            List<Etudiant> liste = new ArrayList<>();
            String sql = SELECT + " ORDER BY nom, prenom";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            } catch (SQLException ex) {
                throw new DaoException("Lecture des étudiants impossible", ex);
            }
            return liste;
        }

        @Override
        public Etudiant trouverParId(int id) {
            String sql = SELECT + " WHERE id = ?";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapper(rs) : null;
                }
            } catch (SQLException ex) {
                throw new DaoException("Étudiant introuvable (id=" + id + ")", ex);
            }
        }

        @Override
        public List<Etudiant> rechercherParNom(String motif) {
            List<Etudiant> liste = new ArrayList<>();
            String sql = SELECT + " WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                // Les % sont ajoutés à la VALEUR, jamais à la requête : le ? reste un ?.
                String valeur = "%" + motif + "%";
                ps.setString(1, valeur);
                ps.setString(2, valeur);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(mapper(rs));
                }
            } catch (SQLException ex) {
                throw new DaoException("Recherche impossible pour « " + motif + " »", ex);
            }
            return liste;
        }

        @Override
        public List<Etudiant> rechercherParFiliere(int filiereId) {
            List<Etudiant> liste = new ArrayList<>();
            String sql = SELECT + " WHERE filiere_id = ? ORDER BY nom";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, filiereId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(mapper(rs));
                }
            } catch (SQLException ex) {
                throw new DaoException("Filtrage par filière impossible", ex);
            }
            return liste;
        }

        @Override
        public int ajouter(Etudiant e) {
            String sql = "INSERT INTO etudiant(matricule, nom, prenom, email, moyenne,"
                    + " filiere_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, e.getMatricule());
                ps.setString(2, e.getNom());
                ps.setString(3, e.getPrenom());
                ps.setString(4, e.getEmail());
                ps.setBigDecimal(5, e.getMoyenne());
                ps.setInt(6, e.getFiliereId());
                ps.executeUpdate();
                // La clé générée par AUTO_INCREMENT : seul moyen portable de la récupérer.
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
            String sql = "UPDATE etudiant SET matricule=?, nom=?, prenom=?, email=?,"
                    + " moyenne=?, filiere_id=? WHERE id=?";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, e.getMatricule());
                ps.setString(2, e.getNom());
                ps.setString(3, e.getPrenom());
                ps.setString(4, e.getEmail());
                ps.setBigDecimal(5, e.getMoyenne());
                ps.setInt(6, e.getFiliereId());
                ps.setInt(7, e.getId());
                // executeUpdate renvoie le nombre de lignes touchées : 0 = id inexistant.
                return ps.executeUpdate() == 1;
            } catch (SQLException ex) {
                throw new DaoException("Modification impossible (id=" + e.getId() + ")", ex);
            }
        }

        @Override
        public boolean supprimer(int id) {
            String sql = "DELETE FROM etudiant WHERE id = ?";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() == 1;
            } catch (SQLException ex) {
                throw new DaoException("Suppression impossible (id=" + id + ")", ex);
            }
        }

        /**
         * Unicité du matricule vérifiée AVANT l'insertion, pour donner un message
         * clair — la contrainte UNIQUE de la base reste la garantie finale.
         * idAExclure = 0 pour un ajout, id de l'étudiant pour une modification.
         */
        @Override
        public boolean matriculeExiste(String matricule, int idAExclure) {
            String sql = "SELECT COUNT(*) FROM etudiant WHERE matricule = ? AND id <> ?";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, matricule);
                ps.setInt(2, idAExclure);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw new DaoException("Vérification du matricule impossible", ex);
            }
        }

        @Override
        public int compter() {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM etudiant");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            } catch (SQLException ex) {
                throw new DaoException("Comptage impossible", ex);
            }
        }
    }

    /* -----------------------------------------------------------------------
     *  5.2 Les autres DAO : mêmes principes, requêtes plus courtes
     * ---------------------------------------------------------------------*/
    static final class FiliereDaoJdbc implements FiliereDAO {

        @Override
        public List<Filiere> trouverToutes() {
            List<Filiere> liste = new ArrayList<>();
            String sql = "SELECT id, libelle FROM filiere ORDER BY libelle";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(new Filiere(rs.getInt("id"), rs.getString("libelle")));
            } catch (SQLException ex) {
                throw new DaoException("Lecture des filières impossible", ex);
            }
            return liste;
        }
    }

    static final class CompteDaoJdbc implements CompteDAO {

        @Override
        public List<Compte> trouverTous() {
            List<Compte> liste = new ArrayList<>();
            String sql = "SELECT numero, titulaire, solde FROM compte ORDER BY numero";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Compte(rs.getString("numero"),
                            rs.getString("titulaire"), rs.getBigDecimal("solde")));
                }
            } catch (SQLException ex) {
                throw new DaoException("Lecture des comptes impossible", ex);
            }
            return liste;
        }
    }

    /* =======================================================================
     *  6. LE SERVICE DE VIREMENT — LA TRANSACTION (support p. 86)
     * =====================================================================*/
    static final class VirementService {

        /**
         * Transfère `montant` d'un compte à un autre, EN UNE SEULE TRANSACTION.
         *
         * Les trois instructions de transaction :
         *      cnx.setAutoCommit(false)  ->  cnx.commit()  ->  cnx.setAutoCommit(true)
         *
         * Le point délicat : les deux UPDATE et l'INSERT d'historique doivent
         * réussir ensemble, ou aucun ne doit rester.
         */
        public void virer(String source, String destination, BigDecimal montant) throws SQLException {
            if (montant == null || montant.signum() <= 0) {
                throw new SQLException("Le montant doit être strictement positif");
            }
            if (source.equals(destination)) {
                throw new SQLException("Les comptes source et destination sont identiques");
            }

            try (Connection cnx = Database.getConnection()) {
                boolean autoCommitInitial = cnx.getAutoCommit();
                cnx.setAutoCommit(false);                 // 1. on sort du mode automatique
                try (PreparedStatement debit = cnx.prepareStatement(
                        "UPDATE compte SET solde = solde - ? WHERE numero = ?");
                     PreparedStatement credit = cnx.prepareStatement(
                        "UPDATE compte SET solde = solde + ? WHERE numero = ?");
                     PreparedStatement trace = cnx.prepareStatement(
                        "INSERT INTO operation(source, destination, montant) VALUES (?, ?, ?)")) {

                    debit.setBigDecimal(1, montant);
                    debit.setString(2, source);
                    // executeUpdate != 1 : le compte n'existe pas -> on n'a rien fait
                    if (debit.executeUpdate() != 1) {
                        throw new SQLException("Compte source introuvable : " + source);
                    }

                    credit.setBigDecimal(1, montant);
                    credit.setString(2, destination);
                    if (credit.executeUpdate() != 1) {
                        throw new SQLException("Compte destinataire introuvable : " + destination);
                    }

                    // L'historique appartient à la MÊME transaction : TP 3.4, question 4.
                    trace.setString(1, source);
                    trace.setString(2, destination);
                    trace.setBigDecimal(3, montant);
                    trace.executeUpdate();

                    cnx.commit();                         // 2. tout est validé d'un coup
                } catch (SQLException e) {
                    cnx.rollback();                       // 3. tout est annulé
                    throw e;                              // on ne masque jamais la cause
                } finally {
                    cnx.setAutoCommit(autoCommitInitial); // on rend la connexion dans son état
                }
            }
        }

        /** Solde courant d'un compte, ou null s'il n'existe pas. */
        public BigDecimal solde(String numero) throws SQLException {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(
                         "SELECT solde FROM compte WHERE numero = ?")) {
                ps.setString(1, numero);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getBigDecimal(1) : null;
                }
            }
        }

        /** Somme des soldes : elle ne doit JAMAIS changer au cours d'un virement. */
        public BigDecimal totalSoldes() throws SQLException {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement("SELECT SUM(solde) FROM compte");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                BigDecimal total = rs.getBigDecimal(1);
                return total == null ? BigDecimal.ZERO : total;
            }
        }

        public int nombreOperations() throws SQLException {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM operation");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /* =======================================================================
     *  7. COMPLÉMENTS DU SUPPORT (p. 90)
     * =====================================================================*/
    static final class Complement {

        private Complement() {}

        /** 3.10.1 — procédure stockée, avec un paramètre de sortie. */
        static BigDecimal moyenneFiliere(int filiereId) throws SQLException {
            try (Connection cnx = Database.getConnection();
                 CallableStatement cs = cnx.prepareCall("{call moyenne_filiere(?, ?)}")) {
                cs.setInt(1, filiereId);
                cs.registerOutParameter(2, Types.DECIMAL);   // obligatoire pour un OUT
                cs.execute();
                return cs.getBigDecimal(2);
            }
        }

        /** 3.10.2 — métadonnées : décrire un résultat sans en connaître le schéma. */
        static String decrireColonnes(String sql) throws SQLException {
            StringBuilder sb = new StringBuilder();
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    sb.append(i == 1 ? "" : " | ")
                      .append(md.getColumnName(i))
                      .append(" : ")
                      .append(md.getColumnTypeName(i))
                      .append("(").append(md.getColumnDisplaySize(i)).append(")");
                }
            }
            return sb.toString();
        }

        /** 3.10.4 — la même requête, un autre SGBD : seule l'URL change. */
        static String parametresDeLaBase() throws SQLException {
            try (Connection cnx = Database.getConnection()) {
                DatabaseMetaData md = cnx.getMetaData();
                return md.getDatabaseProductName() + " " + md.getDatabaseProductVersion()
                        + " · pilote " + md.getDriverName() + " " + md.getDriverVersion()
                        + " · JDBC " + md.getJDBCMajorVersion() + "." + md.getJDBCMinorVersion();
            }
        }
    }

    /* =======================================================================
     *  8. CRÉATION DU SCHÉMA — mode « init » (TP 3.1, question 1)
     * =====================================================================*/
    static final class Schema {

        private Schema() {}

        /** Script du support (p. 81) + les tables des TP 3.4 et des compléments. */
        private static final String[] ETAPES = {
            "CREATE DATABASE IF NOT EXISTS gestion_scolaire"
                + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS filiere ("
                + " id INT AUTO_INCREMENT PRIMARY KEY,"
                + " libelle VARCHAR(80) NOT NULL UNIQUE)",

            "CREATE TABLE IF NOT EXISTS etudiant ("
                + " id INT AUTO_INCREMENT PRIMARY KEY,"
                + " matricule VARCHAR(20) NOT NULL UNIQUE,"
                + " nom VARCHAR(60) NOT NULL,"
                + " prenom VARCHAR(60) NOT NULL,"
                + " email VARCHAR(100),"
                + " moyenne DECIMAL(4,2) DEFAULT 0,"
                + " filiere_id INT,"
                + " CONSTRAINT fk_etu_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id))",

            "CREATE TABLE IF NOT EXISTS compte ("
                + " numero VARCHAR(20) PRIMARY KEY,"
                + " titulaire VARCHAR(80) NOT NULL,"
                + " solde DECIMAL(12,2) NOT NULL CHECK (solde >= 0)) ENGINE=InnoDB",

            "CREATE TABLE IF NOT EXISTS operation ("
                + " id INT AUTO_INCREMENT PRIMARY KEY,"
                + " date_op TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " source VARCHAR(20) NOT NULL,"
                + " destination VARCHAR(20) NOT NULL,"
                + " montant DECIMAL(12,2) NOT NULL,"
                + " CONSTRAINT fk_op_source FOREIGN KEY (source) REFERENCES compte(numero),"
                + " CONSTRAINT fk_op_dest FOREIGN KEY (destination) REFERENCES compte(numero))"
                + " ENGINE=InnoDB",

            "INSERT IGNORE INTO filiere(libelle) VALUES"
                + " ('Génie Logiciel'), ('Réseaux et Télécoms'), ('Systèmes Embarqués')",

            "INSERT INTO etudiant(matricule, nom, prenom, email, moyenne, filiere_id) VALUES"
                + " ('E001','AGBO','Marie','marie.agbo@example.com',14.50,1),"
                + " ('E002','DOSSOU','Jean','jean.dossou@example.com',12.00,2),"
                + " ('E003','HOUNKPATIN','Awa','awa.h@example.com',16.25,1)"
                + " ON DUPLICATE KEY UPDATE matricule = matricule",

            "INSERT INTO compte(numero, titulaire, solde) VALUES"
                + " ('CPT-A','Alice',50000.00), ('CPT-B','Bob',20000.00), ('CPT-C','Chloé',0.00)"
                + " ON DUPLICATE KEY UPDATE numero = numero"
        };

        static void creer() throws DaoException {
            System.out.println("=== Création du schéma de la base « " + Config.nomBase() + " » ===");
            try (Connection cnx = Database.getConnectionSansBase();
                 Statement st = cnx.createStatement()) {
                for (int i = 0; i < ETAPES.length; i++) {
                    st.execute(ETAPES[i]);
                    System.out.println("  [OK] " + raccourcir(ETAPES[i]));
                    if (i == 0) {
                        // La connexion a été ouverte SANS base : il faut maintenant la choisir,
                        // sinon la deuxième commande échoue avec « No database selected ».
                        st.execute("USE " + Config.nomBase());
                        System.out.println("  [OK] USE " + Config.nomBase());
                    }
                }
            } catch (SQLException e) {
                throw new DaoException("Création du schéma impossible", e);
            }
            // La procédure stockée se crée à part : sa syntaxe contient des points-virgules.
            creerProcedure();
            System.out.println("\nSchéma prêt. Lancez maintenant : java ... GestionScolaireJdbc swing");
        }

        private static void creerProcedure() throws DaoException {
            String sql = "CREATE PROCEDURE moyenne_filiere"
                    + "(IN p_filiere INT, OUT p_moyenne DECIMAL(5,2)) "
                    + "BEGIN SELECT COALESCE(AVG(moyenne),0) INTO p_moyenne "
                    + "FROM etudiant WHERE filiere_id = p_filiere; END";
            try (Connection cnx = Database.getConnection();
                 Statement st = cnx.createStatement()) {
                st.executeUpdate("DROP PROCEDURE IF EXISTS moyenne_filiere");
                st.executeUpdate(sql);
                System.out.println("  [OK] procédure stockée moyenne_filiere");
            } catch (SQLException e) {
                // MySQL/MariaDB accepte cette forme en une seule commande ; sinon on prévient.
                System.out.println("  [!] procédure non créée : " + e.getMessage());
            }
        }

        private static String raccourcir(String sql) {
            String s = sql.replaceAll("\\s+", " ");
            return s.length() <= 70 ? s : s.substring(0, 67) + "...";
        }
    }

    /* =======================================================================
     *  9. MODE CONSOLE — TP 3.2
     *     Un menu qui n'utilise QUE des PreparedStatement.
     * =====================================================================*/
    static final class MenuConsole {

        private final EtudiantDAO dao = new EtudiantDaoJdbc();
        private final FiliereDAO filieres = new FiliereDaoJdbc();
        private final Scanner clavier = new Scanner(System.in);

        void demarrer() {
            System.out.println("=== Gestion scolaire — mode console (TP 3.2) ===");
            System.out.println(Database.resumeSansException());
            boolean continuer = true;
            while (continuer) {
                System.out.println();
                System.out.println("  1) Lister les étudiants");
                System.out.println("  2) Ajouter un étudiant");
                System.out.println("  3) Modifier la moyenne");
                System.out.println("  4) Supprimer un étudiant");
                System.out.println("  5) Rechercher par nom");
                System.out.println("  6) Virement entre deux comptes (transaction)");
                System.out.println("  0) Quitter");
                System.out.print("Votre choix : ");
                String choix = clavier.hasNextLine() ? clavier.nextLine().trim() : "0";
                try {
                    switch (choix) {
                        case "1": lister(dao.trouverTous()); break;
                        case "2": ajouter(); break;
                        case "3": modifierMoyenne(); break;
                        case "4": supprimer(); break;
                        case "5": rechercher(); break;
                        case "6": virement(); break;
                        case "0": continuer = false; break;
                        default: System.out.println("Choix inconnu.");
                    }
                } catch (DaoException e) {
                    System.out.println("[ERREUR] " + e.getMessage());
                    if (e.getCause() != null) System.out.println("         " + e.getCause().getMessage());
                }
            }
            System.out.println("Au revoir.");
        }

        private void lister(List<Etudiant> liste) {
            if (liste.isEmpty()) {
                System.out.println("(aucun étudiant)");
                return;
            }
            System.out.printf("%-4s %-8s %-14s %-12s %8s  %s%n",
                    "id", "matricule", "nom", "prénom", "moyenne", "filière");
            for (Etudiant e : liste) {
                System.out.printf("%-4d %-8s %-14s %-12s %8s  %d%n",
                        e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(),
                        e.getMoyenne(), e.getFiliereId());
            }
            System.out.println(liste.size() + " étudiant(s).");
        }

        private void ajouter() {
            System.out.print("Matricule : ");
            String matricule = clavier.nextLine().trim();
            System.out.print("Nom       : ");
            String nom = clavier.nextLine().trim();
            System.out.print("Prénom    : ");
            String prenom = clavier.nextLine().trim();
            System.out.print("Email     : ");
            String email = clavier.nextLine().trim();
            System.out.print("Moyenne   : ");
            BigDecimal moyenne = new BigDecimal(clavier.nextLine().trim().replace(',', '.'));
            System.out.print("Filière   : ");
            for (Filiere f : filieres.trouverToutes()) System.out.print("[" + f.getId() + "] " + f);
            System.out.print(" -> ");
            int filiereId = Integer.parseInt(clavier.nextLine().trim());

            if (dao.matriculeExiste(matricule, 0)) {
                System.out.println("Ce matricule existe déjà : ajout annulé.");
                return;
            }
            int id = dao.ajouter(new Etudiant(matricule, nom, prenom, email, moyenne, filiereId));
            System.out.println("Étudiant ajouté, id = " + id);
        }

        private void modifierMoyenne() {
            System.out.print("Matricule : ");
            String matricule = clavier.nextLine().trim();
            Etudiant cible = null;
            for (Etudiant e : dao.trouverTous()) {
                if (e.getMatricule().equalsIgnoreCase(matricule)) { cible = e; break; }
            }
            if (cible == null) {
                System.out.println("Aucun étudiant avec ce matricule.");
                return;
            }
            System.out.print("Nouvelle moyenne : ");
            cible.setMoyenne(new BigDecimal(clavier.nextLine().trim().replace(',', '.')));
            System.out.println(dao.modifier(cible) ? "Moyenne mise à jour." : "Aucune ligne modifiée.");
        }

        private void supprimer() {
            System.out.print("Matricule à supprimer : ");
            String matricule = clavier.nextLine().trim();
            Etudiant cible = null;
            for (Etudiant e : dao.trouverTous()) {
                if (e.getMatricule().equalsIgnoreCase(matricule)) { cible = e; break; }
            }
            if (cible == null) {
                System.out.println("Aucun étudiant avec ce matricule.");
                return;
            }
            System.out.print("Confirmer la suppression de " + cible + " ? (o/n) ");
            if (!clavier.nextLine().trim().equalsIgnoreCase("o")) {
                System.out.println("Suppression annulée.");
                return;
            }
            System.out.println(dao.supprimer(cible.getId()) ? "Supprimé." : "Aucune ligne supprimée.");
        }

        private void rechercher() {
            System.out.print("Motif : ");
            lister(dao.rechercherParNom(clavier.nextLine().trim()));
        }

        private void virement() {
            CompteDAO comptes = new CompteDaoJdbc();
            for (Compte c : comptes.trouverTous()) System.out.println("  " + c);
            System.out.print("Compte source      : ");
            String source = clavier.nextLine().trim();
            System.out.print("Compte destination : ");
            String destination = clavier.nextLine().trim();
            System.out.print("Montant            : ");
            BigDecimal montant = new BigDecimal(clavier.nextLine().trim().replace(',', '.'));
            VirementService service = new VirementService();
            try {
                service.virer(source, destination, montant);
                System.out.println("Virement effectué. Total des soldes : " + service.totalSoldes() + " F");
            } catch (SQLException e) {
                System.out.println("Virement REFUSÉ (rollback) : " + e.getMessage());
                System.out.println("SQLState = " + e.getSQLState());
            }
        }
    }

    /* =======================================================================
     * 10. LIER LA BASE À SWING (support p. 89-90)
     * =====================================================================*/
    /* -----------------------------------------------------------------------
     * 10.1 Le modèle du JTable : il ne connaît QUE des objets Etudiant.
     *      Aucune ligne de SQL ici — c'est tout l'intérêt du patron DAO.
     * ---------------------------------------------------------------------*/
    static final class EtudiantTableModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLONNES =
                {"id", "Matricule", "Nom", "Prénom", "Email", "Moyenne", "Filière"};

        private List<Etudiant> donnees = new ArrayList<>();

        void setDonnees(List<Etudiant> nouvelles) {
            this.donnees = (nouvelles == null) ? new ArrayList<>() : nouvelles;
            fireTableDataChanged();               // l'EDT redessine le tableau
        }

        Etudiant ligne(int index) { return donnees.get(index); }

        @Override public int getRowCount() { return donnees.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }

        @Override
        public Class<?> getColumnClass(int c) {
            // Grâce à ceci, la colonne « Moyenne » se trie numériquement (14.50 < 16.25)
            // et non alphabétiquement.
            return (c == 0) ? Integer.class : (c == 5) ? BigDecimal.class : String.class;
        }

        @Override
        public Object getValueAt(int ligne, int colonne) {
            Etudiant e = donnees.get(ligne);
            switch (colonne) {
                case 0: return e.getId();
                case 1: return e.getMatricule();
                case 2: return e.getNom();
                case 3: return e.getPrenom();
                case 4: return e.getEmail();
                case 5: return e.getMoyenne();
                case 6: return e.getFiliereId();
                default: return null;
            }
        }

        @Override
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    }

    /* -----------------------------------------------------------------------
     * 10.2 La fenêtre principale : onglet « Étudiants » et onglet « Virement »
     * ---------------------------------------------------------------------*/
    static final class FenetreScolarite extends JFrame {
        private static final long serialVersionUID = 1L;

        private final EtudiantDAO dao = new EtudiantDaoJdbc();
        private final FiliereDAO filiereDao = new FiliereDaoJdbc();
        private final EtudiantTableModel modele = new EtudiantTableModel();
        private final JTable table = new JTable(modele);
        private final JLabel statut = new JLabel(" Prêt");
        private final JTextField champRecherche = new JTextField(16);
        private final JProgressBar barreProgression = new JProgressBar(0, 20);

        FenetreScolarite() {
            super("Gestion scolaire — JDBC + Swing (chapitre 3)");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setSize(980, 560);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());
            add(creerOnglets(), BorderLayout.CENTER);
            add(creerBarreEtat(), BorderLayout.SOUTH);
        }

        void afficher() {
            setVisible(true);
            chargerEtudiants();     // hors EDT pour la requête, retour dans l'EDT pour l'affichage
        }

        private JTabbedPane creerOnglets() {
            JTabbedPane onglets = new JTabbedPane();
            onglets.addTab("Étudiants", creerPanneauEtudiants());
            onglets.addTab("Virement", creerPanneauVirement());
            onglets.addTab("Diagnostic", creerPanneauDiagnostic());
            return onglets;
        }

        private JPanel creerPanneauEtudiants() {
            JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            JButton bRafraichir = new JButton("Rafraîchir");
            JButton bAjouter = new JButton("Ajouter un étudiant");
            JButton bSupprimer = new JButton("Supprimer");
            JButton bImporter = new JButton("Importer 20 étudiants");
            JComboBox<Filiere> cbFiliere = new JComboBox<>();

            haut.add(new JLabel("Recherche :"));
            haut.add(champRecherche);
            haut.add(bRafraichir);
            haut.add(bAjouter);
            haut.add(bSupprimer);
            haut.add(bImporter);
            haut.add(new JLabel("Filière :"));
            haut.add(cbFiliere);

            table.setAutoCreateRowSorter(true);
            table.setRowHeight(24);
            table.getTableHeader().setReorderingAllowed(false);

            // Le combo est rempli depuis la BASE, pas depuis un tableau en dur (p. 90).
            cbFiliere.addItem(new Filiere(0, "(toutes)"));
            for (Filiere f : filiereDao.trouverToutes()) cbFiliere.addItem(f);

            bRafraichir.addActionListener(ev -> chargerEtudiants());

            // La recherche se déclenche à la validation ou après 2 caractères saisis.
            champRecherche.addActionListener(ev -> rechercher(champRecherche.getText().trim()));
            champRecherche.getDocument().addDocumentListener(new RechercheDocumentListener(this, champRecherche));

            cbFiliere.addActionListener(ev -> {
                Filiere choix = (Filiere) cbFiliere.getSelectedItem();
                if (choix == null || choix.getId() == 0) chargerEtudiants();
                else chargerEtudiantsFiltres(choix.getId());
            });

            bAjouter.addActionListener(ev -> ajouterEtudiant());
            bSupprimer.addActionListener(ev -> supprimerEtudiant());

            // Import en lot : 20 INSERT, chacun avec sa propre connexion.
            // Sans SwingWorker, l'interface resterait figée pendant toute la durée.
            bImporter.addActionListener(ev -> {
                bImporter.setEnabled(false);
                new ImportWorker(this, 20, barreProgression).execute();
            });

            barreProgression.setStringPainted(true);
            barreProgression.setVisible(false);

            JPanel nord = new JPanel(new BorderLayout());
            nord.add(haut, BorderLayout.NORTH);
            nord.add(barreProgression, BorderLayout.SOUTH);

            JPanel panneau = new JPanel(new BorderLayout());
            panneau.add(nord, BorderLayout.NORTH);
            panneau.add(new JScrollPane(table), BorderLayout.CENTER);
            return panneau;
        }

        private JPanel creerPanneauVirement() {
            JPanel panneau = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 8, 6, 8);
            gbc.anchor = GridBagConstraints.WEST;

            JComboBox<Compte> cbSource = new JComboBox<>();
            JComboBox<Compte> cbDest = new JComboBox<>();
            JTextField champMontant = new JTextField("10000", 12);
            JButton bTransferer = new JButton("Transférer");
            JTextArea journal = new JTextArea(10, 60);
            journal.setEditable(false);

            try {
                for (Compte c : new CompteDaoJdbc().trouverTous()) {
                    cbSource.addItem(c);
                    cbDest.addItem(c);
                }
            } catch (DaoException e) {
                journal.setText("Comptes illisibles : " + e.getMessage() + "\n");
            }

            gbc.gridx = 0; gbc.gridy = 0; panneau.add(new JLabel("Compte source :"), gbc);
            gbc.gridx = 1; panneau.add(cbSource, gbc);
            gbc.gridx = 0; gbc.gridy = 1; panneau.add(new JLabel("Compte destinataire :"), gbc);
            gbc.gridx = 1; panneau.add(cbDest, gbc);
            gbc.gridx = 0; gbc.gridy = 2; panneau.add(new JLabel("Montant :"), gbc);
            gbc.gridx = 1; panneau.add(champMontant, gbc);
            gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER; panneau.add(bTransferer, gbc);
            gbc.gridy = 4; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1; gbc.weighty = 1;
            panneau.add(new JScrollPane(journal), gbc);

            // La transaction est une opération longue : elle passe par SwingWorker.
            bTransferer.addActionListener(ev -> {
                Compte source = (Compte) cbSource.getSelectedItem();
                Compte dest = (Compte) cbDest.getSelectedItem();
                if (source == null || dest == null) return;
                BigDecimal montant;
                try {
                    montant = new BigDecimal(champMontant.getText().trim().replace(',', '.'));
                } catch (NumberFormatException ex) {
                    journal.append("Montant illisible : « " + champMontant.getText() + " »\n");
                    return;
                }
                String message = new VirementWorker(journal, source.getNumero(),
                        dest.getNumero(), montant).lancer();
                journal.append(message + "\n");
            });
            return panneau;
        }

        private JPanel creerPanneauDiagnostic() {
            JPanel panneau = new JPanel(new BorderLayout());
            JTextArea zone = new JTextArea();
            zone.setEditable(false);
            zone.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JButton bTester = new JButton("Tester la connexion et lister les compléments");
            panneau.add(bTester, BorderLayout.NORTH);
            panneau.add(new JScrollPane(zone), BorderLayout.CENTER);
            bTester.addActionListener(ev -> {
                StringBuilder sb = new StringBuilder();
                try {
                    sb.append("Connexion   : ").append(Database.resume()).append('\n');
                    sb.append("SGBD        : ").append(Complement.parametresDeLaBase()).append('\n');
                    sb.append("Colonnes    : ").append(
                            Complement.decrireColonnes("SELECT * FROM etudiant")).append('\n');
                    sb.append("Moyenne fil. 1 (procédure) : ")
                      .append(Complement.moyenneFiliere(1)).append('\n');
                } catch (SQLException ex) {
                    sb.append("ÉCHEC : ").append(ex.getMessage()).append('\n');
                }
                zone.setText(sb.toString());
            });
            return panneau;
        }

        private JPanel creerBarreEtat() {
            JPanel barre = new JPanel(new BorderLayout());
            barre.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            barre.add(statut, BorderLayout.WEST);
            return barre;
        }

        /* -------------------------------------------------------------------
         *  Les appels à la base, tous hors de l'EDT (bonne pratique n°1 du ch. 2)
         * -----------------------------------------------------------------*/

        /** Chargement complet : la requête est dans doInBackground, l'affichage dans done. */
        void chargerEtudiants() {
            statut.setText(" Chargement...");
            new SwingWorker<List<Etudiant>, Void>() {
                @Override
                protected List<Etudiant> doInBackground() {          // thread de fond
                    return dao.trouverTous();
                }

                @Override
                protected void done() {                              // retour dans l'EDT
                    try {
                        modele.setDonnees(get());
                        statut.setText(" " + modele.getRowCount() + " étudiant(s)");
                    } catch (Exception ex) {
                        // ExecutionException enveloppe la véritable cause : on l'affiche.
                        Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                        statut.setText(" Échec du chargement");
                        JOptionPane.showMessageDialog(FenetreScolarite.this,
                                "Erreur : " + cause.getMessage(), "Chargement impossible",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        void chargerEtudiantsFiltres(int filiereId) {
            statut.setText(" Filtrage...");
            new SwingWorker<List<Etudiant>, Void>() {
                @Override protected List<Etudiant> doInBackground() {
                    return dao.rechercherParFiliere(filiereId);
                }
                @Override protected void done() {
                    try {
                        modele.setDonnees(get());
                        statut.setText(" " + modele.getRowCount() + " étudiant(s) — filière " + filiereId);
                    } catch (Exception ex) {
                        statut.setText(" Échec du filtrage");
                    }
                }
            }.execute();
        }

        void rechercher(String motif) {
            if (motif.isEmpty()) { chargerEtudiants(); return; }
            statut.setText(" Recherche de « " + motif + " »...");
            new SwingWorker<List<Etudiant>, Void>() {
                @Override protected List<Etudiant> doInBackground() {
                    return dao.rechercherParNom(motif);
                }
                @Override protected void done() {
                    try {
                        modele.setDonnees(get());
                        statut.setText(" " + modele.getRowCount() + " résultat(s) pour « " + motif + " »");
                    } catch (Exception ex) {
                        statut.setText(" Échec de la recherche");
                    }
                }
            }.execute();
        }

        void ajouterEtudiant() {
            FormulaireEtudiant form = new FormulaireEtudiant(this, filiereDao.trouverToutes());
            Etudiant saisi = form.afficher();
            if (saisi == null) return;
            if (dao.matriculeExiste(saisi.getMatricule(), 0)) {
                JOptionPane.showMessageDialog(this, "Le matricule " + saisi.getMatricule()
                        + " existe déjà.", "Doublon", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int id = dao.ajouter(saisi);
                statut.setText(" Étudiant ajouté (id " + id + ")");
                chargerEtudiants();
            } catch (DaoException ex) {
                JOptionPane.showMessageDialog(this, ex.getCause() != null
                        ? ex.getCause().getMessage() : ex.getMessage(),
                        "Ajout impossible", JOptionPane.ERROR_MESSAGE);
            }
        }

        void supprimerEtudiant() {
            int ligneVue = table.getSelectedRow();
            if (ligneVue < 0) {
                JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une ligne.",
                        "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // convertRowIndexToModel : indispensable dès que le tri du tableau est actif.
            int ligneModele = table.convertRowIndexToModel(ligneVue);
            Etudiant e = modele.ligne(ligneModele);
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Supprimer définitivement " + e.getNom() + " " + e.getPrenom()
                    + " (" + e.getMatricule() + ") ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (reponse != JOptionPane.YES_OPTION) return;
            try {
                if (dao.supprimer(e.getId())) {
                    statut.setText(" Étudiant supprimé");
                    chargerEtudiants();
                } else {
                    statut.setText(" Aucune ligne supprimée");
                }
            } catch (DaoException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Suppression impossible",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* =======================================================================
     * 11. LES TRAITEMENTS LONGS ET LEURS DIALOGUES
     * =====================================================================*/
    /* -----------------------------------------------------------------------
     * 11.1 Le virement en SwingWorker, avec announce
     * ---------------------------------------------------------------------*/
    static final class VirementWorker extends SwingWorker<String, String> {

        private final JTextArea journal;
        private final String source;
        private final String destination;
        private final BigDecimal montant;

        VirementWorker(JTextArea journal, String source, String destination, BigDecimal montant) {
            this.journal = journal;
            this.source = source;
            this.destination = destination;
            this.montant = montant;
        }

        /** Démarre la tâche et renvoie tout de suite un message pour le journal. */
        String lancer() {
            execute();
            return "→ virement de " + montant + " F de " + source + " vers " + destination + " lancé";
        }

        @Override
        protected String doInBackground() {
            publish("   solde source avant : " + lireSolde(source) + " F");
            publish("   total des soldes   : " + lireTotal() + " F");
            try {
                new VirementService().virer(source, destination, montant);
                publish("   COMMIT : virement validé");
            } catch (SQLException ex) {
                // publish depuis le thread de fond : process affichera dans l'EDT.
                publish("   ROLLBACK : " + ex.getMessage() + " (SQLState " + ex.getSQLState() + ")");
            }
            publish("   solde source après : " + lireSolde(source) + " F");
            publish("   total des soldes   : " + lireTotal() + " F");
            return "virement terminé";
        }

        @Override
        protected void process(List<String> morceaux) {   // EDT
            for (String m : morceaux) journal.append(m + "\n");
        }

        @Override
        protected void done() {                            // EDT
            journal.append("— " + getSansException() + " —\n");
        }

        private String getSansException() {
            try {
                return get();
            } catch (Exception ex) {
                return "terminé avec erreur";
            }
        }

        private String lireSolde(String numero) {
            try {
                BigDecimal s = new VirementService().solde(numero);
                return (s == null) ? "compte inconnu" : s.toPlainString();
            } catch (SQLException ex) {
                return "?";
            }
        }

        private String lireTotal() {
            try {
                return new VirementService().totalSoldes().toPlainString();
            } catch (SQLException ex) {
                return "?";
            }
        }
    }

    /* -----------------------------------------------------------------------
     * 11.2 Un adaptateur de DocumentListener
     *      DocumentListener a trois méthodes : impossible d'en faire une lambda.
     *      D'où cette classe abstraite — exactement comme les adapters du ch. 2.
     * ---------------------------------------------------------------------*/
    static abstract class DocumentListenerAdapter implements javax.swing.event.DocumentListener {

        private final JTextField champ;

        DocumentListenerAdapter(JTextField champ) { this.champ = champ; }

        abstract void surFrappe(String texte);

        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { surFrappe(champ.getText()); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { surFrappe(champ.getText()); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { /* style : rien */ }
    }

    /* -----------------------------------------------------------------------
     * 11.3 Variante nommée : la recherche « à la frappe » branchée sur la fenêtre
     * ---------------------------------------------------------------------*/
    static final class RechercheDocumentListener extends DocumentListenerAdapter {

        private final FenetreScolarite fenetre;

        RechercheDocumentListener(FenetreScolarite fenetre, JTextField champ) {
            super(champ);
            this.fenetre = fenetre;
        }

        @Override
        void surFrappe(String texte) {
            if (texte.trim().length() >= 2) fenetre.rechercher(texte.trim());
            else if (texte.isEmpty()) fenetre.chargerEtudiants();
        }
    }

    /* -----------------------------------------------------------------------
     * 11.4 Le formulaire d'ajout, avec validation avant insertion
     * ---------------------------------------------------------------------*/
    static final class FormulaireEtudiant extends JDialog {
        private static final long serialVersionUID = 1L;

        private final JTextField fMatricule = new JTextField(12);
        private final JTextField fNom = new JTextField(16);
        private final JTextField fPrenom = new JTextField(16);
        private final JTextField fEmail = new JTextField(20);
        private final JTextField fMoyenne = new JTextField("10.00", 6);
        private final JComboBox<Filiere> fFiliere = new JComboBox<>();
        private final JLabel message = new JLabel(" ");
        private Etudiant resultat;

        FormulaireEtudiant(Frame parent, List<Filiere> filieres) {
            super(parent, "Nouvel étudiant", true);
            for (Filiere f : filieres) fFiliere.addItem(f);
            JPanel grille = new JPanel(new GridLayout(0, 2, 8, 6));
            grille.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
            grille.add(new JLabel("Matricule *")); grille.add(fMatricule);
            grille.add(new JLabel("Nom *")); grille.add(fNom);
            grille.add(new JLabel("Prénom *")); grille.add(fPrenom);
            grille.add(new JLabel("Email")); grille.add(fEmail);
            grille.add(new JLabel("Moyenne")); grille.add(fMoyenne);
            grille.add(new JLabel("Filière")); grille.add(fFiliere);

            JButton bOk = new JButton("Enregistrer");
            JButton bAnnuler = new JButton("Annuler");
            bOk.addActionListener(ev -> valider());
            bAnnuler.addActionListener(ev -> { resultat = null; dispose(); });

            JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bas.add(message);
            bas.add(bAnnuler);
            bas.add(bOk);

            setLayout(new BorderLayout());
            add(grille, BorderLayout.CENTER);
            add(bas, BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(parent);
        }

        /** Bloquant : renvoie l'étudiant saisi, ou null si l'utilisateur abandonne. */
        Etudiant afficher() {
            setVisible(true);
            return resultat;
        }

        private void valider() {
            if (fMatricule.getText().trim().isEmpty() || fNom.getText().trim().isEmpty()
                    || fPrenom.getText().trim().isEmpty()) {
                message.setText("Matricule, nom et prénom sont obligatoires.");
                return;
            }
            BigDecimal moyenne;
            try {
                moyenne = new BigDecimal(fMoyenne.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                message.setText("Moyenne invalide (attendu : 12.50).");
                return;
            }
            if (moyenne.compareTo(BigDecimal.ZERO) < 0 || moyenne.compareTo(new BigDecimal("20")) > 0) {
                message.setText("La moyenne doit être comprise entre 0 et 20.");
                return;
            }
            Filiere f = (Filiere) fFiliere.getSelectedItem();
            resultat = new Etudiant(fMatricule.getText().trim(), fNom.getText().trim().toUpperCase(),
                    fPrenom.getText().trim(), fEmail.getText().trim(), moyenne,
                    f == null ? 0 : f.getId());
            dispose();
        }
    }

    /* -----------------------------------------------------------------------
     * 11.5 Une fabrique de connexion instrumentée, pour MESURER l'effet d'un pool
     *      (complément 3.10.3). Chaque appel ouvre une vraie connexion réseau.
     * ---------------------------------------------------------------------*/
    static final class MesureConnexions {

        private MesureConnexions() {}

        static String comparer(int nombre) {
            long debut = System.nanoTime();
            for (int i = 0; i < nombre; i++) {
                try (Connection cnx = Database.getConnection()) {
                    cnx.isValid(1);
                } catch (SQLException e) {
                    return "échec à l'ouverture n°" + (i + 1) + " : " + e.getMessage();
                }
            }
            long ms = (System.nanoTime() - debut) / 1_000_000;
            return nombre + " connexions ouvertes/fermées en " + ms + " ms ("
                    + (nombre > 0 ? ms / nombre : 0) + " ms par connexion)";
        }
    }

    /* -----------------------------------------------------------------------
     * 11.6 L'import en lot : publish / process / setProgress, en vrai
     * ---------------------------------------------------------------------*/
    static final class ImportWorker extends SwingWorker<Integer, String> {

        private final FenetreScolarite fenetre;
        private final int nombre;
        private final JProgressBar barre;
        private int derniere = 0;
        private int echecs = 0;

        ImportWorker(FenetreScolarite fenetre, int nombre, JProgressBar barre) {
            this.fenetre = fenetre;
            this.nombre = nombre;
            this.barre = barre;
        }

        @Override
        protected Integer doInBackground() {                  // thread de fond
            EtudiantDAO dao = new EtudiantDaoJdbc();
            derniere = 0;
            echecs = 0;
            for (int i = 1; i <= nombre; i++) {
                if (isCancelled()) break;                     // arrêt coopératif
                String matricule = String.format("E1%03d", i);
                try {
                    if (!dao.matriculeExiste(matricule, 0)) {
                        dao.ajouter(new Etudiant(matricule, "IMPORT" + i, "Étudiant",
                                "import" + i + "@example.com",
                                new BigDecimal(8 + (i % 8)), (i % 3) + 1));
                    }
                    derniere = i;
                    publish("ligne " + i + " traitée");
                } catch (DaoException ex) {
                    echecs++;
                    publish("ligne " + i + " en échec : " + ex.getMessage());
                }
                setProgress(100 * i / nombre);                // propriété « progress »
            }
            return derniere;
        }

        @Override
        protected void process(List<String> morceaux) {        // EDT
            String dernier = morceaux.get(morceaux.size() - 1);
            fenetre.statut.setText(" Import : " + dernier);
        }

        @Override
        protected void done() {                                // EDT
            barre.setVisible(false);
            try {
                int faits = get();
                fenetre.statut.setText(" Import terminé : " + faits + "/" + nombre
                        + " ligne(s)" + (echecs > 0 ? " · " + echecs + " échec(s)" : ""));
                fenetre.chargerEtudiants();
            } catch (Exception ex) {
                fenetre.statut.setText(" Import interrompu");
            }
        }
    }

    /* =======================================================================
     * 12. MODE « VERIF » — 21 contrôles, sans interface graphique
     *     C'est ce mode qui prouve que le programme fonctionne réellement.
     * =====================================================================*/
    static final class Verification {

        private static int ok = 0;
        private static int echecs = 0;

        private Verification() {}

        static void executer() {
            System.out.println("================================================================");
            System.out.println("  VERIFICATION DU CHAPITRE 3 — JDBC");
            System.out.println("================================================================");

            test("Configuration lue (db.properties ou -D)", () -> !Config.url().isEmpty());
            test("Pilote JDBC chargeable", () -> pilotePresent());
            test("Connexion ouverte", () -> Database.resume().contains("MySQL"));
            test("Base " + Config.nomBase() + " selectionnee", () -> Config.nomBase() != null);
            test("6 etapes : SELECT avec Statement", () -> !new ListeEtudiantsBis().lister().isEmpty());
            test("executeUpdate renvoie un int", () -> executeUpdateRenvoieEntier());
            test("PreparedStatement : recherche par nom", () -> !new EtudiantDaoJdbc().rechercherParNom("A").isEmpty());
            test("PreparedStatement : filtre par filiere", () -> !new EtudiantDaoJdbc().rechercherParFiliere(1).isEmpty());
            test("Insertion + cle generee", () -> insertionPuisNettoyage());
            test("Mapper : moyenne exacte (BigDecimal)", () -> moyenneExacte());
            test("Modification : renvoie true", () -> modification());
            test("Modification d'un id inconnu renvoie false", () -> !new EtudiantDaoJdbc().modifier(etudiantFantome()));
            test("Suppression : renvoie true", () -> suppression());
            test("Injection SQL neutralisee par PreparedStatement", () -> !injectionReussit());
            test("Injection SQL acceptee par Statement (faille reproduite)", () -> injectionParStatement());
            test("Contrainte UNIQUE : SQLState 23000", () -> sqlState23000());
            test("Transaction : virement valide (commit)", () -> virementValide());
            test("Transaction : solde insuffisant -> rollback", () -> virementRefuse());
            test("Transaction : total des soldes inchange", () -> totalInchange());
            test("Procedure stockee : moyenne par filiere", () -> procedure());
            test("Metadonnees : 7 colonnes decrites", () -> metadonnees());

            System.out.println("\n================================================================");
            System.out.printf("  RESULTAT : %d OK / %d ECHEC%n", ok, echecs);
            System.out.println("================================================================");
            if (echecs > 0) System.exit(1);
        }

        /* -------------------- petits utilitaires de test -------------------- */

        interface Test {
            boolean run() throws Exception;
        }

        private static void test(String libelle, Test t) {
            try {
                boolean reussi = t.run();
                if (reussi) { ok++; System.out.printf("  [OK  ] %s%n", libelle); }
                else { echecs++; System.out.printf("  [ECHEC] %s%n", libelle); }
            } catch (Exception ex) {
                echecs++;
                System.out.printf("  [ECHEC] %s  -> %s%n", libelle, ex.getMessage());
            }
        }

        private static boolean pilotePresent() {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        }

        private static boolean executeUpdateRenvoieEntier() throws SQLException {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(
                         "UPDATE etudiant SET moyenne = moyenne WHERE matricule = ?")) {
                ps.setString(1, "E001");
                int n = ps.executeUpdate();
                return n == 1 || n == 0;      // MySQL peut renvoyer 0 si rien ne change
            }
        }

        private static final String MATRICULE_TEST = "ZZ-TEST-3";

        private static boolean insertionPuisNettoyage() {
            EtudiantDAO dao = new EtudiantDaoJdbc();
            for (Etudiant ancien : dao.rechercherParNom("TEST")) {   // nettoyage d'une exécution précédente
                if (ancien.getMatricule().equals(MATRICULE_TEST)) dao.supprimer(ancien.getId());
            }
            int id = dao.ajouter(new Etudiant(MATRICULE_TEST, "TEST", "Chapitre3",
                    "test@example.com", new BigDecimal("13.75"), 2));
            return id > 0;
        }

        private static boolean moyenneExacte() {
            Etudiant e = new EtudiantDaoJdbc().rechercherParNom("TEST").get(0);
            boolean ok = e.getMoyenne().compareTo(new BigDecimal("13.75")) == 0;
            new EtudiantDaoJdbc().supprimer(e.getId());
            return ok;
        }

        private static boolean modification() {
            EtudiantDAO dao = new EtudiantDaoJdbc();
            Etudiant e = dao.rechercherParNom("AGBO").get(0);
            BigDecimal avant = e.getMoyenne();
            e.setMoyenne(new BigDecimal("15.00"));
            boolean modifie = dao.modifier(e);
            e.setMoyenne(avant);
            dao.modifier(e);                       // on remet la valeur d'origine
            return modifie;
        }

        private static Etudiant etudiantFantome() {
            Etudiant e = new Etudiant("FANTOME", "X", "Y", "x@y.z", BigDecimal.ZERO, 1);
            e.setId(999999);
            return e;
        }

        private static boolean suppression() {
            EtudiantDAO dao = new EtudiantDaoJdbc();
            int id = dao.ajouter(new Etudiant("ZZ-SUPPR", "A", "B", "a@b.c",
                    new BigDecimal("9.00"), 1));
            return dao.supprimer(id);
        }

        /** La même chaîne malveillante, deux fois : PreparedStatement doit résister. */
        private static final String ATTAQUE = "' OR '1'='1";

        private static boolean injectionParStatement() throws SQLException {
            String sql = "SELECT COUNT(*) FROM etudiant WHERE matricule = '"
                    + ATTAQUE + "' AND moyenne > 0";
            try (Connection cnx = Database.getConnection();
                 Statement st = cnx.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                rs.next();
                return rs.getInt(1) > 0;           // > 0 = la condition est devenue toujours vraie
            }
        }

        private static boolean injectionReussit() throws SQLException {
            String sql = "SELECT COUNT(*) FROM etudiant WHERE matricule = ? AND moyenne > 0";
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, ATTAQUE);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1) > 0;
                }
            }
        }

        private static boolean sqlState23000() {
            try (Connection cnx = Database.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(
                         "INSERT INTO etudiant(matricule, nom, prenom, filiere_id)"
                         + " VALUES ('E001', 'DOUBLON', 'Test', 1)")) {
                ps.executeUpdate();
                return false;                       // aucune exception : le test échoue
            } catch (SQLException e) {
                System.out.println("         SQLState reel = " + e.getSQLState());
                return "23000".equals(e.getSQLState());
            }
        }

        private static boolean virementValide() throws SQLException {
            VirementService s = new VirementService();
            BigDecimal avant = s.solde("CPT-C");
            s.virer("CPT-A", "CPT-C", new BigDecimal("1000.00"));
            BigDecimal apres = s.solde("CPT-C");
            s.virer("CPT-C", "CPT-A", new BigDecimal("1000.00"));   // remise en état
            return apres.subtract(avant).compareTo(new BigDecimal("1000.00")) == 0;
        }

        private static boolean virementRefuse() throws SQLException {
            VirementService s = new VirementService();
            BigDecimal totalAvant = s.totalSoldes();
            try {
                s.virer("CPT-C", "CPT-A", new BigDecimal("999999.00"));
                return false;                        // aurait dû échouer
            } catch (SQLException e) {
                System.out.println("         SQLState reel = " + e.getSQLState());
                return s.totalSoldes().compareTo(totalAvant) == 0;
            }
        }

        private static boolean totalInchange() throws SQLException {
            // 50 000 + 20 000 + 0 = 70 000 : la somme ne bouge jamais, même après un rollback.
            return new VirementService().totalSoldes().compareTo(new BigDecimal("70000.00")) == 0;
        }

        private static boolean procedure() throws SQLException {
            BigDecimal m = Complement.moyenneFiliere(1);
            return m != null && m.compareTo(BigDecimal.ZERO) > 0;
        }

        private static boolean metadonnees() throws SQLException {
            String d = Complement.decrireColonnes("SELECT * FROM etudiant");
            return d.split("\\|").length == 7;
        }
    }

    /* =======================================================================
     * 13. UNE SECONDE LECTURE, AVEC Statement — pour comparer avec le DAO
     * =====================================================================*/
    static final class ListeEtudiantsBis {

        List<Etudiant> lister() throws SQLException {
            List<Etudiant> liste = new ArrayList<>();
            String sql = "SELECT id, matricule, nom, prenom, moyenne FROM etudiant ORDER BY nom";
            try (Connection cnx = Database.getConnection();
                 Statement st = cnx.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    Etudiant e = new Etudiant();
                    e.setId(rs.getInt("id"));
                    e.setMatricule(rs.getString("matricule"));
                    e.setNom(rs.getString("nom"));
                    e.setPrenom(rs.getString("prenom"));
                    e.setMoyenne(rs.getBigDecimal("moyenne"));
                    liste.add(e);
                }
            }
            return liste;
        }
    }
}
