package etude;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import com.opencsv.CSVWriterBuilder;
import com.opencsv.ICSVWriter;

import arn.ABR;
import arn.ARN;

public class EtudeExp {

    public static void main(String[] args) {

        System.out.println("=== Début de l'étude expérimentale ===");

        // Tailles raisonnables et pédagogiques (conformes à la consigne)
        int[] tailles = {100, 500, 1_000, 2_000, 5_000, 10_000, 20_000};

        Resultats resultats = new Resultats(tailles);

        for (int taille : tailles) {
            System.out.println("Traitement pour n = " + taille);

            List<Integer> clesAleatoires = genererClesAleatoires(taille);
            List<Integer> clesCroissantes = genererClesCroissantes(taille);
            List<Integer> clesAbsentes = genererClesAbsentes(taille);

            // Insertion
            resultats.ajouterTemps("ABR", "Insertion", "Aleatoire", taille,
                    mesurerTempsInsertion(new ABR<>(), clesAleatoires));
            resultats.ajouterTemps("ARN", "Insertion", "Aleatoire", taille,
                    mesurerTempsInsertion(new ARN<>(), clesAleatoires));

            resultats.ajouterTemps("ABR", "Insertion", "Croissant", taille,
                    mesurerTempsInsertion(new ABR<>(), clesCroissantes));
            resultats.ajouterTemps("ARN", "Insertion", "Croissant", taille,
                    mesurerTempsInsertion(new ARN<>(), clesCroissantes));

            // Recherche clés présentes
            resultats.ajouterTemps("ABR", "Recherche", "Aleatoire_Present", taille,
                    mesurerTempsRecherche(new ABR<>(clesAleatoires), clesAleatoires));
            resultats.ajouterTemps("ARN", "Recherche", "Aleatoire_Present", taille,
                    mesurerTempsRecherche(new ARN<>(clesAleatoires), clesAleatoires));

            resultats.ajouterTemps("ABR", "Recherche", "Croissant_Present", taille,
                    mesurerTempsRecherche(new ABR<>(clesCroissantes), clesCroissantes));
            resultats.ajouterTemps("ARN", "Recherche", "Croissant_Present", taille,
                    mesurerTempsRecherche(new ARN<>(clesCroissantes), clesCroissantes));

            // Recherche clés absentes
            resultats.ajouterTemps("ABR", "Recherche", "Aleatoire_Absent", taille,
                    mesurerTempsRecherche(new ABR<>(clesAleatoires), clesAbsentes));
            resultats.ajouterTemps("ARN", "Recherche", "Aleatoire_Absent", taille,
                    mesurerTempsRecherche(new ARN<>(clesAleatoires), clesAbsentes));

            resultats.ajouterTemps("ABR", "Recherche", "Croissant_Absent", taille,
                    mesurerTempsRecherche(new ABR<>(clesCroissantes), clesAbsentes));
            resultats.ajouterTemps("ARN", "Recherche", "Croissant_Absent", taille,
                    mesurerTempsRecherche(new ARN<>(clesCroissantes), clesAbsentes));
        }

        // Sauvegarde CSV (créés dans le dossier d'exécution)
        resultats.sauvegarderCSV("etudeInsertionAleatoire.csv", "Insertion", "Aleatoire");
        resultats.sauvegarderCSV("etudeInsertionCroissante.csv", "Insertion", "Croissant");
        resultats.sauvegarderCSV("etudeRechercheAleatoire_Present.csv", "Recherche", "Aleatoire_Present");
        resultats.sauvegarderCSV("etudeRechercheCroissante_Present.csv", "Recherche", "Croissant_Present");
        resultats.sauvegarderCSV("etudeRechercheAleatoire_Absent.csv", "Recherche", "Aleatoire_Absent");
        resultats.sauvegarderCSV("etudeRechercheCroissante_Absent.csv", "Recherche", "Croissant_Absent");

        System.out.println("=== Fin de l'étude expérimentale ===");
    }

    /* ===================== OUTILS ===================== */

    private static List<Integer> genererClesAleatoires(int taille) {
        List<Integer> cles = new ArrayList<>(taille);
        for (int i = 0; i < taille; i++) cles.add(i);
        Collections.shuffle(cles, new Random());
        return cles;
    }

    private static List<Integer> genererClesCroissantes(int taille) {
        List<Integer> cles = new ArrayList<>(taille);
        for (int i = 0; i < taille; i++) cles.add(i);
        return cles;
    }

    private static List<Integer> genererClesAbsentes(int taille) {
        List<Integer> cles = new ArrayList<>(taille);
        for (int i = taille; i < 2 * taille; i++) cles.add(i);
        return cles;
    }

    private static <T extends Comparable<T>> double mesurerTempsInsertion(ABR<T> structure, List<T> cles) {
        long debut = System.nanoTime();
        for (T cle : cles) structure.add(cle);
        return convertirTemps(debut, System.nanoTime());
    }

    private static <T extends Comparable<T>> double mesurerTempsInsertion(ARN<T> structure, List<T> cles) {
        long debut = System.nanoTime();
        for (T cle : cles) structure.add(cle);
        return convertirTemps(debut, System.nanoTime());
    }

    private static <T extends Comparable<T>> double mesurerTempsRecherche(ABR<T> structure, List<T> cles) {
        long debut = System.nanoTime();
        for (T cle : cles) structure.contains(cle);
        return convertirTemps(debut, System.nanoTime());
    }

    private static <T extends Comparable<T>> double mesurerTempsRecherche(ARN<T> structure, List<T> cles) {
        long debut = System.nanoTime();
        for (T cle : cles) structure.contains(cle);
        return convertirTemps(debut, System.nanoTime());
    }

    private static double convertirTemps(long debut, long fin) {
        return (fin - debut) / 1_000_000_000.0;
    }

    /* ===================== CLASSES INTERNES ===================== */

    private static class Resultats {
        private final int[] tailles;
        private final List<ResultatTest> donnees = new ArrayList<>();

        Resultats(int[] tailles) {
            this.tailles = tailles;
        }

        void ajouterTemps(String structure, String type, String ordre, int taille, double temps) {
            donnees.add(new ResultatTest(taille, structure, type, ordre, temps));
        }

        void sauvegarderCSV(String nomFichier, String type, String ordre) {
            try (ICSVWriter writer = new CSVWriterBuilder(new FileWriter(nomFichier))
                    .withSeparator(';')
                    .build()) {

                String[] header = new String[tailles.length + 1];
                header[0] = "";
                for (int i = 0; i < tailles.length; i++) {
                    header[i + 1] = Integer.toString(tailles[i]);
                }
                writer.writeNext(header);

                ecrireLigne(writer, type, ordre, "ARN");
                ecrireLigne(writer, type, ordre, "ABR");

                System.out.println("CSV créé : " + nomFichier);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void ecrireLigne(ICSVWriter writer, String type, String ordre, String structure) {
            String[] ligne = new String[tailles.length + 1];
            ligne[0] = structure + " - " + type + " - " + ordre;

            for (int i = 0; i < tailles.length; i++) {
                int t = tailles[i];
                double temps = donnees.stream()
                        .filter(r -> r.taille == t && r.structure.equals(structure)
                                && r.type.equals(type) && r.ordre.equals(ordre))
                        .mapToDouble(r -> r.temps)
                        .findFirst()
                        .orElse(0.0);

                ligne[i + 1] = String.format(Locale.US, "%.6f", temps);
            }
            writer.writeNext(ligne);
        }
    }

    private static class ResultatTest {
        int taille;
        String structure, type, ordre;
        double temps;

        ResultatTest(int taille, String structure, String type, String ordre, double temps) {
            this.taille = taille;
            this.structure = structure;
            this.type = type;
            this.ordre = ordre;
            this.temps = temps;
        }
    }
}
