/* ---------------------------------------------------------------------------
 *  Application 6 — JDBC + Swing : le JTable alimenté hors de l'EDT  (TP 3.3)
 *
 *  Les trois ingrédients réunis :
 *      DAO  +  TableModel  +  SwingWorker
 *
 *  Le programme affiche un chronomètre dans la barre d'état : si l'interface
 *  gèle, le compteur s'arrête. C'est la preuve VISUELLE demandée au TP 3.3.
 *
 *  Lancement : java -cp .:mysql-connector-j.jar applications.App03_06TableSwing
 *  ⚠ Une fenêtre s'ouvre : ce programme ne peut pas s'exécuter sans affichage.
 * ------------------------------------------------------------------------- */
package applications;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class App03_06TableSwing {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Application 6 — JDBC + JTable + SwingWorker");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(900, 480);
            f.setLocationRelativeTo(null);

            ModeleEtudiants modele = new ModeleEtudiants();
            JTable table = new JTable(modele);
            table.setAutoCreateRowSorter(true);

            JLabel statut = new JLabel(" Prêt");
            JLabel chrono = new JLabel(" compteur : 0");
            JButton bCharger = new JButton("Charger (SwingWorker)");
            JButton bBloquer = new JButton("Charger en bloquant l'EDT");
            JTextField recherche = new JTextField(14);

            int[] ticks = {0};
            // Ce compteur s'exécute dans l'EDT toutes les 100 ms. S'il s'arrête,
            // c'est que l'EDT est occupé : la démonstration est imparable.
            new Timer(100, e -> chrono.setText(" compteur : " + (++ticks[0]))).start();

            JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            haut.add(new JLabel("Recherche :"));
            haut.add(recherche);
            haut.add(bCharger);
            haut.add(bBloquer);

            JPanel bas = new JPanel(new BorderLayout());
            bas.add(statut, BorderLayout.WEST);
            bas.add(chrono, BorderLayout.EAST);

            bCharger.addActionListener(e -> {
                statut.setText(" Chargement...");
                new SwingWorker<List<LigneEtudiant>, Void>() {
                    @Override protected List<LigneEtudiant> doInBackground() throws Exception {
                        return Lire.dao().trouverTous();
                    }
                    @Override protected void done() {
                        try {
                            modele.setDonnees(get());
                            statut.setText(" " + modele.getRowCount() + " étudiant(s)");
                        } catch (Exception ex) {
                            statut.setText(" Échec : " + ex.getCause().getMessage());
                        }
                    }
                }.execute();
            });

            // Le bouton « faute » : la même requête, mais dans l'écouteur.
            bBloquer.addActionListener(e -> {
                long debut = System.currentTimeMillis();
                try {
                    modele.setDonnees(Lire.dao().trouverTous());   // ← dans l'EDT !
                    long ms = System.currentTimeMillis() - debut;
                    statut.setText(" Chargé en " + ms + " ms DANS l'EDT");
                } catch (Exception ex) {
                    statut.setText(" Échec : " + ex.getMessage());
                }
            });

            recherche.addActionListener(e -> {
                final String motif = recherche.getText().trim();
                new SwingWorker<List<LigneEtudiant>, Void>() {
                    @Override protected List<LigneEtudiant> doInBackground() throws Exception {
                        return motif.isEmpty() ? Lire.dao().trouverTous()
                                               : Lire.dao().rechercherParNom(motif);
                    }
                    @Override protected void done() {
                        try { modele.setDonnees(get()); statut.setText(" " + modele.getRowCount() + " résultat(s)"); }
                        catch (Exception ex) { statut.setText(" Échec de la recherche"); }
                    }
                }.execute();
            });

            f.setLayout(new BorderLayout());
            f.add(haut, BorderLayout.NORTH);
            f.add(new JScrollPane(table), BorderLayout.CENTER);
            f.add(bas, BorderLayout.SOUTH);
            f.setVisible(true);
        });
    }

    /* --------- une ligne « plate » : le modèle ne connaît que ces objets --------- */
    static final class LigneEtudiant {
        final int id; final String matricule; final String nom; final String prenom;
        final BigDecimal moyenne; final String filiere;

        LigneEtudiant(int id, String matricule, String nom, String prenom,
                      BigDecimal moyenne, String filiere) {
            this.id = id; this.matricule = matricule; this.nom = nom;
            this.prenom = prenom; this.moyenne = moyenne; this.filiere = filiere;
        }
    }

    /* --------------------------- l'accès aux données --------------------------- */
    static final class Lire {
        private static final Lire INSTANCE = new Lire();
        static Lire dao() { return INSTANCE; }

        private Connection ouvrir() throws SQLException {
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/gestion_scolaire"
                    + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8",
                    "root", System.getProperty("db.password", ""));
        }

        private static final String SELECT =
                "SELECT e.id, e.matricule, e.nom, e.prenom, e.moyenne, f.libelle"
              + " FROM etudiant e LEFT JOIN filiere f ON f.id = e.filiere_id";

        List<LigneEtudiant> trouverTous() throws SQLException {
            return lire(SELECT + " ORDER BY e.nom", null);
        }

        List<LigneEtudiant> rechercherParNom(String motif) throws SQLException {
            return lire(SELECT + " WHERE e.nom LIKE ? OR e.prenom LIKE ? ORDER BY e.nom",
                    "%" + motif + "%");
        }

        private List<LigneEtudiant> lire(String sql, String motif) throws SQLException {
            List<LigneEtudiant> liste = new ArrayList<>();
            try (Connection cnx = ouvrir();
                 PreparedStatement ps = cnx.prepareStatement(sql)) {
                if (motif != null) { ps.setString(1, motif); ps.setString(2, motif); }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(new LigneEtudiant(rs.getInt(1), rs.getString(2),
                                rs.getString(3), rs.getString(4), rs.getBigDecimal(5),
                                rs.getString(6)));
                    }
                }
            }
            return liste;
        }
    }

    /* ------------------------------ le modèle ------------------------------ */
    static final class ModeleEtudiants extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLONNES =
                {"id", "Matricule", "Nom", "Prénom", "Moyenne", "Filière"};
        private List<LigneEtudiant> donnees = new ArrayList<>();

        void setDonnees(List<LigneEtudiant> d) {
            donnees = (d == null) ? new ArrayList<>() : d;
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return donnees.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Class<?> getColumnClass(int c) {
            return (c == 0) ? Integer.class : (c == 4) ? BigDecimal.class : String.class;
        }

        @Override
        public Object getValueAt(int r, int c) {
            LigneEtudiant l = donnees.get(r);
            switch (c) {
                case 0: return l.id;
                case 1: return l.matricule;
                case 2: return l.nom;
                case 3: return l.prenom;
                case 4: return l.moyenne;
                case 5: return l.filiere;
                default: return null;
            }
        }
    }
}
