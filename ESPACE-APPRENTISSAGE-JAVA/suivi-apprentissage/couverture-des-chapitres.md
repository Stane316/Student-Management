# Couverture des chapitres

**Objet :** établir, pour chaque chapitre du programme, la liste exhaustive des notions à traiter et l'état de leur production.

---

## Chapitre 1 — Interfaces graphiques Java : généralités et composants Swing

**Sources :** PDF p. 8-65 (§1.1 à §1.16) · PPTX slides 10-49
**Statut :** 47 sections identifiées · **44 avec diapositive** · 3 propres au PDF

| # | Section | PDF | Slide | Notion centrale | Priorité |
|---|---|---|---|---|---|
| 1 | 1.1 | p. 8 | 11 | IHM : 4 principes, cycle percevoir→informer | ⭐⭐⭐ |
| 2 | 1.2 | p. 8 | 12 | Panorama : AWT, Swing, JavaFX | ⭐⭐ |
| 3 | 1.2.1 | p. 9 | 13 | AWT, composants lourds | ⭐⭐ |
| 4 | 1.2.2 | p. 9 | 13 | Exemple `FenetreAwt` | ⭐⭐ |
| 5 | 1.2.3 | p. 11 | — | Lecture de code, activités | ⭐ |
| 6 | 1.3 | p. 12 | 14 | Architecture : l'arbre | ⭐⭐⭐ |
| 7 | 1.3.1 | p. 12 | 14 | Hiérarchie des classes | ⭐⭐ |
| 8 | 1.3.2 | p. 12 | 14-15 | Conteneurs haut niveau / intermédiaires | ⭐⭐⭐ |
| 9 | 1.3.3 | p. 12 | 16 | MVC dans Swing | ⭐⭐⭐ |
| 10 | 1.4 | p. 13 | 17 | Première fenêtre : 6 étapes | ⭐⭐⭐ |
| 11 | 1.4.1 | p. 13 | 17 | Explication du code | ⭐⭐ |
| 12 | **1.4.2** | p. 13 | **18** | **EDT** — notion capitale | ⭐⭐⭐ |
| 13 | 1.4.3 | p. 14 | 19 | Hériter de `JFrame` | ⭐⭐ |
| 14 | 1.5 | p. 14 | 20-22 | Conteneurs intermédiaires | ⭐⭐⭐ |
| 15 | 1.5.1 | p. 14 | 20 | `JPanel` | ⭐⭐⭐ |
| 16 | 1.5.2 | p. 15 | 21 | `JScrollPane` | ⭐⭐⭐ |
| 17 | 1.5.3 | p. 16 | 22 | `JSplitPane`, `JTabbedPane` | ⭐⭐⭐ |
| 18 | **1.6** | p. 18 | **23-24** | **Les layouts** | ⭐⭐⭐ |
| 19 | 1.6.1 | p. 19 | 25 | `FlowLayout` | ⭐⭐⭐ |
| 20 | 1.6.2 | p. 20 | 26 | `BorderLayout` | ⭐⭐⭐ |
| 21 | 1.6.3 | p. 21 | 27 | `GridLayout` | ⭐⭐⭐ |
| 22 | 1.6.4 | p. 22 | 28 | `BoxLayout` | ⭐⭐⭐ |
| 23 | 1.6.5 | p. 23 | 29 | `CardLayout` | ⭐⭐⭐ |
| 24 | 1.6.6 | p. 25 | 30 | `GridBagLayout` | ⭐⭐⭐ |
| 25 | 1.6.7 | p. 26 | 31 | Anti-pattern : `setLayout(null)` | ⭐⭐⭐ |
| 26 | 1.7 | p. 27 | 32 | Apparence | ⭐⭐ |
| 27 | 1.7.1 | p. 27 | 32 | Couleurs, polices, bordures, tooltips | ⭐⭐ |
| 28 | 1.7.2 | p. 28 | 33 | Look & Feel | ⭐⭐ |
| 29 | **1.8** | p. 29-33 | 34-35 | **`paintComponent`** (5 pages PDF) | ⭐⭐⭐ |
| 30 | 1.9 | p. 34 | 36-37 | Texte : `JLabel`, `JTextArea`, `JTextField`, `JPasswordField` | ⭐⭐⭐ |
| 31 | 1.10 | p. 36 | 38-40 | Composants de choix | ⭐⭐⭐ |
| 32 | 1.10.1 | p. 36 | 38 | `JCheckBox`, `JRadioButton`, `ButtonGroup` | ⭐⭐⭐ |
| 33 | 1.10.2 | p. 36 | 39 | `JComboBox` | ⭐⭐⭐ |
| 34 | 1.10.3 | p. 37 | 39 | `JList` + `DefaultListModel` | ⭐⭐⭐ |
| 35 | 1.10.4 | p. 38 | 40 | `JSpinner`, `JSlider`, `JProgressBar` | ⭐⭐ |
| 36 | 1.11 | p. 40 | 41-42 | `JTable` | ⭐⭐⭐ |
| 37 | 1.11.1 | p. 40 | 41 | `DefaultTableModel` | ⭐⭐⭐ |
| 38 | 1.11.2 | p. 40 | 42 | `AbstractTableModel` | ⭐⭐⭐ |
| 39 | 1.11.3 | p. 42 | 42 | `TableCellRenderer` | ⭐⭐ |
| 40 | 1.11.4 | p. 43 | 42 | `TableRowSorter` | ⭐⭐⭐ |
| 41 | 1.12 | p. 44 | 43 | Menus, toolbar, popup | ⭐⭐ |
| 42 | 1.13 | p. 45 | 44 | Dialogues | ⭐⭐⭐ |
| 43 | 1.13.1 | p. 45 | 44 | `JOptionPane` | ⭐⭐⭐ |
| 44 | 1.13.2 | p. 46 | 44 | `JFileChooser`, `JColorChooser` | ⭐⭐ |
| 45 | 1.13.3 | p. 47 | — | `JDialog` personnalisée | ⭐⭐ |
| 46 | 1.14 | p. 48 | 45 | **Validation des saisies** | ⭐⭐⭐ |
| 47 | 1.15 | p. 49 | — | Résumé | ⭐ |
| 48 | 1.16 | p. 50-65 | 46-49 | **3 TP + autoévaluation** | ⭐⭐⭐ |

**Total : 48 lignes** (la section 1.16 regroupe les TP et l'autoévaluation).

**État :** les 48 éléments sont couverts par les 5 pages du chapitre 1 — production terminée et
**validée par l'utilisateur**. C'est le seul chapitre adossé à des diapositives (10 à 49).

---

## Chapitre 2 — Gestion des événements Java

**Sources :** PDF p. 66-81 (§2.1 à §2.12) · **PPTX : AUCUNE diapositive**

**État :** les 23 éléments sont couverts par les 5 pages du chapitre 2 — production terminée et **validée par l'utilisateur**.

| # | Section | PDF | Notion centrale | Priorité |
|---|---|---|---|---|
| 1 | 2.1 | p. 66 | Modèle par délégation : source / événement / écouteur | ⭐⭐⭐ |
| 2 | **2.2** | p. 66-69 | **`ActionListener` — les 4 façons** | ⭐⭐⭐ |
| 3 | 2.2.1 | p. 66 | La fenêtre implémente | ⭐⭐⭐ |
| 4 | 2.2.2 | p. 67 | Classe interne | ⭐⭐ |
| 5 | 2.2.3 | p. 68 | Classe anonyme | ⭐⭐⭐ |
| 6 | 2.2.4 | p. 68 | **Lambda / référence de méthode** | ⭐⭐⭐ |
| 7 | **2.3** | p. 70 | **Le tableau des 10 événements / écouteurs** | ⭐⭐⭐ |
| 8 | 2.3.1 | p. 71 | Informations dans un `ActionEvent` | ⭐⭐⭐ |
| 9 | **2.4** | p. 71 | **Les adapters** | ⭐⭐⭐ |
| 10 | 2.5 | p. 72 | Événements de la souris | ⭐⭐⭐ |
| 11 | 2.6 | p. 73 | Événements du clavier | ⭐⭐ |
| 12 | 2.6.1 | p. 73 | Key Bindings | ⭐⭐ |
| 13 | 2.7.1 | p. 74 | `ItemEvent` | ⭐⭐⭐ |
| 14 | 2.7.2 | p. 74 | `ListSelectionEvent` | ⭐⭐⭐ |
| 15 | 2.7.3 | p. 75 | `DocumentEvent` | ⭐⭐⭐ |
| 16 | 2.7.4 | p. 76 | `ChangeEvent` | ⭐⭐ |
| 17 | 2.8 | p. 76 | Les `Action` | ⭐⭐ |
| 18 | **2.9** | p. 77 | **Tâches longues et concurrence** | ⭐⭐⭐ |
| 19 | 2.9.1 | p. 77 | `javax.swing.Timer` | ⭐⭐⭐ |
| 20 | **2.9.2** | p. 78 | **`SwingWorker`** | ⭐⭐⭐ |
| 21 | 2.10 | p. 79 | **5 bonnes pratiques** | ⭐⭐⭐ |
| 22 | 2.11 | p. 79 | Résumé | ⭐ |
| 23 | 2.12 | p. 79-81 | **5 TP** | ⭐⭐⭐ |

**Total : 23 éléments.**

---

## Chapitre 3 — Java et les bases de données (JDBC)

**Sources :** PDF p. 82-93 (§3.1 à §3.12) · **PPTX : AUCUNE diapositive** · + `pratique-jdbc/` (testé 21/21)

> **Convention de pagination** — utilisée dans tout l'espace : « page PDF » = **position dans le fichier**
> (la couverture est la page 1), soit le folio imprimé **+ 1**. Les pages indiquées ici suivent cette
> convention : le chapitre 3 occupe les pages PDF 82 à 93 (folios 81 à 92).

| # | Section | PDF | Notion centrale | Priorité |
|---|---|---|---|---|
| 1 | 3.1 | p. 82 | Rappels bases relationnelles, script `scolarite.sql` | ⭐⭐ |
| 2 | **3.2** | p. 83 | **Architecture JDBC + les 8 classes** | ⭐⭐⭐ |
| 3 | 3.2.1 | p. 83 | **Les 6 étapes d'un accès** | ⭐⭐⭐ |
| 4 | 3.3 | p. 83 | Installation du pilote (Maven / JAR) | ⭐⭐ |
| 5 | **3.4** | p. 84 | **Se connecter : URL, `DriverManager`** | ⭐⭐⭐ |
| 6 | 3.5.1 | p. 85 | `executeQuery` + `ResultSet` | ⭐⭐⭐ |
| 7 | 3.5.2 | p. 85 | `executeUpdate` | ⭐⭐⭐ |
| 8 | **3.5.3** | p. 85 | **L'injection SQL** | ⭐⭐⭐ |
| 9 | **3.6** | p. 86 | **`PreparedStatement`** | ⭐⭐⭐ |
| 10 | 3.6.1 | p. 86 | Insertion + `RETURN_GENERATED_KEYS` | ⭐⭐⭐ |
| 11 | 3.6.2 | p. 86 | Sélection paramétrée | ⭐⭐⭐ |
| 12 | 3.6.3 | p. 86 | Suppression | ⭐⭐⭐ |
| 13 | **3.7** | p. 87 | **Transactions + ACID** | ⭐⭐⭐ |
| 14 | **3.8** | p. 88-89 | **Le patron DAO** | ⭐⭐⭐ |
| 15 | 3.9.1 | p. 90 | Alimenter un `JTable` | ⭐⭐⭐ |
| 16 | **3.9.2** | p. 90 | **Charger sans bloquer l'EDT** | ⭐⭐⭐ |
| 17 | 3.9.3 | p. 91 | Alimenter une `JComboBox` | ⭐⭐ |
| 18 | 3.10.1 | p. 91 | `CallableStatement` | ⭐ |
| 19 | 3.10.2 | p. 91 | `ResultSetMetaData` | ⭐ |
| 20 | 3.10.3 | p. 91 | Pool de connexions | ⭐ |
| 21 | 3.10.4 | p. 91 | Autres SGBD (SQLite, H2) | ⭐ |
| 22 | 3.11 | p. 92 | Résumé | ⭐ |
| 23 | 3.12 | p. 92-93 | **4 TP** | ⭐⭐⭐ |

**Total : 23 éléments.**

**État :** les 23 éléments sont couverts par les 5 pages du chapitre 3 — production terminée et
**validée par l'utilisateur**. Les quatre TP sont traités un par un dans la page ② Applications
(TP 3.1 à 3.3 p. 92 du PDF, TP 3.4 p. 93).

---

## Correspondance entre les 5 pages et les chapitres

| Page | Chapitre 1 (Swing) | Chapitre 2 (Événements) | Chapitre 3 (JDBC) |
|---|---|---|---|
| `cours.html` | 48 éléments · 12 sections | 23 éléments · 12 sections | 23 éléments · 12 sections (§3.1 à §3.12) |
| `applications.html` | exercices par notion | 12 exercices par écouteur | 6 exercices par opération SQL, avec sorties réelles (42000, 08S01, 23000…) |
| `programme-integrateur.html` | formulaire complet multi-layouts | appli à événements multiples, 11 classes | CRUD JDBC complet, 13 classes, 1 778 lignes (dont 1 386 de code hors commentaires), mode `verif` 21/21 |
| `revision.html` | 9 rubriques | 9 rubriques | 9 rubriques + une 10ᵉ consacrée aux mnémotechniques |
| `evaluation.html` | quiz 4 niveaux, 34 questions (59 points) | quiz 4 niveaux, 36 questions (61 points) | quiz 4 niveaux, **40 questions** (36 notées sur 50 points + 4 ouvertes) |
