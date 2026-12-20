package ma.emsi.gestion;

public class Statut {

    // Tester l'interruption d'un thread
    public static void testerInterruption() {
        System.out.println("\n--- TEST INTERRUPTION ---");

        Thread travailleur = new Thread(() -> {

            System.out.println("Travailleur demarre.");

            while (!Thread.currentThread().isInterrupted()) {
                // Le thread attend une interruption
            }

            System.out.println("isInterrupted() : " + Thread.currentThread().isInterrupted());
            System.out.println("Travailleur termine.");

        }, "TRAVAILLEUR");

        travailleur.start();

        try {
            Thread.sleep(200);
            System.out.println("Avant interruption : " + travailleur.isInterrupted());

            travailleur.interrupt();
            travailleur.join();

            System.out.println("Etat final : " + travailleur.getState());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Comparer isInterrupted() et Thread.interrupted()
        Thread test = new Thread(() -> {

            Thread.currentThread().interrupt();

            System.out.println("\n--- TEST DU STATUT ---");

            System.out.println("isInterrupted() : " + Thread.currentThread().isInterrupted());

            System.out.println("Thread.interrupted() : " + Thread.interrupted());

            System.out.println("Apres Thread.interrupted() : " + Thread.currentThread().isInterrupted());

        }, "TEST-STATUT");

        test.start();

        try {
            test.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Surveiller les etats des threads
    public static Thread creerSurveillance(Thread... threads) {

        Thread surveillance = new Thread(() -> {
            boolean travailEnCours = true;
            while (travailEnCours) {
                travailEnCours = false;

                System.out.println("\n--- SURVEILLANCE ---");

                for (Thread t : threads) {
                    System.out.println(t.getName() + " : " + t.getState()
                    );
                    if (t.isAlive()) {
                        travailEnCours = true;
                    }
                }
                try {
                    Thread.sleep(150);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

        }, "SURVEILLANCE");

        // Le thread de surveillance est daemon
        surveillance.setDaemon(true);
        return surveillance;
    }
}
