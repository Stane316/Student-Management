package espace.chap01;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;

/**
 * Application de gestion d'étudiants — programme intégrateur du chapitre 1.
 *
 * <p>Cette application rassemble toutes les notions du chapitre 1 en une seule
 * interface fonctionnelle : conteneurs, les six gestionnaires de disposition,
 * dessin avec paintComponent, composants de saisie et de choix, JTable avec un
 * modèle sur mesure, menus et barre d'outils, boîtes de dialogue, validation.</p>
 *
 * <h2>Périmètre volontairement limité</h2>
 * <p>Les données sont conservées EN MÉMOIRE. Il n'y a aucun accès à une base de
 * données : c'est le sujet du chapitre 3 (JDBC). Ici, la couche « données » se
 * résume à une {@code List} et à un compteur d'identifiants.</p>
 *
 * <h2>Où chaque notion du cours apparaît</h2>
 * <ul>
 *   <li>§1.1 principes ergonomiques — messages précis, confirmation avant suppression,
 *       désactivation contextuelle des boutons.</li>
 *   <li>§1.3 architecture / MVC — {@link ModeleEtudiants} porte les données et
 *       notifie la vue ; l'interface ne les modifie jamais directement.</li>
 *   <li>§1.4 fenêtre et EDT — tout est créé dans {@code invokeLater}.</li>
 *   <li>§1.5 conteneurs — {@code JPanel} imbriqués, {@code JScrollPane},
 *       {@code JTabbedPane}, {@code JSplitPane}.</li>
 *   <li>§1.6 layouts — {@code BorderLayout} pour la structure, {@code FlowLayout}
 *       pour la barre d'outils, {@code GridBagLayout} pour le formulaire,
 *       {@code BoxLayout} pour la colonne latérale, {@code CardLayout} pour les
 *       deux « écrans » de la zone centrale.</li>
 *   <li>§1.7 apparence — polices, couleurs, bordures composées, Look and Feel.</li>
 *   <li>§1.8 dessin — {@link PanneauStatistiques#paintComponent(Graphics)}.</li>
 *   <li>§1.9 / §1.10 saisie et choix — {@code JTextField}, {@code JComboBox},
 *       {@code JRadioButton} + {@code ButtonGroup}, {@code JSpinner},
 *       {@code JCheckBox}.</li>
 *   <li>§1.11 JTable — {@link ModeleEtudiants} étend {@code AbstractTableModel},
 *       tri/filtre par {@code TableRowSorter}, renderer de cellules.</li>
 *   <li>§1.12 menus et actions — {@link Action}s partagées entre menu et barre.</li>
 *   <li>§1.13 dialogues — {@code JOptionPane} et une {@code JDialog} personnalisée.</li>
 *   <li>§1.14 validation — {@link FormulaireEtudiant#valider()}.</li>
 * </ul>
 *
 * <h2>Comment compiler et exécuter</h2>
 * <pre>
 *   javac -d build espace/chap01/GestionEtudiantsSwing.java
 *   java  -cp build espace.chap01.GestionEtudiantsSwing
 * </pre>
 * <p>Aucune bibliothèque externe n'est nécessaire : tout vient du JDK.</p>
 *
 * <h2>Ce qui n'a pas été vérifié</h2>
 * <p>Le programme a été compilé sans erreur ni avertissement. En revanche, aucune
 * fenêtre n'a pu être affichée lors de sa mise au point : l'environnement de
 * production n'avait pas de serveur graphique. Le comportement visuel décrit dans
 * les commentaires découle de la documentation des composants, il n'a pas été
 * constaté à l'écran.</p>
 *
 * @author Espace d'apprentissage Java — chapitre 1
 */
public class GestionEtudiantsSwing {

    /* ================================================================== */
    /* 1. POINT D'ENTRÉE                                                   */
    /* ================================================================== */

    /**
     * Tout le démarrage est planifié sur l'EDT (§1.4.2).
     * {@code invokeLater} ne bloque pas le thread appelant et garantit que les
     * composants sont créés dans le seul thread autorisé à les manipuler.
     */
    public static void main(String[] args) {
        // Look and Feel système AVANT la création du moindre composant (§1.7.2)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // On garde le Look and Feel par défaut : l'application reste utilisable.
            System.err.println("Look and Feel système indisponible, on garde le défaut : " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
    }

    /* ================================================================== */
    /* 2. LE MODÈLE MÉTIER                                                 */
    /* ================================================================== */

    /** Un étudiant. Objet immuable : aucun setter, tout passe par le constructeur. */
    static final class Etudiant {

        private final int id;
        private final String nom;
        private final String prenom;
        private final String filiere;
        private final String niveau;
        private final int age;

        Etudiant(int id, String nom, String prenom, String filiere, String niveau, int age) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.filiere = filiere;
            this.niveau = niveau;
            this.age = age;
        }

        int getId()        { return id; }
        String getNom()    { return nom; }
        String getPrenom() { return prenom; }
        String getFiliere(){ return filiere; }
        String getNiveau() { return niveau; }
        int getAge()       { return age; }

        /** Utilisé par les listes et les messages d'erreur (§1.10.2). */
        @Override
        public String toString() {
            return prenom + " " + nom.toUpperCase() + " — " + niveau;
        }
    }

    /* ================================================================== */
    /* 3. LE MODÈLE DE TABLE (§1.11.2)                                     */
    /* ================================================================== */

    /**
     * Modèle du JTable : il étend {@code AbstractTableModel}, donc il porte
     * réellement les données au lieu de les stocker en texte.
     *
     * <p>Conséquence directe : {@code getColumnClass} renvoie le vrai type de
     * chaque colonne, ce qui rend le tri correct sur l'âge (numérique) et non
     * alphabétique.</p>
     */
    static final class ModeleEtudiants extends AbstractTableModel {

        private static final long serialVersionUID = 1L;

        private static final String[] COLONNES =
                { "Id", "Nom", "Prénom", "Filière", "Niveau", "Âge" };

        private final java.util.List<Etudiant> etudiants = new java.util.ArrayList<>();

        @Override public int getRowCount()    { return etudiants.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int colonne) { return COLONNES[colonne]; }

        /**
         * LE point qui rend le tri correct. Sans cette méthode, tout serait
         * comparé comme du texte : « 10 » se classerait avant « 9 ».
         */
        @Override
        public Class<?> getColumnClass(int colonne) {
            return colonne == 0 || colonne == 5 ? Integer.class : String.class;
        }

        /** Aucune cellule n'est modifiable directement au double-clic. */
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }

        @Override
        public Object getValueAt(int ligne, int colonne) {
            Etudiant e = etudiants.get(ligne);
            switch (colonne) {
                case 0:  return Integer.valueOf(e.getId());
                case 1:  return e.getNom();
                case 2:  return e.getPrenom();
                case 3:  return e.getFiliere();
                case 4:  return e.getNiveau();
                case 5:  return Integer.valueOf(e.getAge());
                default: return null;
            }
        }

        /* ---- Opérations de données : elles notifient TOUJOURS la vue ---- */

        void remplacerTout(java.util.List<Etudiant> nouvelles) {
            etudiants.clear();
            etudiants.addAll(nouvelles);
            fireTableDataChanged();
        }

        Etudiant getEtudiant(int ligneModele) {
            return etudiants.get(ligneModele);
        }

        int taille() {
            return etudiants.size();
        }

        /** Répartition par niveau, pour le panneau de statistiques (§1.8). */
        int compterNiveau(String niveau) {
            int n = 0;
            for (Etudiant e : etudiants) {
                if (niveau.equals(e.getNiveau())) n++;
            }
            return n;
        }
    }

    /* ================================================================== */
    /* 4. LE « DÉPÔT » EN MÉMOIRE                                          */
    /* ================================================================== */

    /**
     * Couche de stockage. Elle est isolée pour que le passage à JDBC
     * (chapitre 3) ne demande de changer QUE cette classe.
     * L'interface graphique ne connaît que ses trois méthodes.
     */
    static final class DepotMemoire {

        private final java.util.List<Etudiant> donnees = new java.util.ArrayList<>();
        private int prochainId = 1;

        DepotMemoire() {
            // Jeu de démonstration : des valeurs fictives, jamais de données réelles
            ajouter("Koffi", "Ama", "Génie logiciel", "Licence 3", 21);
            ajouter("Dossou", "Jean", "Génie logiciel", "Master 1", 24);
            ajouter("Adjovi", "Fatou", "Systèmes d'information", "Licence 2", 20);
            ajouter("Sossou", "Kossi", "Réseaux et télécoms", "Master 2", 26);
            ajouter("Hounkpe", "Akouavi", "Systèmes d'information", "Licence 1", 18);
            ajouter("Agbeko", "Yao", "Réseaux et télécoms", "Licence 3", 22);
        }

        java.util.List<Etudiant> listerTous() {
            return new java.util.ArrayList<>(donnees);
        }

        Etudiant ajouter(String nom, String prenom, String filiere, String niveau, int age) {
            Etudiant e = new Etudiant(prochainId++, nom, prenom, filiere, niveau, age);
            donnees.add(e);
            return e;
        }

        boolean supprimer(int id) {
            return donnees.removeIf(e -> e.getId() == id);
        }
    }

    /* ================================================================== */
    /* 5. LE PANNEAU DE STATISTIQUES (§1.8)                                */
    /* ================================================================== */

    /**
     * Panneau dessiné à la main avec {@code paintComponent}.
     *
     * <p>Deux choix conformes au cours :</p>
     * <ul>
     *   <li>les couleurs et les libellés sont des CHAMPS (créés une fois), pas des
     *       variables locales recréées à chaque cycle de peinture ;</li>
     *   <li>le dessin est proportionnel à {@code getWidth()}/{@code getHeight()},
     *       donc il reste correct quand la fenêtre est redimensionnée.</li>
     * </ul>
     */
    static final class PanneauStatistiques extends JPanel {

        private static final long serialVersionUID = 1L;

        private static final String[] NIVEAUX =
                { "Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2" };

        private static final Color[] COULEURS = {
                new Color(0xA9, 0xCD, 0xF0),
                new Color(0x7F, 0xB3, 0xE6),
                new Color(0x4A, 0x9B, 0xE0),
                new Color(0x25, 0x78, 0xC4),
                new Color(0x1E, 0x5F, 0x9E)
        };

        private final transient ModeleEtudiants modele;

        PanneauStatistiques(ModeleEtudiants modele) {
            this.modele = modele;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(360, 260));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }

        /** Appelé par la fenêtre après toute modification des données. */
        void rafraichir() {
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            // OBLIGATOIRE en premier : efface le fond et évite l'accumulation
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            int largeur = getWidth();
            int hauteur = getHeight();

            int margeG = 46, margeD = 16, margeHaut = 34, margeBas = 30;
            int zoneL = largeur - margeG - margeD;
            int zoneH = hauteur - margeHaut - margeBas;

            // Titre
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
            g2.setColor(new Color(0x14, 0x30, 0x4D));
            g2.drawString("Répartition par niveau", margeG, 20);

            if (zoneL <= 0 || zoneH <= 0) {
                return;   // fenêtre trop petite : on ne dessine pas
            }

            int maxi = 1;
            for (String n : NIVEAUX) {
                maxi = Math.max(maxi, modele.compterNiveau(n));
            }

            // Axes : ligne de base et ligne verticale
            g2.setColor(new Color(0xC9, 0xD2, 0xDC));
            g2.drawLine(margeG, margeHaut + zoneH, margeG + zoneL, margeHaut + zoneH);
            g2.drawLine(margeG, margeHaut, margeG, margeHaut + zoneH);

            int n = NIVEAUX.length;
            int largeurBarre = Math.max(6, (int) (zoneL * 0.55 / n));
            int ecart = Math.max(2, (zoneL - largeurBarre * n) / (n + 1));

            g2.setFont(getFont().deriveFont(Font.PLAIN, 10f));
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < n; i++) {
                int valeur = modele.compterNiveau(NIVEAUX[i]);
                int h = (int) ((double) valeur / maxi * (zoneH - 16));
                int x = margeG + ecart + i * (largeurBarre + ecart);
                int y = margeHaut + zoneH - h;

                g2.setColor(COULEURS[i]);
                g2.fillRect(x, y, largeurBarre, h);

                // Valeur au-dessus de la barre
                String val = String.valueOf(valeur);
                g2.setColor(new Color(0x16, 0x20, 0x2B));
                g2.drawString(val, x + (largeurBarre - fm.stringWidth(val)) / 2, y - 4);

                // Étiquette sous l'axe, abrégée pour tenir en largeur
                String etiq = NIVEAUX[i].replace("Licence", "L").replace("Master", "M");
                g2.drawString(etiq, x + (largeurBarre - fm.stringWidth(etiq)) / 2,
                              margeHaut + zoneH + 14);
            }
        }
    }

    /* ================================================================== */
    /* 6. LE FORMULAIRE DE SAISIE (§1.6.6, §1.9, §1.10, §1.14)             */
    /* ================================================================== */

    /**
     * Formulaire d'ajout, construit en {@code GridBagLayout}.
     *
     * <p>La fabrique {@link #ajouter} crée un {@code GridBagConstraints} NEUF à
     * chaque appel : c'est le moyen le plus sûr d'éviter le piège de la
     * réinitialisation oubliée, signalé au §1.6.6.</p>
     */
    static final class FormulaireEtudiant extends JPanel {

        private static final long serialVersionUID = 1L;

        private static final Border BORDURE_NORMALE =
                BorderFactory.createLineBorder(new Color(0x99, 0xA5, 0xB2), 1);
        private static final Border BORDURE_ERREUR =
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xB4, 0x23, 0x2F), 2),
                        BorderFactory.createEmptyBorder(1, 1, 1, 1));

        private final JTextField champNom      = new JTextField(18);
        private final JTextField champPrenom   = new JTextField(18);
        private final JComboBox<String> champFiliere = new JComboBox<>(new String[]{
                "", "Génie logiciel", "Systèmes d'information", "Réseaux et télécoms"
        });
        private final JComboBox<String> champNiveau = new JComboBox<>(new String[]{
                "", "Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2"
        });
        private final JSpinner champAge = new JSpinner(new SpinnerNumberModel(20, 16, 120, 1));
        private final JRadioButton sexeM = new JRadioButton("Masculin", true);
        private final JRadioButton sexeF = new JRadioButton("Féminin");
        private final JCheckBox boursier = new JCheckBox("Boursier");
        private final JLabel messageErreur = new JLabel(" ");

        FormulaireEtudiant() {
            setLayout(new GridBagLayout());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder("Nouvel étudiant"),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            setBackground(Color.WHITE);

            int y = 0;
            ajouter(new JLabel("Nom :"),        0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(champNom,                   1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(new JLabel("Prénom :"),     0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(champPrenom,                1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(new JLabel("Filière :"),    0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(champFiliere,               1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(new JLabel("Niveau :"),     0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(champNiveau,                1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(new JLabel("Âge :"),        0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(champAge,                   1, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.WEST);
            y++;

            // Groupe de boutons radio : exclusivité uniquement (§1.10.1)
            ButtonGroup groupeSexe = new ButtonGroup();
            groupeSexe.add(sexeM);
            groupeSexe.add(sexeF);

            JPanel ligneSexe = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            ligneSexe.setOpaque(false);
            ligneSexe.add(sexeM);   // ET affichage dans le panneau
            ligneSexe.add(sexeF);

            ajouter(new JLabel("Sexe :"),       0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(ligneSexe,                  1, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.WEST);
            y++;

            ajouter(new JLabel(""),             0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.WEST);
            ajouter(boursier,                   1, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.WEST);
            y++;

            messageErreur.setForeground(new Color(0xB4, 0x23, 0x2F));
            ajouter(messageErreur,              0, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = y; c.gridwidth = 2;
            c.weightx = 1.0; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(4, 4, 4, 4);
            remove(messageErreur);
            add(messageErreur, c);
        }

        /**
         * Fabrique de contraintes : l'objet est NEUF à chaque appel, donc aucune
         * valeur ne peut « fuiter » d'un composant au suivant.
         */
        private void ajouter(Component composant, int x, int y,
                             double weightx, int fill, int anchor) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = x;
            c.gridy = y;
            c.weightx = weightx;
            c.weighty = 0;
            c.gridwidth = 1;
            c.fill = fill;
            c.anchor = anchor;
            c.insets = new Insets(4, 4, 4, 4);
            add(composant, c);
        }

        /**
         * Valide l'ensemble du formulaire (§1.14).
         *
         * <p>Les trois règles du cours sont appliquées : message précis, focus sur
         * le premier champ fautif, bordure colorée ET texte explicatif.</p>
         *
         * @return {@code true} si tout est correct, {@code false} sinon
         */
        boolean valider() {
            marquer(champNom, false);
            marquer(champPrenom, false);
            marquer(champFiliere, false);
            marquer(champNiveau, false);

            java.util.List<JComponent> fautifs = new java.util.ArrayList<>();
            StringBuilder messages = new StringBuilder();

            String nom = champNom.getText().trim();
            if (nom.length() < 2) {
                marquer(champNom, true);
                fautifs.add(champNom);
                ajouterMessage(messages, "Le nom doit contenir au moins 2 caractères.");
            }

            String prenom = champPrenom.getText().trim();
            if (prenom.length() < 2) {
                marquer(champPrenom, true);
                fautifs.add(champPrenom);
                ajouterMessage(messages, "Le prénom doit contenir au moins 2 caractères.");
            }

            if (champFiliere.getSelectedIndex() <= 0) {
                marquer(champFiliere, true);
                fautifs.add(champFiliere);
                ajouterMessage(messages, "Choisissez une filière dans la liste.");
            }

            if (champNiveau.getSelectedIndex() <= 0) {
                marquer(champNiveau, true);
                fautifs.add(champNiveau);
                ajouterMessage(messages, "Choisissez un niveau dans la liste.");
            }

            if (fautifs.isEmpty()) {
                messageErreur.setText(" ");
                return true;
            }

            messageErreur.setText("<html>" + messages + "</html>");

            // Focus sur le PREMIER champ fautif, dans l'ordre de lecture
            JComponent premier = fautifs.get(0);
            SwingUtilities.invokeLater(premier::requestFocusInWindow);
            return false;
        }

        /** Bordure d'erreur + couleur ET texte (jamais la couleur seule). */
        private void marquer(JComponent composant, boolean enErreur) {
            composant.setBorder(enErreur ? BORDURE_ERREUR : BORDURE_NORMALE);
        }

        private void ajouterMessage(StringBuilder sb, String message) {
            if (sb.length() > 0) {
                sb.append("<br>");
            }
            sb.append("• ").append(message);
        }

        /** Remet le formulaire à son état initial après un ajout réussi. */
        void reinitialiser() {
            champNom.setText("");
            champPrenom.setText("");
            champFiliere.setSelectedIndex(0);
            champNiveau.setSelectedIndex(0);
            champAge.setValue(Integer.valueOf(20));
            sexeM.setSelected(true);
            boursier.setSelected(false);
            messageErreur.setText(" ");
            marquer(champNom, false);
            marquer(champPrenom, false);
            marquer(champFiliere, false);
            marquer(champNiveau, false);
            champNom.requestFocusInWindow();
        }

        Etudiant versEtudiant(DepotMemoire depot) {
            return depot.ajouter(
                    champNom.getText().trim(),
                    champPrenom.getText().trim(),
                    (String) champFiliere.getSelectedItem(),
                    (String) champNiveau.getSelectedItem(),
                    ((Integer) champAge.getValue()).intValue());
        }
    }

    /* ================================================================== */
    /* 7. LA FENÊTRE PRINCIPALE                                            */
    /* ================================================================== */

    /** Assemblage général : menus, barre d'outils, split, onglets, barre d'état. */
    static final class FenetrePrincipale extends JFrame {

        private static final long serialVersionUID = 1L;

        private static final String ECRAN_LISTE = "LISTE";
        private static final String ECRAN_DESSIN = "DESSIN";

        private final DepotMemoire depot = new DepotMemoire();
        private final ModeleEtudiants modele = new ModeleEtudiants();

        private final JTable table = new JTable(modele);
        private final JTextField champRecherche = new JTextField(16);
        private final JLabel barreStatut = new JLabel("Prêt");
        private final PanneauStatistiques panneauStats = new PanneauStatistiques(modele);
        private final JTabbedPane onglets = new JTabbedPane();
        private final javax.swing.table.TableRowSorter<ModeleEtudiants> trieur =
                new javax.swing.table.TableRowSorter<>(modele);

        private final FormulaireEtudiant formulaire = new FormulaireEtudiant();

        /* Actions partagées menu / barre d'outils (§1.12) */
        private final Action actionAjouter;
        private final Action actionSupprimer;
        private final Action actionAPropos;
        private final Action actionQuitter;

        FenetrePrincipale() {
            super("Gestion des étudiants — chapitre 1 (Swing)");

            // Ordre imposé par le cours (§1.4.1)
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new GestionFermeture());

            actionAjouter   = creerActionAjouter();
            actionSupprimer = creerActionSupprimer();
            actionAPropos   = creerActionAPropos();
            actionQuitter   = creerActionQuitter();

            setJMenuBar(creerBarreDeMenus());
            add(creerBarreOutils(), BorderLayout.NORTH);
            add(creerCorps(),       BorderLayout.CENTER);
            add(creerBarreStatut(), BorderLayout.SOUTH);

            // Raccourci clavier global : Ctrl+F place le curseur dans la recherche
            JRootPane racine = getRootPane();
            racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                  .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusRecherche");
            racine.getActionMap().put("focusRecherche", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    champRecherche.requestFocusInWindow();
                    champRecherche.selectAll();
                }
            });

            chargerDonnees();
            installerTriEtFiltre();
            installerEcouteursTable();

            setSize(1040, 640);
            setMinimumSize(new Dimension(820, 520));
            setLocationRelativeTo(null);
            // setVisible(true) est appelé par main(), en DERNIER
        }

        /* ---------------- Assemblage ---------------- */

        private JComponent creerCorps() {
            // Panneau gauche en BoxLayout : la colonne latérale (§1.6.4)
            JPanel gauche = new JPanel();
            gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));
            gauche.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            gauche.setPreferredSize(new Dimension(340, 0));

            JLabel titre = new JLabel("Fiche étudiant");
            titre.setFont(titre.getFont().deriveFont(Font.BOLD, 14f));
            titre.setAlignmentX(Component.LEFT_ALIGNMENT);
            gauche.add(titre);
            gauche.add(Box.createVerticalStrut(8));

            formulaire.setAlignmentX(Component.LEFT_ALIGNMENT);
            gauche.add(formulaire);
            gauche.add(Box.createVerticalStrut(10));

            JButton btnValider = new JButton("Enregistrer l'étudiant");
            btnValider.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnValider.addActionListener(e -> enregistrerEtudiant());
            gauche.add(btnValider);
            gauche.add(Box.createVerticalGlue());   // pousse le reste vers le haut

            // Zone centrale : deux « écrans » en CardLayout (§1.6.5)
            JPanel liste = new JPanel(new BorderLayout(0, 6));
            liste.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            liste.add(creerLigneRecherche(), BorderLayout.NORTH);
            liste.add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel dessin = new JPanel(new BorderLayout());
            dessin.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            dessin.add(panneauStats, BorderLayout.CENTER);

            onglets.addTab("Liste", liste);
            onglets.addTab("Statistiques", dessin);
            onglets.addChangeListener(e -> {
                // ChangeEvent : rafraîchir le dessin quand on ouvre l'onglet
                if (onglets.getSelectedIndex() == 1) {
                    panneauStats.rafraichir();
                }
            });

            // Séparation ajustable entre la colonne de saisie et les onglets (§1.5.3)
            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, onglets);
            split.setDividerLocation(350);
            split.setOneTouchExpandable(true);
            split.setBorder(null);
            return split;
        }

        private JComponent creerLigneRecherche() {
            JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            ligne.add(new JLabel("Rechercher :"));
            ligne.add(champRecherche);
            JButton effacer = new JButton("Effacer");
            effacer.addActionListener(e -> {
                champRecherche.setText("");
                champRecherche.requestFocusInWindow();
            });
            ligne.add(effacer);
            return ligne;
        }

        private JComponent creerBarreOutils() {
            JToolBar barre = new JToolBar();
            barre.setFloatable(false);
            barre.add(actionAjouter);
            barre.add(actionSupprimer);
            barre.addSeparator();
            barre.add(actionAPropos);
            return barre;
        }

        private JComponent creerBarreStatut() {
            JPanel p = new JPanel(new BorderLayout());
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xC9, 0xD2, 0xDC)),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            p.add(barreStatut, BorderLayout.WEST);
            JLabel version = new JLabel("Chapitre 1 — Swing");
            version.setForeground(new Color(0x6B, 0x76, 0x83));
            p.add(version, BorderLayout.EAST);
            return p;
        }

        private JMenuBar creerBarreDeMenus() {
            JMenuBar barre = new JMenuBar();

            JMenu menuFichier = new JMenu("Fichier");
            menuFichier.add(actionAjouter);
            menuFichier.add(actionSupprimer);
            menuFichier.addSeparator();
            menuFichier.add(actionQuitter);
            barre.add(menuFichier);

            JMenu menuAide = new JMenu("Aide");
            menuAide.add(actionAPropos);
            barre.add(menuAide);

            return barre;
        }

        /* ---------------- Les Actions (§1.12) ---------------- */

        private Action creerActionAjouter() {
            Action a = new AbstractAction("Ajouter") {
                @Override public void actionPerformed(ActionEvent e) {
                    ouvrirDialogueAjout();
                }
            };
            a.putValue(Action.SHORT_DESCRIPTION, "Ajouter un étudiant (Ctrl+N)");
            a.putValue(Action.ACCELERATOR_KEY,
                    KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
            return a;
        }

        private Action creerActionSupprimer() {
            Action a = new AbstractAction("Supprimer") {
                @Override public void actionPerformed(ActionEvent e) {
                    supprimerSelection();
                }
            };
            a.putValue(Action.SHORT_DESCRIPTION, "Supprimer l'étudiant sélectionné (Suppr)");
            a.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
            a.setEnabled(false);   // désactivée tant qu'aucune ligne n'est sélectionnée
            return a;
        }

        private Action creerActionAPropos() {
            Action a = new AbstractAction("À propos") {
                @Override public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(FenetrePrincipale.this,
                            "Gestion des étudiants — programme intégrateur du chapitre 1.\n\n"
                          + "Illustration de Swing : conteneurs, layouts, dessin,\n"
                          + "JTable, menus, dialogues et validation.\n\n"
                          + "Les données sont fictives et conservées en mémoire.",
                            "À propos",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            };
            a.putValue(Action.SHORT_DESCRIPTION, "Informations sur l'application");
            return a;
        }

        private Action creerActionQuitter() {
            Action a = new AbstractAction("Quitter") {
                @Override public void actionPerformed(ActionEvent e) {
                    confirmerEtQuitter();
                }
            };
            a.putValue(Action.ACCELERATOR_KEY,
                    KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
            a.putValue(Action.SHORT_DESCRIPTION, "Quitter l'application (Ctrl+Q)");
            return a;
        }

        /* ---------------- Données et table ---------------- */

        private void chargerDonnees() {
            modele.remplacerTout(depot.listerTous());
            barreStatut.setText(modele.taille() + " étudiant(s) enregistré(s)");
            panneauStats.rafraichir();
        }

        private void installerTriEtFiltre() {
            table.setRowSorter(trieur);
            table.setRowHeight(24);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            int[] largeurs = { 50, 130, 130, 190, 100, 60 };
            for (int i = 0; i < largeurs.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
            }

            // Renderer : mettre en évidence les Master (§1.11.3)
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object valeur,
                        boolean selectionne, boolean focus, int ligne, int colonne) {
                    Component c = super.getTableCellRendererComponent(
                            t, valeur, selectionne, focus, ligne, colonne);
                    if (!selectionne) {
                        int ligneModele = t.convertRowIndexToModel(ligne);
                        String niveau = (String) t.getModel().getValueAt(ligneModele, 4);
                        if (niveau != null && niveau.startsWith("Master")) {
                            c.setBackground(new Color(0xDB, 0xEA, 0xFB));
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    }
                    return c;
                }
            });

            // Filtre en direct sur la frappe (DocumentEvent : chapitre 2, ici en bref)
            champRecherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
                @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
                @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
            });
        }

        private void filtrer() {
            String texte = champRecherche.getText().trim();
            if (texte.isEmpty()) {
                trieur.setRowFilter(null);
            } else {
                // (?i) : insensible à la casse ; Pattern.quote : neutralise les caractères spéciaux
                trieur.setRowFilter(javax.swing.RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(texte)));
            }
            barreStatut.setText(modele.taille() + " étudiant(s) — " + table.getRowCount() + " affiché(s)");
        }

        private void installerEcouteursTable() {
            // Activation contextuelle de l'action Supprimer (principe de prévention)
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    actionSupprimer.setEnabled(table.getSelectedRow() != -1);
                }
            });
        }

        /* ---------------- Opérations ---------------- */

        private void enregistrerEtudiant() {
            if (!formulaire.valider()) {
                barreStatut.setText("Formulaire incomplet : corrigez les champs signalés.");
                return;
            }
            Etudiant e = formulaire.versEtudiant(depot);
            chargerDonnees();
            formulaire.reinitialiser();
            barreStatut.setText("Étudiant ajouté : " + e);
            JOptionPane.showMessageDialog(this,
                    "L'étudiant a été enregistré.",
                    "Enregistrement effectué", JOptionPane.INFORMATION_MESSAGE);
        }

        private void ouvrirDialogueAjout() {
            DialogueAjout dialogue = new DialogueAjout(this, depot);
            dialogue.setVisible(true);                 // bloque : la boîte est modale
            if (dialogue.isValide()) {
                chargerDonnees();
                barreStatut.setText("Étudiant ajouté via la boîte de dialogue.");
            }
        }

        private void supprimerSelection() {
            int ligneVue = table.getSelectedRow();
            if (ligneVue == -1) {
                JOptionPane.showMessageDialog(this,
                        "Sélectionnez d'abord une ligne dans le tableau.",
                        "Aucune sélection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ⭐ LA CONVERSION INDISPENSABLE (§1.11.4) : le tri est actif
            int ligneModele = table.convertRowIndexToModel(ligneVue);
            Etudiant cible = modele.getEtudiant(ligneModele);

            int reponse = JOptionPane.showConfirmDialog(this,
                    "Supprimer définitivement " + cible + " ?\n\nCette action est irréversible.",
                    "Confirmation de suppression",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (reponse != JOptionPane.YES_OPTION) {
                barreStatut.setText("Suppression annulée.");
                return;
            }

            depot.supprimer(cible.getId());
            chargerDonnees();
            actionSupprimer.setEnabled(false);
            barreStatut.setText("Étudiant supprimé : " + cible);
        }

        private void confirmerEtQuitter() {
            // DO_NOTHING_ON_CLOSE prend tout son sens ici : c'est nous qui décidons
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Quitter l'application ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (reponse == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        }

        /** Écouteur de fermeture par la croix de la fenêtre. */
        private final class GestionFermeture extends WindowAdapter {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmerEtQuitter();
            }
        }
    }

    /* ================================================================== */
    /* 8. LA BOÎTE DE DIALOGUE PERSONNALISÉE (§1.13.3)                     */
    /* ================================================================== */

    /**
     * Boîte de dialogue modale de saisie rapide.
     *
     * <p>Elle ne fait rien elle-même : elle expose un booléen {@code valide} et
     * des accesseurs, et c'est l'appelant qui agit. C'est ce motif qui la rend
     * réutilisable.</p>
     */
    static final class DialogueAjout extends JDialog {

        private static final long serialVersionUID = 1L;

        private final JTextField nom = new JTextField(18);
        private final JTextField prenom = new JTextField(18);
        private final JComboBox<String> filiere = new JComboBox<>(new String[]{
                "Génie logiciel", "Systèmes d'information", "Réseaux et télécoms"
        });
        private final JComboBox<String> niveau = new JComboBox<>(new String[]{
                "Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2"
        });
        private final JSpinner age = new JSpinner(new SpinnerNumberModel(20, 16, 120, 1));
        private final JLabel erreur = new JLabel(" ");

        private final transient DepotMemoire depot;
        private boolean valide = false;

        DialogueAjout(JFrame parent, DepotMemoire depot) {
            super(parent, "Ajout rapide d'un étudiant", true);   // true = modale
            this.depot = depot;

            setLayout(new BorderLayout(10, 10));
            ((JComponent) getContentPane()).setBorder(
                    BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JPanel form = new JPanel(new GridBagLayout());
            int y = 0;
            ajouter(form, new JLabel("Nom :"),    0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(form, nom,                    1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(form, new JLabel("Prénom :"), 0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(form, prenom,                 1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(form, new JLabel("Filière :"),0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(form, filiere,                1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(form, new JLabel("Niveau :"), 0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(form, niveau,                 1, y, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
            y++;
            ajouter(form, new JLabel("Âge :"),    0, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.EAST);
            ajouter(form, age,                    1, y, 0,   GridBagConstraints.NONE,       GridBagConstraints.WEST);

            erreur.setForeground(new Color(0xB4, 0x23, 0x2F));

            JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            JButton ok = new JButton("Enregistrer");
            JButton annuler = new JButton("Annuler");
            ok.addActionListener(e -> validerEtFermer());
            annuler.addActionListener(e -> setVisible(false));
            bas.add(ok);
            bas.add(annuler);

            JPanel centre = new JPanel(new BorderLayout(0, 6));
            centre.add(form, BorderLayout.CENTER);
            centre.add(erreur, BorderLayout.SOUTH);

            add(centre, BorderLayout.CENTER);
            add(bas, BorderLayout.SOUTH);

            pack();
            setLocationRelativeTo(parent);
            nom.requestFocusInWindow();
        }

        private void ajouter(JPanel p, Component composant, int x, int y,
                             double weightx, int fill, int anchor) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = x; c.gridy = y;
            c.weightx = weightx;
            c.fill = fill;
            c.anchor = anchor;
            c.insets = new Insets(4, 4, 4, 4);
            p.add(composant, c);
        }

        private void validerEtFermer() {
            if (nom.getText().trim().length() < 2) {
                erreur.setText("Le nom doit contenir au moins 2 caractères.");
                nom.requestFocusInWindow();
                return;
            }
            if (prenom.getText().trim().length() < 2) {
                erreur.setText("Le prénom doit contenir au moins 2 caractères.");
                prenom.requestFocusInWindow();
                return;
            }
            depot.ajouter(nom.getText().trim(), prenom.getText().trim(),
                          (String) filiere.getSelectedItem(),
                          (String) niveau.getSelectedItem(),
                          ((Integer) age.getValue()).intValue());
            valide = true;
            setVisible(false);
        }

        boolean isValide() {
            return valide;
        }
    }

    /** Constructeur privé : cette classe n'est qu'un conteneur de classes imbriquées. */
    private GestionEtudiantsSwing() {
    }
}
