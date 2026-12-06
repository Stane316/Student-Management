# Version imprimable / PDF

Quatre fichiers, générés à partir des **mêmes 15 pages HTML** que l'espace en ligne. Aucun contenu
n'a été ressaisi : le texte, les encadrés, les tableaux et les blocs de code sont extraits des fichiers
`fiches-html/` par les scripts du dossier `impression/`.

| Fichier | Pages | Contenu |
|---|---|---|
| **`espace-apprentissage-java.pdf`** | 333 | Le livre complet : couverture, mode d'emploi, table des matières, les trois chapitres |
| `chapitre-01-swing.pdf` | 119 | Chapitre 1 seul (Swing) |
| `chapitre-02-evenements.pdf` | 109 | Chapitre 2 seul (événements) |
| `chapitre-03-jdbc.pdf` | 101 | Chapitre 3 seul (JDBC) |

## Ce que contient chaque chapitre

Cinq parties, dans l'ordre de l'espace en ligne : **① Cours · ② Applications · ③ Programme
intégrateur · ④ Fiche de révision · ⑤ Évaluation**. La page d'ouverture de chaque chapitre donne le
numéro de page de chacune ; un rappel « Suite de ce chapitre : … — page N » ferme chaque partie.

## Ce qui a été adapté pour le papier

- Les **sommaires dépliables** deviennent un sommaire de chapitre avec les numéros de page.
- Les blocs **Essentiel / Approfondir / Complément** sont tous ouverts et numérotés : rien n'est caché.
- Les **corrections des exercices** sont imprimées à la suite de l'énoncé : pliez la feuille si vous
  voulez chercher d'abord.
- Les **questions d'évaluation** sont imprimées avec leur **corrigé sous chaque question** (réponse,
  explication, référence de page). Les questions ouvertes gardent leur grille de critères : elles ne
  sont jamais notées automatiquement.
- Les éléments propres à l'écran (boutons, minuteur, historique local, messages cachés) sont retirés.
- Les **16 schémas SVG** sont insérés en images, rendues par le même moteur que les pages web.

## Contrôles effectués sur les PDF

| Contrôle | Résultat |
|---|---|
| Pages sans texte | **0** |
| Pages pauvres en texte (< 12 mots) | **0** |
| Mots hors du cadre de page | **0** (sur les 4 fichiers) |
| Images hors marges | **0** (16 schémas) |
| Signets (menu de navigation du lecteur PDF) | 166 pour le livre complet |
| Titres des pages HTML retrouvés dans le PDF | **359 sur 365** ; les 6 écarts sont des titres de l'interface de quiz (« Choisir son mode », « Mon historique ») volontairement remplacés par des consignes papier |
| Police | DejaVu Sans / DejaVu Sans Mono, **incorporée** au fichier |

## Ce que ces PDF ne prouvent pas

- **Aucune fenêtre Swing n'a été affichée** lors de la production : l'environnement est sans écran
  (`HeadlessException`). Les captures d'interface n'existent donc pas, ici comme dans les pages web.
- La mise en page a été vérifiée par contrôle automatique (débordements, pages vides, présence des
  titres) et par relecture de pages échantillonnées, pas page par page sur les 333.
- Aucune impression sur papier n'a été faite : les réglages sont ceux d'un A4 portrait standard,
  marges de 18 mm.

## Régénérer les PDF

```bash
pip install reportlab pymupdf          # une seule fois
python3 /home/user/impression/diagrammes.py   # extrait les 16 schémas (Chromium requis)
python3 /home/user/impression/construire.py   # écrit les 4 PDF
python3 /home/user/impression/verifier_pdf.py # contrôles de mise en page
python3 /home/user/impression/audit_pdf.py    # comparaison avec les pages HTML
```
