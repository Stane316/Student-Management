import java.sql.*;
public class VerifNull {
    public static void main(String[] a) throws Exception {
        String u="jdbc:mysql://localhost:3306/gestion_scolaire?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
        try (Connection c=DriverManager.getConnection(u,"root","")) {
            try (Statement s=c.createStatement()) {
                s.executeUpdate("INSERT INTO etudiant(matricule,nom,prenom,email,moyenne,filiere_id) VALUES ('NULL-1','TESTNULL','X',NULL,NULL,1) ON DUPLICATE KEY UPDATE nom=nom");
            }
            // 1. lecture d'un NULL avec getString puis getObject
            try (PreparedStatement p=c.prepareStatement("SELECT email, moyenne FROM etudiant WHERE matricule='NULL-1'"); ResultSet r=p.executeQuery()) {
                r.next();
                System.out.println("1a. getString(email NULL)      = " + r.getString("email"));
                System.out.println("1b. wasNull() apres getString  = " + r.wasNull());
                Object o = r.getObject("moyenne");
                System.out.println("1c. getObject(moyenne NULL)    = " + o + "  (classe : " + (o==null?"null":o.getClass().getSimpleName()) + ")");
                double d = r.getDouble("moyenne");
                System.out.println("1d. getDouble sur NULL         = " + d + " ; wasNull() = " + r.wasNull());
            }
            // 2. executeQuery sur un INSERT
            try (Statement s=c.createStatement()) {
                s.executeQuery("UPDATE etudiant SET nom=nom WHERE matricule='NULL-1'");
                System.out.println("2.  executeQuery(UPDATE) : AUCUNE exception (surprise)");
            } catch (SQLException e) {
                System.out.println("2.  executeQuery(UPDATE) -> SQLException : " + e.getMessage() + " | SQLState " + e.getSQLState());
            }
            // 3. executeUpdate sur un SELECT
            try (Statement s=c.createStatement()) {
                int n = s.executeUpdate("SELECT * FROM etudiant");
                System.out.println("3.  executeUpdate(SELECT) -> " + n + " (aucune exception)");
            } catch (SQLException e) {
                System.out.println("3.  executeUpdate(SELECT) -> SQLException : " + e.getMessage() + " | SQLState " + e.getSQLState());
            }
            // 4. UPDATE qui réécrit la même valeur
            try (PreparedStatement p=c.prepareStatement("UPDATE etudiant SET nom = ? WHERE matricule='NULL-1'")) {
                p.setString(1,"TESTNULL");
                System.out.println("4a. UPDATE meme valeur -> lignes = " + p.executeUpdate());
                p.setString(1,"TESTNULL2");
                System.out.println("4b. UPDATE valeur differente -> lignes = " + p.executeUpdate());
            }
            // 4c. avec useAffectedRows=true, la même requête compte les lignes CHANGEES
            try (Connection c3 = DriverManager.getConnection(u + "&useAffectedRows=true","root","");
                 PreparedStatement p=c3.prepareStatement("UPDATE etudiant SET nom = ? WHERE matricule='NULL-1'")) {
                p.setString(1,"TESTNULL2");
                System.out.println("4c. useAffectedRows=true, meme valeur -> lignes = " + p.executeUpdate());
            }
            // 5. getDate / java.sql.Date
            try (PreparedStatement p=c.prepareStatement("INSERT INTO operation(source,destination,montant) VALUES ('CPT-A','CPT-B',1.00)")) { p.executeUpdate(); }
            try (PreparedStatement p=c.prepareStatement("SELECT date_op FROM operation ORDER BY id DESC LIMIT 1"); ResultSet r=p.executeQuery()) {
                r.next();
                Timestamp ts = r.getTimestamp(1);
                System.out.println("5a. getTimestamp(date_op) = " + ts + " (" + ts.getClass().getName() + ")");
                System.out.println("5b. getDate(date_op)      = " + r.getDate(1) + "  <- l'heure est perdue");
                System.out.println("5c. getString(date_op)    = " + r.getString(1));
            }
            // 6. PreparedStatement avec un nombre de parametres errone
            try (PreparedStatement p=c.prepareStatement("SELECT * FROM etudiant WHERE id = ? AND nom = ?")) {
                p.setInt(1,1);
                p.executeQuery();
                System.out.println("6.  parametre non renseigne : AUCUNE exception a l'execution");
            } catch (SQLException e) {
                System.out.println("6.  parametre manquant -> SQLException : " + e.getMessage() + " | SQLState " + e.getSQLState());
            }
            // 7. fermeture puis reutilisation
            Connection c2 = DriverManager.getConnection(u,"root","");
            Statement s2 = c2.createStatement();
            c2.close();
            try { s2.executeQuery("SELECT 1"); System.out.println("7.  statement apres close() : AUCUNE exception"); }
            catch (SQLException e) { System.out.println("7.  statement apres close() -> " + e.getMessage() + " | SQLState " + e.getSQLState()); }
            try (Statement s=c.createStatement()) {
                s.executeUpdate("DELETE FROM etudiant WHERE matricule LIKE 'NULL-%'");
                s.executeUpdate("DELETE FROM operation WHERE montant = 1.00 AND source='CPT-A' AND destination='CPT-B'");
            }
        }
    }
}
