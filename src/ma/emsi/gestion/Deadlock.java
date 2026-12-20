package ma.emsi.gestion;
import java.util.concurrent.CountDownLatch;

public class Deadlock {
    private static final Object verrouInscriptions = new Object();
    private static final Object verrouResultats = new Object();

    public static void testerDeadlock() throws InterruptedException {

        System.out.println("\n--- TEST DEADLOCK ---");
        CountDownLatch depart = new CountDownLatch(2);
        Thread agent1 = new Thread(() -> {
            synchronized (verrouInscriptions) {
                System.out.println("Agent 1 : verrou inscriptions obtenu");
                depart.countDown();
                attendre(depart);
                synchronized (verrouResultats) {
                    System.out.println("Agent 1 : verrou resultats obtenu");
                }
            }
        }, "Agent-1");

        Thread agent2 = new Thread(() -> {
            synchronized (verrouResultats) {
                System.out.println("Agent 2 : verrou resultats obtenu");
                depart.countDown();
                attendre(depart);
                synchronized (verrouInscriptions) {
                    System.out.println("Agent 2 : verrou inscriptions obtenu");
                }
            }
        }, "Agent-2");

        // Les threads sont daemon pour ne pas bloquer la JVM.
        agent1.setDaemon(true);
        agent2.setDaemon(true);

        agent1.start();
        agent2.start();

        agent1.join(1000);
        agent2.join(1000);

        System.out.println("Etat Agent 1 : " + agent1.getState());
        System.out.println("Etat Agent 2 : " + agent2.getState());

        if (agent1.isAlive() && agent2.isAlive()) {
            System.out.println("Deadlock detecte : les deux threads sont bloques.");
        }
    }

    private static void attendre(CountDownLatch depart) {
        try {
            depart.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void testerCorrection() throws InterruptedException {
        System.out.println("\n--- CORRECTION DU DEADLOCK ---");
        Object verrou1 = new Object();
        Object verrou2 = new Object();

        Thread agent1 = new Thread(() -> {
            synchronized (verrou1) {
                System.out.println("Agent 1 : verrou 1 obtenu");

                synchronized (verrou2) {
                    System.out.println("Agent 1 : verrou 2 obtenu");
                }
            }
        });

        Thread agent2 = new Thread(() -> {
            synchronized (verrou1) {
                System.out.println("Agent 2 : verrou 1 obtenu");

                synchronized (verrou2) {
                    System.out.println("Agent 2 : verrou 2 obtenu");
                }
            }
        });

        agent1.start();
        agent2.start();

        agent1.join();
        agent2.join();

        System.out.println("Les deux agents ont termine sans deadlock.");
    }
}
