# Progression des fiches

> **Document de reprise.** À lire en premier après une interruption.

**Dernière mise à jour :** 2026-11-26 (finalisation globale)

---

## 1. Sources analysées

| Source | Statut | Détail |
|---|---|---|
| `Cours Partie 1.pdf` (93 p.) | ✅ **analyse complète** | sommaire des 3 chapitres extrait, 48 sections du chap. 1, 23 du chap. 2, 23 du chap. 3 |
| `Java_Avancee_IFRI P1.pptx` (49 slides) | ✅ **analyse complète** | 49 slides lues ; **chapitre 1 uniquement** confirmé |
| `comprehension-du-cours/` (15 fichiers) | ✅ **inventorié et lu** | 4 232 lignes de synthèses déjà rédigées |
| `comprehension-du-code/` (47 fichiers) | ✅ **inventorié** | 5 744 lignes ; **⚠️ dossier 03 non fiable** |
| `pratique-jdbc/` | ✅ **inventorié** | code testé 21/21 sur MariaDB |

---

## 2. Chapitres identifiés

| Chapitre | Titre | PDF | PPTX | Sections |
|---|---|---|---|---|
| **1** | Interfaces graphiques Java : Swing | p. 8-65 | slides 10-49 | **48** |
| **2** | Gestion des événements Java | p. 66-81 | **aucune** | **23** |
| **3** | Java et les bases de données (JDBC) | p. 82-93 | **aucune** | **23** |

---

## 3. Pages prévues par chapitre

**15 pages HTML au total**, 5 par chapitre.

| Chapitre | cours | applications | programme-integrateur | revision | evaluation |
|---|---|---|---|---|---|
| **1** | ✅ | ✅ | ✅ | ✅ | ✅ |
| **2** | ✅ | ✅ | ✅ | ✅ | ✅ |
| **3** | ✅ | ✅ | ✅ | ✅ | ✅ |

> Chapitre 1 : **validé explicitement par l'utilisateur le 2026-11-26**.
> Chapitre 2 : **validé** (sources PDF p. 66-81, aucune diapositive).
> Chapitre 3 : **cinq pages produites, vérifiées et validées par l'utilisateur** (sources PDF p. 82-93, aucune diapositive).
> **Les 15 pages sont donc validées** ; la phase de finalisation globale a été engagée le 2026-11-26.

---

## 4. Légende des statuts

| Statut | Signification |
|---|---|
| ⬜ **Non commencé** | Rien n'a été produit |
| ⏳ **En cours** | Production commencée, non terminée |
| 📄 **Produit** | Fichier écrit, non vérifié |
| 🔍 **En vérification** | Écrit, vérifications techniques en cours |
| 🔧 **À corriger** | Anomalie identifiée, correction à faire |
| ⏸️ **En attente de validation utilisateur** | Terminé techniquement, attend l'accord |
| ✅ **Validé** | Validé explicitement par l'utilisateur |

---

## 5. Journal de production

| Date | Étape | Statut |
|---|---|---|
| 2026-11-27 | Audit documentaire | ✅ **terminé** |
| 2026-11-27 | `inventaire-des-sources.md` | 📄 **produit** |
| 2026-11-27 | `couverture-des-chapitres.md` | 📄 **produit** |
| 2026-11-27 | Architecture des dossiers | ✅ **créée** |
| 2026-11-27 | `assets/css/styles.css` | ✅ **terminé** (22 sections, 4 media queries, impression) |
| 2026-11-27 | `assets/js/*.js` | ✅ **terminé** (navigation, quiz, progression) |
| 2026-11-27 | `README.md` | ✅ **terminé** |
| 2026-11-27 | `index.html` | ✅ **terminé** |
| 2026-11-27 | Chapitre 1 — `cours.html` | ⏸️ produit, vérifié |
| 2026-11-27 | Chapitre 1 — `applications.html` | ⏸️ produit, vérifié |
| 2026-11-27 | Chapitre 1 — `programme-integrateur.html` | ⏸️ produit, vérifié |
| 2026-11-27 | Chapitre 1 — `revision.html` | ⏸️ produit, vérifié |
| 2026-11-27 | Chapitre 1 — `evaluation.html` | ⏸️ produit, vérifié |
| 2026-11-26 | Programme intégrateur : compilation réelle | ✅ `javac -encoding UTF-8 -Xlint:all` → 0 erreur, 0 avertissement, 16 `.class` |
| 2026-11-26 | Programme intégrateur : tests de logique | ✅ `TestLogique` → 18 OK / 0 ÉCHEC |
| 2026-11-26 | Moteur de quiz : 9 correctifs | ✅ vrai/faux, textes à trous, remise en ordre, barème |
| 2026-11-26 | Mise en page mobile : 5 correctifs CSS | ✅ code en ligne, `<select>`, schémas, nav, ancres |
| 2026-11-26 | Coloriseur de code : 1 correctif | ✅ 110 blocs de code vérifiés identiques à la source |
| 2026-11-26 | **Chapitre 1 présenté et validé** | ✅ **validé par l'utilisateur** |
| 2026-11-26 | Chapitre 2 — lecture des sources | ✅ terminé |
| 2026-11-26 | Chapitre 2 — programme intégrateur compilé | ✅ `javac -Xlint:all` → 0/0, **52 `.class`**, test de logique **23 OK / 0 échec** |
| 2026-11-27 | Chapitre 2 — `cours.html` | ⏸️ produit, vérifié (3 244 l., 12 sections, 45 blocs à 3 niveaux, 40 blocs de code) |
| 2026-11-27 | Chapitre 2 — `applications.html` | ⏸️ produit, vérifié (2 645 l., 12 exercices, 21 blocs de code, 11 tableaux) |
| 2026-11-27 | Chapitre 2 — `programme-integrateur.html` | ⏸️ produit, vérifié (1 793 l., 19 blocs, 13 extraits conformes au source) |
| 2026-11-27 | Chapitre 2 — `revision.html` | ⏸️ produit, vérifié (1 434 l., 9 rubriques, 12 pièges, 20 points de checklist) |
| 2026-11-27 | Chapitre 2 — `evaluation.html` | ⏸️ produit, vérifié (776 l., **36 questions**, 11 types, 4 niveaux, 52 points) |
| 2026-11-27 | Chapitre 2 — `index.html` mis à jour | ✅ les 5 pages du chapitre 2 sont accessibles depuis l'accueil |
| 2026-11-27 | **Chapitre 2 présenté et validé** | ✅ **validé par l'utilisateur** |
| 2026-11-27 | Chapitre 3 — MariaDB 11.8.9 + connecteur 9.4.0 | ✅ installés et opérationnels ; base `gestion_scolaire` créée |
| 2026-11-27 | Chapitre 3 — `schema-chap03.sql` et `GestionScolaireJdbc.java` | ✅ 1 778 lignes, 13 classes ; mode `verif` → **21 OK / 0 échec** |
| 2026-11-27 | Chapitre 3 — six applications | ✅ compilées et **exécutées sur la base** (App03_01…06) |
| 2026-11-27 | Chapitre 3 — `programme-integrateur.html` | ⏸️ produit, vérifié (105 817 car., 18 sections, 40 blocs, 27 blocs contrôlés / 0 écart) |
| 2026-11-27 | Chapitre 3 — `cours.html` | ⏸️ produit, vérifié (138 803 car., 12 sections, 46 blocs, 20 blocs contrôlés / 220 lignes / 0 écart) |
| 2026-11-27 | Chapitre 3 — `applications.html` | ⏸️ produit, vérifié (65 434 car., 8 sections, 6 exercices, 33 blocs, 22 contrôlés / 349 lignes / 0 écart) |
| 2026-12-03 | Chapitre 3 — `revision.html` | ⏸️ produit, vérifié (70 265 car., 10 sections, 20 tableaux, 32 `<details>`, 24 points de checklist) |
| 2026-12-03 | Chapitre 3 — `evaluation.html` + `banque3.js` | ⏸️ produit, vérifié (49 049 car., **40 questions**, 11 types, 4 niveaux, 50 points notés + 4 ouvertes) |
| 2026-12-03 | Chapitre 3 — correctifs CSS et liens | ✅ `td.longue` (débordement 760 px), `<pre>` nus encadrés, lien Accueil `../../index.html` |
| 2026-12-03 | Chapitre 3 — `index.html` mis à jour | ✅ carte du chapitre 3 active, chapitres 1 et 2 marqués « validés » |
| 2026-11-26 | **Chapitre 3 validé par l'utilisateur** | ✅ **les 15 pages sont validées** |
| 2026-11-26 | Finalisation — pagination du chapitre 3 | ✅ convention « page PDF = position » actée ; carte `carte_pdf.py` / `index_pdf.py` ; **29 `ref-source` recalés** puis contrôlés (**0 fausse référence**) |
| 2026-11-26 | Finalisation — citations attribuées au support | ✅ **18 justes, 0 décalée** : citation JDBC alignée mot pour mot, « Ne jamais écrire de mots de passe en dur » (p. 84), DAO (p. 88), injection SQL (p. 85), transaction (p. 87), énoncés de TP (p. 92-93) |
| 2026-11-26 | Finalisation — `index.html` | ✅ chapitre 3 marqué **« validé »** ; comptages corrigés (46 blocs au cours du chap. 3, 40 au chap. 2, 777 lignes pour le programme intégrateur, 6 exercices + 4 TP) |
| 2026-11-26 | Finalisation — accessibilité tactile | ✅ `.btn-copier` (66 boutons) et `summary` du sommaire portés à **44 px** : 16 pages sans aucune cible interactive sous 34 px |
| 2026-11-26 | Finalisation — audit 390 px et parcours réel | ✅ 16 pages à 390 px : **0 débordement**, 0 erreur JS, captures dans `finalisation/captures/` ; quiz du chap. 3 joué en entier (40 q. → **12/20**, historique enregistré) ; **199 liens internes, 0 cassé** |
| 2026-11-26 | **Version imprimable (PDF)** | ✅ 4 fichiers dans `PDF/` (livre complet 333 p. + 3 chapitres) ; 16 schémas insérés, 167 signets, **0 page vide, 0 débordement**, 359 titres sur 365 retrouvés (les 6 écarts = interface de quiz retirée) |

---

## 6. Vérifications à effectuer pour le chapitre 1

| Vérification | Statut | Preuve |
|---|---|---|
| Couverture des 48 sections du chapitre 1 | ✅ | `cours.html` : 16 sections `s1-1`…`s1-16`, **49** ancres de source |
| Références PDF + slide pour chaque notion | ✅ | 49 `p.ref-source` ; réattributions corrigées après recoupement PDF↔PPTX |
| Programme intégrateur : code complet, testé, exécutable | ✅ | `javac -encoding UTF-8 -Xlint:all` → **0 erreur / 0 avertissement**, **16 `.class`** ; `TestLogique` → **18 OK / 0 ÉCHEC** |
| Corrections du quiz : exactes et justifiées | ✅ | 34 questions, **0 erreur d'intégrité** ; 11 types, 4 niveaux ; chaque correction a `explication` + `reference` |
| Calcul des scores (barème, /20, détail) | ✅ | réponses justes → **20/20** ; réponses fausses → **0/20** ; ouvertes **hors barème** ; crédit partiel des QCM multiples vérifié |
| Tous les liens relatifs fonctionnels | ✅ | 6 pages HTML, **0 lien cassé** (vérification sur disque) |
| Responsive 375 px (téléphone) | ✅ | 320 / 375 / 414 / 768 / 1280 px × 6 pages : **aucun débordement horizontal** ; parcours complet joué dans Chromium à 375 px |
| Ouverture en `file://` sans réseau | ✅ | **0 requête réseau** émise sur les 6 pages ; 0 CDN, 0 police distante, 0 image distante |
| `localStorage` : gestion d'erreur si indisponible | ✅ | `localStorage` rendu inopérant de force : bandeau d'alerte, historique signalé indisponible, **quiz entièrement fonctionnel**, 0 exception |
| Export / import de progression | ✅ | export JSON produit ; import valide → 2 lignes ; import invalide → alerte + historique intact |
| Aucun CDN, aucune police distante, aucune image distante | ✅ | confirmé par la mesure réseau ci-dessus |
| Mode entraînement vs mode évaluation réellement distincts | ✅ | entraînement : bouton « Vérifier » + indices ; évaluation : **0 bouton Vérifier, 0 indice**, tirage mélangé, correction à la fin |
| **Colorisation du code non destructrice** | ✅ | **110 blocs** de code comparés au texte source : **0 écart** |

---

## 6 bis. Vérifications effectuées pour le chapitre 2

| Vérification | Statut | Preuve |
|---|---|---|
| Programme intégrateur : compilation | ✅ | `javac -encoding UTF-8 -Xlint:all` sur `AtelierEvenementsSwing.java` + `TestLogique2.java` → **0 erreur, 0 avertissement**, **53 `.class`** |
| Programme intégrateur : logique | ✅ | `TestLogique2` (réflexion, sans interface) → **23 assertions OK, 0 échec** |
| Programme intégrateur : exécution | ⚠️ | `HeadlessException` attendue : environnement sans affichage. **Aucune fenêtre n'a été observée** |
| Extraits de code du programme intégrateur | ✅ | **13 extraits** comparés ligne à ligne au fichier source : **0 écart** |
| Code des exercices compilable | ✅ | **12 fichiers** extraits de `applications.html` compilés ensemble : 0 erreur, 0 avertissement |
| Code des exercices exécutable | ⚠️ | non exécuté (aucun affichage disponible) |
| Colorisation du code non destructrice | ✅ | 21 blocs (applications), 19 (programme), 7 (révision), 40 (cours) : texte rendu **identique à la source** |
| `data-hl` dans les bornes | ✅ | tous les blocs vérifiés : aucune ligne surlignée hors du bloc |
| Validation des pages (structure) | ✅ | analyse par pile `html.parser` : **0 erreur** sur les 5 pages |
| Responsive 320 / 375 / 414 / 768 / 1280 px | ✅ | **50 chargements** (10 pages × 5 largeurs) : **aucun débordement réel**, 0 erreur JS, **0 requête réseau** |
| Quiz : tirage et barème | ✅ | série complète de 36 questions jouée dans Chromium : note calculée, détail par niveau, historique enregistré |
| Quiz : les 4 niveaux | ✅ | 10 / 9 / 9 / 8 questions ; notes maximales 4 / 3,5 / 7 / 6 sur 20 |
| Quiz : les 11 types | ✅ | les 11 types sont présents ; appariement (5 options), remise en ordre (6 éléments, 12 boutons) rendus correctement |
| Liens relatifs | ✅ | **124 liens** vérifiés sur disque + ancres internes : **0 lien cassé** |
| Aucun CDN, police ou image distante | ✅ | 0 requête réseau sur les 10 pages |
| Correctifs CSS ajoutés | ✅ | `th/td code { white-space: nowrap }`, `td code.longue`, `.legende-code code`, `.niveau > summary { flex-wrap: wrap }` |

---

## 6 ter. Vérifications effectuées pour le chapitre 3

| Vérification | Statut | Preuve |
|---|---|---|
| Programme intégrateur : compilation | ✅ | `javac -encoding UTF-8 -Xlint:all` sur `GestionScolaireJdbc.java` → **0 erreur, 0 avertissement**, **13 classes internes** |
| Programme intégrateur : mode `verif` | ✅ | **21 contrôles OK / 0 échec** sur MariaDB 11.8.9 / connecteur 9.4.0 |
| Applications : compilation et exécution | ✅ | 6 applications compilées ; App03_01 → SQLState 42000/08S01/28000/08001 ; App03_02 → 2 lignes (injection) contre 0 ; App03_04 → 70 000 F conservés, 23 000 en rollback, 65 000 dans le cas fautif ; App03_06 → `HeadlessException` attendue, **aucune capture de fenêtre** |
| Classes du support (paquet `support/`) | ✅ | `VerifSupport` → **8 OK / 0 échec** |
| Mesures sur les valeurs NULL | ✅ | `VerifNull` → 11 mesures (`getDouble` sur NULL = `0.0`, `wasNull()` = `true`, etc.) |
| Extraits de code du programme intégrateur | ✅ | **27 blocs** comparés au fichier source : **0 écart** |
| Extraits de code du cours | ✅ | **20 blocs** java/sql, 220 lignes : **0 écart** |
| Code des exercices | ✅ | **22 blocs**, 349 lignes : **0 écart** |
| Structure des pages | ✅ | sections équilibrées (12/8/18/10/4), `nav-chapitre`, pied de page et scripts présents sur les 5 pages |
| Responsive 390 px (sans débordement horizontal) | ✅ | 5 pages du chapitre 3 + 10 pages des chapitres 1 et 2 + l'accueil : **largeur 390 px exactement** (largeur du document = largeur de la fenêtre = 390), 0 erreur JS, 16 captures dans `finalisation/captures/` |
| Quiz : les 4 niveaux et les 11 types | ✅ | 12 / 10 / 8 / 6 notées + 4 ouvertes ; série niveau 1 → 13,5/20, série niveau 4 → 13,5/20 avec avertissement sur les 4 ouvertes |
| Quiz : modes entraînement et évaluation | ✅ | entraînement : boutons « Vérifier » ; évaluation : **0 bouton Vérifier, 0 indice**, tirage mélangé |
| Liens relatifs | ✅ | **199 liens internes** sur 16 pages (mesure refaite après la finalisation) : **0 cassé** |
| Aucun CDN, police ou image distante | ✅ | aucun `http` externe dans les 5 pages |

---

## 7. Finalisation globale (2026-11-26)

Le chapitre 3 ayant été validé, la finalisation des 15 pages a été menée. Ce qui a été **mesuré** :

| Contrôle | Résultat |
|---|---|
| Structure des 15 pages (`finalisation/controler.py`) | **15 pages, 0 problème** |
| Blocs de code | **326** (java 202, text 111, sql 11, xml 1, properties 1) — tous avec `data-lang`, nom de fichier, bouton de copie |
| Code recopié des sources (`verif_code.py`) | **66 blocs conformes, 1 035 lignes, 0 écart** ; **19 blocs didactiques** sans source dans le dépôt (écrits pour la fiche et signalés comme tels) ; **3 blocs « Exemple du support »** comparés au texte du PDF (p. 85 et p. 91) : **0 écart** |
| Références `PDF p. N` (`verif_pages.py`) | **0 fausse référence** après recalage de 29 mentions |
| Citations attribuées au support (`finalisation/citations.py`) | **18 justes, 0 décalée** ; 6 citations courtes non vérifiables automatiquement (mots isolés, sorties de programme) — vérifiées à la main sur le texte extrait |
| Liens internes (`finalisation/liens.py`) | **199 liens, 0 cassé** |
| Audit 390 px (`finalisation/audit390.py`) | **16 pages, 0 débordement horizontal**, 0 erreur JS, 16 captures dans `finalisation/captures/` |
| Cibles tactiles (`finalisation/audit_cibles.py`) | **aucune cible sous 34 px** : navigation 42 px, boutons ≥ 42 px, sommaires 44 px, champs 44 px — hors liens insérés dans une phrase |
| Quiz joué de bout en bout (`finalisation/audit_quiz.py`) | 40 questions rendues, **note calculée**, détail par niveau, **historique enregistré**, 0 erreur JS |

Ce qui reste **non vérifié**, et qui doit être dit tel quel :

- **Aucune fenêtre Swing n'a été affichée** : l'environnement est sans écran (`HeadlessException`). La
  vérification visuelle des chapitres 1 à 3 reste à faire sur un poste graphique.
- Les affichages de quiz ont été mesurés sur Chromium uniquement (un seul moteur de rendu).
- Le rendu à 390 px est mesuré page par page, sans interaction de clavier physique ni lecteur d'écran.
- Les mesures de performance de JDBC (temps de connexion, blocage de l'EDT) proviennent d'exécutions
  réelles sur MariaDB 11.8.9 dans cet environnement ; elles ne préjugent pas des temps sur une autre machine.

---

## 8. Contraintes permanentes

- ❌ **Aucune modification** du dépôt `Student-Management`.
- ❌ **Aucun commit, aucun push, aucune publication.**
- ❌ **Aucune suppression** de document pédagogique existant.
- ✅ Tout reste dans `ESPACE-APPRENTISSAGE-JAVA/`, **hors du dépôt**.
- ✅ **Un seul chapitre à la fois.**
