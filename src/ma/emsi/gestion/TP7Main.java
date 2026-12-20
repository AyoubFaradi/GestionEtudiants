package ma.emsi.gestion;
import java.util.List;

public class TP7Main {

    public static void main(String[] args) throws Exception {

        System.out.println("--- TP7 : THREADS ET PROGRAMMATION CONCURRENTE ---");

        // 1. Importation des étudiants
        EtudiantFichierService service = new EtudiantFichierService();
        List<Etudiant> etudiants = service.importer();

        if (service.contientErreursImport()) {
            System.out.println("Attention : certaines lignes du fichier CSV sont incorrectes.");
        }

        List<Etudiant> instantane = Traitements.creerInstantane(etudiants);

        System.out.println("\n--- 1. TRAITEMENTS ET THREADS ---");

        System.out.println("Nombre d'etudiants : " + instantane.size());

        // Test de start() et run()
        Thread threadRun = new Thread(() -> System.out.println("Execution avec run() : " + Thread.currentThread().getName()));
        threadRun.run();

        Thread threadStart = new Thread(() -> System.out.println("Execution avec start() : " + Thread.currentThread().getName()));

        threadStart.start();
        threadStart.join();

        // Test des traitements en parallèle
        Traitements.StatistiquesThread statistiques =
                new Traitements.StatistiquesThread(instantane);

        Thread recherche = new Thread(new Traitements.RechercheRunnable(instantane),"Thread-Recherche");

        Thread export = new Thread(Traitements.creerExportTask(instantane),"Thread-Export");

        statistiques.setName("Thread-Statistiques");
        statistiques.setPriority(Thread.MAX_PRIORITY);
        System.out.println("Etat avant start : " + statistiques.getState());

        long debut = System.nanoTime();

        statistiques.start();
        recherche.start();
        export.start();

        statistiques.join();
        recherche.join();
        export.join();

        long fin = System.nanoTime();

        System.out.println("Etat apres execution : " + statistiques.getState());
        System.out.println("Temps parallele : " + (fin - debut) / 1_000_000 + " ms");

        // Test du deuxième start()
        try {
            statistiques.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("Impossible de relancer un thread deja utilise.");
        }

        System.out.println("\n--- 2. INTERRUPTION ET DAEMON ---");
        Statut.testerInterruption();

        Thread surveillance = Statut.creerSurveillance();
        surveillance.start();

        Thread.sleep(350);
        surveillance.interrupt();
        surveillance.join();

        System.out.println("\n--- 3. GESTION DES INSCRIPTIONS ---");

        System.out.println("\nVersion simple :");
        Inscriptions.lancerAgents(new Inscriptions.Simple());

        System.out.println("\nVersion synchronisee :");
        Inscriptions.lancerAgents(new Inscriptions.Sync());

        System.out.println("\nVersion avec bloc :");
        Inscriptions.lancerAgents(new Inscriptions.Bloc());

        // Test des compteurs
        Inscriptions.testerRaceConditionCompteur();

        System.out.println("\n--- 4. VOLATILE ET ATOMICINTEGER ---");

        Inscriptions.testerVolatile();
        Inscriptions.testerAtomicInteger();

        System.out.println("\n--- TEST STOCK ET CAS ---");

        Inscriptions.testerStock();

        System.out.println("\n--- 5. DEADLOCK ---");

        Deadlock.testerDeadlock();

        Deadlock.testerCorrection();

        System.out.println("\n--- FIN DU TP7 ---");
    }
}
