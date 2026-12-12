package ma.emsi.gestion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TP6Main {

    public static void main(String[] args) {

        try {
            // Initialiser le service de fichiers
            EtudiantFichierService service = new EtudiantFichierService();

            Path fichierCSV = Path.of("data").resolve("etudiants.csv");

            boolean fichierExistant = Files.exists(fichierCSV);

            // Charger les etudiants depuis le CSV
            List<Etudiant> listeEtudiants;

            if (fichierExistant) {
                System.out.println("\nChargement des etudiants...");
                listeEtudiants = service.lister();
            } else {

                // Initialiser les étudiants
                System.out.println("\nInitialisation des étudiants du TP5");
                listeEtudiants = List.of(
                        new Etudiant(1, "Amina", 15.0),
                        new Etudiant(2, "Youssef", 9.0),
                        new Etudiant(3, "Sara", 12.5),
                        new Etudiant(4, "Omar", 14.0),
                        new Etudiant(5, "Lina", 18.0),
                        new Etudiant(6, "Karim", 7.5)
                );
            }

            // Verifier les erreurs d'importation
            boolean erreurs = service.contientErreursImport();

            // Creer le stockage mémoire
            StockageMemoire<Etudiant> stockage = new StockageMemoire<>();

            for (Etudiant e : listeEtudiants) {
                stockage.ajouter(e);
            }

            // Définir la regle d'admission
            RegleAdmission regle = e -> e.getNote() >= 10;

            // Afficher la liste des étudiants
            System.out.println("\n----- LISTE DES ETUDIANTS -----");

            for (Etudiant e : stockage.lister()) {
                System.out.println(e.getId() + " - "+ e.getNom() + " - "+ e.getNote() + "/20");
            }

            // Afficher les etudiants admis
            System.out.println("\n---- ETUDIANTS ADMIS ----");

            List<String> nomsAdmis = AnalyseEtudiants.nomsAdmis(stockage.lister(), regle);

            nomsAdmis.forEach(System.out::println);

            // Calculer la moyenne generale
            double moyenne = stockage.lister().stream().mapToDouble(Etudiant::getNote).average().orElse(0.0);

            System.out.printf("\nMoyenne generale : %.2f/20%n", moyenne);

            // Ne pas sauvegarder si l'importation contient des erreurs
            if (erreurs) {
                System.err.println("\nImportation avec des erreurs");
                System.err.println("Les lignes invalides ont ete ignorees");
                System.err.println("Aucune modification ni sauvegarde");
                return;
            }

            if (!fichierExistant) {
                System.out.println("\nPremier lancement : sauvegarde initiale");

            } else {

                // Modifier la note de Youssef et supprimer Karim
                System.out.println("\n---- MODIFICATION ET SUPPRESSION ----");

                List<Etudiant> nouvelleListe = stockage.lister().stream().filter(e -> e.getId() != 6).map(e -> e.getId() == 2
                        ? new Etudiant(e.getId(),e.getNom(),11.0): e).toList();

                // Mettre a jour le stockage memoire
                stockage = new StockageMemoire<>();

                for (Etudiant e : nouvelleListe) {
                    stockage.ajouter(e);
                }
                System.out.println("Note de Youssef modifiee : 11.0");
                System.out.println("Karim supprime avec succes");
            }

            // Afficher les resultats
            System.out.println("\n---- ETAT FINAL ----");

            for (Etudiant e : stockage.lister()) {
                System.out.println(e.getId() + " - "+ e.getNom() + " - "+ e.getNote() + "/20");
            }
            // Calculer la moyenne finale
            double nouvelleMoyenne = stockage.lister().stream().mapToDouble(Etudiant::getNote).average().orElse(0.0);

            System.out.printf("\nMoyenne finale : %.2f/20%n",nouvelleMoyenne);
            service.exporter(stockage.lister());
            System.out.println("\nFermeture normale du programme");
        } catch (IOException e) {
            System.err.println("\nErreur d'entree/sortie : " + e.getMessage());
            System.err.println("Arret du programme sans sauvegarde");
        }
    }
}
