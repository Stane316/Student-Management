# Rapport de finalisation — Espace d'apprentissage Java

**Date :** 2026-11-26
**Objet :** état final des 15 pages de l'espace, contrôles réellement exécutés, limites assumées.
**Portée :** `ESPACE-APPRENTISSAGE-JAVA/` uniquement. Aucun fichier du dépôt `Student-Management`
n'a été modifié, aucun commit n'a été fait.

---

## 1. Ce qui est livré

**15 pages HTML** (3 chapitres × 5 pages), autonomes, sans dépendance externe, lisibles hors ligne.
Chiffres mesurés sur les fichiers (`recapitulatif.py`), pas estimés.

| Chapitre | Pages | Caractères de HTML | Blocs de code | Questions d'évaluation |
|---|---|---|---|---|
| 1 — Swing | 5 | 515 398 | 110 | 34 (59 points) |
| 2 — Événements | 5 | 431 105 | 87 | 36 (61 points) |
| 3 — JDBC | 5 | 433 770 | 129 | 40 (50 points notés + 4 questions ouvertes) |
| **Total** | **15 + l'accueil** | **1 380 273** | **326** | **110** |

Plus : `index.html` (accueil et carte de progression), `README.md`, trois documents de suivi,
`assets/css/styles.css` (une seule feuille), `assets/js/` (navigation, quiz, progression),
et `code-source/chap01|02|03/` (les programmes réels dont les fiches sont tirées).

---

## 2. Contrôles exécutés, avec leur résultat

Tous les chiffres ci-dessous viennent de scripts exécutés dans `finalisation/`, pas de lectures.

| Contrôle | Script | Résultat |
|---|---|---|
| Structure des 15 pages (en-tête, navigation, pied, scripts, sections) | `controler.py` | **15 pages, 0 problème** |
| Blocs de code : conformité à la structure attendue | `controler.py` | **326 blocs** (java 202, text 111, sql 11, xml 1, properties 1), tous avec langue, nom de fichier, bouton de copie et `pre > code` |
| Code recopié des fichiers réels | `verif_code.py` | **66 blocs conformes, 1 035 lignes, 0 écart** ; 19 blocs didactiques signalés comme tels ; **3 blocs « Exemple du support » comparés au PDF, 0 écart** |
| Références `PDF p. N` des sections | `verif_pages.py` | **0 fausse référence** (après recalage de 29 mentions) |
| Citations attribuées au support | `citations.py` | **18 justes, 0 décalée** ; 6 citations trop courtes pour l'algorithme, relues à la main sur le texte extrait |
| Liens internes | `liens.py` | **199 liens, 0 cassé** |
| Audit 390 px, 16 pages | `audit390.py` | **0 débordement horizontal**, 0 erreur JS, 16 captures dans `captures/` |
| Cibles tactiles | `audit_cibles.py` | **0 cible sous 34 px** pour la navigation (42 px), les boutons (≥ 42 px), les sommaires (44 px) et les champs (44 px). Les seuls liens plus petits (15 à 19 px) sont des liens **à l'intérieur d'une phrase** (renvois bibliographiques) : les agrandir casserait la lecture, et la règle de taille de cible les exempte explicitement. C'est un choix, pas un oubli. |
| Quiz joué de bout en bout (chap. 3) | `audit_quiz.py` | 40 questions rendues, note calculée (12/20 sur un parcours automatique), détail par niveau, historique enregistré, **0 erreur JS** |

### La convention de pagination, une fois pour toutes

« Page PDF » = **position dans le fichier** (la couverture est la page 1) = folio imprimé **+ 1**.
Le document fait **93 pages** ; le chapitre 3 occupe donc les **pages PDF 82 à 93** (folios 81 à 92),
la dernière page du PDF (position 93, folio 92) portant le TP 3.4. Répartition utile :
§3.11 à §3.12 et les TP 3.1 à 3.3 → **page 92**, TP 3.4 → **page 93**. Toutes les références des
fiches ont été vérifiées sur le texte extrait, page par page, par `verif_pages.py` et `citations.py`.

---

## 3. Corrections apportées pendant la finalisation

Elles sont toutes de nature documentaire : aucune page n'a été remaniée.

1. **29 références de section recalées** d'une page (cours, applications, programme intégrateur),
   puis 2 références de `suivi-apprentissage/couverture-des-chapitres.md`.
2. **Citations mises mot pour mot** : la définition de JDBC (§3.2), la phrase sur les mots de passe
   en dur (§3.4), les énoncés des TP 3.1, 3.2 et 3.4.
3. **Citations recollées à leur page réelle** : DAO → p. 88, injection SQL → p. 85, transaction → p. 87,
   procédure stockée et métadonnées → p. 91, énoncés des TP 3.1 à 3.3 → p. 92, TP 3.4 → p. 93,
   `scolarite.sql` → p. 82.
4. **Titres de blocs « Exemple du support »** : p. 90 → **p. 91** pour les deux extraits de la
   section 3.10 (procédure stockée et métadonnées), avec un titre distinct pour chacun.
5. **Un bloc SQL requalifié** : la procédure `moyenne_filiere` est écrite en Java dans le programme
   (lignes 769-772) ; la fiche la présente en SQL lisible et le dit désormais explicitement.
6. **Boutons de copie et sommaires portés à 44 px**, navigation de chapitre à 42 px : plus aucune
   cible tactile sous 34 px sur les 16 pages (mesuré), hors liens insérés dans une phrase.
7. **`index.html`** : chapitre 3 marqué « validé » ; comptages corrigés à la mesure (46 blocs au
   cours du chap. 3, 40 au chap. 2, 777 lignes pour le programme intégrateur, 6 exercices + 4 TP).
8. **`README.md` et les trois documents de suivi** mis à jour, y compris la convention de pagination.

---

## 3 bis. Version imprimable (PDF)

Ajoutée à la demande, après la finalisation des pages web. **Quatre fichiers dans `PDF/`**, générés à
partir des mêmes pages HTML — aucun contenu ressaisi.

| Fichier | Pages | Signets | Schémas |
|---|---|---|---|
| `espace-apprentissage-java.pdf` (livre complet) | 333 | 167 | 16 |
| `chapitre-01-swing.pdf` | 119 | 56 | 10 |
| `chapitre-02-evenements.pdf` | 109 | 52 | 3 |
| `chapitre-03-jdbc.pdf` | 101 | 56 | 3 |

**Comment c'est produit** : un extracteur (`impression/dom.py`, `impression/construire.py`) lit les
15 pages HTML, les convertit en blocs typés (titres, encadrés, tableaux, listes, blocs de code,
schémas) et les compose avec ReportLab en A4, police DejaVu incorporée. Les 16 schémas SVG sont
rendus en images par Chromium, le même moteur que les pages web.

**Adaptations assumées pour le papier** : sommaires dépliables remplacés par un sommaire paginé ;
niveaux Essentiel / Approfondir / Complément tous ouverts et numérotés ; corrigés imprimés à la suite
des énoncés ; quiz imprimé avec sa correction sous chaque question ; éléments d'interface retirés
(boutons, minuteur, historique local) ; renvoi « Suite de ce chapitre — page N » à la fin de chaque partie.

**Contrôles mesurés** (`impression/verifier_pdf.py`, `impression/audit_pdf.py`) :

| Contrôle | Résultat |
|---|---|
| Pages sans texte | **0** sur les 4 fichiers |
| Pages pauvres en texte (< 12 mots) | **0** |
| Mots sortant du cadre de page | **0** |
| Images hors marges | **0** |
| Titres des pages HTML présents dans le PDF | **359 / 365** ; les 6 écarts sont les titres de l'interface de quiz (« Choisir son mode », « Mon historique »), remplacés volontairement par des consignes papier |

Ce que ces PDF **ne prouvent pas** : aucune impression papier n'a été faite (contrôle automatique et
relecture de pages échantillonnées, pas des 333 pages une à une) ; aucune fenêtre Swing n'y figure,
pour la même raison que dans les pages web (`HeadlessException`).

---

## 4. Limites — ce qui n'est pas vérifié

Elles sont données telles quelles, sans les atténuer.

- **Aucune fenêtre Swing n'a été affichée.** L'environnement de production est sans écran :
  toute tentative d'affichage lève une `HeadlessException`. Les programmes Swing des chapitres 1 et 2
  et la fenêtre du chapitre 3 sont compilés, lus et testés en logique, mais leur **rendu visuel n'a
  pas été observé**. La vérification visuelle reste à faire sur un poste graphique.
- **Un seul moteur de rendu a été mesuré** (Chromium sans interface, à 390 px). Le rendu sur Firefox,
  Safari ou un vrai téléphone n'a pas été contrôlé.
- **Pas de lecteur d'écran, pas de clavier physique** : l'accessibilité est vérifiée par la structure
  (rôles natifs, `aria-current`, contrastes définis en CSS) et non par essai avec une aide technique.
- **Les quiz des chapitres 1 et 2 n'ont pas été rejoués** intégralement pendant la finalisation ;
  seul le quiz du chapitre 3 l'a été. Les pages des chapitres 1 et 2 ont été chargées et mesurées.
- **Les liens sortants** (vers `comprehension-du-cours/`, `comprehension-du-code/`, `pratique-jdbc/`)
  sont vérifiés sur le disque, pas ouverts dans un navigateur.
- **Les mesures de performance JDBC** (connexion, blocage de l'EDT) proviennent d'exécutions réelles
  dans cet environnement (MariaDB 11.8.9, connecteur 9.4.0) ; elles ne préjugent pas d'une autre
  machine ni d'un MySQL 8 d'origine.
- **Les fichiers `captures/*.png`** sont des copies d'écran de la première vue de chaque page à
  390 px, pas des preuves d'un parcours complet page par page.

---

## 5. Comment revérifier soi-même

```bash
cd /home/user/finalisation
python3 controler.py            # structure des 15 pages
python3 verif_pages.py          # références PDF p. N
python3 citations.py            # citations attribuées au support
python3 liens.py                # liens internes
python3 verif_code.py /home/user/ESPACE-APPRENTISSAGE-JAVA/fiches-html/chapitre-03/{cours,applications,programme-integrateur}.html
python3 audit390.py             # 390 px + captures
python3 audit_cibles.py         # cibles tactiles
python3 audit_quiz.py           # quiz complet du chapitre 3
```

`pypdf` est nécessaire pour les contrôles qui lisent le PDF ; `playwright` et son navigateur sans
interface pour les audits d'écran. Les deux sont à réinstaller si l'environnement a été réinitialisé.
