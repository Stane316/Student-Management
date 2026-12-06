# Espace d'apprentissage Java avancé

**Fiches HTML autonomes, hors ligne, pensées d'abord pour le téléphone.**

Ce dossier transforme le cours « Programmation Java Avancée » (Swing · JDBC · Java EE) et ses
49 diapositives en un support d'apprentissage consultable partout, sans installation, sans
connexion, sans dépendance externe.

---

## Démarrage immédiat

**Ouvrez `index.html`** dans votre navigateur (double-clic, ou clic droit → « Ouvrir avec »).

Aucune installation, aucun serveur, aucune connexion Internet n'est nécessaire.

### En version imprimable (PDF)

Le dossier **`PDF/`** contient le même contenu prêt à imprimer ou à lire hors ligne sur une liseuse :

| Fichier | Pages |
|---|---|
| `espace-apprentissage-java.pdf` — le livre complet | 333 |
| `chapitre-01-swing.pdf` | 119 |
| `chapitre-02-evenements.pdf` | 109 |
| `chapitre-03-jdbc.pdf` | 101 |

Ils sont **générés à partir de ces mêmes pages HTML** (aucun contenu ressaisi) et contiennent en plus
un sommaire paginé, les 16 schémas en image, les corrigés de tous les exercices et des 110 questions.
La méthode et les contrôles sont décrits dans `PDF/LISEZ-MOI.md`.

### Si le style ne s'affiche pas sur le téléphone

Ouvrir `installer-sur-telephone.html` (lien en bas du bloc « Version imprimable » de l'accueil).
Cause la plus fréquente : l'adresse commence par `content://` — Android a ouvert le fichier **à
l'intérieur du ZIP**, donc le CSS et le JS voisins sont inaccessibles. Il faut décompresser l'archive
et ouvrir `index.html` depuis le dossier extrait.

### Sur téléphone

1. Copiez le dossier complet sur le téléphone (câble USB, carte SD, ou envoi de fichier).
2. Ouvrez le fichier `index.html` avec votre navigateur.
3. Facultatif : « Ajouter à l'écran d'accueil » pour y accéder en un geste.

> Sur Android, ouvrir un fichier local depuis le gestionnaire de fichiers fonctionne directement.
> Sur iPhone, utilisez l'application **Fichiers** puis « Partager → Ouvrir dans Safari ».

---

## Ce que contient cet espace

```
ESPACE-APPRENTISSAGE-JAVA/
├── index.html                  ← point d'entrée
├── README.md                   ← ce fichier
│
├── fiches-html/
│   ├── assets/                 ← ressources communes aux 15 pages
│   │   ├── css/styles.css      ← feuille de styles unique (palette bleue, mobile-first)
│   │   └── js/
│   │       ├── navigation.js   ← sommaire, coloration du code, copie, progression de lecture
│   │       ├── quiz.js         ← moteur d'évaluation (11 types, 4 niveaux, note sur 20)
│   │       └── progression.js  ← suivi de lecture, export / import
│   │
│   ├── chapitre-01/            ← Swing
│   │   ├── cours.html
│   │   ├── applications.html
│   │   ├── programme-integrateur.html
│   │   ├── revision.html
│   │   └── evaluation.html
│   ├── chapitre-02/            ← Événements
│   │   ├── cours.html
│   │   ├── applications.html
│   │   ├── programme-integrateur.html
│   │   ├── revision.html
│   │   └── evaluation.html
│   └── chapitre-03/            ← JDBC
│       ├── cours.html
│       ├── applications.html
│       ├── programme-integrateur.html
│       ├── revision.html
│       └── evaluation.html
│
├── PDF/                        ← version imprimable (livre complet + 3 chapitres)
├── RAPPORT-DE-FINALISATION.md  ← contrôles exécutés et limites
│
└── suivi-apprentissage/
    ├── inventaire-des-sources.md      ← ce qui existe, ce qui a été lu, ce qui manque
    ├── couverture-des-chapitres.md    ← toutes les notions à traiter, une par ligne
    └── progression-des-fiches.md      ← où en est la production
```

---

## Les cinq pages d'un chapitre

| Page | Ce que vous y faites | Comment elle est construite |
|---|---|---|
| **`cours.html`** | Vous apprenez. | Chaque notion du support, avec **trois niveaux de lecture** : *l'essentiel* (ouvert par défaut), *l'approfondissement*, *le complément*. Chaque notion indique sa source : page du PDF et numéro de diapositive. |
| **`applications.html`** | Vous vous entraînez. | Des exemples progressifs, puis des exercices dont la **correction est masquée** : vous cherchez d'abord. |
| **`programme-integrateur.html`** | Vous lisez du code réel. | Un programme **complet, fonctionnel et commenté** — pas un énoncé. Plus les choix techniques, les alternatives écartées et les améliorations possibles. |
| **`revision.html`** | Vous consolidez. | Neuf rubriques fixes : essentiel · définitions · vocabulaire · syntaxes · différences · pièges · réflexes · questions probables · checklist. |
| **`evaluation.html`** | Vous vous évaluez. | Un quiz **noté sur 20**, corrigé et justifié, avec historique et export des résultats. |

---

## Fonctionnement de l'évaluation

### Deux modes réellement différents

| | **Entraînement** | **Évaluation** |
|---|---|---|
| Correction | immédiate, question par question | à la fin, toutes ensemble |
| Indices | disponibles | aucun |
| Ordre des questions | fixe (ordre du cours) | **mélangé** |
| Objectif | apprendre de ses erreurs | se mesurer |

### Onze types de questions

QCM à réponse unique · QCM à réponses multiples · vrai/faux · appariement · texte à trous ·
remise en ordre · lecture de code · détection d'erreur · réponse courte · analyse ouverte ·
programme à compléter.

### Quatre niveaux

| Niveau | Nom | Ce qu'on vous demande |
|---|---|---|
| 1 | Connaissance | Restituer une définition, reconnaître une syntaxe |
| 2 | Compréhension | Expliquer un comportement, distinguer deux notions voisines |
| 3 | Application | Choisir le bon outil, écrire la ligne qui manque, corriger une erreur |
| 4 | Analyse | Lire un programme, anticiper un résultat, justifier un choix |

### Le calcul de la note

La note est **ramenée sur 20** proportionnellement au barème effectif de la série :

```
note = (points obtenus ÷ points totaux de la série) × 20
```

Chaque question affiche son nombre de points. Le détail par niveau apparaît à la fin.

**Les questions ouvertes ne sont jamais notées automatiquement.** Elles sont présentées avec une
grille de critères ; vous vous évaluez vous-même. Le total affiché précise combien de questions
sont concernées.

---

## Vos données

La progression et les scores sont stockés **uniquement sur votre appareil**
(`localStorage` du navigateur). Rien n'est transmis.

**Ce stockage n'est pas fiable** : navigation privée, nettoyage du navigateur, changement
d'appareil, ou ouverture en `file://` peuvent le rendre indisponible ou l'effacer.

C'est pourquoi chaque page propose :

- **Exporter** → un fichier `.json` téléchargé ;
- **Importer** → avec **confirmation obligatoire** avant tout écrasement ;
- un message clair si le stockage est indisponible — les pages restent entièrement utilisables.

---

## Contraintes techniques respectées

| Exigence | Comment elle est tenue |
|---|---|
| **Hors ligne complet** | Aucun lien vers un CDN, aucune police distante, aucune image distante, aucune bibliothèque externe. Zéro requête réseau. |
| **Compatible `file://`** | Tous les liens sont relatifs. Aucun module ES6, aucun `fetch`, aucun service worker. |
| **Mobile d'abord** | Styles écrits pour 375 px ; les media queries n'ajoutent que du confort desktop. Cibles tactiles ≥ 44 px. |
| **Pas de débordement horizontal** | Les tableaux et les blocs de code défilent dans **leur propre cadre**. |
| **Palette bleue sobre** | Variables CSS centralisées en tête de `styles.css`. |
| **`localStorage` non supposé fiable** | Test d'écriture au chargement, `try/catch` partout, repli par copie manuelle, export/import manuel. |
| **Aucun bouton décoratif** | Chaque bouton a un effet vérifiable. |
| **Pas de fausse précision** | Les questions ouvertes renvoient à une grille de critères, jamais à une note inventée. |

---

## Accessibilité

- Structure sémantique (`header`, `nav`, `main`, `section`, `article`, `footer`).
- Navigation au clavier : tous les contrôles sont des `button`, `a`, `input` ou `select` natifs.
- `aria-current="page"` sur l'onglet actif, `aria-pressed` sur les modes.
- Le sens n'est **jamais** porté par la couleur seule : chaque code couleur est doublé d'un texte.
- Respect de `prefers-reduced-motion`.
- Feuille d'impression : le contenu des sections repliées est déplié automatiquement.

---

## Sources

| Support | Couverture |
|---|---|
| `Cours Partie 1.pdf` — 93 pages | Chapitre 1 p. 8-65 · Chapitre 2 p. 66-81 · Chapitre 3 p. 82-93 |
| `Java_Avancee_IFRI P1.pptx` — 49 diapositives | **Chapitre 1 uniquement** (diapos 10 à 49) |

> **Conséquence assumée :** pour les chapitres 2 et 3, aucune référence de diapositive ne peut être
> fournie — elles n'existent pas. Les fiches l'indiquent explicitement.

---

## État de production

| Chapitre | Statut |
|---|---|
| **1 — Swing** | **Validé** (2026-11-26) |
| **2 — Événements** | **Validé** |
| **3 — JDBC** | **Validé** (2026-11-26) |

**Les 15 pages sont produites, vérifiées et validées.** Ensemble : environ 1 380 000 caractères de HTML,
326 blocs de code, 199 liens internes (aucun cassé), 16 pages contrôlées à 390 px sans débordement
horizontal.

Le chapitre 2 représente 5 pages et environ 431 000 caractères de HTML, un programme intégrateur de
1 455 lignes (11 classes, compilé sans avertissement, 23 assertions de logique) et une banque de
36 questions d'évaluation.

Le chapitre 3 représente 5 pages et environ 433 000 caractères de HTML, un programme intégrateur de
1 777 lignes (13 classes, vérifié sur une vraie base : **21 contrôles sur 21**), six applications
compilées et exécutées sur MariaDB 11.8.9, et une banque de **40 questions** (36 notées sur 50 points,
4 questions ouvertes). Les mesures du chapitre — 2 lignes obtenues par injection contre 0 avec un
`PreparedStatement`, 70 000 F conservés après un `rollback`, connexion de 12,30 à 1,82 ms, EDT bloqué
2 009 ms contre 108 ms — viennent toutes d'exécutions réelles, pas de lectures.

Le détail se trouve dans `suivi-apprentissage/progression-des-fiches.md`, et le bilan complet
(contrôles exécutés, corrections apportées, limites assumées) dans **`RAPPORT-DE-FINALISATION.md`**,
à la racine de cet espace.

### Comment les références de page se lisent

Chaque notion renvoie au support sous la forme `PDF p. N`. **N est la position dans le fichier PDF**
(la couverture compte pour la page 1), ce qui correspond au numéro imprimé en bas de page **plus un**.
Exemple : le chapitre 3 occupe les pages PDF 82 à 93, alors que les folios imprimés vont de 81 à 92.
Un contrôle automatique (`finalisation/verif_pages.py`) vérifie que chaque référence pointe sur une page
qui contient bien ce qu'elle annonce.

---

## Ce que ces fiches ne font pas

- Elles **ne remplacent pas** le support du professeur : chaque notion porte sa référence pour vérification.
- Elles **ne fabriquent aucun contenu** : ce qui vient du cours est référencé, ce qui est un complément est signalé comme tel.
- Elles **ne prétendent pas** avoir affiché les fenêtres Swing : aucun environnement graphique n'était disponible lors de la production. Le programme intégrateur est vérifié par compilation et par lecture, la vérification visuelle reste à faire sur votre machine.
- Elles **ne notent pas** les réponses ouvertes.
