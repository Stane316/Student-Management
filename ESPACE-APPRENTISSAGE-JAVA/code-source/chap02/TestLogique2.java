package espace.chap02;

import java.awt.Color;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * ============================================================================
 *  TestLogique2.java
 *  Vérification de la logique du chapitre 2, SANS interface graphique.
 *  ---------------------------------------------------------------------------
 *  22 assertions, aucun composant créé : le test tourne donc sur un serveur
 *  sans affichage (pas de HeadlessException).
 *
 *      javac -encoding UTF-8 -cp build -d build TestLogique2.java
 *      java -cp build espace.chap02.TestLogique2
 *
 *  Les classes testées sont imbriquées dans AtelierEvenementsSwing et de
 *  visibilité « package » : le test, placé dans le même paquet, y accède par
 *  réflexion. Aucune ligne du programme n'a été modifiée pour le test.
 * ============================================================================
 */
public final class TestLogique2 {

    private static int ok = 0;
    private static int echecs = 0;

    private TestLogique2() {
    }

    /* ---------------------------- utilitaires ---------------------------- */

    private static Class<?> classe(String nomSimple) throws Exception {
        return Class.forName("espace.chap02.AtelierEvenementsSwing$" + nomSimple);
    }

    private static Object instance(String nomSimple, Class<?>[] types, Object... args) throws Exception {
        Constructor<?> c = classe(nomSimple).getDeclaredConstructor(types);
        c.setAccessible(true);
        return c.newInstance(args);
    }

    private static Object appel(Object cible, String methode, Class<?>[] types, Object... args) throws Exception {
        Method m = cible.getClass().getDeclaredMethod(methode, types);
        m.setAccessible(true);
        return m.invoke(cible, args);
    }

    private static void verifier(String libelle, boolean condition) {
        if (condition) {
            ok++;
            System.out.println("  OK    " + libelle);
        } else {
            echecs++;
            System.out.println("  ÉCHEC " + libelle);
        }
    }

    private static Object etudiant(int id, String nom, String prenom, String filiere, double moyenne)
            throws Exception {
        return instance("Etudiant",
                new Class<?>[] { int.class, String.class, String.class, String.class, double.class },
                id, nom, prenom, filiere, moyenne);
    }

    private static String mention(double moyenne) throws Exception {
        return (String) appel(etudiant(0, "X", "Y", "Z", moyenne), "getMention", new Class<?>[0]);
    }

    /* ------------------------------- tests ------------------------------- */

    public static void main(String[] args) throws Exception {

        System.out.println("1. Etudiant.getMention() — les cinq bornes du barème (TP 2.5)");
        verifier("9,99  → Ajourné", "Ajourné".equals(mention(9.99)));
        verifier("10,00 → Passable", "Passable".equals(mention(10.0)));
        verifier("12,00 → Assez bien", "Assez bien".equals(mention(12.0)));
        verifier("14,00 → Bien", "Bien".equals(mention(14.0)));
        verifier("16,00 → Très bien (et non Bien)", "Très bien".equals(mention(16.0)));

        System.out.println("\n2. DepotMemoire — ajout, recherche, suppression, moyenne");
        Object depot = instance("DepotMemoire", new Class<?>[0]);
        int avant = (Integer) appel(depot, "taille", new Class<?>[0]);
        verifier("le dépôt de démonstration contient 6 étudiants", avant == 6);

        Object nouveau = appel(depot, "ajouter",
                new Class<?>[] { String.class, String.class, String.class, double.class },
                "TEST", "Ada", "Réseaux", 13.0);
        verifier("ajouter() renvoie l'étudiant créé, avec son identifiant",
                nouveau != null && (Integer) appel(nouveau, "getId", new Class<?>[0]) == 7);
        verifier("taille() passe à 7 après l'ajout",
                (Integer) appel(depot, "taille", new Class<?>[0]) == 7);
        verifier("parId(7) retrouve l'étudiant ajouté",
                appel(depot, "parId", new Class<?>[] { int.class }, 7) == nouveau);
        verifier("supprimer(999) refuse un identifiant absent",
                !((Boolean) appel(depot, "supprimer", new Class<?>[] { int.class }, 999)));

        double moyenne = (Double) appel(depot, "moyenneGenerale", new Class<?>[0]);
        verifier("moyenne générale = (82 + 13) / 7 = 13,571…",
                Math.abs(moyenne - (95.0 / 7.0)) < 1e-9);
        verifier("compterAdmis() compte les moyennes ≥ 10 : 5 + 1 = 6",
                (Integer) appel(depot, "compterAdmis", new Class<?>[0]) == 6);

        System.out.println("\n3. ModeleEtudiants — cohérence avec le dépôt");
        Object modele = instance("ModeleEtudiants", new Class<?>[] { depot.getClass() }, depot);
        verifier("getRowCount() = 7 lignes",
                (Integer) appel(modele, "getRowCount", new Class<?>[0]) == 7);
        verifier("getColumnCount() = 6 colonnes",
                (Integer) appel(modele, "getColumnCount", new Class<?>[0]) == 6);
        verifier("la colonne 5 (Mention) est calculée, pas stockée",
                "Passable".equals(appel(modele, "getValueAt", new Class<?>[] { int.class, int.class }, 3, 5)));
        verifier("getColumnClass(4) = Double, ce qui rend le tri numérique correct",
                Double.class.equals(appel(modele, "getColumnClass", new Class<?>[] { int.class }, 4)));

        appel(modele, "rafraichir", new Class<?>[0]);
        verifier("rafraichir() conserve les 7 lignes",
                (Integer) appel(modele, "getRowCount", new Class<?>[0]) == 7);
        verifier("la suppression dans le dépôt se répercute sur le modèle",
                supprimerPuisCompter(depot, modele));

        System.out.println("\n4. PanneauChronometre.formater()");
        Method formater = classe("PanneauChronometre").getDeclaredMethod("formater", int.class);
        formater.setAccessible(true);
        verifier("0 s      → 00:00:00", "00:00:00".equals(formater.invoke(null, 0)));
        verifier("59 s     → 00:00:59", "00:00:59".equals(formater.invoke(null, 59)));
        verifier("3 661 s  → 01:01:01", "01:01:01".equals(formater.invoke(null, 3661)));

        System.out.println("\n5. PanneauSouris.Segment — couleur et épaisseur mémorisées");
        Object segment = instance("PanneauSouris$Segment",
                new Class<?>[] { int.class, int.class, int.class, int.class, Color.class, int.class },
                10, 20, 30, 40, Color.RED, 5);
        verifier("le segment garde coordonnées et épaisseur (10,20 → 30,40, ép. 5)",
                litChamp(segment, "epaisseur") == 5
                        && litChamp(segment, "x1") == 10 && litChamp(segment, "y2") == 40);

        System.out.println("\n6. Etudiant.toString()");
        verifier("format « NOM Prénom (filière) »",
                "AGBO Marie (Génie logiciel)".equals(
                        ((String) appel(etudiant(1, "AGBO", "Marie", "Génie logiciel", 14.5),
                                "toString", new Class<?>[0])).toString())
                        && "AGBO Marie (Génie logiciel)".equals(
                                etudiant(1, "AGBO", "Marie", "Génie logiciel", 14.5).toString()));

        System.out.println("\n==================================================");
        System.out.println("RÉSULTAT : " + ok + " assertion(s) OK, " + echecs + " échec(s)");
        System.out.println("==================================================");
        if (echecs > 0) {
            System.exit(1);
        }
    }

    private static int litChamp(Object cible, String nom) throws Exception {
        java.lang.reflect.Field f = cible.getClass().getDeclaredField(nom);
        f.setAccessible(true);
        return f.getInt(cible);
    }

    private static boolean supprimerPuisCompter(Object depot, Object modele) throws Exception {
        Object cible = appel(depot, "parId", new Class<?>[] { int.class }, 7);
        if (cible == null) return false;
        boolean supprime = (Boolean) appel(depot, "supprimer", new Class<?>[] { int.class }, 7);
        appel(modele, "rafraichir", new Class<?>[0]);
        return supprime && (Integer) appel(modele, "getRowCount", new Class<?>[0]) == 6;
    }
}
