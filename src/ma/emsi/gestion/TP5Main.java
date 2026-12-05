package ma.emsi.gestion;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class TP5Main {
    public static void main(String[] args) {

        // EXERCICE 1 : CREER UN STOCKAGE GENERIQUE
        // 1.3 : Creer un stockage d'etudiants
        Stockage<Etudiant> etudiants = new StockageMemoire<>();
        // Inserer les six etudiants
        etudiants.ajouter(new Etudiant(1, "Amina", 15.0));
        etudiants.ajouter(new Etudiant(2, "Youssef", 9.0));
        etudiants.ajouter(new Etudiant(3, "Sara", 12.5));
        etudiants.ajouter(new Etudiant(4, "Omar", 14.0));
        etudiants.ajouter(new Etudiant(5, "Lina", 18.0));
        etudiants.ajouter(new Etudiant(6, "Karim", 7.5));

        // Afficher les etudiants
        System.out.println("\nListe des etudiants :");

        for (Etudiant e : etudiants.lister()) {System.out.println(e.getId() + " - " + e.getNom() + " - " + e.getNote());
        }

        // Creer un stockage de filieres
        Stockage<String> filieres = new StockageMemoire<>();

        filieres.ajouter("Informatique");
        filieres.ajouter("Reseaux");

        System.out.println("\nListe des filieres :");
        System.out.println(filieres.lister());

        // Verifier que lister() retourne une copie
        List<Etudiant> copie = etudiants.lister();
        copie.clear();

        System.out.println("\nApres vidage de la copie :");
        System.out.println("Nombre d'etudiants dans le stockage : " + etudiants.lister().size());

        // Predicate d'admission du TP3
        Predicate<Etudiant> admission = e -> e.getNote() >= 10;

        // Adapter le Predicate a RegleAdmission
        RegleAdmission regle = admission::test;

        // Passer une nouvelle copie a nomsAdmis
        List<Etudiant> copieAdmis = etudiants.lister();
        System.out.println("\nNoms des etudiants admis :");

        System.out.println(AnalyseEtudiants.nomsAdmis(copieAdmis, regle)
        );

        // 1.4 : Cette ligne ne compile pas
        // etudiants.ajouter("Informatique");


        // EXERCICE 2 : RECHERCHE GENERIQUE

        // Recuperer les listes du stockage
        List<Etudiant> listeEtudiants = etudiants.lister();
        List<String> listeFilieres = filieres.lister();

        // 2.2 : Rechercher l'etudiant ayant l'identifiant 3
        Optional<Etudiant> resultatEtudiant = OutilsGeneriques.trouverPremier(
                        listeEtudiants,e -> e.getId() == 3);

        System.out.println("\nRecherche de l'etudiant ID 3 :");
        resultatEtudiant.ifPresentOrElse(e -> System.out.println(e.getNom()),
                () -> System.out.println("Aucun etudiant trouve")
        );

        // Rechercher une filiere commencant par R

        Optional<String> resultatFiliere = OutilsGeneriques.trouverPremier(
                        listeFilieres,f -> f.startsWith("R"));

        System.out.println("\nFiliere commencant par R :");
        System.out.println(resultatFiliere);

        // 2.3 : Rechercher un identifiant absent (999)
        Optional<Etudiant> resultatAbsent = OutilsGeneriques.trouverPremier(
                        listeEtudiants,e -> e.getId() == 999);

        System.out.println("\nRecherche de l'ID 999 :");
        System.out.println(resultatAbsent);

        // Rechercher dans une liste vide
        List<Etudiant> listeVide = new ArrayList<>();

        Optional<Etudiant> resultatVide = OutilsGeneriques.trouverPremier(
                        listeVide,e -> e.getId() == 3);

        System.out.println("\nRecherche dans une liste vide :");
        System.out.println(resultatVide);


        // EXERCICE 3 : COPIER DES NOTES ENTRE DEUX LISTES

        // 3.1 : Creer la liste source
        List<Integer> notesEntieres = new ArrayList<>(List.of(12, 15, 18));

        // Creer la liste destination
        List<Number> destination = new ArrayList<>();
        destination.add(12.5);

        // 3.2 : Copier les elements
        OutilsGeneriques.copier(notesEntieres, destination);

        // 3.3 : Afficher les deux listes
        System.out.println("\nListe destination :");
        System.out.println(destination);

        System.out.println("\nListe source :");
        System.out.println(notesEntieres);

        // 3.4 : Analyser les deux lignes
        // OutilsGeneriques.copier(destination, notesEntieres);
        // List<Number> nombres = notesEntieres;

    }
}
