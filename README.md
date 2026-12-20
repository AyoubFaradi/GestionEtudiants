# EMSI - Gestion des Étudiants

Travaux pratiques de programmation Java  
EMSI - Semestre 1

## Technologies utilisées

- Java 21
- IntelliJ IDEA
- Java Collections Framework
- Programmation fonctionnelle
- Java Stream API
- Programmation générique (Generics)
- Optional
- Predicate
- Wildcards (`extends` et `super`)
- Java NIO (`Path`, `Files`)
- Gestion des fichiers CSV
- Gestion des exceptions (`try-catch`)
- Encodage UTF-8
- Sauvegarde et restauration des données
- Programmation concurrente avec Threads
- Synchronisation et gestion des ressources partagées
- AtomicInteger et opérations CAS

## Travaux pratiques

### TP1 - Gestion des étudiants

- Classes et objets
- Encapsulation
- Héritage
- Interfaces
- Collections

### TP2 - Programmation fonctionnelle et Records

- Interfaces fonctionnelles
- Expressions Lambda
- Predicate
- Function
- Consumer
- Supplier
- Records

### TP3 - API Stream

- `filter()`
- `map()`
- `forEach()`
- `sorted()`
- `limit()`
- `count()`
- `anyMatch()`
- `allMatch()`
- `max()`
- `average()`
- `partitioningBy()`
- `groupingBy()`
- `reduce()`
- `flatMap()`

### TP5 - La généricité en Java

- Interfaces génériques
- Classes génériques
- Stockage générique avec `Stockage<T>`
- Implémentation avec `ArrayList<T>`
- Copie indépendante des listes
- Méthodes génériques
- Recherche générique avec `Optional<T>`
- Utilisation de `Predicate<T>`
- Wildcards `? extends T` et `? super T`
- Copie d'éléments entre listes de types différents

### TP6 - Gestion des fichiers et persistance des données

- Manipulation des chemins avec `Path` et `resolve()`
- Création des dossiers avec `Files.createDirectories()`
- Lecture et écriture des fichiers CSV
- Utilisation de `BufferedReader` et `BufferedWriter`
- Encodage UTF-8
- Gestion des ressources avec `try-with-resources`
- Validation des données avant l'exportation
- Détection des identifiants en double
- Gestion des lignes invalides lors de l'importation
- Gestion des exceptions avec `IOException`
- Sauvegarde automatique du fichier CSV
- Vérification de l'intégrité du fichier de sauvegarde
- Importation des données dans `StockageMemoire`
- Conservation des données valides en cas d'erreurs d'importation

### TP7 - Threads et programmation concurrente en Java

- Création et gestion des threads avec `Thread` et `Runnable`
- Différence entre `start()` et `run()`
- Cycle de vie des threads : `NEW`, `RUNNABLE`, `TIMED_WAITING`, `WAITING`, `BLOCKED` et `TERMINATED`
- Gestion des priorités avec `setPriority()`
- Coordination des threads avec `join()`
- Comparaison de l'exécution séquentielle et concurrente avec `System.nanoTime()`
- Interruption des threads avec `interrupt()` et `isInterrupted()`
- Différence entre `isInterrupted()` et `Thread.interrupted()`
- Gestion de l'annulation des traitements
- Utilisation des fichiers temporaires et suppression en cas d'échec ou d'annulation
- Threads daemon et non-daemon
- Ressources partagées et conditions de concurrence (*Race Conditions*)
- Sections critiques et problèmes de mise à jour perdue (*Lost Updates*)
- Synchronisation avec `synchronized`
- Utilisation d'un verrou dédié avec `private final Object`
- Visibilité des variables avec `volatile`
- Limites de `volatile` pour les opérations non atomiques
- Gestion des compteurs atomiques avec `AtomicInteger`
- Utilisation de `compareAndSet()` et du principe CAS
- Gestion des stocks et prévention des dépassements de capacité
- Détection et prévention des interblocages (*Deadlocks*)
- Vérification des invariants et de la cohérence des données

## Structure des données

- `data/etudiants.csv` : fichier principal contenant les données des étudiants.
- `backup/etudiants_backup.csv` : copie de sauvegarde du fichier CSV.

## Exécution du projet

1. Ouvrir le projet dans IntelliJ IDEA.
2. Configurer le JDK 21.
3. Ouvrir le package `ma.emsi.gestion`.
4. Exécuter les classes principales suivantes :

- `Main.java`
- `TP2Main.java`
- `TP3Main.java`
- `TP5Main.java`
- `TP6Main.java`
- `TP7Main.java`

## Auteur

Ayoub Faradi

## Établissement

EMSI - École Marocaine des Sciences de l'Ingénieur
