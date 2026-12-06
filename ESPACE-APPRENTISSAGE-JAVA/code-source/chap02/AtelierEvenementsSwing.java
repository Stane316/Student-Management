package espace.chap02;

/*
 * ============================================================================
 *  AtelierEvenementsSwing.java
 *  Programme intégrateur du CHAPITRE 2 — Gestion des événements Java
 *  ---------------------------------------------------------------------------
 *  Un seul fichier, sans dépendance, compilable avec le JDK 11 :
 *
 *      javac -encoding UTF-8 -Xlint:all -d build AtelierEvenementsSwing.java
 *      java -cp build espace.chap02.AtelierEvenementsSwing
 *
 *  Ce programme met en œuvre TOUS les événements du chapitre :
 *    §2.1  modèle par délégation (source → événement → écouteur)
 *    §2.2  quatre façons d'écrire un ActionListener
 *    §2.3  tableau des événements et informations d'un ActionEvent
 *    §2.4  adapters (MouseAdapter, WindowAdapter, FocusAdapter)
 *    §2.5  souris : MouseListener + MouseMotionListener
 *    §2.6  clavier : KeyListener (et sa limite) → Key Bindings
 *    §2.7  ItemEvent, ListSelectionEvent, DocumentEvent, ChangeEvent
 *    §2.8  Actions partagées (AbstractAction)
 *    §2.9  Timer et SwingWorker
 *    §2.10 bonnes pratiques : aucun accès aux données dans un écouteur
 *
 *  Chaque classe porte, dans son en-tête, les sections du cours qu'elle illustre.
 * ============================================================================
 */

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

public final class AtelierEvenementsSwing {

    /** Rayon de référence du dessin, en pixels logiques. */
    static final String VERSION = "1.0";

    private AtelierEvenementsSwing() {
        // classe d'entrée : pas d'instance
    }

    /**
     * Point d'entrée unique.
     *
     * §1.4.2 / §2.1 : toute la construction de l'interface passe par l'EDT.
     * Le Look and Feel est choisi AVANT la création du premier composant.
     */
    public static void main(String[] args) {
        // §1.7.2 repris ici : le L&F doit être installé avant tout composant.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            // On ne masque pas l'échec : on le trace et on continue avec le L&F par défaut.
            System.err.println("Look and Feel système indisponible : " + ex.getMessage());
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FenetrePrincipale().setVisible(true);
            }
        });
    }

    /* ========================================================================
     *  MODÈLE MÉTIER — aucune connaissance de Swing
     * ===================================================================== */

    /**
     * Étudiant : objet de valeur immuable.
     * Aucune méthode ici ne touche à l'interface.
     */
    static final class Etudiant {
        private final int id;
        private final String nom;
        private final String prenom;
        private final String filiere;
        private final double moyenne;

        Etudiant(int id, String nom, String prenom, String filiere, double moyenne) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.filiere = filiere;
            this.moyenne = moyenne;
        }

        int getId() { return id; }
        String getNom() { return nom; }
        String getPrenom() { return prenom; }
        String getFiliere() { return filiere; }
        double getMoyenne() { return moyenne; }

        /**
         * Mention calculée selon la règle du TP 2.5 (PDF p. 81) :
         * < 10 Ajourné · 10-12 Passable · 12-14 Assez bien · 14-16 Bien · ≥ 16 Très bien.
         */
        String getMention() {
            if (moyenne < 10) return "Ajourné";
            if (moyenne < 12) return "Passable";
            if (moyenne < 14) return "Assez bien";
            if (moyenne < 16) return "Bien";
            return "Très bien";
        }

        @Override
        public String toString() {
            return nom + " " + prenom + " (" + filiere + ")";
        }
    }

    /**
     * Dépôt en mémoire — c'est la « classe de service » du §2.10.
     * Les écouteurs l'appellent ; ils ne manipulent jamais directement la liste.
     */
    static final class DepotMemoire {
        private final List<Etudiant> etudiants = new ArrayList<>();
        private int prochainId = 1;

        DepotMemoire() {
            ajouter("AGBO", "Marie", "Génie logiciel", 14.5);
            ajouter("DOSSOU", "Jean", "Génie logiciel", 9.75);
            ajouter("HOUNKPATIN", "Awa", "Systèmes d'info.", 16.25);
            ajouter("ADJOVI", "Falou", "Réseaux", 11.0);
            ajouter("SOSSOU", "Kossi", "Génie logiciel", 12.5);
            ajouter("KOFFI", "Ana", "Réseaux", 18.0);
        }

        /** Ajoute et renvoie l'étudiant créé, avec son identifiant définitif. */
        Etudiant ajouter(String nom, String prenom, String filiere, double moyenne) {
            Etudiant e = new Etudiant(prochainId++, nom, prenom, filiere, moyenne);
            etudiants.add(e);
            return e;
        }

        List<Etudiant> tous() {
            return new ArrayList<>(etudiants);
        }

        int taille() {
            return etudiants.size();
        }

        Etudiant parId(int id) {
            for (Etudiant e : etudiants) {
                if (e.getId() == id) return e;
            }
            return null;
        }

        boolean supprimer(int id) {
            for (int i = 0; i < etudiants.size(); i++) {
                if (etudiants.get(i).getId() == id) {
                    etudiants.remove(i);
                    return true;
                }
            }
            return false;
        }

        double moyenneGenerale() {
            if (etudiants.isEmpty()) return 0.0;
            double somme = 0.0;
            for (Etudiant e : etudiants) somme += e.getMoyenne();
            return somme / etudiants.size();
        }

        /** Compte les étudiants dont la moyenne atteint le seuil. */
        int compterAdmis() {
            int n = 0;
            for (Etudiant e : etudiants) if (e.getMoyenne() >= 10) n++;
            return n;
        }
    }

    /* ========================================================================
     *  MODÈLE DE TABLE — la source du ListSelectionEvent
     * ===================================================================== */

    /**
     * §2.7.2 : le ListSelectionListener observe la SÉLECTION de la vue, mais les
     * données vivent ici. Trois méthodes abstraites suffisent ; getColumnClass
     * et isCellEditable sont les deux surcharges qui changent tout.
     */
    static final class ModeleEtudiants extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLONNES = { "Id", "Nom", "Prénom", "Filière", "Moyenne", "Mention" };

        private final transient DepotMemoire depot;
        private List<Etudiant> lignes;

        ModeleEtudiants(DepotMemoire depot) {
            this.depot = depot;
            this.lignes = depot.tous();
        }

        /** À appeler après toute modification du dépôt, sinon la table reste figée. */
        void rafraichir() {
            lignes = depot.tous();
            fireTableDataChanged();
        }

        Etudiant etudiantEn(int ligneModele) {
            return lignes.get(ligneModele);
        }

        @Override
        public int getRowCount() {
            return lignes.size();
        }

        @Override
        public int getColumnCount() {
            return COLONNES.length;
        }

        @Override
        public String getColumnName(int colonne) {
            return COLONNES[colonne];
        }

        @Override
        public Object getValueAt(int ligne, int colonne) {
            Etudiant e = lignes.get(ligne);
            switch (colonne) {
                case 0: return e.getId();
                case 1: return e.getNom();
                case 2: return e.getPrenom();
                case 3: return e.getFiliere();
                case 4: return e.getMoyenne();
                default: return e.getMention();
            }
        }

        /** Le type déclaré rend le tri NUMÉRIQUE correct sur les colonnes 0 et 4. */
        @Override
        public Class<?> getColumnClass(int colonne) {
            if (colonne == 0) return Integer.class;
            if (colonne == 4) return Double.class;
            return String.class;
        }

        /** Tableau en lecture seule : la modification passe par le formulaire. */
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    }

    /* ========================================================================
     *  JOURNAL D'ÉVÉNEMENTS — rendre visible ce qui se passe
     * ===================================================================== */

    /**
     * Un JTextArea non éditable qui horodate chaque événement reçu.
     * C'est l'outil de diagnostic du §2.3.1 : on VOIT quel écouteur s'est déclenché.
     *
     * Toutes les écritures passent par l'EDT : soit on y est déjà (un écouteur y
     * est exécuté), soit on y revient explicitement avec invokeLater.
     */
    static final class Journal extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JTextArea zone = new JTextArea(8, 40);
        private final JCheckBox traceSouris = new JCheckBox("Tracer les déplacements de souris", false);
        private final Runnable effacerAction;

        Journal() {
            super(new BorderLayout(0, 4));
            setBorder(BorderFactory.createTitledBorder("Journal des événements"));

            zone.setEditable(false);
            zone.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            zone.setLineWrap(true);
            zone.setWrapStyleWord(true);

            JButton effacer = new JButton("Effacer le journal");
            // §2.2.4 : lambda, forme la plus concise pour une action courte.
            effacerAction = new Runnable() {
                @Override public void run() { zone.setText(""); }
            };
            effacer.addActionListener(e -> effacerAction.run());

            JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            barre.add(effacer);
            barre.add(traceSouris);

            add(barre, BorderLayout.NORTH);
            add(new JScrollPane(zone), BorderLayout.CENTER);

            // On garde une trace de la préférence, utile aux écouteurs de souris.
            traceSouris.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    noter("ItemEvent", "trace souris = " + (e.getStateChange() == ItemEvent.SELECTED));
                }
            });
        }

        boolean tracerSouris() {
            return traceSouris.isSelected();
        }

        /** Ajoute une ligne préfixée par le type d'événement. */
        void noter(String type, String message) {
            if (!SwingUtilities.isEventDispatchThread()) {
                final String t = type;
                final String m = message;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override public void run() { noter(t, m); }
                });
                return;
            }
            zone.append(type + " — " + message + '\n');
            zone.setCaretPosition(zone.getDocument().getLength());
        }

        void noterAction(ActionEvent e) {
            noter("ActionEvent", "source=" + nomCourt(e.getSource())
                    + " · commande=\"" + e.getActionCommand() + "\""
                    + " · when=" + e.getWhen()
                    + " · modificateurs=" + e.getModifiers());
        }

        static String nomCourt(Object source) {
            return source == null ? "null" : source.getClass().getSimpleName();
        }
    }

    /* ========================================================================
     *  FORMULAIRE — DocumentEvent, FocusEvent, ItemEvent
     * ===================================================================== */

    /**
     * §2.7.3 : DocumentListener pour réagir à la frappe, sans bouton « Vérifier ».
     * §2.4   : FocusAdapter pour ne réagir qu'à la perte de focus.
     * §2.7.1 : ItemListener pour activer/désactiver un champ.
     *
     * Le formulaire ne modifie JAMAIS le dépôt lui-même : il publie un événement
     * applicatif (via le rappel `soumettre`) que la fenêtre traite (§2.10).
     */
    static final class PanneauFormulaire extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JTextField champNom = new JTextField(12);
        private final JTextField champPrenom = new JTextField(12);
        private final JComboBox<String> choixFiliere =
                new JComboBox<>(new String[] { "Génie logiciel", "Réseaux", "Systèmes d'info." });
        private final JTextField champMoyenne = new JTextField(5);
        private final JCheckBox caseBoursier = new JCheckBox("Boursier");
        private final JTextField champBourse = new JTextField(10);
        private final JButton boutonEnregistrer = new JButton("Enregistrer");
        private final JLabel indicateur = new JLabel(" ");

        private final transient Journal journal;

        /** Rappel fourni par la fenêtre : le formulaire ne connaît pas le dépôt. */
        interface Soumission {
            void enregistrer(String nom, String prenom, String filiere, double moyenne, String bourse);
        }

        PanneauFormulaire(Journal journal, final Soumission soumission) {
            super(new GridBagLayout());
            this.journal = journal;
            setBorder(BorderFactory.createTitledBorder("Nouvel étudiant"));

            champBourse.setEnabled(false);
            indicateur.setFont(indicateur.getFont().deriveFont(Font.PLAIN, 11f));
            indicateur.setForeground(new Color(0xC0, 0x39, 0x2B));

            /* ---- §2.7.3 : un seul écouteur, trois méthodes, sur le Document ---- */
            DocumentListener surveillance = new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { verifierEnDirect(e); }
                @Override public void removeUpdate(DocumentEvent e) { verifierEnDirect(e); }
                @Override public void changedUpdate(DocumentEvent e) { verifierEnDirect(e); }
            };
            champNom.getDocument().addDocumentListener(surveillance);
            champPrenom.getDocument().addDocumentListener(surveillance);
            champMoyenne.getDocument().addDocumentListener(surveillance);

            /* ---- §2.4 : FocusAdapter, une seule méthode sur cinq ---- */
            champNom.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    String v = champNom.getText().trim();
                    String majuscules = v.toUpperCase();
                    if (!v.equals(majuscules)) {
                        champNom.setText(majuscules);
                        journal.noter("FocusEvent", "nom passé en majuscules à la perte du focus");
                    } else {
                        journal.noter("FocusEvent", "focus perdu sur le champ Nom");
                    }
                }
            });

            /* ---- §2.7.1 : ItemListener sur la case à cocher ---- */
            caseBoursier.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    boolean actif = e.getStateChange() == ItemEvent.SELECTED;
                    champBourse.setEnabled(actif);
                    if (!actif) champBourse.setText("");
                    journal.noter("ItemEvent", "case Boursier " + (actif ? "cochée" : "décochée"));
                    verifierEnDirect(null);
                }
            });

            /* ---- §2.7.1 : ItemListener sur la liste déroulante ---- */
            choixFiliere.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        journal.noter("ItemEvent", "filière choisie : " + e.getItem());
                    }
                }
            });

            /* ---- §2.2.4 : lambda sur le bouton d'enregistrement ---- */
            boutonEnregistrer.setEnabled(false);
            boutonEnregistrer.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    journal.noterAction(e);
                    if (!estValide()) return;
                    String bourse = caseBoursier.isSelected() ? champBourse.getText().trim() : "";
                    soumission.enregistrer(
                            champNom.getText().trim(),
                            champPrenom.getText().trim(),
                            (String) choixFiliere.getSelectedItem(),
                            Double.parseDouble(champMoyenne.getText().trim().replace(',', '.')),
                            bourse);
                    reinitialiser();
                }
            });

            construire();
            verifierEnDirect(null);
        }

        /** Disposition en GridBagLayout : libellés fixes, champs extensibles (§1.6.6). */
        private void construire() {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(3, 4, 3, 4);
            c.anchor = GridBagConstraints.WEST;

            ajouterLigne(0, "Nom :", champNom, c);
            ajouterLigne(1, "Prénom :", champPrenom, c);
            ajouterLigne(2, "Filière :", choixFiliere, c);
            ajouterLigne(3, "Moyenne :", champMoyenne, c);

            c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
            c.fill = GridBagConstraints.NONE; c.weightx = 0;
            add(caseBoursier, c);

            c.gridy = 5; c.gridwidth = 1; c.gridx = 0; c.anchor = GridBagConstraints.EAST;
            add(new JLabel("N° bourse :"), c);
            c.gridx = 1; c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
            add(champBourse, c);

            c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
            c.fill = GridBagConstraints.NONE; c.weightx = 0;
            add(boutonEnregistrer, c);

            c.gridy = 7; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
            add(indicateur, c);

            // Contrainte de remplissage vertical pour que le panneau ne s'étire pas.
            c.gridy = 8; c.weighty = 1.0; c.fill = GridBagConstraints.BOTH;
            add(Box.createGlue(), c);
        }

        private void ajouterLigne(int ligne, String libelle, JComponent champ, GridBagConstraints c) {
            c.gridx = 0; c.gridy = ligne; c.gridwidth = 1;
            c.fill = GridBagConstraints.NONE; c.weightx = 0;
            add(new JLabel(libelle), c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
            add(champ, c);
        }

        /** Un seul point de vérité pour la validité — appelé à chaque frappe. */
        private boolean estValide() {
            return nomValide() && prenomValide() && moyenneValide() && bourseValide();
        }

        private boolean nomValide() {
            String v = champNom.getText().trim();
            return v.length() >= 2 && v.matches("[A-Za-zÀ-ÿ' -]+");
        }

        private boolean prenomValide() {
            String v = champPrenom.getText().trim();
            return v.length() >= 2 && v.matches("[A-Za-zÀ-ÿ' -]+");
        }

        private boolean moyenneValide() {
            String v = champMoyenne.getText().trim().replace(',', '.');
            if (v.isEmpty()) return false;
            try {
                double d = Double.parseDouble(v);
                return d >= 0.0 && d <= 20.0;
            } catch (NumberFormatException ex) {
                return false;
            }
        }

        private boolean bourseValide() {
            if (!caseBoursier.isSelected()) return true;
            return !champBourse.getText().trim().isEmpty();
        }

        /**
         * §2.7.3 : appelée à CHAQUE modification du document.
         * Elle ne reconstruit rien : elle met à jour un indicateur et l'état du bouton.
         */
        private void verifierEnDirect(DocumentEvent evenement) {
            boolean ok = estValide();
            boutonEnregistrer.setEnabled(ok);
            if (ok) {
                indicateur.setText("Saisie valide");
                indicateur.setForeground(new Color(0x12, 0x7A, 0x52));
            } else {
                indicateur.setText(raisonInvalidite());
                indicateur.setForeground(new Color(0xC0, 0x39, 0x2B));
            }
            if (evenement != null) {
                journal.noter("DocumentEvent", "type=" + evenement.getType()
                        + " · longueur du document=" + evenement.getDocument().getLength());
            }
        }

        private String raisonInvalidite() {
            if (!nomValide()) return "Nom : 2 lettres minimum, sans chiffre.";
            if (!prenomValide()) return "Prénom : 2 lettres minimum, sans chiffre.";
            if (!moyenneValide()) return "Moyenne : nombre entre 0 et 20.";
            if (!bourseValide()) return "Numéro de bourse obligatoire pour un boursier.";
            return " ";
        }

        void reinitialiser() {
            champNom.setText("");
            champPrenom.setText("");
            champMoyenne.setText("");
            caseBoursier.setSelected(false);
            champBourse.setText("");
            champNom.requestFocusInWindow();
        }

        void donnerFocusNom() {
            champNom.requestFocusInWindow();
        }

        void majusculesForcees() {
            champNom.setText(champNom.getText().toUpperCase());
            journal.noter("Action", "nom passé en majuscules depuis le menu");
        }
    }

    /* ========================================================================
     *  TABLEAU BLANC — MouseListener + MouseMotionListener (§2.5)
     * ===================================================================== */

    /**
     * TP 2.2 : dessin à main levée.
     *
     * Point clé : les segments sont STOCKÉS dans une liste, pas dessinés « en
     * dur ». Ainsi le dessin survit au redimensionnement, car paintComponent
     * rejoue la liste à chaque cycle de peinture (§1.8).
     */
    static final class PanneauSouris extends JPanel {
        private static final long serialVersionUID = 1L;

        /** Un segment entre deux points, avec la couleur et l'épaisseur du moment. */
        static final class Segment {
            final int x1, y1, x2, y2, epaisseur;
            final Color couleur;

            Segment(int x1, int y1, int x2, int y2, Color couleur, int epaisseur) {
                this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
                this.couleur = couleur; this.epaisseur = epaisseur;
            }
        }

        private final transient List<Segment> segments = new ArrayList<>();
        private final transient Journal journal;
        private transient Point dernier;
        private transient Color couleur = new Color(0x1E, 0x5F, 0x9E);
        private transient int epaisseur = 3;

        PanneauSouris(final Journal journal) {
            this.journal = journal;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 260));
            setBorder(BorderFactory.createLoweredBevelBorder());
            setToolTipText("Maintenir le bouton gauche pour dessiner · clic droit pour effacer");

            /* ---- §2.5 : MouseAdapter (5 méthodes, on en redéfinit 3) ---- */
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        effacerTout();
                        journal.noter("MouseEvent", "clic droit → effacement du dessin");
                        return;
                    }
                    dernier = e.getPoint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    dernier = null;
                    journal.noter("MouseEvent", "relâchement en (" + e.getX() + ", " + e.getY() + ")");
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        journal.noter("MouseEvent", "double-clic détecté (getClickCount() == 2)");
                    }
                }
            });

            /* ---- §2.5 : MouseMotionAdapter (2 méthodes, on en redéfinit 1) ---- */
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (dernier == null) { dernier = e.getPoint(); return; }
                    segments.add(new Segment(dernier.x, dernier.y, e.getX(), e.getY(),
                            couleur, epaisseur));
                    dernier = e.getPoint();
                    repaint();     // sans repaint(), la donnée change mais l'écran ne bouge pas
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    if (journal.tracerSouris()) {
                        journal.noter("MouseMotionEvent", "survol en (" + e.getX() + ", " + e.getY() + ")");
                    }
                }
            });
        }

        void setCouleur(Color c) {
            this.couleur = c;
            journal.noter("Action", "couleur du trait = " + c);
        }

        void setEpaisseur(int px) {
            this.epaisseur = px;
        }

        void effacerTout() {
            segments.clear();
            repaint();
        }

        int nombreSegments() {
            return segments.size();
        }

        /**
         * §1.8 : super.paintComponent efface le fond, sinon les traits s'empilent.
         * La liste est rejouée intégralement : le dessin résiste au redimensionnement.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            for (Segment s : segments) {
                g2.setColor(s.couleur);
                g2.setStroke(new BasicStroke(s.epaisseur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(s.x1, s.y1, s.x2, s.y2);
            }
            g2.dispose();
        }
    }

    /* ========================================================================
     *  CHRONOMPTRE — javax.swing.Timer (§2.9.1)
     * ===================================================================== */

    /**
     * Un Timer Swing déclenche son ActionListener DANS l'EDT : on peut donc y
     * toucher aux composants sans précaution.
     */
    static final class PanneauChronometre extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JLabel affichage = new JLabel("00:00:00");
        private final JButton demarrer = new JButton("Démarrer");
        private final JButton pause = new JButton("Pause");
        private final JButton raz = new JButton("Remise à zéro");

        private int secondes = 0;
        private final transient Journal journal;

        PanneauChronometre(Journal journal) {
            super(new BorderLayout(0, 6));
            this.journal = journal;
            setBorder(BorderFactory.createTitledBorder("Chronomètre · javax.swing.Timer"));

            affichage.setFont(new Font(Font.MONOSPACED, Font.BOLD, 26));
            affichage.setHorizontalAlignment(SwingConstants.CENTER);

            final Timer minuteur = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    secondes++;
                    affichage.setText(formater(secondes));
                }
            });
            minuteur.setInitialDelay(0);

            demarrer.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    minuteur.start();
                    demarrer.setEnabled(false);
                    pause.setEnabled(true);
                    journal.noterAction(e);
                    journal.noter("Timer", "start() · isRunning=" + minuteur.isRunning());
                }
            });

            pause.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    minuteur.stop();
                    demarrer.setEnabled(true);
                    pause.setEnabled(false);
                    journal.noter("Timer", "stop() · isRunning=" + minuteur.isRunning());
                }
            });

            raz.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    secondes = 0;
                    affichage.setText(formater(0));
                    journal.noter("Timer", "remise à zéro");
                }
            });

            pause.setEnabled(false);
            JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            boutons.add(demarrer);
            boutons.add(pause);
            boutons.add(raz);

            add(affichage, BorderLayout.CENTER);
            add(boutons, BorderLayout.SOUTH);
        }

        static String formater(int total) {
            int h = total / 3600;
            int m = (total % 3600) / 60;
            int s = total % 60;
            return String.format("%02d:%02d:%02d", h, m, s);
        }
    }

    /* ========================================================================
     *  CHARGEMENT — SwingWorker (§2.9.2)
     * ===================================================================== */

    /**
     * TP 2.3, seconde partie.
     *
     * Trois zones distinctes :
     *   doInBackground  → thread de fond : INTERDIT de toucher aux composants
     *   process         → EDT : mise à jour de la barre et du journal
     *   done            → EDT : résultat final et réactivation du bouton
     *
     * L'annulation utilise cancel(true) puis isCancelled() dans la boucle.
     */
    static final class PanneauChargement extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JProgressBar barre = new JProgressBar(0, 100);
        private final JLabel statut = new JLabel("Prêt");
        private final JButton lancer = new JButton("Lancer le traitement");
        private final JButton annuler = new JButton("Annuler");
        private final JTextArea journalTraitement = new JTextArea(4, 30);

        private final transient Journal journal;
        private transient SwingWorker<String, Integer> travailleur;

        PanneauChargement(Journal journal) {
            super(new BorderLayout(0, 6));
            this.journal = journal;
            setBorder(BorderFactory.createTitledBorder("Traitement long · SwingWorker"));

            barre.setStringPainted(true);
            journalTraitement.setEditable(false);
            journalTraitement.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

            final String[] fichiers = {
                "notes-2024.csv", "etudiants.csv", "filieres.csv", "notes-2025.csv",
                "absences.csv", "deliberations.csv", "recap-moyennes.csv",
                "archive-2023.csv", "archive-2024.csv", "archive-2025.csv"
            };

            lancer.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    journal.noterAction(e);
                    demarrerTraitement(fichiers);
                }
            });

            annuler.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (travailleur != null && !travailleur.isDone()) {
                        travailleur.cancel(true);      // true = interrompt le thread de fond
                        journal.noter("SwingWorker", "cancel(true) demandé");
                        statut.setText("Annulation demandée…");
                    }
                }
            });

            annuler.setEnabled(false);
            JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            boutons.add(lancer);
            boutons.add(annuler);

            JPanel haut = new JPanel(new BorderLayout(0, 4));
            haut.add(statut, BorderLayout.NORTH);
            haut.add(barre, BorderLayout.CENTER);

            add(haut, BorderLayout.NORTH);
            add(new JScrollPane(journalTraitement), BorderLayout.CENTER);
            add(boutons, BorderLayout.SOUTH);
        }

        private void demarrerTraitement(final String[] fichiers) {
            lancer.setEnabled(false);
            annuler.setEnabled(true);
            barre.setValue(0);
            barre.setString("0 %");
            journalTraitement.setText("");
            statut.setText("Traitement en cours…");

            travailleur = new SwingWorker<String, Integer>() {

                /**
                 * Thread de fond. Aucun composant ici : on ne fait que publier.
                 * Thread.sleep simule un accès disque ou réseau.
                 */
                @Override
                protected String doInBackground() throws Exception {
                    for (int i = 0; i < fichiers.length; i++) {
                        if (isCancelled()) {
                            return "Annulé après " + i + " fichier(s)";
                        }
                        Thread.sleep(180);                 // simulation d'un traitement
                        int pourcentage = (int) Math.round((i + 1) * 100.0 / fichiers.length);
                        publish(pourcentage);              // → process(), dans l'EDT
                        journal.noter("SwingWorker", "traité : " + fichiers[i]);
                    }
                    return "Traitement terminé : " + fichiers.length + " fichiers";
                }

                /** Exécuté dans l'EDT : on peut toucher aux composants. */
                @Override
                protected void process(List<Integer> morceaux) {
                    int dernier = morceaux.get(morceaux.size() - 1);
                    barre.setValue(dernier);
                    barre.setString(dernier + " %");
                    journalTraitement.append("Avancement : " + dernier + " %\n");
                }

                /** Exécuté dans l'EDT, après le retour de doInBackground. */
                @Override
                protected void done() {
                    try {
                        statut.setText(get());
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        statut.setText("Interrompu");
                    } catch (ExecutionException ex) {
                        statut.setText("Erreur : " + ex.getCause().getMessage());
                    } catch (java.util.concurrent.CancellationException ex) {
                        statut.setText("Traitement annulé");
                    }
                    lancer.setEnabled(true);
                    annuler.setEnabled(false);
                    journal.noter("SwingWorker", "done() · état affiché");
                }
            };
            travailleur.execute();
        }
    }

    /* ========================================================================
     *  PANNEAU DE DÉTAIL — ListSelectionListener (§2.7.2)
     * ===================================================================== */

    /**
     * Maître-détail du TP 2.5 : la sélection d'une ligne alimente le détail.
     *
     * Les deux pièges du cours sont traités ici :
     *   getValueIsAdjusting() → ignore les notifications intermédiaires
     *   convertRowIndexToModel() → indispensable dès que le tri est actif
     */
    static final class PanneauDetail extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JLabel nom = new JLabel("—");
        private final JLabel prenom = new JLabel("—");
        private final JLabel moyenne = new JLabel("—");
        private final JLabel mention = new JLabel("—");

        private final transient Journal journal;

        PanneauDetail(Journal journal) {
            super(new GridLayout(4, 2, 6, 4));
            this.journal = journal;
            setBorder(BorderFactory.createTitledBorder("Détail de la ligne sélectionnée"));

            add(new JLabel("Nom :")); add(nom);
            add(new JLabel("Prénom :")); add(prenom);
            add(new JLabel("Moyenne :")); add(moyenne);
            add(new JLabel("Mention :")); add(mention);
        }

        void afficher(Etudiant e) {
            if (e == null) return;
            nom.setText(e.getNom());
            prenom.setText(e.getPrenom());
            moyenne.setText(String.format("%.2f / 20", e.getMoyenne()));
            mention.setText(e.getMention());
        }

        void vider() {
            nom.setText("—");
            prenom.setText("—");
            moyenne.setText("—");
            mention.setText("—");
        }
    }

    /* ========================================================================
     *  ACTION PARTAGÉE — AbstractAction (§2.8)
     * ===================================================================== */

    /**
     * Une seule Action, trois déclencheurs : l'élément de menu, le bouton de la
     * barre d'outils et le raccourci Ctrl+S. Cocher la case « Désactiver »
     * désactive les TROIS à la fois — c'est tout l'intérêt de l'Action.
     */
    static final class ActionEnregistrer extends AbstractAction {
        private static final long serialVersionUID = 1L;

        private final transient PanneauFormulaire formulaire;
        private final transient Journal journal;

        ActionEnregistrer(PanneauFormulaire formulaire, Journal journal) {
            super("Enregistrer");
            this.formulaire = formulaire;
            this.journal = journal;
            putValue(Action.SHORT_DESCRIPTION, "Enregistrer l'étudiant saisi (Ctrl+S)");
            putValue(Action.MNEMONIC_KEY, Integer.valueOf(KeyEvent.VK_E));
            putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke("control S"));
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            journal.noterAction(e);
            journal.noter("Action", "ActionEnregistrer déclenchée par " + Journal.nomCourt(e.getSource()));
            formulaire.donnerFocusNom();
        }
    }

    /* ========================================================================
     *  FENÊTRE PRINCIPALE
     * ===================================================================== */

    /**
     * Assemble les panneaux, installe les menus, la barre d'outils, les
     * Key Bindings et le WindowAdapter de fermeture.
     */
    static final class FenetrePrincipale extends JFrame {
        private static final long serialVersionUID = 1L;

        private final transient DepotMemoire depot = new DepotMemoire();
        private final transient Journal journal = new Journal();
        private final transient ModeleEtudiants modele = new ModeleEtudiants(depot);

        private final JTable table = new JTable(modele);
        private final transient PanneauDetail detail = new PanneauDetail(journal);
        private final transient PanneauSouris zoneDessin = new PanneauSouris(journal);
        private final JLabel barreEtat = new JLabel(" ");
        private final JLabel coordonnees = new JLabel("x=0  y=0");

        private transient PanneauFormulaire formulaire;
        private transient ActionEnregistrer actionEnregistrer;

        /** Élément de menu partagé avec le bouton de la barre d'outils (§2.8). */
        private final JCheckBoxMenuItem basculeEnregistrer =
                new JCheckBoxMenuItem("Désactiver la commande Enregistrer");

        /** Garde-fou : évite que menu et bouton se répondent indéfiniment. */
        private transient boolean synchronisation;

        FenetrePrincipale() {
            super("Atelier d'événements Swing — chapitre 2");
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);   // la fermeture est gérée plus bas
            setLayout(new BorderLayout());

            formulaire = new PanneauFormulaire(journal, new PanneauFormulaire.Soumission() {
                @Override
                public void enregistrer(String nom, String prenom, String filiere,
                                        double moyenne, String bourse) {
                    // §2.10 : l'écouteur délègue au dépôt, il ne fait pas le travail lui-même.
                    Etudiant e = depot.ajouter(nom, prenom, filiere, moyenne);
                    modele.rafraichir();
                    journal.noter("Service", "étudiant ajouté : " + e
                            + (bourse.isEmpty() ? "" : " · bourse n°" + bourse));
                    majBarreEtat();
                }
            });

            actionEnregistrer = new ActionEnregistrer(formulaire, journal);

            JTabbedPane onglets = new JTabbedPane();
            onglets.addTab("Étudiants", construireOngletEtudiants());
            onglets.addTab("Souris", construireOngletSouris());
            onglets.addTab("Traitement long", construireOngletTraitement());
            onglets.addChangeListener(new javax.swing.event.ChangeListener() {
                @Override
                public void stateChanged(javax.swing.event.ChangeEvent e) {
                    journal.noter("ChangeEvent", "onglet actif = " + onglets.getSelectedIndex());
                }
            });

            JSplitPane separateur = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    onglets, journal);
            separateur.setResizeWeight(0.72);
            separateur.setDividerLocation(420);

            add(construireBarreOutils(), BorderLayout.NORTH);
            add(separateur, BorderLayout.CENTER);
            add(construirePied(), BorderLayout.SOUTH);

            setJMenuBar(construireMenus());
            installerKeyBindings();
            installerFermetureConfirmee();

            setSize(940, 700);
            setMinimumSize(new Dimension(760, 560));
            setLocationRelativeTo(null);
            majBarreEtat();
        }

        /* ---------- Onglets ---------- */

        private JComponent construireOngletEtudiants() {
            table.setAutoCreateRowSorter(true);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setRowHeight(24);
            table.getTableHeader().setReorderingAllowed(false);

            // §1.11.3 : renderer qui colore les moyennes sous 10, avec un else obligatoire.
            DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getTableCellRendererComponent(JTable t, Object valeur,
                        boolean selectionne, boolean focus, int ligne, int colonne) {
                    Component c = super.getTableCellRendererComponent(
                            t, valeur, selectionne, focus, ligne, colonne);
                    if (colonne == 4 && valeur instanceof Number) {
                        double m = ((Number) valeur).doubleValue();
                        if (!selectionne) {
                            c.setBackground(m < 10 ? new Color(0xFB, 0xE3, 0xE1) : Color.WHITE);
                            c.setForeground(m < 10 ? new Color(0x8C, 0x2A, 0x1E) : Color.BLACK);
                        }
                    } else if (!selectionne) {
                        // LE else qui manque toujours : sans lui, la couleur « colle ».
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                    return c;
                }
            };
            table.getColumnModel().getColumn(4).setCellRenderer(renderer);

            /* ---- §2.7.2 : ListSelectionListener sur le SelectionModel ---- */
            table.getSelectionModel().addListSelectionListener(
                    new javax.swing.event.ListSelectionListener() {
                @Override
                public void valueChanged(ListSelectionEvent e) {
                    // Piège n°9 : ignorer les notifications intermédiaires du glissement.
                    if (e.getValueIsAdjusting()) return;
                    int vue = table.getSelectedRow();
                    if (vue < 0) { detail.vider(); return; }
                    // Piège n°10 : la vue est triée, le modèle ne l'est pas.
                    int modeleLigne = table.convertRowIndexToModel(vue);
                    Etudiant etudiant = modele.etudiantEn(modeleLigne);
                    detail.afficher(etudiant);
                    journal.noter("ListSelectionEvent", "ligne vue=" + vue
                            + " → modèle=" + modeleLigne + " · " + etudiant);
                }
            });

            /* ---- §2.5 : menu contextuel au clic droit ---- */
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { peutEtreMenu(e); }
                @Override
                public void mouseReleased(MouseEvent e) { peutEtreMenu(e); }

                private void peutEtreMenu(MouseEvent e) {
                    if (!e.isPopupTrigger()) return;
                    int vue = table.rowAtPoint(e.getPoint());
                    if (vue >= 0) {
                        table.setRowSelectionInterval(vue, vue);
                        journal.noter("MouseEvent", "menu contextuel demandé sur la ligne " + vue);
                        construireMenuContextuel().show(table, e.getX(), e.getY());
                    }
                }
            });

            JPanel gauche = new JPanel(new BorderLayout(0, 6));
            gauche.add(new JScrollPane(table), BorderLayout.CENTER);
            gauche.add(detail, BorderLayout.SOUTH);

            JPanel conteneur = new JPanel(new BorderLayout(8, 0));
            conteneur.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            conteneur.add(formulaire, BorderLayout.WEST);
            conteneur.add(gauche, BorderLayout.CENTER);
            return conteneur;
        }

        private JPopupMenu construireMenuContextuel() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem supprimer = new JMenuItem("Supprimer l'étudiant sélectionné");
            supprimer.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    supprimerSelection();
                }
            });
            JMenuItem copier = new JMenuItem("Copier le nom dans le formulaire");
            copier.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int vue = table.getSelectedRow();
                    if (vue < 0) return;
                    Etudiant etu = modele.etudiantEn(table.convertRowIndexToModel(vue));
                    journal.noter("Action", "nom copié : " + etu.getNom());
                }
            });
            menu.add(copier);
            menu.addSeparator();
            menu.add(supprimer);
            return menu;
        }

        private void supprimerSelection() {
            int vue = table.getSelectedRow();
            if (vue < 0) {
                journal.noter("Action", "aucune ligne sélectionnée : rien à supprimer");
                return;
            }
            Etudiant etu = modele.etudiantEn(table.convertRowIndexToModel(vue));
            boolean ok = depot.supprimer(etu.getId());
            modele.rafraichir();
            detail.vider();
            journal.noter("Service", "suppression de " + etu + " : " + (ok ? "effectuée" : "refusée"));
            majBarreEtat();
        }

        private JComponent construireOngletSouris() {
            JPanel palette = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            palette.add(new JLabel("Couleur :"));
            String[] noms = { "Bleu", "Rouge", "Vert", "Noir" };
            final Color[] teintes = {
                new Color(0x1E, 0x5F, 0x9E), new Color(0xC0, 0x39, 0x2B),
                new Color(0x12, 0x7A, 0x52), Color.BLACK
            };
            for (int i = 0; i < noms.length; i++) {
                final Color teinte = teintes[i];
                JButton b = new JButton(noms[i]);
                b.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        zoneDessin.setCouleur(teinte);
                    }
                });
                palette.add(b);
            }

            palette.add(new JLabel("   Épaisseur :"));
            final JSlider epaisseur = new JSlider(1, 12, 3);
            epaisseur.setPreferredSize(new Dimension(110, 26));
            epaisseur.addChangeListener(new javax.swing.event.ChangeListener() {
                @Override
                public void stateChanged(javax.swing.event.ChangeEvent e) {
                    zoneDessin.setEpaisseur(epaisseur.getValue());
                }
            });
            palette.add(epaisseur);

            JButton vider = new JButton("Tout effacer");
            vider.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) { zoneDessin.effacerTout(); }
            });
            palette.add(vider);

            /* ---- §2.5 : affichage des coordonnées dans la barre d'état ---- */
            zoneDessin.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    coordonnees.setText("x=" + e.getX() + "  y=" + e.getY());
                }
            });

            JPanel bas = new JPanel(new BorderLayout());
            bas.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            bas.add(palette, BorderLayout.WEST);
            bas.add(coordonnees, BorderLayout.EAST);

            JPanel conteneur = new JPanel(new BorderLayout(0, 4));
            conteneur.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            conteneur.add(new JLabel("Maintenir le bouton gauche pour dessiner · clic droit pour effacer."),
                    BorderLayout.NORTH);
            conteneur.add(zoneDessin, BorderLayout.CENTER);
            conteneur.add(bas, BorderLayout.SOUTH);
            return conteneur;
        }

        private JComponent construireOngletTraitement() {
            JPanel conteneur = new JPanel(new GridLayout(2, 1, 8, 8));
            conteneur.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            conteneur.add(new PanneauChronometre(journal));
            conteneur.add(new PanneauChargement(journal));
            return conteneur;
        }

        /* ---------- Menus, barre d'outils, état ---------- */

        private JMenuBar construireMenus() {
            JMenuBar barre = new JMenuBar();

            JMenu menuFichier = new JMenu("Fichier");
            menuFichier.setMnemonic(KeyEvent.VK_F);

            // §2.8 : l'élément de menu utilise l'Action partagée.
            JMenuItem itemEnregistrer = new JMenuItem(actionEnregistrer);
            menuFichier.add(itemEnregistrer);
            menuFichier.addSeparator();

            JMenuItem itemQuitter = new JMenuItem("Quitter");
            itemQuitter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
            itemQuitter.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) { demanderFermeture(); }
            });
            menuFichier.add(itemQuitter);

            JMenu menuEdition = new JMenu("Édition");
            menuEdition.setMnemonic(KeyEvent.VK_E);

            JMenuItem itemMajuscules = new JMenuItem("Nom en majuscules");
            itemMajuscules.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_U, InputEvent.CTRL_DOWN_MASK));
            itemMajuscules.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    journal.noterAction(e);
                    formulaire.majusculesForcees();
                }
            });
            menuEdition.add(itemMajuscules);

            // §2.8 : cet élément de menu pilote la MÊME Action que le bouton de la barre d'outils.
            basculeEnregistrer.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    boolean desactive = e.getStateChange() == ItemEvent.SELECTED;
                    // Un seul setEnabled désactive le menu ET le bouton : c'est le but de l'Action.
                    actionEnregistrer.setEnabled(!desactive);
                    journal.noter("ItemEvent", "commande Enregistrer "
                            + (desactive ? "désactivée" : "réactivée") + " (menu + barre d'outils)");
                }
            });
            menuEdition.addSeparator();
            menuEdition.add(basculeEnregistrer);
            menuEdition.addSeparator();

            JMenuItem itemSupprimer = new JMenuItem("Supprimer la ligne sélectionnée");
            itemSupprimer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
            itemSupprimer.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) { supprimerSelection(); }
            });
            menuEdition.add(itemSupprimer);

            JMenu menuAide = new JMenu("Aide");
            menuAide.setMnemonic(KeyEvent.VK_A);
            JMenuItem itemApropos = new JMenuItem("À propos de l'atelier");
            itemApropos.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(FenetrePrincipale.this,
                            "Atelier d'événements Swing\nversion " + VERSION
                            + "\n\nChapitre 2 — Gestion des événements Java",
                            "À propos", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            menuAide.add(itemApropos);

            barre.add(menuFichier);
            barre.add(menuEdition);
            barre.add(menuAide);
            return barre;
        }

        private JToolBar construireBarreOutils() {
            JToolBar outils = new JToolBar("Principales actions");
            outils.setFloatable(false);

            // §2.8 : le MÊME objet Action alimente le bouton de la barre d'outils.
            JButton boutonEnregistrer = new JButton(actionEnregistrer);
            boutonEnregistrer.setHideActionText(false);
            outils.add(boutonEnregistrer);

            outils.addSeparator();

            JToggleButton boutonBascule = new JToggleButton("Désactiver Enregistrer");
            // Menu et bouton partagent le même état, avec un garde-fou anti-boucle.
            boutonBascule.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    if (synchronisation) return;
                    synchronisation = true;
                    try {
                        basculeEnregistrer.setSelected(e.getStateChange() == ItemEvent.SELECTED);
                    } finally {
                        synchronisation = false;
                    }
                }
            });
            outils.add(boutonBascule);

            return outils;
        }

        private JPanel construirePied() {
            JPanel pied = new JPanel(new BorderLayout(8, 0));
            pied.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            pied.add(barreEtat, BorderLayout.WEST);

            JLabel aide = new JLabel("Ctrl+S enregistrer · Suppr supprimer · Échap fermer");
            aide.setFont(aide.getFont().deriveFont(Font.PLAIN, 11f));
            aide.setForeground(new Color(0x5A, 0x67, 0x76));
            pied.add(aide, BorderLayout.EAST);
            return pied;
        }

        private void majBarreEtat() {
            barreEtat.setText(depot.taille() + " étudiant(s) · moyenne générale "
                    + String.format("%.2f", depot.moyenneGenerale())
                    + " · admis " + depot.compterAdmis());
        }

        /* ---------- Key Bindings (§2.6.1) ---------- */

        /**
         * KeyListener exige le focus ; les Key Bindings non. C'est pourquoi le
         * cours les présente comme « l'alternative moderne ».
         */
        private void installerKeyBindings() {
            JRootPane racine = getRootPane();

            racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fermerAtelier");
            racine.getActionMap().put("fermerAtelier", new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    journal.noter("Key Binding", "Échap pressée (WHEN_IN_FOCUSED_WINDOW)");
                    demanderFermeture();
                }
            });

            racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("control N"), "nouveauFormulaire");
            racine.getActionMap().put("nouveauFormulaire", new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    journal.noter("Key Binding", "Ctrl+N : formulaire réinitialisé");
                    formulaire.reinitialiser();
                }
            });

            racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("control S"), "enregistrerAction");
            racine.getActionMap().put("enregistrerAction", actionEnregistrer);
        }

        /* ---------- Fermeture confirmée (§2.4) ---------- */

        /**
         * Le support choisit DO_NOTHING_ON_CLOSE pour garder la main : la fenêtre
         * ne se ferme que si l'utilisateur confirme.
         */
        private void installerFermetureConfirmee() {
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    journal.noter("WindowEvent", "windowClosing intercepté");
                    demanderFermeture();
                }

                @Override
                public void windowOpened(WindowEvent e) {
                    journal.noter("WindowEvent", "windowOpened");
                }
            });
        }

        private void demanderFermeture() {
            int rep = JOptionPane.showConfirmDialog(this,
                    "Quitter l'atelier d'événements ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (rep == JOptionPane.YES_OPTION) {
                dispose();
                // Un System.exit est nécessaire : d'autres threads (SwingWorker)
                // pourraient maintenir la JVM en vie.
                System.exit(0);
            } else {
                journal.noter("WindowEvent", "fermeture annulée par l'utilisateur");
            }
        }
    }
}
