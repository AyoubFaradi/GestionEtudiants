package ma.emsi.gestion;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Inscriptions {

    private static final int CAPACITE = 100;

    // Interface commune aux trois versions
    public interface Promotion {
        boolean inscrire(Etudiant etudiant);
        int compteur();
        List<Etudiant> liste();
    }

    public static class Simple implements Promotion {
        private final List<Etudiant> etudiants = Collections.synchronizedList(new ArrayList<>());
        private int compteur = 0;

        @Override
        public boolean inscrire(Etudiant etudiant) {
            if (etudiants.size() >= CAPACITE) {
                return false;
            }
            if (contientId(etudiant.getId())) {
                return false;
            }
            etudiants.add(etudiant);
            compteur++;
            return true;
        }
        private boolean contientId(int id) {
            synchronized (etudiants) {
                for (Etudiant e : etudiants) {
                    if (e.getId() == id) {
                        return true;
                    }
                }
            }
            return false;
        }
        @Override
        public int compteur() {
            return compteur;
        }
        @Override
        public List<Etudiant> liste() {
            synchronized (etudiants) {
                return new ArrayList<>(etudiants);
            }
        }
    }

    public static class Sync implements Promotion {
        private final List<Etudiant> etudiants = new ArrayList<>();
        private int compteur = 0;
        @Override
        public synchronized boolean inscrire(Etudiant etudiant) {
            if (etudiants.size() >= CAPACITE) {
                return false;
            }
            for (Etudiant e : etudiants) {
                if (e.getId() == etudiant.getId()) {
                    return false;
                }
            }
            etudiants.add(etudiant);
            compteur++;
            return true;
        }

        @Override
        public synchronized int compteur() {
            return compteur;
        }

        @Override
        public synchronized List<Etudiant> liste() {
            return new ArrayList<>(etudiants);
        }
    }

    public static class Bloc implements Promotion {
        private final List<Etudiant> etudiants = new ArrayList<>();
        private int compteur = 0;
        private final Object verrou = new Object();

        @Override
        public boolean inscrire(Etudiant etudiant) {
            synchronized (verrou) {

                if (etudiants.size() >= CAPACITE) {
                    return false;
                }

                for (Etudiant e : etudiants) {
                    if (e.getId() == etudiant.getId()) {
                        return false;
                    }
                }
                etudiants.add(etudiant);
                compteur++;
                return true;
            }
        }

        @Override
        public int compteur() {
            synchronized (verrou) {
                return compteur;
            }
        }

        @Override
        public List<Etudiant> liste() {
            synchronized (verrou) {
                return new ArrayList<>(etudiants);
            }
        }
    }

    // CREATION DES AGENTS

    private static Thread[] creerAgents(Promotion promotion,AtomicInteger acceptes) {
        Thread agentA = new Thread(() -> {
            for (int id = 1000; id <= 1039; id++) {
                inscrireEtudiant(promotion, id, acceptes);
            }
        }, "Agent-A");

        Thread agentB = new Thread(() -> {
            for (int id = 1100; id <= 1134; id++) {
                inscrireEtudiant(promotion, id, acceptes);
            }
        }, "Agent-B");

        Thread agentC = new Thread(() -> {
            for (int id = 1200; id <= 1234; id++) {
                inscrireEtudiant(promotion, id, acceptes);
            }
        }, "Agent-C");

        return new Thread[]{agentA, agentB, agentC};
    }

    private static void inscrireEtudiant(Promotion promotion,int id,AtomicInteger acceptes) {
        Etudiant etudiant = new Etudiant(id,"Etudiant-" + id,12.0
        );
        boolean resultat = promotion.inscrire(etudiant);
        if (resultat) {
            acceptes.incrementAndGet();
            System.out.println("Inscription acceptee : " + id);
        } else {
            System.out.println("Inscription refusee : " + id);
        }
    }

    // LANCEMENT ET BILAN DES INSCRIPTIONS
    public static void lancerAgents(Promotion promotion)
            throws InterruptedException {
        AtomicInteger acceptes = new AtomicInteger(0);
        Thread[] agents = creerAgents(promotion, acceptes);

        for (Thread agent : agents) {
            agent.start();
        }

        for (Thread agent : agents) {
            agent.join();
        }

        afficherBilan(promotion, acceptes.get());
    }

    private static void afficherBilan(Promotion promotion,int acceptes) {

        List<Etudiant> liste = promotion.liste();
        int effectif = liste.size();
        int compteur = promotion.compteur();
        Set<Integer> identifiants = new HashSet<>();

        for (Etudiant e : liste) {
            identifiants.add(e.getId());
        }

        boolean uniques = identifiants.size() == effectif;
        int refusees = 110 - acceptes;
        int restantes = CAPACITE - compteur;
        boolean invariants = effectif <= CAPACITE && uniques && acceptes == effectif && effectif == compteur && restantes >= 0;

        System.out.println("\n--- BILAN DES INSCRIPTIONS ---");
        System.out.println("Demandes : 110");
        System.out.println("Acceptees : " + acceptes);
        System.out.println("Refusees : " + refusees);
        System.out.println("Effectif reel : " + effectif);
        System.out.println("Compteur : " + compteur);
        System.out.println("Places restantes : " + restantes);
        System.out.println("Identifiants uniques : " + uniques);
        System.out.println("Invariants respectes : " + invariants);
    }

    // TEST RACE CONDITION SUR UN COMPTEUR
    public static void testerRaceConditionCompteur()
            throws InterruptedException {
        System.out.println("\n--- RACE CONDITION COMPTEUR ---");
        int[] compteur = {0};

        Thread agentA = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                compteur[0]++;
            }
        });
        Thread agentB = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                compteur[0]++;
            }
        });

        agentA.start();
        agentB.start();

        agentA.join();
        agentB.join();

        System.out.println("Resultat obtenu : " + compteur[0]);
        System.out.println("Resultat attendu : 200000");
    }
    //TEST VOLATILE

    public static void testerVolatile() throws InterruptedException {
        System.out.println("\n--- TEST VOLATILE ---");
        class Etat {volatile boolean ouvert = true;volatile int compteur = 0;}

        Etat etat = new Etat();
        Thread surveillance = new Thread(() -> {
            while (etat.ouvert) {
                // Attente de fermeture
            }
            System.out.println("Fermeture detectee.");
        });
        surveillance.start();
        Thread.sleep(200);
        etat.ouvert = false;

        surveillance.join();

        Thread agentA = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                etat.compteur++;
            }
        });
        Thread agentB = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                etat.compteur++;
            }
        });
        agentA.start();
        agentB.start();

        agentA.join();
        agentB.join();

        System.out.println("Compteur volatile : " + etat.compteur);
        System.out.println("Resultat attendu : 200000");
    }

    // TEST ATOMIC INTEGER

    public static void testerAtomicInteger() {
        System.out.println("\n--- TEST ATOMIC INTEGER ---");
        AtomicInteger compteur = new AtomicInteger(10);
        System.out.println("get() : " + compteur.get());
        compteur.set(20);
        System.out.println("set(20) : " + compteur.get());
        System.out.println("incrementAndGet() : " + compteur.incrementAndGet());
        System.out.println("getAndIncrement() : " + compteur.getAndIncrement());
        System.out.println("Valeur actuelle : " + compteur.get());
        System.out.println("decrementAndGet() : " + compteur.decrementAndGet());
        System.out.println("addAndGet(5) : " + compteur.addAndGet(5));
    }

    // STOCK NAIF

    static class StockNaif {
        int places;
        StockNaif(int places) {
            this.places = places;
        }
        boolean reserver() {
            if (places > 0) {
                places--;
                return true;
            }
            return false;
        }
    }

    // TEST DU STOCK NAIF

    public static void testerStock() throws InterruptedException {
        System.out.println("\n--- STOCK NAIF : 100 PLACES ---");
        StockNaif stock100 = new StockNaif(100);

        Thread agentA = new Thread(() -> {
            System.out.println("Agent A : " + stock100.reserver());
        });

        Thread agentB = new Thread(() -> {
            System.out.println("Agent B : " + stock100.reserver());
        });

        agentA.start();
        agentB.start();

        agentA.join();
        agentB.join();

        System.out.println("Places restantes : " + stock100.places);

        System.out.println("\n--- STOCK NAIF : 1 PLACE ---");

        StockNaif stockUnePlace = new StockNaif(1);

        CountDownLatch verification = new CountDownLatch(2);
        CountDownLatch depart = new CountDownLatch(1);

        Runnable demande = () -> {

            boolean disponible = stockUnePlace.places > 0;

            verification.countDown();

            try {
                depart.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (disponible) {
                stockUnePlace.places--;
                System.out.println(Thread.currentThread().getName() + " : true"
                );
            } else {
                System.out.println(Thread.currentThread().getName() + " : false"
                );
            }
        };

        Thread agentC = new Thread(demande, "Demande-C");
        Thread agentD = new Thread(demande, "Demande-D");

        agentC.start();
        agentD.start();

        verification.await();
        depart.countDown();

        agentC.join();
        agentD.join();

        System.out.println("Places restantes : " + stockUnePlace.places);

        // Test CAS
        System.out.println("\n--- STOCK CAS : 1 PLACE ---");
        StockCAS stockCAS = new StockCAS(1);
        Thread agentE = new Thread(() -> {
            System.out.println("Demande E : " + stockCAS.reserver());
        });

        Thread agentF = new Thread(() -> {
            System.out.println("Demande F : " + stockCAS.reserver());
        });

        agentE.start();
        agentF.start();

        agentE.join();
        agentF.join();
        System.out.println("Places restantes : " + stockCAS.places());
    }

    // STOCK AVEC CAS

    static class StockCAS {
        private final AtomicInteger places;
        StockCAS(int places) {
            this.places = new AtomicInteger(places);
        }

        boolean reserver() {
            while (true) {
                int actuel = places.get();
                if (actuel <= 0) {
                    return false;
                }
                if (places.compareAndSet(actuel, actuel - 1)) {
                    return true;
                }
            }
        }
        int places() {
            return places.get();
        }
    }
}
