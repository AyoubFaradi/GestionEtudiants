package ma.emsi.gestion;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Traitements {

    private static final Path DOSSIER_EXPORT = Path.of("export");
    private static final Path FICHIER_EXPORT = DOSSIER_EXPORT.resolve("export.csv");

    // Création d'un instantané indépendant des étudiants
    public static List<Etudiant> creerInstantane(List<Etudiant> etudiants) {
        List<Etudiant> copie = new ArrayList<>();
        for (Etudiant e : etudiants) {
            copie.add(new Etudiant(
                    e.getId(),
                    e.getNom(),
                    e.getNote()
            ));
        }
        return copie;
    }

    // Calcul des statistiques avec les Streams
    public static void calculerStatistiques(List<Etudiant> etudiants) {

        long effectif = etudiants.stream().count();

        OptionalDouble moyenne = etudiants.stream()
                .mapToDouble(Etudiant::getNote)
                .average();

        OptionalDouble minimum = etudiants.stream()
                .mapToDouble(Etudiant::getNote)
                .min();

        OptionalDouble maximum = etudiants.stream()
                .mapToDouble(Etudiant::getNote)
                .max();

        long admis = etudiants.stream()
                .filter(e -> e.getNote() >= 10)
                .count();

        System.out.println("\n--- STATISTIQUES ---");
        System.out.println("Effectif : " + effectif);

        if (effectif == 0) {
            System.out.println("Aucun étudiant à traiter.");
        } else {
            System.out.printf("Moyenne : %.2f%n", moyenne.getAsDouble());
            System.out.println("Note minimale : " + minimum.getAsDouble());
            System.out.println("Note maximale : " + maximum.getAsDouble());
            System.out.println("Nombre d'admis : " + admis);
        }
    }

    // Recherche des étudiants admis
    public static List<Etudiant> rechercherAdmis(List<Etudiant> etudiants) {

        return etudiants.stream().filter(e -> e.getNote() >= 10).collect(Collectors.toList());
    }

    // Export classique
    public static void exporter(List<Etudiant> etudiants) throws IOException {

        Files.createDirectories(DOSSIER_EXPORT);

        try (BufferedWriter writer = Files.newBufferedWriter(FICHIER_EXPORT)) {
            writer.write("id;nom;note");
            writer.newLine();

            for (Etudiant e : etudiants) {
                writer.write(e.getId() + ";" + e.getNom() + ";" + e.getNote());
                writer.newLine();
            }
        }
        System.out.println("Export terminé : " + FICHIER_EXPORT);
    }

    // Thread chargé du calcul des statistiques
    public static class StatistiquesThread extends Thread {
        private final List<Etudiant> etudiants;

        public StatistiquesThread(List<Etudiant> etudiants) {
            this.etudiants = etudiants;
            setName("THREAD-STATISTIQUES");
        }

        @Override
        public void run() {
            try {
                Thread.sleep(300);
                System.out.println("\nExécution de " + getName() + " | ID : " + getId());
                calculerStatistiques(etudiants);

            } catch (InterruptedException e) {
                System.out.println("Calcul des statistiques interrompu.");
                Thread.currentThread().interrupt();
            }
        }
    }
    // Tâche Runnable pour rechercher les étudiants admis
    public static class RechercheRunnable implements Runnable {
        private final List<Etudiant> etudiants;

        public RechercheRunnable(List<Etudiant> etudiants) {
            this.etudiants = etudiants;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(400);

                Thread thread = Thread.currentThread();

                System.out.println("\nExécution de RECHERCHE" + " | Thread : " + thread.getName() + " | ID : " + thread.getId());

                List<Etudiant> admis = rechercherAdmis(etudiants);

                System.out.println("Étudiants admis :");

                for (Etudiant e : admis) {System.out.println(e.getId() + " - " + e.getNom() + " - " + e.getNote());
                }
            } catch (InterruptedException e) {
                System.out.println("Recherche interrompue.");
                Thread.currentThread().interrupt();
            }
        }
    }

    // Création d'une tâche d'export avec une lambda
    public static Runnable creerExportTask(List<Etudiant> etudiants) {

        return () -> {
            try {
                Thread thread = Thread.currentThread();
                System.out.println("\nExécution de EXPORT" + " | Thread : " + thread.getName() + " | ID : " + thread.getId());

                for (Etudiant e : etudiants) {
                    Thread.sleep(120);
                }
                exporter(etudiants);

            } catch (InterruptedException e) {
                System.out.println("Export interrompu.");
                Thread.currentThread().interrupt();

            } catch (IOException e) {
                System.out.println("Erreur pendant l'export : " + e.getMessage());
            }
        };
    }

    // Export annulable par interruption
    public static Runnable creerExportAnnulable(
            List<Etudiant> etudiants,
            AtomicInteger statut) {
        return () -> {
            Path fichierTemporaire = null;

            try {
                Files.createDirectories(DOSSIER_EXPORT);

                fichierTemporaire = Files.createTempFile(DOSSIER_EXPORT,"export-temp-",".csv");

                try (BufferedWriter writer = Files.newBufferedWriter(fichierTemporaire)) {
                    writer.write("id;nom;note");
                    writer.newLine();

                    for (Etudiant e : etudiants) {

                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException();
                        }

                        writer.write(e.getId() + ";" + e.getNom() + ";" + e.getNote());
                        writer.newLine();

                        // Délai permettant de tester l'interruption
                        Thread.sleep(120);
                    }
                }

                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }

                // Publication du fichier uniquement après réussite
                try {
                    Files.move(fichierTemporaire,FICHIER_EXPORT,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING
                    );

                } catch (AtomicMoveNotSupportedException e) {Files.move(fichierTemporaire,FICHIER_EXPORT,StandardCopyOption.REPLACE_EXISTING
                    );
                }
                statut.set(1);
                System.out.println("Export terminé avec succès.");

            } catch (InterruptedException e) {

                statut.set(2);
                System.out.println("Export annulé par interruption.");

                Thread.currentThread().interrupt();

                supprimerFichierTemporaire(fichierTemporaire);

            } catch (IOException e) {
                statut.set(3);
                System.out.println("Échec de l'export : " + e.getMessage());
                supprimerFichierTemporaire(fichierTemporaire);
            }
        };
    }

    private static void supprimerFichierTemporaire(Path fichier) {
        if (fichier != null) {
            try {
                Files.deleteIfExists(fichier);
            } catch (IOException e) {
                System.out.println("Impossible de supprimer le fichier temporaire.");
            }
        }
    }
}
