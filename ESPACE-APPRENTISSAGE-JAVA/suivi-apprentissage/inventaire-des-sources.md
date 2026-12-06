# Inventaire des sources

**Date de l'audit :** 2026-11-27
**Objet :** recensement exhaustif et vérifié de toutes les sources disponibles avant toute production HTML.

---

## 1. Les deux supports officiels du professeur

### 1.1. `Cours Partie 1.pdf` — LE support de référence

| Propriété | Valeur |
|---|---|
| **Chemin** | `Student-Management/support/Cours Partie 1.pdf` |
| **Taille** | 1,2 Mo |
| **Pages** | **93** |
| **Titre** | « Programmation Java Avancée — Swing • JDBC • Java EE » |
| **Auteur** | Ing. Quentin S. CHOUKPIN — Nov. 2026 |
| **Rôle** | ⭐ **C'est lui qui définit le programme.** Il contient les **3 chapitres** complets. |

**Structure vérifiée par extraction du sommaire :**

| Chapitre | Titre | Pages du PDF | Pagination interne | Sections |
|---|---|---|---|---|
| **Chapitre 1** | Interfaces graphiques Java : généralités et composants Swing | **8 → 65** | 7 → 64 | **1.1 à 1.16** (16 sections, 25 sous-sections) |
| **Chapitre 2** | Gestion des événements Java | **66 → 81** | 65 → 80 | **2.1 à 2.12** (12 sections) |
| **Chapitre 3** | Java et les bases de données (JDBC) | **82 → 93** | 81 → 92 | **3.1 à 3.12** (12 sections) |
| *(préliminaires)* | Présentation, objectifs, prérequis, organisation, environnement, évaluation | **2 → 7** | i → 6 | — |

### 1.2. `Java_Avancee_IFRI P1.pptx` — le support de présentation

| Propriété | Valeur |
|---|---|
| **Chemin** | `Student-Management/support/Java_Avancee_IFRI P1.pptx` |
| **Taille** | 328 Ko |
| **Diapositives** | **49** |
| **Rôle** | ⭐ **Il montre COMMENT le professeur présente.** |

> ### ⚠️ Constat déterminant pour la conception des fiches
>
> **Les 49 diapositives ne couvrent QUE le chapitre 1.**
> Vérifié : de la slide 10 à la slide 49, le fil d'Ariane affiche **« Chapitre 1 »** sur **toutes** les diapositives.
>
> | Contenu | Dans le PDF | Dans le PPTX |
> |---|---|---|
> | Chapitre 1 — Swing | ✅ p. 8-65 | ✅ **slides 10 à 49** |
> | Chapitre 2 — Événements | ✅ p. 66-81 | ❌ **absent** |
> | Chapitre 3 — JDBC | ✅ p. 82-93 | ❌ **absent** (3 mentions seulement : slides 2, 5, 9) |
>
> **Conséquence pour les fiches :**
> - **Chapitre 1** → les deux sources se complètent ; la colonne « diapositive » sera remplie.
> - **Chapitres 2 et 3** → **le PDF est la SEULE source.** La référence « diapositive » sera explicitement marquée **« non disponible — notion absente du PPTX »**, conformément à la règle de fiabilité n°4 de la mission (§14).

---

## 2. Les documents pédagogiques déjà produits

### 2.1. `comprehension-du-code/` — 836 Ko, 47 fichiers

Analyse du **projet `Student-Management`** (le code de l'étudiant, pas le cours).

| Dossier | Fichiers | Contenu | Utilité pour les fiches |
|---|---|---|---|
| `00_LIRE_MOI.md` | 1 | ordre de lecture en 11 étapes, note de fidélité, état des vérifications | 🟡 référence |
| `01_INVENTAIRE_DU_PROJET/` | 1 | inventaire des 18 fichiers du projet | 🟡 |
| `02_CODE_ORIGINAL/` | 17 | copie fidèle du projet | 🟡 |
| `03_CODE_INTEGRALEMENT_COMMENTE/` | 17 | version commentée | 🟡 **⚠️ fidèle pour 4 fichiers sur 7** |
| `04_DOCUMENTATION_TECHNIQUE/` | 1 | architecture et explications | 🟢 **utile** |
| `05_GUIDE_DE_PRESENTATION/` | 1 | guide de soutenance | 🟡 |
| `06_GLOSSAIRE_TECHNIQUE/` | 1 | glossaire | 🟢 **utile** |
| `07_VERIFICATION_DE_COMPLETUDE/` | 1 | vérification | 🟡 |
| **`08_ANALYSE_APPROFONDIE_DES_AJOUTS/`** | **5 + 2 .java** | 70 éléments inventoriés, normalisation/validation, boutons, **2 programmes de test exécutés** | 🟢 **TRÈS UTILE** |
| **`09_COMPREHENSION_DE_L_ARCHITECTURE_NETBEANS/`** | **6** | `nbproject`, Ant/Maven/Gradle, bilan du choix architectural | 🟢 **utile (hors périmètre cours)** |

> **⚠️ Point de fiabilité identifié :** `03_CODE_INTEGRALEMENT_COMMENTE` **diverge du code réel** sur `EtudiantCardPanel`, `RestitutionPanel` et `MainFrame`. **Ne pas s'y fier** ; utiliser `02_CODE_ORIGINAL` comme référence.

### 2.2. `comprehension-du-cours/` — 324 Ko, 15 fichiers

Analyse du **cours** (le support du professeur). **C'est la base directe des fiches HTML.**

| Fichier | Lignes | Chapitre | Statut |
|---|---|---|---|
| `00_SUIVI_DE_PROGRESSION/PROGRESSION.md` | 138 | — | 🟢 suivi fiable |
| `01_SUPPORTS_ET_REFERENCES/REFERENCES.md` | — | — | 🟢 |
| `02_SYNTHESES_PAR_DIAPOSITIVE/SLIDE_01.md` | 41 | Chap. 1 | 🟢 |
| `02_.../SLIDE_02.md` | 219 | Intro | 🟢 |
| `02_.../SLIDES_03_A_08_INTRODUCTION.md` | 375 | Intro | 🟢 |
| **`02_.../SLIDES_10_A_23_CHAPITRE_1.md`** | **720** | **Chap. 1 (slides 10-23)** | 🟢 **base directe** |
| **`02_.../CHAPITRE_02_EVENEMENTS.md`** | **950** | **Chap. 2** | 🟢 **base directe** |
| **`02_.../CHAPITRE_03_JDBC.md`** | **921** | **Chap. 3** | 🟢 **base directe** |
| `04_.../ANALYSE_DU_PROJET_DU_PROFESSEUR.md` | 545 | Chap. 3 | 🟢 **testé 18/18** |
| `04_.../INSTALLATION_MYSQL_PAS_A_PAS.md` | 560 | Chap. 3 | 🟢 |
| `04_.../experiences-jdbc/` | 3 .java | Chap. 3 | 🟢 **exécutés** |
| `06_FICHE_DE_REVISION/FICHE_DE_REVISION.md` | 250 | tous | 🟢 |

### 2.3. `pratique-jdbc/` — 5,2 Mo

Projet du professeur rendu fonctionnel + 7 exercices. **Testé 21/21 sur MariaDB.**
**Utilité :** source directe pour le **programme intégrateur du chapitre 3** et pour les exercices du chapitre 2.

---

## 3. Croisement PDF ↔ PPTX — couverture du chapitre 1

**C'est le tableau de travail pour construire `cours.html`.**

| § PDF | Titre | Page PDF | Slide PPTX | Alignement |
|---|---|---|---|---|
| 1.1 | Introduction aux IHM | 8 | **11** | ✅ identique |
| 1.1.1 | Principes ergonomiques | 8 | **11** | ✅ 4 principes |
| 1.2 | Panorama des technologies graphiques | 8 | **12** | ✅ |
| 1.2.1 | AWT : notions indispensables | 9 | **13** | ✅ |
| 1.2.2 | Exemple complet d'interface AWT | 9 | **13** | ✅ `FenetreAwt` |
| 1.2.3 | Lecture du code et activités | 11 | ❌ | 🔵 PDF seul |
| 1.3 | Architecture de Swing | 12 | **14** | ✅ |
| 1.3.1 | Hiérarchie des classes | 12 | **14** | 🟡 PPTX plus condensé |
| 1.3.2 | Conteneurs haut niveau / intermédiaires | 12 | **14, 15** | ✅ |
| 1.3.3 | Le modèle MVC dans Swing | 12 | **16** | ✅ |
| 1.4 | Première fenêtre Swing | 13 | **17** | ✅ `PremiereFenetre` |
| 1.4.1 | Explication | 13 | **17** | ✅ |
| 1.4.2 | **L'EDT** | 13 | **18** | ✅ ⚠️ PPTX renvoie `SwingWorker` au chap. 2 |
| 1.4.3 | Hériter de `JFrame` | 14 | **19** | ✅ |
| 1.5 | Conteneurs intermédiaires | 14 | **20-22** | ✅ |
| 1.5.1 | `JPanel` | 14 | **20** | ✅ |
| 1.5.2 | `JScrollPane` | 15 | **21** | ✅ |
| 1.5.3 | `JSplitPane` et `JTabbedPane` | 16 | **22** | ✅ |
| 1.6 | Les Layout Managers | 18 | **23, 24** | ✅ |
| 1.6.1 | `FlowLayout` | 19 | **25** | ✅ |
| 1.6.2 | `BorderLayout` | 20 | **26** | ✅ |
| 1.6.3 | `GridLayout` | 21 | **27** | ✅ |
| 1.6.4 | `BoxLayout` | 22 | **28** | ✅ |
| 1.6.5 | `CardLayout` | 23 | **29** | ✅ |
| 1.6.6 | `GridBagLayout` | 25 | **30** | ✅ |
| 1.6.7 | Positionnement absolu (anti-pattern) | 26 | **31** | ✅ |
| 1.7 | Personnalisation de l'apparence | 27 | **32** | ✅ |
| 1.7.1 | Couleurs, polices, bordures, icônes | 27 | **32** | ✅ |
| 1.7.2 | Look and Feel | 28 | **33** | ✅ |
| 1.8 | Dessiner : `paintComponent` | 29 | **34, 35** | ✅ |
| 1.9 | Composants d'affichage et de saisie de texte | 34 | **36, 37** | ✅ |
| 1.10 | Composants de choix | 36 | **38-40** | ✅ |
| 1.10.1 | `JCheckBox`, `JRadioButton`, `ButtonGroup` | 36 | **38** | ✅ |
| 1.10.2 | `JComboBox` | 36 | **39** | ✅ |
| 1.10.3 | `JList` avec `DefaultListModel` | 37 | **39** | ✅ |
| 1.10.4 | `JSpinner`, `JSlider`, `JProgressBar` | 38 | **40** | ✅ |
| 1.11 | Le composant `JTable` | 40 | **41, 42** | ✅ |
| 1.11.1 | `DefaultTableModel` | 40 | **41** | ✅ |
| 1.11.2 | `AbstractTableModel` | 40 | **42** | ✅ |
| 1.11.3 | Rendu personnalisé des cellules | 42 | **42** | ✅ |
| 1.11.4 | `TableRowSorter` | 43 | **42** | ✅ |
| 1.12 | Menus, barres d'outils, menus contextuels | 44 | **43** | ✅ |
| 1.13 | Boîtes de dialogue | 45 | **44** | ✅ |
| 1.13.1 | `JOptionPane` | 45 | **44** | ✅ |
| 1.13.2 | `JFileChooser` et `JColorChooser` | 46 | **44** | 🟡 PPTX les cite seulement |
| 1.13.3 | `JDialog` personnalisée | 47 | ❌ | 🔵 PDF seul |
| 1.14 | Validation des saisies | 48 | **45** | ✅ |
| 1.15 | Résumé du chapitre | 49 | ❌ | 🔵 PDF seul |
| 1.16 | Travaux pratiques | 50-65 | **46, 47, 48, 49** | ✅ 3 TP + autoéval |

**Bilan du croisement :**
- **44 sections du PDF sur 47** ont une diapositive correspondante.
- **3 sections sont propres au PDF** (1.2.3, 1.13.3, 1.15).
- **Aucune section du PPTX n'est absente du PDF** — le PPTX est bien un **sous-ensemble** du PDF pour le chapitre 1.
- **Les TP sont identiques** (mêmes 3 TP, même autoévaluation).

---

## 4. Erreurs et imprécisions identifiées dans les supports

**Conformément à la règle n°5 de la mission (§14), elles seront signalées dans les fiches, jamais reproduites silencieusement.**

| # | Support | Page / slide | Problème | Traitement prévu |
|---|---|---|---|---|
| **1** | PPTX | slide 21 | Le code passe `notes` au constructeur de `JScrollPane` mais la fenêtre affichée montre un `JTextArea` **avec** ses barres : correct. En revanche le titre de l'onglet affiché est « Éditeur de notes » alors que le code fait `setTitle` implicitement absent. | 🟡 **détail cosmétique**, non repris |
| **2** | PDF | p. 45 (slide 44) | `JFileChooser` : `Path p = fc.getSelectedFile().toPath();` — la variable `p` n'est **jamais utilisée**, et `java.nio.file.Path` est importé. Code **valide mais inutile** (démo). | 🔵 signalé comme démonstration |
| **3** | PDF | p. 48 (slide 45) | `Validation.valider()` n'est appelée **qu'une fois** dans `main`, avant l'interaction : la validation ne peut pas refléter une saisie réelle. **Le code est pédagogique, pas opérationnel.** | 🔵 signalé + corrigé en exercice |
| **4** | PDF | p. 34-35 (slides 34-35) | `PanneauStats` déclare `Color[] c` et `int[] h` en variables **locales dans `paintComponent`**, donc recréées à **chaque** cycle de peinture. Fonctionne, mais **contraire aux bonnes pratiques** de performance. | 🟠 signalé comme défaut |
| **5** | PDF | p. 73 (chap. 2) | `SaisieNumerique` compare un `char` à `KeyEvent.VK_BACK_SPACE` (int = 8) : **fonctionne par coïncidence numérique** et **refuse la touche `Suppr`**. **Vérifié par exécution.** | 🔵 déjà documenté (`CHAPITRE_02_EVENEMENTS.md` §4 piège 8) |
| **6** | PDF | p. 71 (chap. 2) | Commentaire `// Quitte l'application à la fermeture` posé sur `DO_NOTHING_ON_CLOSE` : **commentaire faux** (copié-collé de `EXIT_ON_CLOSE`). | 🔵 déjà documenté |
| **7** | PDF | p. 80 (chap. 2) | Solution du TP 2.1 utilisant `switch … case X ->` : syntaxe **Java 14+**, alors que le cours cible Java 17 mais annonce « Java 8+ » ailleurs. **Incohérence de version.** | 🟠 à signaler |
| **8** | PDF | p. 52 et suivantes | Le TP 1 demande « Projet **Maven** ou IDE exécutable », alors que la slide 5 recommande Maven **et** que le projet du professeur est en **Ant**. | 🟡 incohérence d'outillage |
| **9** | ZIP du professeur | `lib/` | Le connecteur JDBC est **à la racine** au lieu de `lib/mysql-connector-j.jar`. `lib/` ne contient qu'un `PLACEHOLDER.txt`. | ✅ **corrigé** dans `pratique-jdbc/` |

---

## 5. Notions insuffisamment couvertes par les documents existants

**Lacunes à combler dans les fiches HTML :**

| # | Notion | Statut actuel | Action |
|---|---|---|---|
| 1 | **`JFileChooser` et `JColorChooser`** (1.13.2) | Le PPTX les cite seulement ; le PDF les traite p. 46 | ✅ à développer |
| 2 | **`JDialog` personnalisée** (1.13.3) | Absent du PPTX, présent PDF p. 47 | ✅ à développer |
| 3 | **`AbstractTableModel` + `TableCellRenderer`** (1.11.2, 1.11.3) | Traité en 2 lignes dans les fiches existantes | ✅ à approfondir |
| 4 | **`TableRowSorter`** (1.11.4) | Mention + piège `convertRowIndexToModel` | ✅ à approfondir |
| 5 | **Sections 1.2.3 et 1.15** | Non traitées | ✅ à reprendre du PDF |
| 6 | **Les 3 TP + l'autoévaluation** (slides 46-49) | Non traités | ✅ à intégrer |
| 7 | **`paintComponent` en profondeur** (1.8, p. 29-33 : 5 pages) | Résumé en 1 section | ✅ **à approfondir sérieusement** |
| 8 | **Les 5 pages du PDF sur `paintComponent`** incluent un TP de dessin | Non exploité | ✅ |

---

## 6. Ce qui n'est PAS dans les sources (à ne pas inventer)

| Notion | Présente dans le support ? |
|---|---|
| `JFXPanel`, JavaFX | Mentionné **en panorama** (1.2) uniquement |
| `GridBagConstraints` exhaustif (tous les champs) | Partiellement (p. 25-26) |
| Les 9 autres chapitres (Java EE, JPA, REST…) | Annoncés seulement (Partie II) |
| Événements (chap. 2) dans le PPTX | ❌ **absent** |
| JDBC (chap. 3) dans le PPTX | ❌ **absent** |

---

## 7. Décisions de conception prises à partir de cet audit

1. **Chapitre 1 → deux sources croisées.** Chaque notion porte sa référence `PDF p. X` **et** `Slide N`.
2. **Chapitres 2 et 3 → PDF seul.** La mention « diapositive non disponible » sera **explicite**.
3. **`comprehension-du-cours/` sert de base rédactionnelle** — pas de recommencer ce qui est déjà écrit et vérifié.
4. **`pratique-jdbc/` sert de base pour le programme intégrateur du chapitre 3** (code déjà testé 21/21).
5. **Les 9 erreurs identifiées** seront signalées dans les fiches avec la mention « ⚠️ imprécision du support » et une correction distincte.
6. **Les 8 lacunes** seront comblées par une lecture directe du PDF, pas par des connaissances générales.
